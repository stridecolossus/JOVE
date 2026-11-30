package org.sarge.jove.platform.vulkan.core;

import static org.junit.jupiter.api.Assertions.*;
import static org.sarge.jove.platform.vulkan.VkResult.VK_SUCCESS;

import java.util.*;

import org.junit.jupiter.api.*;
import org.sarge.jove.common.Handle;
import org.sarge.jove.foreign.Pointer;
import org.sarge.jove.platform.vulkan.*;
import org.sarge.jove.platform.vulkan.core.DefaultLogicalDevice.Builder.RequiredQueue;
import org.sarge.jove.platform.vulkan.core.WorkQueue.Family;
import org.sarge.jove.util.BitField;

class DefaultLogicalDeviceTest {
	static class MockLogicalDeviceLibrary implements DefaultLogicalDevice.LogicalDeviceLibrary {
		public boolean destroyed;
		public boolean deviceWaitIdle;
		public boolean queueWaitIdle;

		@Override
		public VkResult vkCreateDevice(PhysicalDevice physicalDevice, VkDeviceCreateInfo pCreateInfo, Handle pAllocator, Pointer device) {
			// Check descriptor
			assertEquals(VkStructureType.DEVICE_CREATE_INFO, pCreateInfo.sType);
			assertEquals(0, pCreateInfo.flags);
			assertEquals(1, pCreateInfo.queueCreateInfoCount);

			// Check device features
			assertEquals(true, pCreateInfo.pEnabledFeatures[0].wideLines);

			// Check extensions
			assertEquals(1, pCreateInfo.enabledExtensionCount);
			assertArrayEquals(new String[]{"extension"}, pCreateInfo.ppEnabledExtensionNames);

			// Check validation layers
			assertEquals(1, pCreateInfo.enabledLayerCount);
			assertArrayEquals(new String[]{DiagnosticHandler.STANDARD_VALIDATION}, pCreateInfo.ppEnabledLayerNames);

			// Check required queues
			final VkDeviceQueueCreateInfo queue = pCreateInfo.pQueueCreateInfos[0];
			assertEquals(new BitField<>(0), queue.flags);
			assertEquals(1, queue.queueCount);
			assertEquals(0, queue.queueFamilyIndex);
			assertArrayEquals(new float[]{1}, queue.pQueuePriorities);

			// Create device
			device.set(1);
			return VK_SUCCESS;
		}

		@Override
		public void vkGetDeviceQueue(Handle device, int queueFamilyIndex, int queueIndex, Pointer pQueue) {
			assertEquals(0, queueFamilyIndex);
			assertEquals(0, queueIndex);
			pQueue.set(2);
		}

		@Override
		public void vkDestroyDevice(LogicalDevice device, Handle pAllocator) {
			destroyed = true;
		}

		@Override
		public VkResult vkDeviceWaitIdle(LogicalDevice device) {
			deviceWaitIdle = true;
			return VK_SUCCESS;
		}

		@Override
		public VkResult vkQueueWaitIdle(WorkQueue queue) {
			queueWaitIdle = true;
			return VK_SUCCESS;
		}
	}

	private DefaultLogicalDevice device;
	private MockLogicalDeviceLibrary library;
	private Family family;

	@BeforeEach
	void before() {
		// Init a physical device
		final var physical = new MockPhysicalDevice() {
			@Override
			public VkPhysicalDeviceProperties properties() {
				final var properties = new VkPhysicalDeviceProperties();
				properties.limits = new VkPhysicalDeviceLimits();
				return properties;
			}
		};

		// Init a queue family
		family = physical.families().iterator().next();

		// Create library
		library = new MockLogicalDeviceLibrary();

		// Create device
		device = new DefaultLogicalDevice.Builder(physical)
				.queue(new RequiredQueue(family))
				.features(new DeviceFeatures(Set.of("wideLines")))
				.extension("extension")
				.layer(DiagnosticHandler.STANDARD_VALIDATION)
				.build(library);
	}

	@Test
	void constructor() {
		assertEquals(1, device.queues().size());
		assertFalse(device.isDestroyed());
	}

	@Test
	void features() {
		assertEquals(new DeviceFeatures(Set.of("wideLines")), device.features());
	}

	@Test
	void invalidDeviceFeatures() {
		final var builder = new DefaultLogicalDevice.Builder(new MockPhysicalDevice());
		final var features = new DeviceFeatures(Set.of("samplerAnisotropy"));
		assertThrows(IllegalArgumentException.class, () -> builder.features(features));
	}

	@Test
	void limits() {
		assertNotNull(device.limits());
	}

	@Test
	void queues() {
		final WorkQueue queue = device.queue(family);
		assertEquals(family, queue.family());
		assertEquals(Map.of(family, List.of(queue)), device.queues());
	}

	@Test
	void deviceWaitIdle() {
		device.waitIdle();
		assertTrue(library.deviceWaitIdle);
	}

	@Test
	void queueWaitIdle() {
		final WorkQueue queue = device.queue(family);
		device.waitIdle(queue);
		assertTrue(library.queueWaitIdle);
	}

	@Test
	void destroy() {
		device.destroy();
		assertTrue(device.isDestroyed());
		assertTrue(library.destroyed);
	}

	@DisplayName("A required queue...")
	@Nested
	class RequiredQueueTest {
		private DefaultLogicalDevice.Builder builder;
		private PhysicalDevice physical;

		@BeforeEach
		void before() {
			physical = new MockPhysicalDevice();
			builder = new DefaultLogicalDevice.Builder(physical);
		}

		@DisplayName("must be a member of the physical device")
		@Test
		void unknown() {
			final var unknown = new Family(1, 2, Set.of());
			assertThrows(IllegalArgumentException.class, () -> builder.queue(new RequiredQueue(unknown, 1)));
		}

		@DisplayName("cannot exceed the maximum number of queues for that family")
		@Test
		void maximum() {
			assertThrows(IllegalArgumentException.class, () -> builder.queue(new RequiredQueue(family, 2)));
		}

		@DisplayName("with a duplicate queue family is silently ignored")
		@Test
		void duplicate() {
			builder.queue(new RequiredQueue(family, 1));
			builder.queue(new RequiredQueue(family, 1));
		}
	}
}
