package org.sarge.jove.platform.vulkan.pipeline;

import static org.junit.jupiter.api.Assertions.*;
import static org.sarge.jove.platform.vulkan.VkAccessFlags.*;
import static org.sarge.jove.platform.vulkan.VkPipelineStageFlags.*;

import java.util.Set;

import org.junit.jupiter.api.Test;
import org.sarge.jove.platform.vulkan.*;
import org.sarge.jove.platform.vulkan.core.*;
import org.sarge.jove.platform.vulkan.core.WorkQueue.Family;
import org.sarge.jove.platform.vulkan.image.MockImage;
import org.sarge.jove.platform.vulkan.pipeline.Barrier.BarrierType.*;
import org.sarge.jove.platform.vulkan.pipeline.GraphicsPipelineBuilderTest.MockPipelineLibrary;
import org.sarge.jove.util.BitField;

class BarrierTest {
	@Test
	void builder() {
		final var device = new MockLogicalDevice(new MockPipelineLibrary());

		final Command barrier = new Barrier.Builder()
        		.source(TOP_OF_PIPE)
        		.destination(TRANSFER)
        		.flag(VkDependencyFlags.DEVICE_GROUP)
        		.add(Set.of(MEMORY_READ), Set.of(MEMORY_WRITE), new MemoryBarrier())
				.build(device);

		barrier.execute(null);
//		assertEquals(1, mockery.mock("vkCmdPipelineBarrier").count());
	}

	@Test
	void memory() {
		final var memory = new MemoryBarrier();
		final VkMemoryBarrier descriptor = memory.populate(new BitField<>(MEMORY_READ), new BitField<>(MEMORY_WRITE));
		assertEquals(VkStructureType.MEMORY_BARRIER, descriptor.sType);
		assertEquals(new BitField<>(MEMORY_READ), descriptor.srcAccessMask);
		assertEquals(new BitField<>(MEMORY_WRITE), descriptor.dstAccessMask);
	}

	@Test
	void buffer() {
		// TODO
	}

	@Test
	void image() {
		final var image = new MockImage();
		final var barrier = new ImageBarrier(
				image,
				image.descriptor(),
				VkImageLayout.UNDEFINED,
				VkImageLayout.COLOR_ATTACHMENT_OPTIMAL,
				Family.IGNORED,
				Family.IGNORED
		);
		final VkImageMemoryBarrier descriptor = barrier.populate(new BitField<>(), new BitField<>());
		assertEquals(VkStructureType.IMAGE_MEMORY_BARRIER, descriptor.sType);
		assertEquals(image.handle(), descriptor.image);
		assertNotNull(descriptor.subresourceRange);
		assertEquals(VkImageLayout.UNDEFINED, descriptor.oldLayout);
		assertEquals(VkImageLayout.COLOR_ATTACHMENT_OPTIMAL, descriptor.newLayout);
		assertEquals(-1, descriptor.srcQueueFamilyIndex);
		assertEquals(-1, descriptor.dstQueueFamilyIndex);
	}
}
