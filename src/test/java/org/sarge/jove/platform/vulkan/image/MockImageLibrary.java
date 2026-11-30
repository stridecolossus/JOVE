package org.sarge.jove.platform.vulkan.image;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.sarge.jove.common.Handle;
import org.sarge.jove.foreign.Pointer;
import org.sarge.jove.platform.vulkan.*;
import org.sarge.jove.platform.vulkan.core.*;
import org.sarge.jove.platform.vulkan.core.Command.Buffer;
import org.sarge.jove.platform.vulkan.memory.DeviceMemory;
import org.sarge.jove.util.BitField;

class MockImageLibrary implements Image.ImageLibrary {
	@Override
	public VkResult vkCreateImage(LogicalDevice device, VkImageCreateInfo pCreateInfo, Handle pAllocator, Pointer pImage) {
		assertEquals(VkStructureType.IMAGE_CREATE_INFO, pCreateInfo.sType);
		assertEquals(new BitField<>(), pCreateInfo.flags);
		assertEquals(VkImageType.TYPE_2D, pCreateInfo.imageType);
		assertEquals(VkFormat.R32G32B32A32_SFLOAT, pCreateInfo.format);
		assertEquals(640, pCreateInfo.extent.width);
		assertEquals(480, pCreateInfo.extent.height);
		assertEquals(1, pCreateInfo.extent.depth);
		assertEquals(1, pCreateInfo.mipLevels);
		assertEquals(1, pCreateInfo.arrayLayers);
		assertEquals(new BitField<>(VkSampleCountFlags.COUNT_1), pCreateInfo.samples);
		assertEquals(VkImageTiling.OPTIMAL, pCreateInfo.tiling);
		assertEquals(VkImageLayout.PREINITIALIZED, pCreateInfo.initialLayout);
		assertEquals(new BitField<>(VkImageUsageFlags.COLOR_ATTACHMENT), pCreateInfo.usage);
		assertEquals(VkSharingMode.EXCLUSIVE, pCreateInfo.sharingMode);
		assertEquals(0, pCreateInfo.queueFamilyIndexCount);
		pImage.set(1);
		return VkResult.VK_SUCCESS;
	}

	@Override
	public void vkGetImageMemoryRequirements(LogicalDevice device, Handle image, VkMemoryRequirements pMemoryRequirements) {
		pMemoryRequirements.size = 640 * 480 * 4;
	}

	@Override
	public VkResult vkBindImageMemory(LogicalDevice device, Handle image, DeviceMemory memory, long memoryOffset) {
		assertEquals(640 * 480 * 4, memory.size());
		assertEquals(0, memoryOffset);
		return VkResult.VK_SUCCESS;
	}

	@Override
	public void vkDestroyImage(LogicalDevice device, Image image, Handle pAllocator) {
	}

	@Override
	public void vkCmdCopyImage(Buffer commandBuffer, Image srcImage, VkImageLayout srcImageLayout, Image dstImage, VkImageLayout dstImageLayout,
			int regionCount, VkImageCopy[] pRegions) {
	}

	@Override
	public void vkCmdCopyBufferToImage(Buffer commandBuffer, VulkanBuffer srcBuffer, Image dstImage, VkImageLayout dstImageLayout, int regionCount,
			VkBufferImageCopy[] pRegions) {
	}

	@Override
	public void vkCmdCopyImageToBuffer(Buffer commandBuffer, Image srcImage, VkImageLayout srcImageLayout, VulkanBuffer dstBuffer, int regionCount,
			VkBufferImageCopy[] pRegions) {
	}

	@Override
	public void vkCmdBlitImage(Buffer commandBuffer, Image srcImage, VkImageLayout srcImageLayout, Image dstImage, VkImageLayout dstImageLayout,
			int regionCount, VkImageBlit[] pRegions, VkFilter filter) {
	}
}
