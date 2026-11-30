package org.sarge.jove.foreign;

import static java.lang.foreign.ValueLayout.JAVA_INT;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.*;

class PrimitiveTransformerTest {
	private PrimitiveTransformer<Integer> transformer;

	@BeforeEach
	void before() {
		transformer = new PrimitiveTransformer<>(JAVA_INT);
	}

	@Test
	void layout() {
		assertEquals(JAVA_INT, transformer.layout());
	}

	@Test
	void marshal() {
		assertEquals(3, transformer.marshal(3, null));
	}

	@Test
	void empty() {
		assertThrows(AssertionError.class, () -> transformer.marshal(null, null));
	}

	@Test
	void unmarshal() {
		assertEquals(4, transformer.unmarshal().apply(4));
	}

//	@Test
//	void update() {
//		assertThrows(UnsupportedOperationException.class, () -> transformer.update());
//	}
}

//	@Nested
//	class ArrayTest {
//		@SuppressWarnings("rawtypes")
//		private Transformer arrayTransformer;
//		private SegmentAllocator allocator;
//
//		@BeforeEach
//		void before() {
//			arrayTransformer = transformer.array();
//			allocator = Arena.ofAuto();
//		}
//
//		@Test
//		void layout() {
//			assertEquals(ValueLayout.ADDRESS, arrayTransformer.layout());
//		}
//
//		@Test
//		void empty() {
//			assertEquals(MemorySegment.NULL, arrayTransformer.empty());
//		}
//
//		@SuppressWarnings("unchecked")
//		@Test
//		void marshal() {
//			final var address = (MemorySegment) arrayTransformer.marshal(new int[]{2, 3}, allocator);
//			assertEquals(2 * 4, address.byteSize());
//			assertEquals(2, address.getAtIndex(JAVA_INT, 0L));
//			assertEquals(3, address.getAtIndex(JAVA_INT, 1L));
//		}
//
//		@Test
//		void unmarshal() {
//			assertThrows(UnsupportedOperationException.class, () -> arrayTransformer.unmarshal());
//		}
//
//		@SuppressWarnings("unchecked")
//		@Test
//		void update() {
//			final MemorySegment address = allocator.allocate(JAVA_INT, 2);
//			address.setAtIndex(JAVA_INT, 0L, 2);
//			address.setAtIndex(JAVA_INT, 1L, 3);
//
//			final int[] array = new int[2];
//			arrayTransformer.update().accept(address, array);
//			assertArrayEquals(new int[]{2, 3}, array);
//		}
//	}
