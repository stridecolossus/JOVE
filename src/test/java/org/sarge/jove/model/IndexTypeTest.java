package org.sarge.jove.model;

import static org.junit.jupiter.api.Assertions.*;
import static org.sarge.jove.model.IndexType.*;

import java.util.NoSuchElementException;

import org.junit.jupiter.api.Test;

class IndexTypeTest {
	@Test
	void bytes() {
		assertEquals(1, BYTE.bytes());
		assertEquals(256, BYTE.maximum());
		assertEquals(BYTE, IndexType.minimum(0));
		assertEquals(BYTE, IndexType.minimum(256));
	}

	@Test
	void shorts() {
		assertEquals(2, SHORT.bytes());
		assertEquals(65536, SHORT.maximum());
		assertEquals(SHORT, IndexType.minimum(257));
		assertEquals(SHORT, IndexType.minimum(65536));
	}

	@Test
	void integers() {
		assertEquals(4, INTEGER.bytes());
		assertEquals(4294967296L, INTEGER.maximum());
		assertEquals(INTEGER, IndexType.minimum(65537));
		assertEquals(INTEGER, IndexType.minimum(4294967296L));
		assertThrows(NoSuchElementException.class, () -> IndexType.minimum(4294967297L));
	}
}
