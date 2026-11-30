package org.sarge.jove.foreign;

import static org.junit.jupiter.api.Assertions.*;

import java.lang.foreign.*;

import org.junit.jupiter.api.*;
import org.sarge.jove.foreign.Registry.TransformerFactory;

class RegistryTest {
	private Registry registry;
	private Transformer<Number, MemorySegment> transformer;

	@BeforeEach
	void before() {
		transformer = new AbstractReferenceTransformer<>() {
			@Override
			public MemorySegment marshalNonNull(Number arg, SegmentAllocator allocator) {
				throw new UnsupportedOperationException();
			}
		};

		registry = new Registry();
	}

	@DisplayName("A transformer can be registered for a given type")
	@Test
	void register() {
		registry.register(Number.class, transformer);
		assertEquals(transformer, registry.transformer(Number.class));
	}

	@DisplayName("A registered transformer automatically applies to sub-classes of a given type")
	@Test
	void subtype() {
		registry.register(Number.class, transformer);
		assertEquals(transformer, registry.transformer(Integer.class));
	}

	@DisplayName("Arrays of a registered type are automatically supported")
	@Test
	void array() {
		registry.register(Number.class, transformer);
		final var array = registry.transformer(Number[].class);
		assertEquals(AddressLayout.ADDRESS, array.layout());
	}

	@DisplayName("An unregistered type cannot be transformed")
	@Test
	void unknown() {
		assertThrows(IllegalArgumentException.class, () -> registry.transformer(Number.class));
		assertThrows(IllegalArgumentException.class, () -> registry.transformer(Number[].class));
	}

	@DisplayName("A transformer factory can be registered for a given type and its sub-classes")
	@Test
	void factory() {
		final TransformerFactory<Number> factory = _ -> transformer;
		registry.register(Number.class, factory);
		assertEquals(transformer, registry.transformer(Number.class));
		assertEquals(transformer, registry.transformer(Integer.class));
	}

	@DisplayName("A transformer factory cannot return a null transformer")
	@Test
	void factoryReturnsNull() {
		final TransformerFactory<Number> factory = _ -> null;
		registry.register(Number.class, factory);
		assertThrows(NullPointerException.class, () -> registry.transformer(Number.class));
	}
}
