package org.sarge.jove.platform.vulkan.core;

import org.sarge.jove.common.Handle;

public class MockFence extends Fence {
	public MockFence() {
		super(new Handle(1), new MockLogicalDevice(null));
	}

	@Override
	public void waitReady() {
	}

	@Override
	public void reset() {
	}

	@Override
	protected void release() {
	}
}
