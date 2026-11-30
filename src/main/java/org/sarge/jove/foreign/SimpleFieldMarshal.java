package org.sarge.jove.foreign;

import java.lang.foreign.MemorySegment;
import java.lang.invoke.VarHandle;

/**
 * An <i>simple field marshal</i> marshals a primitive or reference type using a {@link VarHandle}.
 * @author Sarge
 */
class SimpleFieldMarshal implements FieldMarshal {
	private final VarHandle handle;

	/**
	 * Constructor.
	 * @param handle Off-heap field handle
	 */
	public SimpleFieldMarshal(VarHandle handle) {
		this.handle = Transformer.removeOffset(handle);
	}

	@SuppressWarnings({"unchecked", "rawtypes"})
	@Override
	public void marshal(Object value, MemorySegment address) {
		handle.set(address, value);
	}
//	public void marshal(Object value, Transformer transformer, MemorySegment address, SegmentAllocator allocator) {
//		final Object result = transformer.marshal(value, allocator);
//		handle.set(address, result);
//	}

	@SuppressWarnings({"unchecked", "rawtypes"})
	@Override
	public Object unmarshal(MemorySegment address) {
		final Object value = handle.get(address);
		if(MemorySegment.NULL.equals(value)) {
			return null;
		}
		else {
			return value;
		}
	}
//	public Object unmarshal(MemorySegment address, Transformer transformer) {
//		// Retrieve off-heap field value
//		final Object value = handle.get(address);
//
//		// Skip empty fields
//		if(MemorySegment.NULL.equals(value)) {
//			return null;
//		}
//
//		// Unmarshal field
//		return transformer.unmarshal().apply(value);
//	}

	@Override
	public String toString() {
		return String.format("SimpleFieldMarshal[handle=%s]", handle);
	}
}
