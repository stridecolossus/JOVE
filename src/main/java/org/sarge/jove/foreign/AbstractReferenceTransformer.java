package org.sarge.jove.foreign;

import java.lang.foreign.*;
import java.util.function.Function;

/**
 * Skeleton implementation for reference types marshalled as a {@link MemorySegment}.
 * The {@link #marshal(Object, SegmentAllocator)} method returns the special {@link MemorySegment#NULL} value for {@code null} references.
 * @param <T> Reference type
 * @author Sarge
 */
public abstract class AbstractReferenceTransformer<T> implements Transformer<T, MemorySegment> {
	@Override
	public MemoryLayout layout() {
		return ValueLayout.ADDRESS;
	}

	@Override
	public MemorySegment marshal(T arg, SegmentAllocator allocator) {
		if(arg == null) {
			return MemorySegment.NULL;
		}
		else {
			return marshalNonNull(arg, allocator);
		}
	}

	/**
	 * Marshals a non-null reference.
	 * @param arg			Argument
	 * @param allocator		Allocator
	 * @return Native value
	 */
	protected abstract MemorySegment marshalNonNull(T arg, SegmentAllocator allocator);

	@Override
	public Function<MemorySegment, T> unmarshal() {
		throw new UnsupportedOperationException();
	}
}
