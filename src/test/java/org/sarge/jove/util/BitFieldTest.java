package org.sarge.jove.util;

import static org.junit.jupiter.api.Assertions.*;
import static org.sarge.jove.util.MockEnum.*;

import java.lang.foreign.ValueLayout;
import java.util.Set;

import org.junit.jupiter.api.*;
import org.sarge.jove.util.BitField.BitFieldTransformer;
import org.sarge.jove.util.IntEnum.ReverseMapping;

class BitFieldTest {
	private ReverseMapping<MockEnum> mapping;

	@BeforeEach
	void before() {
		mapping = new ReverseMapping<>(MockEnum.class);
	}

	@Test
	void contains() {
		final var mask = new BitField<>(A);
		assertEquals(true, mask.contains(mask));
		assertEquals(true, mask.contains(new BitField<>()));
		assertEquals(false, mask.contains(new BitField<>(B)));
		assertEquals(false, mask.contains(new BitField<>(A, B)));
	}

	@DisplayName("A collection of enumeration constants can be reduced to a bitfield")
	@Test
	void bitfield() {
		assertEquals(0, 	new BitField<>().bits());
		assertEquals(0b001, new BitField<>(A).bits());
		assertEquals(0b010, new BitField<>(B).bits());
		assertEquals(0b011, new BitField<>(A, B).bits());
	}

	@DisplayName("A bitfield can be converted to the corresponding set of constants")
	@Test
	void enumerate() {
		assertEquals(Set.of(),		new BitField<MockEnum>(0).enumerate(mapping));
		assertEquals(Set.of(A),		new BitField<MockEnum>(0b001).enumerate(mapping));
		assertEquals(Set.of(B),		new BitField<MockEnum>(0b010).enumerate(mapping));
		assertEquals(Set.of(A, B),	new BitField<MockEnum>(0b011).enumerate(mapping));
	}

	@Test
	void equals() {
		final var mask = new BitField<>(A);
		assertEquals(mask, mask);
		assertEquals(mask, new BitField<>(A));
		assertNotEquals(mask, null);
		assertNotEquals(mask, new BitField<>(B));
	}

	@Nested
	class TransformerTests {
		private BitFieldTransformer transformer;

		@BeforeEach
		void before() {
			transformer = new BitFieldTransformer();
		}

		@Test
		void layout() {
			assertEquals(ValueLayout.JAVA_INT, transformer.layout());
		}

		@Test
		void marshal() {
			assertEquals(1, transformer.marshal(new BitField<>(A), null));
		}

		@Test
		void empty() {
			assertEquals(0, transformer.marshal(null, null));
		}

//		@Test
//		void empty() {
//			assertEquals(0, transformer.empty());
//		}

		@Test
		void unmarshal() {
			assertEquals(new BitField<>(1), transformer.unmarshal().apply(1));
		}

//		@Test
//		void update() {
//			assertThrows(UnsupportedOperationException.class, () -> transformer.update());
//		}
	}
}
