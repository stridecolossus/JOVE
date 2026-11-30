package org.sarge.jove.platform.vulkan.render;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.*;
import org.sarge.jove.platform.vulkan.*;
import org.sarge.jove.platform.vulkan.core.*;

class ResourceBufferTest {
	private ResourceBuffer resource;
	private MockLogicalDevice device;

	@BeforeEach
	void before() {
		device = new MockLogicalDevice(null);
		device.limits.maxUniformBufferRange = 42;
		final var buffer = new MockVulkanBuffer(device, VkBufferUsageFlags.UNIFORM_BUFFER, 42L);
		resource = new ResourceBuffer(VkDescriptorType.UNIFORM_BUFFER, 0L, buffer);
	}

	@Test
	void build() {
		final VkDescriptorBufferInfo info = resource.descriptor();
		assertEquals(resource.buffer().handle(), info.buffer);
		assertEquals(0L, info.offset);
		assertEquals(42L, info.range);
	}

	@Test
	void length() {
		final var buffer = new MockVulkanBuffer(device, VkBufferUsageFlags.UNIFORM_BUFFER, 42 + 1);
		assertThrows(IllegalStateException.class, () -> new ResourceBuffer(VkDescriptorType.UNIFORM_BUFFER, 0L, buffer));
	}

	@Test
	void invalid() {
		final VulkanBuffer invalid = new MockVulkanBuffer(device, VkBufferUsageFlags.TRANSFER_SRC, 42);
		assertThrows(IllegalStateException.class, () -> new ResourceBuffer(VkDescriptorType.UNIFORM_BUFFER, 0L, invalid));
	}
}
