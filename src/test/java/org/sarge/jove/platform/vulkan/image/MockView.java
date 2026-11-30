package org.sarge.jove.platform.vulkan.image;

import org.sarge.jove.common.Handle;
import org.sarge.jove.platform.vulkan.core.MockLogicalDevice;

public class MockView extends View {
	public MockView() {
		super(new Handle(1), new MockLogicalDevice(null), new MockImage(), false);
	}
}
