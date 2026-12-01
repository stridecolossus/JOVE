package org.sarge.jove.model;

import static org.sarge.jove.util.Validation.requireOneOrMore;

import java.util.*;

/**
 * An <i>index type</i> specifies the element byte size of an index.
 * @author Sarge
 */
public enum IndexType {
	BYTE(Byte.BYTES),
	SHORT(Short.BYTES),
	INTEGER(Integer.BYTES);

	private final int bytes;

	private IndexType(int bytes) {
		this.bytes = requireOneOrMore(bytes);
	}

	/**
	 * @return Number of bytes per index element
	 */
	public int bytes() {
		return bytes;
	}

	/**
	 * @return Maximum number of vertices supported by this index
	 */
	public long maximum() {
		return 1L << bytes * Byte.SIZE;
	}

	/**
	 * Determines the smallest index type that supports the given number of vertices.
	 * @param vertices Vertex count
	 * @return Minimum index
	 * @throws NoSuchElementException if the number of vertices is larger than {@link #INTEGER}
	 */
	public static IndexType minimum(long vertices) {
		return Arrays
				.stream(IndexType.values())
				.dropWhile(type -> vertices > type.maximum())
				.findAny()
				.orElseThrow();
	}
}
