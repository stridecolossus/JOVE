package org.sarge.jove.platform.vulkan.core;

import org.sarge.jove.platform.vulkan.present.VulkanSurface;

public // TODO
interface VulkanCoreLibrary extends Instance.Library, PhysicalDevice.Library, DefaultLogicalDevice.Library, VulkanSurface.Library, Fence.Library, VulkanSemaphore.Library, Command.Library, VulkanBuffer.Library {
	// Aggregate interface
}
