package org.sarge.jove.platform.vulkan.core;

import java.util.*;

import org.sarge.jove.common.Handle;
import org.sarge.jove.platform.vulkan.core.PhysicalDeviceTest.MockPhysicalDeviceLibrary;
import org.sarge.jove.platform.vulkan.core.WorkQueue.Family;

public class MockPhysicalDevice extends PhysicalDevice {
	public MockPhysicalDevice() {
		final Family family = new Family(0, 1, Set.of());
		super(new Handle(1), List.of(family), new MockPhysicalDeviceLibrary());
	}
}
