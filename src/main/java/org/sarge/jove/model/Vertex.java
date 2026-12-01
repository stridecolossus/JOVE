package org.sarge.jove.model;

import java.nio.ByteBuffer;
import java.util.List;

import org.sarge.jove.common.Bufferable;

/**
 * A <i>vertex</i> is a mutable composition of the components of a mesh vertex.
 * @author Sarge
 */
public record Vertex(List<Bufferable> components) implements Bufferable {
	/**
	 * Constructor.
	 * @param components Vertex components
	 */
	public Vertex {
		components = List.copyOf(components);
	}

	/**
	 * Convenience constructor.
	 * @param components Vertex components
	 */
	public Vertex(Bufferable... components) {
		this(List.of(components));
	}

	/**
	 * Helper.
	 * Retrieves a component of this vertex by index.
	 * @param <T> Component type
	 * @param index Component index
	 * @return Component
	 * @throws IndexOutOfBoundsException if {@link #index} is invalid for this vertex
	 */
	@SuppressWarnings("unchecked")
	public <T> T component(int index) {
		return (T) components.get(index);
	}

	@Override
	public void buffer(ByteBuffer buffer) {
		for(Bufferable b : components) {
			b.buffer(buffer);
		}
	}
}
