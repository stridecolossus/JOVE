package org.sarge.jove.util;

import static java.util.stream.Collectors.toSet;

import java.lang.foreign.*;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.IntStream;

import org.sarge.jove.foreign.Transformer;
import org.sarge.jove.util.IntEnum.ReverseMapping;

/**
 * A <i>bit field</i> represents a set of enumeration constants represented as a native compacted integer.
 * @see IntEnum
 * @param <E> Enumeration type
 * @author Sarge
 */
public record BitField<E extends IntEnum>(int bits) {
	/**
	 * Constructor given a set of constants.
	 * @param values Enumeration constants
	 */
	public BitField(Set<E> values) {
		this(reduce(values));
	}

	/**
	 * Reduces the given set of constants to a compacted integer.
	 * @param values Enumeration constants
	 * @return Bitfield
	 */
	private static int reduce(Set<? extends IntEnum> values) {
		return values
				.stream()
				.mapToInt(IntEnum::value)
				.sum();
	}

	/**
	 * Convenience constructor given an array of enumeration constants.
	 * @param values Enumeration constants
	 */
	@SafeVarargs
	public BitField(E... values) {
		this(Set.of(values));
	}

	/**
	 * @param that Bitfield
	 * @return Whether this bitfield contains the given bitfield
	 * @see #contains(int)
	 */
	public boolean contains(BitField<E> that) {
		return contains(that.bits);
	}

	/**
	 * @param mask Bit mask
	 * @return Whether this bitfield contains the given mask
	 * @see #contains(BitField)
	 */
	public boolean contains(int mask) {
		return (bits & mask) == mask;
	}

	/**
	 * Expands the set of enumeration constants from this bitfield.
	 * @param mapping Enumeration mapping
	 * @return Constants
	 */
	public Set<E> enumerate(ReverseMapping<E> mapping) {
		return IntStream
				.range(0, Integer.SIZE - Integer.numberOfLeadingZeros(bits))
				.map(n -> 1 << n)
				.filter(n -> (bits & n) == n)
				.mapToObj(mapping::map)
				.collect(toSet());
	}

	@Override
	public String toString() {
		return Integer.toBinaryString(bits);
	}

	/**
	 * Native transformer for an enumeration bitfield.
	 */
	@SuppressWarnings("rawtypes")
	public static class BitFieldTransformer implements Transformer<BitField, Integer> {
		@Override
		public MemoryLayout layout() {
			return ValueLayout.JAVA_INT;
		}

		@Override
		public Integer marshal(BitField bitfield, SegmentAllocator allocator) {
			if(bitfield == null) {
				return 0;
			}
			else {
				return bitfield.bits();
			}
		}

		@Override
		public Function<Integer, BitField> unmarshal() {
			return BitField::new;
		}
	}
}
