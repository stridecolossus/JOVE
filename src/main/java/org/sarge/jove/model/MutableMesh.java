package org.sarge.jove.model;

import static java.util.Objects.requireNonNull;

import java.nio.ByteBuffer;
import java.util.*;

import org.sarge.jove.common.Layout;
import org.sarge.jove.geometry.*;
import org.sarge.jove.scene.volume.Bounds;

/**
 * A <i>mutable mesh</i> is a builder for a mesh with an optional index.
 * @author Sarge
 */
public class MutableMesh implements Mesh {
	/**
	 * Special case value to restart the index.
	 * @see #restart()
	 */
	public static final int RESTART = -1;

	private final Primitive primitive;
	private final List<Layout> layout;
	private final List<Vertex> vertices = new ArrayList<>();
	private final List<Integer> indices = new ArrayList<>();
	private IndexType type = IndexType.INTEGER;
	private boolean restart;

	/**
	 * Constructor.
	 * @param primitive 	Drawing primitive
	 * @param layout		Vertex layout
	 * @throws IllegalArgumentException if {@link #layout} contains a {@link Normal#LAYOUT} but the {@link #primitive} does not support normals
	 * @see Primitive#isTriangle()
	 */
	public MutableMesh(Primitive primitive, Layout... layout) {
		this.primitive = requireNonNull(primitive);
		this.layout = new ArrayList<>(List.of(layout));
		validate();
	}

	private void validate() {
		if(!primitive.isTriangle() && this.layout().contains(Normal.LAYOUT)) {
			throw new IllegalArgumentException("Vertex normals are not supported by the drawing primitive: " + primitive);
		}
	}
	// TODO - vertex layout is mandatory?

	@Override
	public Primitive primitive() {
		return primitive;
	}

	@Override
	public List<Layout> layout() {
		return Collections.unmodifiableList(layout);
	}

	@Override
	public int count() {
		if(indices.isEmpty()) {
			return vertices.size();
		}
		else {
			return indices.size();
		}
	}

	/**
	 * @return Vertices of this mesh
	 */
	public List<Vertex> vertices() {
		return Collections.unmodifiableList(vertices);
	}

	@Override
	public MeshData vertexBuffer() {
		return new MeshData() {
			@Override
			public int length() {
				return vertices.size() * Layout.stride(layout);
			}

			@Override
			public void buffer(ByteBuffer buffer) {
				for(Vertex v : vertices) {
					v.buffer(buffer);
				}
			}
		};
	}

	/**
	 * Adds a vertex to this mesh.
	 * @param vertex Vertex to add
	 * @throws IllegalArgumentException if the number of vertex components does not match the layout of this mesh
	 * @throws IllegalStateException if the number of vertices would exceed the maximum length of the index
	 * @see #index(IndexType)
	 */
	public void add(Vertex vertex) {
		requireNonNull(vertex);
		if(vertex.components().size() != layout.size()) {
			throw new IllegalArgumentException("Expected %d components in vertex [%s]".formatted(layout.size(), vertex));
		}
		if(vertices.size() == type.maximum()) {
			throw new IllegalStateException("Mesh cannot exceed index size: " + type);
		}

		vertices.add(vertex);
	}

	/**
	 * @return Indices of this mesh
	 */
	public List<Integer> indices() {
		return Collections.unmodifiableList(indices);
	}

	@Override
	public IndexType indexType() {
		return type;
	}

	/**
	 * Sets the index type of this mesh.
	 * @param index Index
	 * @throws IllegalStateException if the number of vertices is larger than the {@link IndexType#maximum()} of the given index
	 */
	public void index(IndexType index) {
		if(vertices.size() > index.maximum()) {
			throw new IllegalStateException("Index %s cannot be smaller than the number of vertices %s".formatted(index, vertices.size()));
		}

		this.type = requireNonNull(index);
	}

	@Override
	public MeshData index() {
		return new MeshData() {
			@Override
			public int length() {
				return indices.size() * type.bytes();
			}

			@Override
			public void buffer(ByteBuffer buffer) {
				switch(type) {
					case BYTE -> {
						for(int n : indices) {
							buffer.put((byte) n);
						}
					}

					case SHORT -> {
						for(int n : indices) {
							buffer.putShort((short) n);
						}
					}

					case INTEGER -> {
						for(int n : indices) {
							buffer.putInt(n);
						}
					}
				}
			}
		};
	}

	/**
	 * Adds a vertex index to this mesh.
	 * @param index Vertex index
	 * @throws IndexOutOfBoundsException if the vertex index is invalid
	 */
	public void add(int index) {
		if(index < 0 || index >= vertices.size()) {
			throw new IndexOutOfBoundsException();
		}
		indices.add(index);
	}

	@Override
	public boolean isRestartIndex() {
		return restart;
	}

	/**
	 * Restarts the index.
	 * @see #RESTART
	 */
	public void restart() {
		this.indices.add(RESTART);
		restart = true;
	}
	// TODO - is restart allowed for bytes (or shorts?)

	/**
	 * Calculates the bounds of this mesh.
	 * @return Mesh bounds
	 * @throws IllegalArgumentException if this mesh does not contain a {@link Point#LAYOUT} component
	 * @see #indexOf(Layout)
	 */
	public Bounds bounds() {
		if(vertices.isEmpty()) {
			return Bounds.EMPTY;
		}

		final int position = layout.indexOf(Point.LAYOUT);

		return vertices
				.parallelStream()
				.map(vertex -> (Point) vertex.component(position))
				.collect(Bounds.Builder.collector());
	}

	@Override
	public String toString() {
		return String.format("MeshBuilder[primitive=%s layout=%s vertices=%d index=%s:%d".formatted(primitive, layout, vertices.size(), type, indices.size()));
	}
}
