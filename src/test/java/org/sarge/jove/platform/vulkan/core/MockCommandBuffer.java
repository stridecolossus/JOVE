package org.sarge.jove.platform.vulkan.core;

import org.sarge.jove.common.Handle;
import org.sarge.jove.platform.vulkan.core.CommandTest.MockCommandLibrary;

public class MockCommandBuffer extends Command.Buffer {
	public MockCommandBuffer() {
		final var device = new MockLogicalDevice(new MockCommandLibrary());
		final var pool = new Command.Pool(new Handle(1), device, device.queue());
		super(new Handle(2), pool, true);
	}
}
