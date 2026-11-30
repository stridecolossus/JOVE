package org.sarge.jove.platform.vulkan.core;

import org.sarge.jove.common.NativeObject;

/**
 * The <i>logical device</i> is an instance of a {@link PhysicalDevice}.
 * TODO
 * - central object used throughout API
 * - library provider
 * @author Sarge
 */
public interface LogicalDevice extends NativeObject {
	/**
	 * @param <T> Library type
	 * @return Vulkan library
	 */
	<T> T library();

	/**
	 * @return Device limits
	 */
	DeviceLimits limits();

	/**
	 * @return Enabled device features
	 */
	DeviceFeatures features();

	// TODO
	void waitIdle();
}
