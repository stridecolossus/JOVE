package org.sarge.jove.platform.vulkan.pipeline;

import static org.junit.jupiter.api.Assertions.*;
import static org.sarge.jove.platform.vulkan.VkResult.VK_SUCCESS;

import java.lang.foreign.Arena;
import java.util.*;

import org.junit.jupiter.api.*;
import org.sarge.jove.common.Handle;
import org.sarge.jove.foreign.Pointer;
import org.sarge.jove.platform.vulkan.*;
import org.sarge.jove.platform.vulkan.core.*;
import org.sarge.jove.platform.vulkan.core.Command.Buffer;
import org.sarge.jove.platform.vulkan.pipeline.PushConstant.Range;
import org.sarge.jove.platform.vulkan.render.DescriptorSet;
import org.sarge.jove.platform.vulkan.render.DescriptorSetTest.MockDescriptorSetLibrary;
import org.sarge.jove.util.BitField;

class PipelineLayoutTest {

	static class MockPipelineLayoutLibrary implements PipelineLayout.PipelineLayoutLibrary {
		@Override
		public VkResult vkCreatePipelineLayout(LogicalDevice device, VkPipelineLayoutCreateInfo pCreateInfo, Handle pAllocator, Pointer pPipelineLayout) {
			assertEquals(VkStructureType.PIPELINE_LAYOUT_CREATE_INFO, pCreateInfo.sType);
			assertEquals(0, pCreateInfo.flags);
			assertEquals(pCreateInfo.setLayoutCount, pCreateInfo.pSetLayouts.length);
//			assertEquals(1, pCreateInfo.pushConstantRangeCount);
//			assertEquals(1, pCreateInfo.pPushConstantRanges.length);
//			assertEquals(new EnumMask<>(VkShaderStageFlags.FRAGMENT), pCreateInfo.pPushConstantRanges[0].stageFlags);
//			assertEquals(0, pCreateInfo.pPushConstantRanges[0].offset);
			pPipelineLayout.set(1);
			return VK_SUCCESS;
		}

		public VkResult vkCreateDescriptorSetLayout(LogicalDevice device, VkDescriptorSetLayoutCreateInfo pCreateInfo, Handle pAllocator, Pointer pSetLayout) {
			pSetLayout.set(2);
			return VK_SUCCESS;
		}

		@Override
		public void vkCmdPushConstants(Buffer commandBuffer, PipelineLayout layout, BitField<VkShaderStageFlags> stageFlags, int offset, int size, Handle pValues) {
			assertNotNull(layout);
			assertNotEquals(0, stageFlags.bits());
			assertEquals(0, offset);
			assertTrue(offset + size <= pValues.address().byteSize());
			assertEquals(0, size % 4);
		}

		@Override
		public void vkDestroyPipelineLayout(LogicalDevice device, PipelineLayout pipelineLayout, Handle pAllocator) {
		}
	}

	private PipelineLayout layout;
	private LogicalDevice device;
	private PushConstant constant;

	@BeforeEach
	void before() {
		// Init pipeline layout library
		device = new MockLogicalDevice(new MockPipelineLayoutLibrary());

		// Create a push constant
		@SuppressWarnings("resource")
		final var allocator = Arena.ofAuto();
		final var range = new Range(0, 256, Set.of(VkShaderStageFlags.FRAGMENT));
		constant = new PushConstant(List.of(range), allocator);

		// Create a descriptor set layout
		final var binding = new DescriptorSet.Binding(1, VkDescriptorType.SAMPLER, 1, Set.of(VkShaderStageFlags.VERTEX));
		final var descriptors = DescriptorSet.Layout.create(new MockLogicalDevice(new MockDescriptorSetLibrary()), List.of(binding), Set.of());

		// Create layout
		layout = new PipelineLayout.Builder()
				.add(descriptors)
				.constant(constant)
				.build(device);
	}

	@Test
	void constructor() {
		assertFalse(layout.isDestroyed());
		assertEquals(Optional.of(constant), layout.constant());
	}

	@Test
	void destroy() {
		layout.destroy();
		assertTrue(layout.isDestroyed());
	}
}
