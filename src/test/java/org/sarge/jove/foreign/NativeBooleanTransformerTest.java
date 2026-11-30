package org.sarge.jove.foreign;

import static java.lang.foreign.ValueLayout.JAVA_INT;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.*;

class NativeBooleanTransformerTest {
	private NativeBooleanTransformer transformer;

	@BeforeEach
	void before() {
		transformer = new NativeBooleanTransformer();
	}

	@Test
	void layout() {
		assertEquals(JAVA_INT, transformer.layout());
	}

	@Test
	void marshal() {
		assertEquals(1, transformer.marshal(true, null));
		assertEquals(0, transformer.marshal(false, null));
	}

	@Test
	void empty() {
		assertThrows(NullPointerException.class, () -> transformer.marshal(null, null));
	}

	@Test
	void unmarshal() {
		assertEquals(true, transformer.unmarshal().apply(1));
		assertEquals(false, transformer.unmarshal().apply(0));
	}
}
