package org.sarge.jove.geometry;

import static org.junit.jupiter.api.Assertions.*;
import static org.sarge.jove.geometry.Axis.Y;
import static org.sarge.jove.util.MathsUtility.PI;

import org.junit.jupiter.api.*;

class QuaternionTest {
	private AxisAngle rotation;
	private Quaternion quaternion;

	@BeforeEach
	void before() {
		rotation = new AxisAngle(Y, PI);
		quaternion = Quaternion.of(rotation, CosineFunction.DEFAULT);
	}

	@Test
	void toAxisAngle() {
		assertEquals(rotation, quaternion.toAxisAngle(CosineFunction.DEFAULT));
	}

	@Test
	void conjugate() {
		final Quaternion conjugate = quaternion.conjugate();
		assertEquals(new AxisAngle(Y.invert(), PI), conjugate.toAxisAngle(CosineFunction.DEFAULT));
	}

	@Test
	void inverse() {
		assertEquals(quaternion, quaternion.conjugate().conjugate());
	}

	@Test
	void multiply() {
		final var x = new AxisAngle(Axis.X, PI);
		final var result = quaternion.multiply(Quaternion.of(x, CosineFunction.DEFAULT));
		final Matrix expected = rotation.matrix().multiply(x.matrix());
		assertEquals(expected, result.matrix());
	}

	@Test
	void matrix() {
		assertEquals(rotation.matrix(), quaternion.matrix());
	}

	@Test
	void rotate() {
		assertEquals(new Vector(-1, 0, 0), quaternion.rotate(new Vector(1, 0, 0)));
	}

	@Test
	void equals() {
		assertEquals(quaternion, quaternion);
		assertEquals(quaternion, new Quaternion(quaternion.scalar(), quaternion.vector()));
		assertNotEquals(quaternion, null);
		assertNotEquals(quaternion, Quaternion.IDENTITY);
	}
}
