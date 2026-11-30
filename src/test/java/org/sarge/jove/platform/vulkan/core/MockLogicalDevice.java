package org.sarge.jove.platform.vulkan.core;

import java.util.*;

import org.sarge.jove.common.Handle;
import org.sarge.jove.platform.vulkan.VkPhysicalDeviceLimits;
import org.sarge.jove.platform.vulkan.core.WorkQueue.Family;

public class MockLogicalDevice implements LogicalDevice {
	private final Object library;
	private final WorkQueue queue = new WorkQueue(new Handle(2), new Family(0, 1, Set.of()));
	private final Set<String> features = new HashSet<>();
	public VkPhysicalDeviceLimits limits = new VkPhysicalDeviceLimits();

	public MockLogicalDevice(Object library) {
		this.library = library;
		this.limits.maxDrawIndexedIndexValue = Integer.MAX_VALUE;
	}

	@Override
	public Handle handle() {
		return new Handle(1);
	}

	@SuppressWarnings("unchecked")
	@Override
	public <T> T library() {
		return (T) library;
	}

	public WorkQueue queue() {
		return queue;
	}

	@Override
	public DeviceLimits limits() {
		return new DeviceLimits(limits);
	}

	@Override
	public DeviceFeatures features() {
		return new DeviceFeatures(features);
	}

	/**
	 * Adds a device feature.
	 * @param name
	 */
	public void feature(String name) {
		features.add(name);
	}

	// TODO
	@Override
	public void waitIdle() {
	}
}
