package org.sarge.jove.foreign;

import static org.sarge.jove.util.Validation.*;

import java.lang.foreign.MemorySegment;

/**
 * A <i>slice field marshal</i> marshals a block type (TODO ???) to/from off-heap memory.
 * @author Sarge
 */
@SuppressWarnings("rawtypes")
public class SliceFieldMarshal implements FieldMarshal {
	private final long offset, size;

	/**
	 * Constructor.
	 * @param offset		Field offset
	 * @param size			Field size
	 */
	public SliceFieldMarshal(long offset, long size) {
		this.offset = requireZeroOrMore(offset);
		this.size = requireOneOrMore(size);
	}

	@Override
	public void marshal(Object value, MemorySegment address) {
		// Skip empty values
		if(value == null) {
			return;
		}

		final MemorySegment slice = address.asSlice(offset, size);
		slice.copyFrom((MemorySegment) value);
	}

	@Override
	public Object unmarshal(MemorySegment address) {
		// TODO
		return null;
	}
}
