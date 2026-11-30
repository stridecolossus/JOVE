package org.sarge.jove.foreign;

import static java.lang.foreign.ValueLayout.JAVA_INT;
import static org.junit.jupiter.api.Assertions.*;

import java.lang.foreign.*;

import org.junit.jupiter.api.*;

class FieldMappingTest {
	private Registry registry;
	private SegmentAllocator allocator;
	private FieldMapping mapping;
	private MemorySegment address;

	@BeforeEach
	void before() throws Exception {
		// Init supported types
		final var transformer = new PrimitiveTransformer<Integer>(JAVA_INT);
		registry = new Registry();
		registry.register(int.class, transformer);

		// Init structure and off-heap memory
		allocator = Arena.ofAuto();
		address = allocator.allocate(MockStructure.LAYOUT);

		// Create field mapping
		final var builder = new FieldMapping.Builder(MockStructure.class, MockStructure.LAYOUT, registry);
		mapping = builder.mappings().getFirst();
	}

	@DisplayName("A structure field can be marshalled to off-heap memory")
	@Test
	void marshal() {
		final var structure = new MockStructure();
		structure.field = 2;

		mapping.marshal(structure, address, allocator);
		assertEquals(2, address.get(JAVA_INT, 0L));
	}

	@DisplayName("A structure field can be unmarshalled from off-heap memory")
	@Test
	void unmarshal() {
		address.set(JAVA_INT, 0L, 3);

		final var structure = new MockStructure();
		mapping.unmarshal(address, structure);
		assertEquals(3, structure.field);
	}

	@DisplayName("A structure field must have a configured name")
	@Test
	void anonymous() {
		final var layout = MemoryLayout.structLayout(JAVA_INT);
		final var builder = new FieldMapping.Builder(MockStructure.class, layout, registry);
		final var e = assertThrows(IllegalArgumentException.class, () -> builder.mappings());
		assertTrue(e.getMessage().contains("Structure member cannot be anonymous"));
	}

	@DisplayName("A structure field specified in the layout must be present in the class")
	@Test
	void unknown() {
		final var layout = MemoryLayout.structLayout(JAVA_INT.withName("cobblers"));
		final var builder = new FieldMapping.Builder(MockStructure.class, layout, registry);
		final var e = assertThrows(IllegalArgumentException.class, () -> builder.mappings());
		assertTrue(e.getMessage().contains("Unknown structure field"));
	}

	@DisplayName("The type of a structure field must be supported by the transformer registry")
	@Test
	void unsupported() {
		final var builder = new FieldMapping.Builder(MockStructure.class, MockStructure.LAYOUT, new Registry());
		final var e = assertThrows(IllegalArgumentException.class, () -> builder.mappings());
		assertTrue(e.getMessage().contains("Unsupported type"));
	}

	// TODO - this builder needs total refactor so we can easily test the mapping for each case
	// - primitive
	// - reference/address
	// - sequence/array
	// - structure
	// - nested structure
	// - etc

//	static class ValueField implements NativeStructure {
//		public int field;
//
//		@Override
//		public GroupLayout layout() {
//			return MemoryLayout.structLayout(JAVA_INT);
//		}
//	}

	@DisplayName("A structure field with a value layout TODO")
	@Test
	void value() {
		final var layout = MemoryLayout.structLayout(JAVA_INT.withName("field"));
		final var structure = new NativeStructure() {
			public int field;

			@Override
			public GroupLayout layout() {
				return layout;
			}
		};
		final var builder = new FieldMapping.Builder(structure.getClass(), layout, registry);
		final FieldMapping mapping = builder.mappings().getFirst();


	}
}
