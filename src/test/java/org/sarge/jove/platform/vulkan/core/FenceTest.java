package org.sarge.jove.platform.vulkan.core;

import static org.junit.jupiter.api.Assertions.*;
import static org.sarge.jove.platform.vulkan.VkResult.VK_SUCCESS;

import org.junit.jupiter.api.*;
import org.sarge.jove.common.Handle;
import org.sarge.jove.foreign.Pointer;
import org.sarge.jove.platform.vulkan.*;
import org.sarge.jove.util.BitField;

class FenceTest {

	static class MockFenceLibrary implements Fence.FenceLibrary {
		public VkResult status = VK_SUCCESS;

		@Override
		public VkResult vkCreateFence(LogicalDevice device, VkFenceCreateInfo pCreateInfo, Handle pAllocator, Pointer pFence) {
			assertEquals(VkStructureType.FENCE_CREATE_INFO, pCreateInfo.sType);
			assertEquals(new BitField<>(VkFenceCreateFlags.SIGNALED), pCreateInfo.flags);
			pFence.set(1);
			return VK_SUCCESS;
		}

		@Override
		public VkResult vkResetFences(LogicalDevice device, int fenceCount, Fence[] pFences) {
			assertEquals(fenceCount, pFences.length);
			return VK_SUCCESS;
		}

		@Override
		public VkResult vkWaitForFences(LogicalDevice device, int fenceCount, Fence[] pFences, boolean waitAll, long timeout) {
			assertEquals(fenceCount, pFences.length);
			assertEquals(true, waitAll);
			assertEquals(Long.MAX_VALUE, timeout);
    		status = VkResult.VK_NOT_READY;
			return VK_SUCCESS;
		}

		@Override
		public int vkGetFenceStatus(LogicalDevice device, Fence fence) {
			return status.value();
		}

		@Override
		public void vkDestroyFence(LogicalDevice device, Fence fence, Handle pAllocator) {
		}
	}

	private Fence fence;
	private MockFenceLibrary library;

	@BeforeEach
	void before() {
		library = new MockFenceLibrary();
		fence = Fence.create(new MockLogicalDevice(library), VkFenceCreateFlags.SIGNALED);
	}

	@Test
	void constructor() {
		assertTrue(fence.signalled());
	}

	@Nested
	class StatusTest {
    	@Test
    	void signalled() {
    		library.status = VK_SUCCESS;
    		assertTrue(fence.signalled());
    	}

    	@Test
    	void waiting() {
    		library.status = VkResult.VK_NOT_READY;
    		assertFalse(fence.signalled());
    	}

    	@Test
    	void invalid() {
    		library.status = VkResult.VK_ERROR_DEVICE_LOST;
    		assertThrows(VulkanException.class, () -> fence.signalled());
    	}
	}

	@Test
	void reset() {
		fence.reset();
		// TODO
	}

	@Test
	void waitReady() {
		fence.waitReady();
		assertEquals(VkResult.VK_NOT_READY, library.status);
	}

	@Test
	void destroy() {
		fence.destroy();
		assertTrue(fence.isDestroyed());
	}
}
