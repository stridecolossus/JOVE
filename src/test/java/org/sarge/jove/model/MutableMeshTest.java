package org.sarge.jove.model;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.*;
import org.sarge.jove.geometry.*;
import org.sarge.jove.scene.volume.Bounds;

class MutableMeshTest {
	private MutableMesh mesh;
	private Vertex vertex;

	@BeforeEach
	void before() {
		vertex = new Vertex(Point.ORIGIN);
		mesh = new MutableMesh(Primitive.TRIANGLE, Point.LAYOUT);
	}

	@Test
	void constructor() {
		assertEquals(Primitive.TRIANGLE, mesh.primitive());
		assertEquals(List.of(Point.LAYOUT), mesh.layout());
		assertEquals(0, mesh.count());
		assertEquals(List.of(), mesh.vertices());
		assertEquals(List.of(), mesh.indices());
		assertEquals(IndexType.INTEGER, mesh.indexType());
		assertEquals(false, mesh.isRestartIndex());
		assertEquals(0, mesh.vertexBuffer().length());
		assertEquals(0, mesh.index().length());
		assertEquals(Bounds.EMPTY, mesh.bounds());
	}

	@Test
	void vertices() {
		mesh.add(vertex);
		assertEquals(1, mesh.count());
		assertEquals(List.of(vertex), mesh.vertices());
		assertEquals(List.of(), mesh.indices());
		assertEquals(12, mesh.vertexBuffer().length());
	}

	@Test
	void bounds() {
		final var min = new Point(1, 2, 3);
		final var max = new Point(4, 5, 6);
		mesh.add(new Vertex(min));
		mesh.add(new Vertex(max));
		mesh.add(new Vertex(max));
		assertEquals(new Bounds(min, max), mesh.bounds());
	}

	@Nested
	class Indexed {
		@Test
		void add() {
			mesh.add(vertex);
			mesh.add(0);
			mesh.add(0);
			assertEquals(2, mesh.count());
			assertEquals(false, mesh.isRestartIndex());
			assertEquals(List.of(vertex), mesh.vertices());
			assertEquals(List.of(0, 0), mesh.indices());
		}

		@Test
		void invalid() {
			assertThrows(IndexOutOfBoundsException.class, () -> mesh.add(-1));
			assertThrows(IndexOutOfBoundsException.class, () -> mesh.add(0));
		}

		@Test
		void restart() {
			mesh.restart();
			assertEquals(true, mesh.isRestartIndex());
			assertEquals(1, mesh.count());
		}

		@Test
		void length() {
			mesh.add(vertex);
			mesh.add(0);
			assertEquals(4, mesh.index().length());
		}
	}

	@DisplayName("The index type...")
	@Nested
	class Maximum {
		@BeforeEach
		void before() {
			for(int n = 0; n < 256; ++n) {
				mesh.add(vertex);
				mesh.add(n);
			}
		}

		@DisplayName("can be set to a smaller element size that accomodates")
		@Test
		void integers() {
			mesh.index(IndexType.INTEGER);
			assertEquals(IndexType.INTEGER, mesh.indexType());
			assertEquals(1024, mesh.index().length());
		}

		@Test
		void shorts() {
			mesh.index(IndexType.SHORT);
			assertEquals(IndexType.SHORT, mesh.indexType());
			assertEquals(512, mesh.index().length());
		}

		@Test
		void bytes() {
			mesh.index(IndexType.BYTE);
			assertEquals(IndexType.BYTE, mesh.indexType());
			assertEquals(256, mesh.index().length());
		}

		@DisplayName("cannot be smaller")
		@Test
		void maximum() {
			mesh.add(vertex);
			assertThrows(IllegalStateException.class, () -> mesh.index(IndexType.BYTE));
		}

		@DisplayName("cannot add if exceeds")
		@Test
		void add() {
			mesh.index(IndexType.BYTE);
			assertThrows(IllegalStateException.class, () -> mesh.add(vertex));
		}
	}

	@Test
	void normals() {
		assertThrows(IllegalArgumentException.class, () -> new MutableMesh(Primitive.POINT, Point.LAYOUT, Normal.LAYOUT));
	}
}
