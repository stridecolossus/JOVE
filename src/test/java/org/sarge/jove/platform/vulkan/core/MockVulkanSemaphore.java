package org.sarge.jove.platform.vulkan.core;

import org.sarge.jove.common.Handle;

public class MockVulkanSemaphore extends VulkanSemaphore {
	public MockVulkanSemaphore() {
		super(new Handle(1), new MockLogicalDevice(null));
	}

	@Override
	public boolean equals(Object obj) {
		return obj == this;
	}

	@Override
	protected void release() {
	}
}
