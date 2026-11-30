package org.sarge.jove.platform.vulkan.pipeline;

import static org.junit.jupiter.api.Assertions.*;
import static org.sarge.jove.platform.vulkan.VkPipelineStageFlags.*;

import java.util.Arrays;

import org.junit.jupiter.api.*;
import org.sarge.jove.common.*;
import org.sarge.jove.platform.vulkan.*;
import org.sarge.jove.platform.vulkan.core.*;
import org.sarge.jove.platform.vulkan.core.Command.Buffer;
import org.sarge.jove.platform.vulkan.render.MockRenderPass;
import org.sarge.jove.util.BitField;

class GraphicsPipelineBuilderTest {
	/**
	 * Pipeline library.
	 */
	static class MockPipelineLibrary implements Pipeline.PipelineLibrary {
		@Override
		public VkResult vkCreateGraphicsPipelines(LogicalDevice device, PipelineCache pipelineCache, int createInfoCount, VkGraphicsPipelineCreateInfo[] pCreateInfos, Handle pAllocator, Handle[] pPipelines) {
			// Check configuration
			assertEquals(null, pipelineCache);
			assertEquals(createInfoCount, pCreateInfos.length);

			// Check pipeline descriptor
			assertEquals(new BitField<>(), pCreateInfos[0].flags);
			assertNotNull(pCreateInfos[0].layout);
			assertNotNull(pCreateInfos[0].renderPass);
			assertEquals(0, pCreateInfos[0].subpass);

			// Check viewport stage configured
			assertNotNull(pCreateInfos[0].pViewportState);

			// Check vertex shader provided
			final var vertex = new BitField<>(VkShaderStageFlags.VERTEX);
			assertNotEquals(0, pCreateInfos[0].stageCount);
			assertEquals(true, Arrays.stream(pCreateInfos[0].pStages).map(e -> e.stage).anyMatch(vertex::equals));

			// Mock pipeline
			assertEquals(1, pPipelines.length);
			pPipelines[0] = new Handle(1);
			return VkResult.VK_SUCCESS;
		}

		@Override
		public void vkCmdBindPipeline(Buffer commandBuffer, VkPipelineBindPoint pipelineBindPoint, Pipeline pipeline) {
		}

		@Override
		public void vkCmdPipelineBarrier(
				Buffer commandBuffer,
				BitField<VkPipelineStageFlags> srcStageMask, BitField<VkPipelineStageFlags> dstStageMask,
				BitField<VkDependencyFlags> dependencyFlags,
				int memoryBarrierCount,
				VkMemoryBarrier[] pMemoryBarriers,
				int bufferMemoryBarrierCount,
				VkBufferMemoryBarrier[] pBufferMemoryBarriers,
				int imageMemoryBarrierCount,
				VkImageMemoryBarrier[] pImageMemoryBarriers
		)
		{
			assertEquals(new BitField<>(TOP_OF_PIPE), srcStageMask);
			assertEquals(new BitField<>(TRANSFER), dstStageMask);
			assertEquals(new BitField<>(VkDependencyFlags.DEVICE_GROUP), dependencyFlags);
			assertEquals(memoryBarrierCount, pMemoryBarriers.length);
			assertEquals(bufferMemoryBarrierCount, pBufferMemoryBarriers.length);
			assertEquals(imageMemoryBarrierCount, pImageMemoryBarriers.length);
		}

		@Override
		public void vkDestroyPipeline(LogicalDevice device, Pipeline pipeline, Handle pAllocator) {
		}
	}

	private GraphicsPipelineBuilder builder;
	private LogicalDevice device;
	private ProgrammableShaderStage shader;

	@BeforeEach
	void before() {
		device = new MockLogicalDevice(new MockPipelineLibrary());
		shader = ProgrammableShaderStage.of(VkShaderStageFlags.VERTEX, new MockShader());
		builder = new GraphicsPipelineBuilder();
		builder.layout(new MockPipelineLayout());
		builder.pass(new MockRenderPass());
	}

	@Test
	void build() {
		// Init shader
		builder.shader(shader);

		// Add viewport and scissor
		builder
				.viewport()
				.viewportAndScissor(new Rectangle(0, 0, 640, 480));

		// Create pipeline
		final Pipeline pipeline = builder.build(device);
		assertEquals(new Handle(1), pipeline.handle());
		assertEquals(device, pipeline.device());
		assertEquals(false, pipeline.isParent());
		assertNotNull(pipeline.layout());

	}

	@DisplayName("A graphics pipeline requires a vertex shader")
	@Test
	void shader() {
		assertThrows(IllegalStateException.class, () -> builder.build(device));
	}

	@DisplayName("A programmable shader stage cannot be added more than once")
	@Test
	void duplicate() {
		builder.shader(shader);
		assertThrows(IllegalStateException.class, () -> builder.shader(shader));
	}

	@DisplayName("A graphics pipeline requires at least one viewport and scissor rectangle")
	@Test
	void viewport() {
		builder.shader(shader);
		assertThrows(IllegalStateException.class, () -> builder.build(device));
	}
}
