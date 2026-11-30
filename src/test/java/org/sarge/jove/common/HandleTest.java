package org.sarge.jove.common;

import static org.junit.jupiter.api.Assertions.*;

import java.lang.foreign.*;
import java.util.List;

import org.junit.jupiter.api.*;
import org.sarge.jove.common.Handle.HandleTransformer;
import org.sarge.jove.foreign.StringTransformer;

class HandleTest {
	private Handle handle;
	private MemorySegment address;

	@BeforeEach
	void before() {
		address = MemorySegment.ofAddress(2);
		handle = new Handle(2);
	}

	@Test
	void address() {
		assertEquals(address, handle.address());
		assertTrue(handle.address().isReadOnly());
	}

	@Test
	void invalid() {
		assertThrows(NullPointerException.class, () -> new Handle(MemorySegment.NULL));
		assertThrows(NullPointerException.class, () -> new Handle(null));
	}

	@Test
	void equals() {
		assertEquals(handle, handle);
		assertEquals(handle, new Handle(2));
		assertNotEquals(handle, null);
		assertNotEquals(handle, new Handle(3));
	}

	@Test
	void array() {
		@SuppressWarnings("resource")
		final var allocator = Arena.ofAuto();
		final String string = "string";
		final MemorySegment address = allocator.allocate(ValueLayout.ADDRESS, 2);
		address.setAtIndex(ValueLayout.ADDRESS, 0L, allocator.allocateFrom(string));
		address.setAtIndex(ValueLayout.ADDRESS, 1L, allocator.allocateFrom(string));

		final var handle = new Handle(address);
		assertEquals(List.of(string, string), handle.array(2, StringTransformer::unmarshal));
	}

	@Nested
	class TransformerTest {
		private HandleTransformer transformer;

		@BeforeEach
		void before() {
			transformer = new HandleTransformer();
		}

		@Test
    	void layout() {
			assertEquals(ValueLayout.ADDRESS, transformer.layout());
		}

		@Test
    	void marshal() {
    		assertEquals(address, transformer.marshal(handle, null));
    	}

		@Test
		void empty() {
			assertEquals(MemorySegment.NULL, transformer.marshal(null, null));
		}

    	@Test
    	void unmarshal() {
    		assertEquals(handle, transformer.unmarshal().apply(address));
    	}

//    	@Test
//    	void update() {
//    		assertThrows(UnsupportedOperationException.class, () -> transformer.update());
//    	}
    }
}
