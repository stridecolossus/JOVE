package org.sarge.jove.platform.vulkan.present;

import static org.junit.jupiter.api.Assertions.*;
import static org.sarge.jove.platform.vulkan.VkResult.VK_SUCCESS;

import java.util.List;

import org.junit.jupiter.api.*;
import org.sarge.jove.common.*;
import org.sarge.jove.foreign.*;
import org.sarge.jove.platform.vulkan.*;
import org.sarge.jove.platform.vulkan.core.*;
import org.sarge.jove.platform.vulkan.image.Image;
import org.sarge.jove.platform.vulkan.present.Swapchain.*;
import org.sarge.jove.util.BitField;

class SwapchainTest {
	/**
	 * PResentation library.
	 */
	static class MockSwapchainLibrary implements Swapchain.SwapchainLibrary {
		public VkResult result = VkResult.VK_SUCCESS;

		@Override
		public VkResult vkCreateSwapchainKHR(LogicalDevice device, VkSwapchainCreateInfoKHR pCreateInfo, Handle pAllocator, Pointer pSwapchain) {
			assertEquals(VkStructureType.SWAPCHAIN_CREATE_INFO_KHR, pCreateInfo.sType);
			assertEquals(new BitField<>(), pCreateInfo.flags);
			assertNotNull(pCreateInfo.surface);
			assertEquals(new BitField<>(VkImageUsageFlags.COLOR_ATTACHMENT), pCreateInfo.imageUsage);
			assertTrue(pCreateInfo.minImageCount > 0);
			assertEquals(VkFormat.B8G8R8A8_UNORM, pCreateInfo.imageFormat);
			assertEquals(VkColorSpaceKHR.SRGB_NONLINEAR_KHR, pCreateInfo.imageColorSpace);
			assertTrue(pCreateInfo.imageExtent.width >= 640);
			assertTrue(pCreateInfo.imageExtent.width <= 1024);
			assertTrue(pCreateInfo.imageExtent.height >= 480);
			assertTrue(pCreateInfo.imageExtent.height <= 768);
			assertEquals(1, pCreateInfo.imageArrayLayers);
			assertEquals(new BitField<>(VkImageUsageFlags.COLOR_ATTACHMENT), pCreateInfo.imageUsage);
			assertEquals(new BitField<>(VkSurfaceTransformFlagsKHR.IDENTITY_KHR), pCreateInfo.preTransform);
			assertEquals(new BitField<>(VkCompositeAlphaFlagsKHR.OPAQUE_KHR), pCreateInfo.compositeAlpha);
			assertNotNull(pCreateInfo.presentMode);
			assertEquals(true, pCreateInfo.clipped);
			assertEquals(null, pCreateInfo.oldSwapchain);
			pSwapchain.set(1);
			return VK_SUCCESS;
		}

		@Override
		public VkResult vkGetSwapchainImagesKHR(LogicalDevice device, Swapchain swapchain, IntegerReference pSwapchainImageCount, Handle[] pSwapchainImages) {
			if(pSwapchainImages == null) {
				pSwapchainImageCount.set(2);
			}
			else {
				pSwapchainImages[0] = new Handle(1);
				pSwapchainImages[1] = new Handle(2);
			}
			return VK_SUCCESS;
		}

		@Override
		public int vkAcquireNextImageKHR(LogicalDevice device, Swapchain swapchain, long timeout, VulkanSemaphore semaphore, Fence fence, IntegerReference pImageIndex) {
			assertEquals(Long.MAX_VALUE, timeout);
			pImageIndex.set(1);
			return result.value();
		}

		@Override
		public int vkQueuePresentKHR(WorkQueue queue, VkPresentInfoKHR pPresentInfo) {
			return result.value();
		}

		@Override
		public void vkDestroySwapchainKHR(LogicalDevice device, Swapchain swapchain, Handle pAllocator) {
		}
	}

	private Swapchain swapchain;
	private LogicalDevice device;
	private MockSwapchainLibrary library;

	@BeforeEach
	void before() {
		library = new MockSwapchainLibrary();
		device = new MockLogicalDevice(library);
		swapchain = new Swapchain(new Handle(2), device, VkFormat.B8G8R8A8_UNORM, new Dimensions(640, 480));
	}

	@Test
	void constructor() {
		assertEquals(VkFormat.B8G8R8A8_UNORM, swapchain.format());
		assertEquals(new Dimensions(640, 480), swapchain.extents());
	}

	@Test
	void attachments() {
		final List<Image> attachments = swapchain.attachments();
		assertEquals(2, attachments.size());

		final Image.Descriptor descriptor = attachments.getFirst().descriptor();
		assertEquals(VkFormat.B8G8R8A8_UNORM, descriptor.format());
		assertEquals(new Dimensions(640, 480), descriptor.extents().size());
	}

	@Test
	void destroy() {
		swapchain.destroy();
		assertTrue(swapchain.isDestroyed());
//		assertEquals(1, mockery.mock("vkDestroySwapchainKHR").count());
	}

	@Nested
	class AcquireTest {
		private VulkanSemaphore semaphore;

		@BeforeEach
		void before() {
			semaphore = new MockVulkanSemaphore();
		}

		@Test
		void acquire() {
			assertEquals(1, swapchain.acquire(semaphore, null));
			assertEquals(1, swapchain.index());
		}

		@Test
		void suboptimal() {
			library.result = VkResult.VK_SUBOPTIMAL_KHR;
			assertEquals(1, swapchain.acquire(semaphore, null));
			assertEquals(1, swapchain.index());
		}

		@Test
		void invalidated() {
			library.result = VkResult.VK_ERROR_OUT_OF_DATE_KHR;
			assertThrows(Invalidated.class, () -> swapchain.acquire(semaphore, null));
		}

		@Test
		void sync() {
			assertThrows(IllegalArgumentException.class, () -> swapchain.acquire(null, null));
		}
	}

	@Nested
	class BuilderTest {
		private Builder builder;
		private MockSurfaceProperties properties;

		@BeforeEach
		void before() {
			properties = new MockSurfaceProperties();
			builder = new Swapchain.Builder();
		}

		@Test
		void build() {
			final Swapchain swapchain = builder
					.count(1)
					.format(MockSurfaceProperties.FORMAT)
					.extents(Vulkan.extents(new Dimensions(640, 480)))
					.build(device, properties);

			assertEquals(new Dimensions(640, 480), swapchain.extents());
			assertEquals(MockSurfaceProperties.FORMAT.format, swapchain.format());
			assertEquals(false, swapchain.isDestroyed());
			assertEquals(2, swapchain.attachments().size());
		}

		// TODO
		// - count: zero, min/max, capabilities.min
		// - format: null, unsupported
		// - extent: null, min/max, capabilities.current
		// - others?
	}
}
