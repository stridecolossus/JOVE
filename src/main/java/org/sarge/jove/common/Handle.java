package org.sarge.jove.common;

import java.lang.foreign.*;
import java.util.List;
import java.util.function.Function;
import java.util.stream.IntStream;

import org.sarge.jove.foreign.AbstractReferenceTransformer;

/**
 * A <i>handle</i> is an immutable wrapper for a native memory address.
 * @author Sarge
 */
public record Handle(MemorySegment address) {
	/**
	 * Constructor.
	 * @param address Memory address
	 * @throws NullPointerException if {@link #address} is {@code null} or {@link MemorySegment#NULL}
	 */
	public Handle {
		if(MemorySegment.NULL.equals(address)) {
			throw new NullPointerException();
		}
		address = address.asReadOnly();
	}

	/**
	 * Constructor given a literal address.
	 * @param address Memory address
	 */
	public Handle(long address) {
		this(MemorySegment.ofAddress(address));
	}

	@Override
	public final String toString() {
		return "0x" + Long.toHexString(address.address());
	}

	/**
	 * Helper.
	 * Unmarshals an array of the given length from this handle.
	 * @param <T> Element type
	 * @param length		Array length
	 * @param mapper		Element mapper
	 * @return Array as a list
	 */
	public <T> List<T> array(int length, Function<MemorySegment, T> mapper) {
		final MemorySegment array = address.reinterpret(ValueLayout.ADDRESS.byteSize() * length);

		return IntStream
				.range(0, length)
				.mapToObj(n -> array.getAtIndex(ValueLayout.ADDRESS, n))
				.map(mapper)
				.toList();
	}

	/**
	 * Native transformer for a handle.
	 */
	public static class HandleTransformer extends AbstractReferenceTransformer<Handle> {
		@Override
		protected MemorySegment marshalNonNull(Handle handle, SegmentAllocator allocator) {
			return handle.address();
		}

		@Override
		public Function<MemorySegment, Handle> unmarshal() {
			return Handle::new;
		}
	}
}
