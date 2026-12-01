package org.sarge.jove.platform.obj;

import static org.junit.jupiter.api.Assertions.*;
import static org.sarge.jove.geometry.Point.ORIGIN;
import static org.sarge.jove.model.Coordinate.Coordinate2D.TOP_RIGHT;

import java.util.List;

import org.junit.jupiter.api.*;
import org.sarge.jove.geometry.*;
import org.sarge.jove.model.*;
import org.sarge.jove.model.Coordinate.Coordinate2D;

class FaceParserTest {
	private FaceParser parser;
	private ObjectModel model;
	private MutableMesh mesh;

	@BeforeEach
	void before() {
		model = new ObjectModel();
		parser = new FaceParser(model);
	}

	private MutableMesh parse(String face) {
		model.start();
		parser.parse(face.split(" "));
		return model.meshes().getFirst();
	}

	@Test
	void position() {
		model.positions().add(ORIGIN);
		mesh = parse("f 1 1 1");
		assertEquals(List.of(Point.LAYOUT), mesh.layout());
		assertEquals(3, mesh.count());
		assertEquals(List.of(new Vertex(ORIGIN)), mesh.vertices());
		assertEquals(List.of(0, 0, 0), mesh.indices());
	}


	@Test
	void coordinates() {
		model.positions().add(ORIGIN);
		model.coordinates().add(TOP_RIGHT);
		mesh = parse("f 1/1 1/1 1/1");
		assertEquals(List.of(Point.LAYOUT, Coordinate2D.LAYOUT), mesh.layout());
		assertEquals(3, mesh.count());
		assertEquals(List.of(new Vertex(ORIGIN, TOP_RIGHT)), mesh.vertices());
		assertEquals(List.of(0, 0, 0), mesh.indices());
	}


	@Test
	void normals() {
		model.positions().add(Point.ORIGIN);
		model.normals().add(Axis.X);
		mesh = parse("f 1//1 1//1 1//1");
		assertEquals(List.of(Point.LAYOUT, Normal.LAYOUT), mesh.layout());
		assertEquals(3, mesh.count());
		assertEquals(List.of(new Vertex(ORIGIN, Axis.X)), mesh.vertices());
		assertEquals(List.of(0, 0, 0), mesh.indices());
	}

	@Test
	void invalid() {
		assertThrows(IndexOutOfBoundsException.class, () -> parse("f"));
		assertThrows(IndexOutOfBoundsException.class, () -> parse("f 1 1"));
	}

	@Test
	void triangle() {
		assertThrows(IllegalArgumentException.class, () -> parse("f 1/1/1/1 1 1"));
	}
}
