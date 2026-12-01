package org.sarge.jove.foreign;

import static java.util.Objects.requireNonNull;

import java.lang.foreign.*;
import java.lang.foreign.MemoryLayout.PathElement;
import java.lang.invoke.*;
import java.lang.invoke.MethodHandles.Lookup;
import java.lang.reflect.Field;
import java.util.List;
import java.util.function.Predicate;

/**
 * A <i>field mapping</i> marshals a structure field to/from off-heap memory.
 * @author Sarge
 */
@SuppressWarnings("rawtypes")
class FieldMapping {
	private final Transformer transformer;
	private final VarHandle handle;
	private final FieldMarshal marshal;

	/**
	 * Constructor.
	 * @param local			Structure field
	 * @param transformer	Transformer
	 * @param foreign		Off-heap field
	 */
	public FieldMapping(VarHandle handle, Transformer transformer, FieldMarshal marshal) {
		this.handle = requireNonNull(handle);
		this.transformer = requireNonNull(transformer);
		this.marshal = requireNonNull(marshal);
	}

	/**
	 * Marshals this structure field.
	 * @param structure		Structure
	 * @param address		Off-heap memory
	 * @param allocator		Allocator
	 */
	@SuppressWarnings("unchecked")
	public void marshal(NativeStructure structure, MemorySegment address, SegmentAllocator allocator) {
		final Object arg = handle.get(structure);
		final Object value = transformer.marshal(arg, allocator);
		marshal.marshal(value, address);
	}

	/**
	 * Unmarshals this field to the given structure.
	 * @implNote Skips final fields
	 * @param address			Off-heap structure
	 * @param structure			Structure instance
	 */
	public void unmarshal(MemorySegment address, NativeStructure structure) {
		// TODO - skip final fields? using field.isAccessModeSupported(AccessMode.SET)
		final Object value = marshal.unmarshal(address);
//		final Object result = marshal.unmarshal(address, transformer);
		final Object result = transformer.unmarshal().apply(value);
		handle.set(structure, result);
	}

//	/**
//	 * @return Unmarshalled structure field value
//	 */
//	@SuppressWarnings("unchecked")
//	private Object unmarshal(MemorySegment address) {
//		final Object value = foreign.get(address);
//		if(MemorySegment.NULL.equals(value)) {
//			return null;
//		}
//		else {
//			return transformer.unmarshal().apply(value);
//		}
//	}

	@Override
	public String toString() {
		return String.format("FieldMapping[handle=%s transformer=%s marshal=%s]", handle, transformer, marshal);
	}

	/**
	 * Builder for the field mappings of a structure.
	 */
	static class Builder {
		private final Lookup lookup = MethodHandles.lookup();
		private final Class<? extends NativeStructure> type;
		private final GroupLayout layout;
		private final Registry registry;

		/**
		 * Constructor.
		 * @param type			Structure type
		 * @param layout		Memory layout
		 * @param registry		Transformer registry
		 */
		public Builder(Class<? extends NativeStructure> type, GroupLayout layout, Registry registry) {
			this.type = requireNonNull(type);
			this.layout = requireNonNull(layout);
			this.registry = requireNonNull(registry);
		}

		/**
		 * Builds the field mappings for this structure.
		 * @return Field mappings
		 * @throws IllegalArgumentException if any layout member is anonymous or not present in the structure
		 * @throws IllegalArgumentException if the type of any structure field is not supported
		 */
		public List<FieldMapping> mappings() {
			return layout
					.memberLayouts()
					.stream()
					.filter(Predicate.not(member -> member instanceof PaddingLayout))
					.map(this::mapping)
					.toList();
		}

		/**
		 * Builds the mapping for the given structure member.
		 * @param member Structure member
		 * @return Field mapping
		 */
		FieldMapping mapping(MemoryLayout member) {
			final String name = name(member);
			final VarHandle local = local(name);
			final var transformer = transformer(local, name);
			final FieldMarshal marshal = marshaller(member, name);
			return new FieldMapping(local, transformer, marshal);
		}

		/**
		 * @return Name of the given structure field
		 */
		private String name(MemoryLayout member) {
			return member.name().orElseThrow(() -> new IllegalArgumentException("Structure member cannot be anonymous: type=%s member=%s".formatted(type, member)));
		}

		/**
		 * Retrieves a handle for the structure field with the given member name.
		 * @param name Field name
		 * @return Field handle
		 * @throws IllegalArgumentException if the field is not declared in the structure
		 * @throws RuntimeException if the field cannot be accessed
		 */
		private VarHandle local(String name) {
			try {
				final Field field = type.getField(name);
				return lookup.unreflectVarHandle(field);
			}
			catch(NoSuchFieldException e) {
				throw new IllegalArgumentException("Unknown structure field %s::%s".formatted(type, name));
			}
			catch(Exception e) {
				throw new RuntimeException(e);
			}
		}

		/**
		 * Determines the transformer for the given structure field.
		 * @param name		Field name
		 * @param local		Structure field
		 * @return Transformer
		 * @throws IllegalArgumentException if the field type is unsupported
		 */
		private Transformer transformer(VarHandle local, String name) {
			try {
				return registry.transformer(local.varType());
			}
			catch(IllegalArgumentException e) {
				final String message = String.format("Unsupported type %s for field %s::%s", local.varType(), type, name);
				throw new IllegalArgumentException(message, e);
			}
		}

		/**
		 *
		 * @param member		Field layout
		 * @param name			Field name
		 * @return Off-heap handle
		 */
		private FieldMarshal marshaller(MemoryLayout member, String name) {
			final PathElement path = PathElement.groupElement(name);
			return switch(member) {
				case ValueLayout _ -> {
					final VarHandle handle = layout.varHandle(path);
					yield new SimpleFieldMarshal(handle);
				}

				case SequenceLayout seq	-> {

//					final VarHandle handle = member.arrayElementVarHandle();

					//System.out.println("type=%s member=%s path=%s seq=%s".formatted(type, member, path, seq));

					final long length = seq.elementCount();
					final long offset = seq.byteOffset();
					final long size = seq.byteSize();
					yield new SliceFieldMarshal(offset, size);
				}

				//case GroupLayout nested		-> nested(path, nested);
				//default -> throw new IllegalArgumentException("Unsupported structure field layout: " + member);
				default -> throw new RuntimeException();
			};
		}

	}
}


/**
 *
 * example use cases:
 *
 * out-going
 *
 * VkImageBlit
 *  	MemoryLayout.sequenceLayout(2, MemoryLayout.structLayout(
 *  	only (?) out-going structure with fixed size arrays (of structure)
 *
 * by-reference / in-coming
 *
 * VkLayerProperties
 * 		MemoryLayout.sequenceLayout(256, JAVA_BYTE).withName("layerName")
 * 		String
 *
 * VkPhysicalDeviceMemoryProperties
 * 		MemoryLayout.sequenceLayout(32, MemoryLayout.structLayout
 * 		VkMemoryType[]
 *
 * VkPhysicalDeviceLimits
 * 		MemoryLayout.sequenceLayout(3, JAVA_INT).withName("maxComputeWorkGroupCount")
 *		int[]
 *
 */

///**
//* Creates a field marshaller for an array.
//* <p>
//* Note that if the structure field is <b>not</b> an array type this implementation delegates to a simple {@link SliceFieldMarshal}.
//* This allows compound types such as {@link String} to be transparently marshalled to/from an off-heap array.
//* <p>
//* @param path			Field path
//* @param type			Field type
//* @param sequence		Sequence layout
//* @return Array field marshaller
//*/
//private FieldMarshal sequence(PathElement path, Class<?> type, SequenceLayout sequence) {
//	final long offset = layout.byteOffset(path);
//	final long size = sequence.byteSize();
//
//	if(type.isArray()) {
//		// Create array field marshaller
//		final Class<?> component = type.componentType();
//		final int count = (int) sequence.elementCount();
//		return new ArrayFieldMarshal(offset, size, component, count);
//	}
//	else {
//		// Otherwise transparently marshal to a compound type, i.e. string
//		return new SliceFieldMarshal(offset, size);
//	}
//}
//
///**
//* Creates a nested structure field marshaller.
//* @param path			Field path
//* @param nested		Nested structure layout
//* @return Nested field marshaller
//*/
//private FieldMarshal nested(PathElement path, GroupLayout nested) {
//	final long offset = layout.byteOffset(path);
//	final long size = nested.byteSize();
//	return new SliceFieldMarshal(offset, size) {
//		@SuppressWarnings("rawtypes")
//		@Override
//		public void marshal(Object value, Transformer transformer, MemorySegment address, SegmentAllocator allocator) {
//			if(value == null) {
//				return;
//			}
//
//			// TODO...
//			final var structure = (StructureTransformer) transformer;
//			structure.marshal((NativeStructure) value, slice(address), allocator);
//			// ...TODO
//		}
//	};
//}
//}

/**
 *
 * 							parameter				structure field
 *
 * primitive				-						-
 * integer enumeration		-						-
 * bitfield					-						-
 *
 * handle					pointer					-
 * native object			pointer					n/a
 * string					pointer/special			pointer/special
 * native reference			special					n/a
 *
 * structure				allocate				-
 *
 * primitive array			allocate				-
 * structure array			allocate				-
 * reference array			allocate				-
 *
 * ---------------
 *
 * TRANSFORMER USE CASES
 *
 * primitives
 * - VALUE layout
 * - transform: none
 * - parameter: does not allocate
 * - field: does not allocate
 *
 * simple reference
 * - ADDRESS layout
 * - transform: arg -> MemorySegment
 * - parameter: does not allocate
 * - field: does not allocate
 *
 * string
 * - ADDRESS layout
 * - transform: string -> allocateFrom() -> MemorySegment
 * - parameter: does not allocate
 * - field: does not allocate
 *
 * structure
 * - transform: field[]
 * - parameter: structure layout -> address
 * - field: does not allocate -> group layout
 * => address as transformer argument?
 *
 * primitive array
 * - element transform: ???
 * - parameter: allocated, POINTER (???)
 * - field: fixed, not allocated, sequence layout [primitive]
 *
 * handle array
 * - element transform: handle
 * - parameter: allocated, ADDRESS[]
 * - field: fixed, not allocated, sequence[ADDRESS]
 *
 * structure array
 * - element transform: structure, not allocated
 * - parameter: allocated, layout[]
 * - field: fixed, not allocated, sequence[structure]
 *
 * -----------------------
 *
 * PARAMETER
 *
 * primitive	transformer
 * reference	transformer -> MemorySegment
 * array		allocate array -> ADDRESS, iterate elements
 * structure	allocate structure, iterate fields
 *
 * BY REFERENCE PARAMETER
 *
 * integer		special
 * pointer		special
 * array		allocate array -> ADDRESS, iterate elements
 * structure	allocate structure, iterate fields
 *
 * STRUCTURE FIELD
 *
 * value		transformer
 * address		transformer -> MemorySegment
 * sequence *
 * - primitive	iterate -> value[]
 * - handle		iterate -> address[]
 * - structure	iterate -> structure[]
 * group *
 * - ref		iterate fields
 * - nested		???
 *
 * where * = off-heap memory is ALREADY allocated => address is not allocated by transformer, but passed as an argument (?)
 *
 * =>
 *
 * - parameter 'extends' structure field, + allocation for sequence/group
 *
 * - transformer for primitives and domain types only
 *
 *
 * => => =>
 *
 * so major difference between atomic values (primitives, references) and block types (array, structure)
 * atomic - no allocation, returns T -> N
 * block  - parameters allocate off-heap memory N, pass T/N to transformer
 *
 * implies 2 x behaviour when:
 * 1. initially allocation of off-heap memory for parameters
 * 2. allocation of block types when recursively marshalling
 * 3. whether atomic: T -> N or block: accept(T, N) during marshalling
 *
 *
 */


//* 						block?	pointer?	allocates?
//		 *
//		 * REFERENCE TYPES:
//		 *
//		 * handle				n		y			n
//		 * native object		n		y			n
//		 * reference			n		y			y (?)
//		 * string				n		y			y				pointer or char[]
//		 *
//		 * PRIMITIVES:
//		 *
//		 * integer enum			n		n			n
//		 * bitfield				n		n			n
//		 * primitive			n		n			n
//		 *
//		 * BLOCK TYPES:
//		 *
//		 * structure			y		n			y				allocates if parameter, can be pointer to structure
//		 * array				y		n (?)		y				allocates if parameter
//		 *
