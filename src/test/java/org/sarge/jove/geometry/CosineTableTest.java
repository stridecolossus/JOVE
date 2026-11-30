package org.sarge.jove.geometry;

import static org.junit.jupiter.api.Assertions.*;
import static org.sarge.jove.util.MathsUtility.*;
import static org.sarge.jove.util.MathsUtilityTest.assertApproxEquals;

import org.junit.jupiter.api.*;

class CosineTableTest {
	private CosineTable table;

	@BeforeEach
	void before() {
		table = new CosineTable(360);
	}

	@Test
	void invalid() {
		assertThrows(IllegalArgumentException.class, () -> new CosineTable(0));
		assertThrows(IllegalArgumentException.class, () -> new CosineTable(3));
	}

	@Test
	void table() {
		for(int n = -360; n < +360; ++n) {
			final float angle = toRadians(n);
			assertNotNull(table.cos(angle));
		}
	}

	@Test
	void cardinal() {
		assertApproxEquals(+1, table.cos(0));
		assertApproxEquals( 0, table.cos(HALF_PI));
		assertApproxEquals(-1, table.cos(PI));
		assertApproxEquals(+1, table.cos(TWO_PI));
	}

	@Test
	void negative() {
		assertApproxEquals( 0, table.cos(-HALF_PI));
		assertApproxEquals(-1, table.cos(-PI));
		assertApproxEquals(+1, table.cos(-TWO_PI));
	}
}
