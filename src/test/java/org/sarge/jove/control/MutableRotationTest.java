package org.sarge.jove.control;

import static org.junit.jupiter.api.Assertions.*;
import static org.sarge.jove.geometry.Axis.*;
import static org.sarge.jove.util.MathsUtility.PI;

import org.junit.jupiter.api.*;
import org.sarge.jove.geometry.*;

class MutableRotationTest {
	private MutableRotation rotation;

	@BeforeEach
	void before() {
		rotation = new MutableRotation(Y);
	}

	@Test
	void angle() {
		rotation.set(PI);
		assertEquals(new AxisAngle(Y, PI), rotation.toAxisAngle());
	}

	@Test
	void axis() {
		final var x = new AxisAngle(X, PI);
		rotation.set(x);
		assertEquals(x, rotation.toAxisAngle());
	}

	@Test
	void with() {
		// TODO
		rotation.with(CosineFunction.DEFAULT);
	}

	@Test
	void equals() {
		assertEquals(rotation, rotation);
		assertEquals(rotation, new MutableRotation(Y));
		assertNotEquals(rotation, null);
		assertNotEquals(rotation, new MutableRotation(X));
	}
}
