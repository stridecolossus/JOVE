package org.sarge.jove.foreign;

import static org.junit.jupiter.api.Assertions.*;

import java.lang.foreign.*;

import org.junit.jupiter.api.*;
import org.sarge.jove.foreign.StructureTransformer.StructureTransformerFactory;

class StructureTransformerTest {
	private StructureTransformer transformer;
	private StructureTransformerFactory factory;
	private SegmentAllocator allocator;
	private MockStructure structure;

	@BeforeEach
	void before() {
		factory = new StructureTransformerFactory(DefaultRegistry.create());
		transformer = factory.transformer(MockStructure.class);
		allocator = Arena.ofAuto();
		structure = new MockStructure();
	}

	@Test
	void layout() {
		assertEquals(structure.layout(), transformer.layout());
	}

	@DisplayName("A structure can be marshalled to off-heap memory")
	@Test
	void marshal() {
		structure.field = 42;
		final MemorySegment address = transformer.marshal(structure, allocator);
		assertEquals(4, address.byteSize());
		assertEquals(42, address.get(ValueLayout.JAVA_INT, 0L));
	}

	@DisplayName("An empty structure can be marshalled")
	@Test
	void empty() {
		assertEquals(MemorySegment.NULL, transformer.marshal(null, allocator));
	}

	@DisplayName("A new structure instance can be unmarshalled from off-heap memory")
	@Test
	void unmarshal() {
		final MemorySegment address = allocator.allocate(4);
		address.set(ValueLayout.JAVA_INT, 0L, 3);

		final var result = (MockStructure) transformer.unmarshal().apply(address);
		assertEquals(3, result.field);
	}

	static class NullLayout implements NativeStructure {
		public NullLayout() {
		}

		@Override
		public StructLayout layout() {
			return null;
		}
	}

	@DisplayName("A structure must specify a memory layout")
	@Test
	void factoryRequiresStructureLayout() {
		assertThrows(NullPointerException.class, () -> factory.transformer(NullLayout.class));
	}

	@DisplayName("A structure must have a default constructor")
	@Test
	void factoryRequiresDefaultConstructor() {
		final var invalid = new NativeStructure() {
			@Override
			public GroupLayout layout() {
				return MemoryLayout.structLayout();
			}
		};

		assertThrows(IllegalArgumentException.class, () -> factory.transformer(invalid.getClass()));
	}
}
