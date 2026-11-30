package org.sarge.jove.foreign;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.lang.foreign.*;

import org.junit.jupiter.api.*;
class StringTransformerTest {
	private StringTransformer transformer;
	private SegmentAllocator allocator;
	private String string;

	@BeforeEach
	void before() {
		string = "whatever";
		allocator = Arena.ofAuto();
		transformer = new StringTransformer();
	}

	@Test
	void layout() {
		assertEquals(ValueLayout.ADDRESS, transformer.layout());
	}

	@Test
	void marshal() {
		final MemorySegment address = transformer.marshal(string, allocator);
		assertEquals(string, address.getString(0));
	}

	@Test
	void empty() {
		assertEquals(MemorySegment.NULL, transformer.marshal(null, allocator));
	}

	@DisplayName("A string can be unmarshalled from an off-heap pointer")
	@Test
	void unmarshal() {
		final MemorySegment address = allocator.allocateFrom(string);
		assertEquals(string, transformer.unmarshal().apply(address));
	}

	@DisplayName("A string can be unmarshalled from an off-heap sequence of bytes")
	@Test
	void segment() {
		final var layout = MemoryLayout.sequenceLayout(16, ValueLayout.JAVA_BYTE);
		final MemorySegment address = allocator.allocate(layout);
		address.setString(0, string);
		assertEquals(string, StringTransformer.unmarshal(address));
	}
}
