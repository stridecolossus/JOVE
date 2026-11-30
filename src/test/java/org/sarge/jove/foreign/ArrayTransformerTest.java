package org.sarge.jove.foreign;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.lang.foreign.*;

import org.junit.jupiter.api.*;
import org.sarge.jove.common.Handle;
import org.sarge.jove.common.Handle.HandleTransformer;

class ArrayTransformerTest {
	private ArrayTransformer transformer;
	private SegmentAllocator allocator;

	@BeforeEach
	void before() {
		allocator = Arena.ofAuto();
		transformer = new ArrayTransformer(new HandleTransformer());
	}

	@Test
	void empty() {
		assertEquals(MemorySegment.NULL, transformer.marshal(null, allocator));
	}

	@Test
	void marshal() {
		final Handle[] array = {
			new Handle(1L),
			new Handle(2L)
		};
		final MemorySegment memory = transformer.marshal(array, allocator);
		assertEquals(2 * 8, memory.byteSize());
		assertEquals(MemorySegment.ofAddress(1L), memory.getAtIndex(AddressLayout.ADDRESS, 0L));
		assertEquals(MemorySegment.ofAddress(2L), memory.getAtIndex(AddressLayout.ADDRESS, 1L));
	}

	@Test
	void marshalNullElement() {
		final Handle[] array = {null};
		final MemorySegment memory = transformer.marshal(array, allocator);
		assertEquals(1 * 8, memory.byteSize());
		assertEquals(MemorySegment.NULL, memory.getAtIndex(AddressLayout.ADDRESS, 0L));
	}
}
