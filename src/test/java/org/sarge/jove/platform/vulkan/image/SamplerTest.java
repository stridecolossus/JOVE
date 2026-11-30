package org.sarge.jove.platform.vulkan.image;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Set;

import org.junit.jupiter.api.*;
import org.sarge.jove.common.Handle;
import org.sarge.jove.foreign.Pointer;
import org.sarge.jove.platform.vulkan.*;
import org.sarge.jove.platform.vulkan.core.*;
import org.sarge.jove.platform.vulkan.image.Sampler.AddressMode;
import org.sarge.jove.platform.vulkan.render.DescriptorSet;
import org.sarge.jove.util.BitField;

class SamplerTest {
	static class MockSamplerLibrary implements Sampler.SamplerLibrary {
		@Override
		public VkResult vkCreateSampler(LogicalDevice device, VkSamplerCreateInfo pCreateInfo, Handle pAllocator, Pointer pSampler) {
			assertEquals(new BitField<>(), pCreateInfo.flags);
			assertEquals(VkFilter.LINEAR, pCreateInfo.minFilter);
			assertEquals(VkFilter.LINEAR, pCreateInfo.magFilter);
			assertEquals(VkSamplerMipmapMode.LINEAR, pCreateInfo.mipmapMode);
			assertEquals(0f, pCreateInfo.mipLodBias);
			assertEquals(0f, pCreateInfo.minLod);
			assertEquals(1000f, pCreateInfo.maxLod);
			assertEquals(VkSamplerAddressMode.REPEAT, pCreateInfo.addressModeU);
			assertEquals(VkSamplerAddressMode.REPEAT, pCreateInfo.addressModeV);
			assertEquals(VkSamplerAddressMode.REPEAT, pCreateInfo.addressModeW);
			assertEquals(VkBorderColor.FLOAT_TRANSPARENT_BLACK, pCreateInfo.borderColor);
			assertEquals(false, pCreateInfo.unnormalizedCoordinates);
			pSampler.set(1);
			return VkResult.VK_SUCCESS;
		}

		@Override
		public void vkDestroySampler(LogicalDevice device, Sampler sampler, Handle pAllocator) {
		}
	}

	private Sampler sampler;

	@BeforeEach
	void before() {
		sampler = new Sampler.Builder().build(new MockLogicalDevice(new MockSamplerLibrary()));
	}

	@Test
	void constructor() {
		assertFalse(sampler.isDestroyed());
	}

	@Test
	void destroy() {
		sampler.destroy();
		assertTrue(sampler.isDestroyed());
	}

	@Nested
	class AddressModeTest {
		@Test
		void modes() {
			assertEquals(VkSamplerAddressMode.REPEAT, AddressMode.REPEAT.mode());
			assertEquals(VkSamplerAddressMode.CLAMP_TO_EDGE, AddressMode.EDGE.mode());
			assertEquals(VkSamplerAddressMode.CLAMP_TO_BORDER, AddressMode.BORDER.mode());
		}

		@Test
		void mirrored() {
			assertEquals(VkSamplerAddressMode.MIRRORED_REPEAT, AddressMode.REPEAT.mirror());
			assertEquals(VkSamplerAddressMode.MIRROR_CLAMP_TO_EDGE, AddressMode.EDGE.mirror());
		}

		@Test
		void invalid() {
			assertThrows(IllegalStateException.class, () -> AddressMode.BORDER.mirror());
		}
	}

	@Nested
	class AnisotropyTest {
		private Sampler.Builder builder;
		private LogicalDevice device;

		@BeforeEach
		void before() {
			device = new MockLogicalDevice(new MockSamplerLibrary()) {
				@Override
				public DeviceFeatures features() {
					return new DeviceFeatures(Set.of("samplerAnisotropy"));
				}

				@Override
				public DeviceLimits limits() {
					final var limits = new VkPhysicalDeviceLimits();
					limits.maxSamplerAnisotropy = 4;
					return new DeviceLimits(limits);
				}
			};

			builder = new Sampler.Builder().anisotropy(4);
		}

		@Test
		void anisotropy() {
			builder.build(device);
		}

		@Test
		void feature() {
			assertThrows(UnsupportedOperationException.class, () -> builder.build(new MockLogicalDevice(new MockSamplerLibrary())));
		}

		@Test
		void max() {
			builder.anisotropy(8);
			assertThrows(IllegalArgumentException.class, () -> builder.build(device));
		}
	}

	@Nested
	class ResourceTest {
		private DescriptorSet.Resource resource;
		private View view;

		@BeforeEach
		void before() {
			view = new MockView();
			resource = sampler.new SamplerResource(view);
		}

		@Test
		void constructor() {
			assertEquals(VkDescriptorType.COMBINED_IMAGE_SAMPLER, resource.type());
		}

		@Test
		void build() {
			final var info = (VkDescriptorImageInfo) resource.descriptor();
			assertEquals(sampler.handle(), info.sampler);
			assertEquals(view.handle(), info.imageView);
			assertEquals(VkImageLayout.SHADER_READ_ONLY_OPTIMAL, info.imageLayout);
		}
	}
}
