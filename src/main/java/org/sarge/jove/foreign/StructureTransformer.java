package org.sarge.jove.foreign;

import static java.util.Objects.requireNonNull;

import java.lang.foreign.*;
import java.lang.reflect.Constructor;
import java.util.List;
import java.util.function.*;

/**
 * Transformer for native structures.
 * @author Sarge
 */
public class StructureTransformer extends AbstractReferenceTransformer<NativeStructure> {
	private final Supplier<NativeStructure> factory;
	private final GroupLayout layout;
	private final List<FieldMapping> mappings;

	/**
	 * Constructor.
	 * @param factory		Factory for new instances
	 * @param layout		Structure layout
	 * @param mappings		Field mappings
	 */
	StructureTransformer(Supplier<NativeStructure> factory, GroupLayout layout, List<FieldMapping> mappings) {
		this.factory = requireNonNull(factory);
		this.layout = requireNonNull(layout);
		this.mappings = List.copyOf(mappings);
	}

	@Override
	public MemoryLayout layout() {
		return layout;
	}

	@Override
	protected MemorySegment marshalNonNull(NativeStructure structure, SegmentAllocator allocator) {
		final MemorySegment address = allocator.allocate(layout);
		// TODO - no need to actually marshal if by-reference parameter, but how do we know? => simply don't invoke? just allocate empty.
		for(FieldMapping f : mappings) {
			f.marshal(structure, address, allocator);
		}
		return address;
	}

	@Override
	public Function<MemorySegment, NativeStructure> unmarshal() {
		return address -> {
			final NativeStructure structure = factory.get();
			unmarshal(address, structure);
			return structure;
		};
	}

	/**
	 * Unmarshals from off-heap memory to the given structure.
	 * @param address		Off-heap memory
	 * @param structure		Structure to update
	 */
	public void unmarshal(MemorySegment address, NativeStructure structure) {
		for(FieldMapping f : mappings) {
			f.unmarshal(address, structure);
		}
	}

//	/**
//	 * Accesses off-heap elements using memory slicing.
//	 */
//	private class StructureElementAccessor implements ElementAccessor {
//		private final long size = layout.byteSize();
//
//		@Override
//		public void set(MemorySegment address, int index, Object element) {
//			final MemorySegment slice = get(address, index);
//			slice.copyFrom((MemorySegment) element);
//		}
//
//		@Override
//		public MemorySegment get(MemorySegment address, int index) {
//			return address.asSlice(index * size, size);
//		}
//	}

	/**
	 * Transformer factory for native structures.
	 * TODO - failure cases
	 */
	public static class StructureTransformerFactory implements Registry.TransformerFactory<NativeStructure> {
		private final Registry registry;

		/**
		 * Constructor.
		 * @param registry Transformer registry for structure fields
		 */
		public StructureTransformerFactory(Registry registry) {
			this.registry = requireNonNull(registry);
		}

		@Override
		public StructureTransformer transformer(Class<? extends NativeStructure> type) {
			final Supplier<NativeStructure> factory = factory(type);
			final GroupLayout layout = factory.get().layout();
			final var builder = new FieldMapping.Builder(type, layout, registry);
			return new StructureTransformer(factory, layout, builder.mappings());
		}

		/**
		 * Creates a factory for the given structure using the default constructor.
		 */
		private static Supplier<NativeStructure> factory(Class<? extends NativeStructure> type) {
			// Reflect default constructor
			final Constructor<? extends NativeStructure> constructor;
			try {
				constructor = type.getConstructor();
			}
			catch(NoSuchMethodException e) {
				throw new IllegalArgumentException("Cannot find default constructor: " + type, e);
			}

			// Create factory
			return () -> {
				try {
					return constructor.newInstance();
				}
				catch(Exception e) {
					throw new RuntimeException("Cannot instantiate structure: " + type, e);
				}
			};
		}
	}
}
