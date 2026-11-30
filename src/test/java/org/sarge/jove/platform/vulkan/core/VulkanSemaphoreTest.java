package org.sarge.jove.platform.vulkan.core;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.*;
import org.sarge.jove.common.Handle;
import org.sarge.jove.foreign.Pointer;
import org.sarge.jove.platform.vulkan.*;

class VulkanSemaphoreTest {
	private static class MockSemaphoreLibrary implements VulkanSemaphore.VulkanSemaphoreLibrary {
		@Override
		public VkResult vkCreateSemaphore(LogicalDevice device, VkSemaphoreCreateInfo pCreateInfo, Handle pAllocator, Pointer pSemaphore) {
			assertEquals(VkStructureType.SEMAPHORE_CREATE_INFO, pCreateInfo.sType);
			assertEquals(0, pCreateInfo.flags);
			pSemaphore.set(2);
			return VkResult.VK_SUCCESS;
		}

		@Override
		public void vkDestroySemaphore(LogicalDevice device, VulkanSemaphore semaphore, Handle pAllocator) {
		}
	}

	private VulkanSemaphore semaphore;
	private LogicalDevice device;
	private VulkanSemaphore.VulkanSemaphoreLibrary library;

	@BeforeEach
	void before() {
		library = new MockSemaphoreLibrary();
		device = new MockLogicalDevice(library);
		semaphore = VulkanSemaphore.create(device);
	}

	@Test
	void create() {
		assertNotNull(semaphore.handle());
		assertFalse(semaphore.isDestroyed());
	}

	@Test
	void destroy() {
		semaphore.destroy();
		assertTrue(semaphore.isDestroyed());
	}
}
