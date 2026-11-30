package org.sarge.jove.platform.vulkan.pipeline;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.*;
import org.sarge.jove.common.Handle;
import org.sarge.jove.foreign.Pointer;
import org.sarge.jove.platform.vulkan.*;
import org.sarge.jove.platform.vulkan.core.*;

class ShaderTest {
	static class MockShaderLibrary implements Shader.ShaderLibrary {
		@Override
		public VkResult vkCreateShaderModule(LogicalDevice device, VkShaderModuleCreateInfo info, Handle pAllocator, Pointer shader) {
			assertEquals(VkStructureType.SHADER_MODULE_CREATE_INFO, info.sType);
			assertEquals(42L, info.codeSize);
			assertArrayEquals(new byte[42], info.pCode);
			shader.set(1);
			return VkResult.VK_SUCCESS;
		}

		@Override
		public void vkDestroyShaderModule(LogicalDevice device, Shader shader, Handle pAllocator) {
		}
	}

	private Shader shader;

	@BeforeEach
	void before() {
		final var device = new MockLogicalDevice(new MockShaderLibrary());
		shader = Shader.create(device, new byte[42]);
	}

	@Test
	void create() {
		assertFalse(shader.isDestroyed());
	}

	@Test
	void destroy() {
		shader.destroy();
		assertTrue(shader.isDestroyed());
	}
}
