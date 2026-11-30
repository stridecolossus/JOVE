package org.sarge.jove.platform.vulkan.core;

import static org.junit.jupiter.api.Assertions.*;
import static org.sarge.jove.platform.vulkan.VkResult.VK_SUCCESS;

import java.util.*;

import org.junit.jupiter.api.*;
import org.sarge.jove.common.Handle;
import org.sarge.jove.foreign.IntegerReference;
import org.sarge.jove.platform.vulkan.*;
import org.sarge.jove.platform.vulkan.core.PhysicalDevice.Selector;
import org.sarge.jove.platform.vulkan.core.WorkQueue.Family;
import org.sarge.jove.util.BitField;

class PhysicalDeviceTest {
	/**
	 * Device library.
	 */
	static class MockPhysicalDeviceLibrary implements PhysicalDevice.PhysicalDeviceLibrary {
		@Override
		public VkResult vkEnumeratePhysicalDevices(Instance instance, IntegerReference pPhysicalDeviceCount, Handle[] devices) {
			if(devices == null) {
				pPhysicalDeviceCount.set(1);
			}
			else {
				devices[0] = new Handle(3);
			}
			return VK_SUCCESS;
		}

		@Override
		public void vkGetPhysicalDeviceProperties(PhysicalDevice device, VkPhysicalDeviceProperties props) {
			props.deviceType = VkPhysicalDeviceType.DISCRETE_GPU;
		}

		@Override
		public void vkGetPhysicalDeviceFeatures(Handle device, VkPhysicalDeviceFeatures features) {
			features.wideLines = true;
		}

		@Override
		public void vkGetPhysicalDeviceQueueFamilyProperties(Handle device, IntegerReference pQueueFamilyPropertyCount, VkQueueFamilyProperties[] pQueueFamilyProperties) {
			if(pQueueFamilyProperties == null) {
				pQueueFamilyPropertyCount.set(1);
			}
			else {
				final var properties = new VkQueueFamilyProperties();
				properties.queueCount = 1;
				properties.queueFlags = new BitField<>(VkQueueFlags.GRAPHICS);
				pQueueFamilyProperties[0] = properties;
			}
		}

		@Override
		public VkResult vkEnumerateDeviceExtensionProperties(PhysicalDevice device, String layer, IntegerReference count, VkExtensionProperties[] extensions) {
			count.set(1);
			return VK_SUCCESS;
		}

		@Override
		public void vkGetPhysicalDeviceMemoryProperties(PhysicalDevice device, VkPhysicalDeviceMemoryProperties pMemoryProperties) {
		}

		@Override
		public VkResult vkEnumerateDeviceLayerProperties(PhysicalDevice device, IntegerReference count, VkLayerProperties[] layers) {
			throw new UnsupportedOperationException();
		}

		@Override
		public void vkGetPhysicalDeviceFormatProperties(PhysicalDevice device, VkFormat format, VkFormatProperties properties) {
			assertNotNull(format);
			properties.linearTilingFeatures = new BitField<>(Set.of(VkFormatFeatureFlags.COLOR_ATTACHMENT));
		}
	}

	private PhysicalDevice device;
	private PhysicalDevice.PhysicalDeviceLibrary library;
	private Family family;

	@BeforeEach
	void before() {
		library = new MockPhysicalDeviceLibrary();
		family = new Family(0, 1, Set.of(VkQueueFlags.GRAPHICS));
		device = new PhysicalDevice(new Handle(2), List.of(family), library);
	}

	@Test
	void properties() {
		final VkPhysicalDeviceProperties properties = device.properties();
		assertEquals(VkPhysicalDeviceType.DISCRETE_GPU, properties.deviceType);
	}

	@Test
	void families() {
		assertEquals(List.of(family), device.families());
	}

	@Test
	void features() {
		assertEquals(new DeviceFeatures(Set.of("wideLines")), device.features());
	}

	@Test
	void extensions() {
		final VkExtensionProperties[] extensions = device.extensions(null);
		assertEquals(1, extensions.length);
	}

	@Test
	void formatProperties() {
		final var properties = device.properties(VkFormat.B8G8R8_SINT);
		assertEquals(new BitField<>(Set.of(VkFormatFeatureFlags.COLOR_ATTACHMENT)), properties.linearTilingFeatures);
	}

	@DisplayName("The devices supported by the instance can be enumerated")
	@Test
	void enumerate() {
		final var instance = new MockInstance();
		final var devices = PhysicalDevice.enumerate(library, instance).toList();
		assertEquals(1, devices.size());

		final PhysicalDevice result = devices.getFirst();
		assertEquals(new Handle(3), result.handle());
		assertEquals(List.of(family), result.families());
	}

	@DisplayName("Devices can be selected that match a given queue specification")
	@Test
	void selector() {
		final Selector selector = Selector.queue(VkQueueFlags.GRAPHICS);
		assertEquals(true, selector.test(device));
		assertEquals(family, selector.family(device));
		assertEquals(false, selector.test(new PhysicalDevice(new Handle(999), List.of(), library)));
	}
}
