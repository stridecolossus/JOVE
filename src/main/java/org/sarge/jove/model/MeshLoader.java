package org.sarge.jove.model;

import java.io.*;
import java.nio.ByteBuffer;
import java.nio.file.*;
import java.util.*;

import org.sarge.jove.common.Layout;
import org.sarge.jove.model.Mesh.MeshData;

/**
 * The <i>mesh loader</i> is used to persist a {@link Mesh}.
 * @author Sarge
 */
public class MeshLoader {
	private static final int VERSION = 1;

	/**
	 * Loads a mesh from the given file.
	 * @param path File path
	 * @return Mesh
	 * @throws IOException if the mesh cannot be loaded
	 */
	public Mesh load(Path path) throws IOException {
		try(var in = new DataInputStream(Files.newInputStream(path))) {
			return load(in);
		}
	}

	/**
	 * Loads a persisted mesh from the given input stream.
	 * @param in Input stream
	 * @return Mesh
	 * @throws IOException if the mesh cannot be loaded
	 */
	public Mesh load(DataInputStream in) throws IOException {
		// Verify file version
		if(in.readInt() > VERSION) {
			throw new IOException("Unsupported mesh version");
		}

		// Load model header
		final Primitive primitive = Primitive.valueOf(in.readUTF());
		final int count = in.readInt();
		final IndexType indexType = IndexType.valueOf(in.readUTF());
		final boolean restart = in.readBoolean();

		// Load vertex layout
		final List<Layout> layouts = new ArrayList<>();
		final int num = in.readInt();
		for(int n = 0; n < num; ++n) {
			final int size = in.readInt();
			final var type = Layout.Type.valueOf(in.readUTF());
			final boolean signed = in.readBoolean();
			final int bytes = in.readInt();
			final var layout = new Layout(size, type, signed, bytes);
			layouts.add(layout);
		}

		// Load mesh data
		final byte[] vertices = bytes(in);
		final byte[] indices = bytes(in);

		// Create mesh
		return new Mesh() {
			@Override
			public Primitive primitive() {
				return primitive;
			}

			@Override
			public List<Layout> layout() {
				return List.copyOf(layouts);
			}

			@Override
			public int count() {
				return count;
			}

			@Override
			public MeshData vertexBuffer() {
				return data(vertices);
			}

			@Override
			public IndexType indexType() {
				return indexType;
			}

			@Override
			public boolean isRestartIndex() {
				return restart;
			}

			@Override
			public MeshData index() {
				return data(indices);
			}
		};
	}

	private static byte[] bytes(DataInputStream in) throws IOException {
		final int length = in.readInt();
		final byte[] bytes = new byte[length];
		in.read(bytes, 0, length);
		return bytes;
	}

	private static MeshData data(byte[] bytes) {
		return new MeshData() {
			@Override
			public int length() {
				return bytes.length;
			}

			@Override
			public void buffer(ByteBuffer buffer) {
				buffer.put(bytes);
			}
		};
	}

	/**
	 * Writes a mesh to the given file.
	 * @param mesh Mesh to write
	 * @param path File path
	 * @throws IOException if the mesh cannot be persisted
	 */
	public void write(Mesh mesh, Path path) throws IOException {
		try(var out = new DataOutputStream(Files.newOutputStream(path))) {
			write(mesh, out);
		}
	}

	/**
	 * Writes a mesh to the given output stream.
	 * @param mesh		Mesh
	 * @param out		Output stream
	 * @throws IOException if the mesh cannot be written
	 */
	public void write(Mesh mesh, DataOutputStream out) throws IOException {
		// Write file header
		out.writeInt(VERSION);

		// Write model header
		out.writeUTF(mesh.primitive().name());
		out.writeInt(mesh.count());
		out.writeUTF(mesh.indexType().name());
		out.writeBoolean(mesh.isRestartIndex());

		// Write vertex layout
		final List<Layout> layouts = mesh.layout();
		out.writeInt(layouts.size());
		for(Layout layout : layouts) {
			out.writeInt(layout.count());
			out.writeUTF(layout.type().name());
			out.writeBoolean(layout.signed());
			out.writeInt(layout.bytes());
		}

		// Write mesh data
		write(mesh.vertexBuffer(), out);
		write(mesh.index(), out);

		// Done
		out.flush();
	}

	private static void write(MeshData data, DataOutputStream out) throws IOException {
		final int length = data.length();
		final var buffer = ByteBuffer.allocateDirect(length);
		data.buffer(buffer);
		buffer.flip();
		out.writeInt(length);
		out.write(buffer.array());
	}
}
