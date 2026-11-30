package org.sarge.jove.platform.vulkan.render;

import static org.junit.jupiter.api.Assertions.*;

import java.util.*;

import org.junit.jupiter.api.*;
import org.sarge.jove.common.Handle;
import org.sarge.jove.foreign.Pointer;
import org.sarge.jove.platform.vulkan.*;
import org.sarge.jove.platform.vulkan.core.*;
import org.sarge.jove.platform.vulkan.core.Command.Buffer;
import org.sarge.jove.platform.vulkan.present.MockSwapchain;
import org.sarge.jove.platform.vulkan.render.Dependency.Properties;
import org.sarge.jove.util.BitField;

class RenderPassTest {

	static class MockRenderPassLibrary implements RenderPass.RenderPassLibrary {
		@Override
		public VkResult vkCreateRenderPass(LogicalDevice device, VkRenderPassCreateInfo pCreateInfo, Handle pAllocator, Pointer pRenderPass) {
			assertEquals(new BitField<>(), pCreateInfo.flags);
			assertEquals(1, pCreateInfo.attachmentCount);
			assertEquals(1, pCreateInfo.pAttachments.length);
			assertEquals(1, pCreateInfo.subpassCount);
			assertEquals(1, pCreateInfo.pAttachments.length);
			assertEquals(1, pCreateInfo.dependencyCount);
			assertEquals(1, pCreateInfo.pAttachments.length);
			pRenderPass.set(1);
			return VkResult.VK_SUCCESS;
		}

		@Override
		public void vkCmdNextSubpass(Buffer commandBuffer, VkSubpassContents contents) {
		}

		@Override
		public void vkGetRenderAreaGranularity(LogicalDevice dev, RenderPass renderPass, VkExtent2D pGranularity) {
		}

		@Override
		public void vkCmdClearAttachments(Buffer commandBuffer, int attachmentCount, VkClearAttachment[] pAttachments, int rectCount, VkClearRect[] pRects) {
		}

		@Override
		public void vkDestroyRenderPass(LogicalDevice device, RenderPass renderPass, Handle pAllocator) {
		}
	}

	private RenderPass pass;
	private ColourAttachment attachment;

	@BeforeEach
	void before() {
		// Create an attachment
		attachment = new ColourAttachment(AttachmentDescription.colour(), () -> new MockSwapchain());

		// Create subpass
		final var subpass = new Subpass(Set.of(), List.of(attachment.reference()));

		// Specify a dependency on the start of the render pass
		final var dependency = new Dependency(
				new Properties(subpass, Set.of(VkPipelineStageFlags.FRAGMENT_SHADER), Set.of()),
				new Properties(Dependency.VK_SUBPASS_EXTERNAL, Set.of(VkPipelineStageFlags.VERTEX_SHADER), Set.of()),
				Set.of()
		);

		// Create render pass
		pass = new RenderPass.Builder()
				.add(subpass)
				.dependency(dependency)
				.build(new MockLogicalDevice(new MockRenderPassLibrary()));
	}

	@Test
	void constructor() {
		assertFalse(pass.isDestroyed());
		assertEquals(List.of(attachment), pass.attachments());
	}

	@Test
	void granularity() {
	}

	@Test
	void empty() {
		final var builder = new RenderPass.Builder();
		assertThrows(IllegalArgumentException.class, () -> builder.build(pass.device()));
	}

	@Test
	void destroy() {
		pass.destroy();
		assertTrue(pass.isDestroyed());
	}
}
