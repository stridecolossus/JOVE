package org.sarge.jove.foreign;

import org.junit.jupiter.api.*;
import org.sarge.jove.common.*;
import org.sarge.jove.util.*;

class DefaultRegistryTest {
	private Registry registry;

	@BeforeEach
	void before() {
		registry = DefaultRegistry.create();
	}

	@Test
	void primitives() {
		final Class<?>[] primitives = {
				byte.class,
				char.class,
				boolean.class,
				short.class,
				int.class,
				long.class,
				float.class,
				double.class
		};

		for(Class<?> type : primitives) {
			registry.transformer(type);
		}
	}

	@Test
	void string() {
		registry.transformer(String.class);
	}

	@Test
	void common() {
		registry.transformer(Handle.class);
		registry.transformer(NativeObject.class);
	}

	@Test
	void reference() {
		registry.transformer(NativeReference.class);
	}

	@Test
	void enumerations() {
		registry.transformer(MockEnum.class);
		registry.transformer(BitField.class);
	}

	@Test
	void structures() {
		registry.transformer(MockStructure.class);
	}
}
