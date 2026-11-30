package org.sarge.jove.foreign;

import java.lang.foreign.*;
import java.lang.invoke.*;
import java.util.function.Function;

/**
 * A <i>transformer</i> marshals a domain type to/from its corresponding native representation.
 * @param <T> Domain type
 * @param <N> Native representation
 * @author Sarge
 */
public interface Transformer<T, N> {
    /**
     * @return Memory layout of the native type
     */
	MemoryLayout layout();

	/**
	 * Marshals a method argument to its off-heap representation.
	 * @param arg			Argument
	 * @param allocator		Off-heap allocator
	 * @return Off-heap argument
	 */
	N marshal(T arg, SegmentAllocator allocator);

	/**
	 * Provides a function to unmarshal an off-heap return value.
	 * @return Unmarshalling function
	 * @throws UnsupportedOperationException if the domain type cannot be returned from a native method
	 */
	Function<N, T> unmarshal();

//	/**
//	 * Provides an array transformer for this native type
//	 * @return Array transformer
//	 */
//	default AbstractArrayTransformer array() {
//		return new DefaultArrayTransformer(this);
//	}
//
//	/**
//	 * Provides a consumer to update a by-reference parameter after invocation.
//	 * @return Update function
//	 * @throws UnsupportedOperationException if the native type cannot be returned as a by-reference parameter
//	 */
//	default BiConsumer<MemorySegment, T> update() {
//		throw new UnsupportedOperationException();
//	}

    /**
     * Helper.
     * Injects a zero byte offset coordinate into the given method handle at index <b>one</b>.
     * @param handle Method handle
     * @return Method handle without an offset
     * @see MethodHandles#insertCoordinates(VarHandle, int, Object...)
     */
	static VarHandle removeOffset(VarHandle handle) {
		return MethodHandles.insertCoordinates(handle, 1, 0L);
	}
}
