package org.sarge.jove.platform.vulkan.image;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.*;
import org.sarge.jove.common.Dimensions;
import org.sarge.jove.platform.vulkan.*;
import org.sarge.jove.platform.vulkan.core.MockLogicalDevice;
import org.sarge.jove.platform.vulkan.memory.*;

class DefaultImageTest {
	private DefaultImage image;
	private Image.Descriptor descriptor;

	@BeforeEach
	void before() {
		descriptor = new Image.Descriptor.Builder()
				.format(VkFormat.R32G32B32A32_SFLOAT)
				.extents(new Dimensions(640, 480))
				.aspect(VkImageAspectFlags.COLOR)
				.build();

		final var properties = new MemoryProperties.Builder<VkImageUsageFlags>()
				.usage(VkImageUsageFlags.COLOR_ATTACHMENT)
				.build();

		image = new DefaultImage.Builder()
				.descriptor(descriptor)
				.properties(properties)
				.initialLayout(VkImageLayout.PREINITIALIZED)
				.build(new MockAllocator(new MockLogicalDevice(new MockImageLibrary())));
	}

	@Test
	void create() {
		assertEquals(descriptor, image.descriptor());
		assertEquals(640 * 480 * 4, image.memory().size());
		assertFalse(image.isDestroyed());
	}

	@Test
	void destroy() {
		image.destroy();
		assertTrue(image.isDestroyed());
	}
}
