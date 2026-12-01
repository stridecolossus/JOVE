package org.sarge.jove.platform.vulkan.render;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.*;
import org.sarge.jove.geometry.Point;
import org.sarge.jove.model.*;
import org.sarge.jove.platform.vulkan.core.*;
import org.sarge.jove.platform.vulkan.core.Command.Buffer;

class DrawCommandTest {

	static class MockDrawLibrary implements DrawCommand.Library {
		@Override
		public void vkCmdDraw(Buffer commandBuffer, int vertexCount, int instanceCount, int firstVertex, int firstInstance) {
			assertEquals(3, vertexCount);
			assertEquals(1, instanceCount);
			assertEquals(0, firstVertex);
			assertEquals(0, firstInstance);
		}

		@Override
		public void vkCmdDrawIndexed(Buffer commandBuffer, int indexCount, int instanceCount, int firstIndex, int firstVertex, int firstInstance) {
			assertEquals(3, indexCount);
			assertEquals(1, instanceCount);
			assertEquals(0, firstIndex);
			assertEquals(0, firstVertex);
			assertEquals(0, firstInstance);
		}

		@Override
		public void vkCmdDrawIndirect(Buffer commandBuffer, VulkanBuffer buffer, long offset, int drawCount, int stride) {
		}

		@Override
		public void vkCmdDrawIndexedIndirect(Buffer commandBuffer, VulkanBuffer buffer, long offset, int drawCount, int stride) {
		}
	}

	private MockLogicalDevice device;

	@BeforeEach
	void before() {
		device = new MockLogicalDevice(new MockDrawLibrary());
	}

	@Test
	void draw() {
		final DrawCommand draw = DrawCommand.of(3, device);
		draw.execute(null);
//		assertEquals(1, mockery.mock("vkCmdDraw").count());
	}

	@Test
	void indexed() {
		final DrawCommand indexed = new DrawCommand.Builder()
				.vertexCount(3)
				.indexed()
				.build(device);

		indexed.execute(null);
//		assertEquals(1, mockery.mock("vkCmdDrawIndexed").count());
	}

	@DisplayName("A draw command for a mesh...")
	class MeshTest {
		@DisplayName("can be derived from the mesh")
		@Test
		void mesh() {
			final var mesh = new MutableMesh(Primitive.TRIANGLE, Point.LAYOUT);
			mesh.add(new Vertex(Point.ORIGIN));
			mesh.add(0);
			mesh.add(0);
			mesh.add(0);

			final DrawCommand expected = new DrawCommand(3, 1, 0, 0, 0, device.library());
			assertEquals(expected, DrawCommand.of(mesh, device));
		}

		@DisplayName("requires a device feature if the mesh index is restarted")
		@Test
		void restart() {
			final var mesh = new MutableMesh(Primitive.TRIANGLE, Point.LAYOUT);
			mesh.restart();
			assertThrows(UnsupportedOperationException.class, () -> DrawCommand.of(mesh, device));

			device.feature(DrawCommand.FEATURE_RESTART);
			DrawCommand.of(mesh, device);
		}

		@DisplayName("requires a device feature if the mesh has a list topology and the index is restarted")
		@Test
		void topology() {
			final var mesh = new MutableMesh(Primitive.TRIANGLE_STRIP, Point.LAYOUT);
			mesh.restart();
			device.feature(DrawCommand.FEATURE_RESTART);
			assertThrows(UnsupportedOperationException.class, () -> DrawCommand.of(mesh, device));

			device.feature(DrawCommand.FEATURE_LIST_RESTART);
			DrawCommand.of(mesh, device);
		}
	}
}
