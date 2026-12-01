package org.sarge.jove.model;
import static org.junit.jupiter.api.Assertions.*;
import static org.sarge.jove.model.Coordinate.Coordinate2D.TOP_RIGHT;

import java.nio.*;

import org.junit.jupiter.api.*;
import org.sarge.jove.geometry.Point;

class VertexTest {
	private Vertex vertex;
	private Point position;

	@BeforeEach
	void before() {
		position = new Point(1, 2, 3);
		vertex = new Vertex(position, TOP_RIGHT);
	}

	@Test
	void buffer() {
		final var expected = FloatBuffer.allocate(3 + 2);
		expected.put(1);
		expected.put(2);
		expected.put(3);
		expected.put(1);
		expected.put(0);

		final var buffer = ByteBuffer.allocate((3 + 2) * Float.BYTES);
		vertex.buffer(buffer);
		assertEquals(expected, buffer.asFloatBuffer());
	}

	@Test
	void index() {
		assertEquals(position, vertex.component(0));
		assertEquals(TOP_RIGHT, vertex.component(1));
		assertThrows(IndexOutOfBoundsException.class, () -> vertex.component(2));
	}
}
