package org.sarge.jove.platform.vulkan.render;

import java.util.List;

import org.sarge.jove.common.Handle;
import org.sarge.jove.platform.vulkan.core.MockLogicalDevice;
import org.sarge.jove.platform.vulkan.present.MockSwapchain;

public class MockRenderPass extends RenderPass {
	public MockRenderPass() {
		final var attachment = new ColourAttachment(AttachmentDescription.colour(), () -> new MockSwapchain());
		super(new Handle(1), new MockLogicalDevice(null), List.of(attachment));
	}
}
