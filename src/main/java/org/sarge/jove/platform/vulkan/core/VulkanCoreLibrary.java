package org.sarge.jove.platform.vulkan.core;

import org.sarge.jove.platform.vulkan.core.Command.CommandLibrary;
import org.sarge.jove.platform.vulkan.core.DefaultLogicalDevice.LogicalDeviceLibrary;
import org.sarge.jove.platform.vulkan.core.Fence.FenceLibrary;
import org.sarge.jove.platform.vulkan.core.Instance.InstanceLibrary;
import org.sarge.jove.platform.vulkan.core.PhysicalDevice.PhysicalDeviceLibrary;
import org.sarge.jove.platform.vulkan.core.VulkanBuffer.VulkanBufferLibrary;
import org.sarge.jove.platform.vulkan.core.VulkanSemaphore.VulkanSemaphoreLibrary;
import org.sarge.jove.platform.vulkan.present.VulkanSurface.VulkanSurfaceLibrary;

public // TODO
interface VulkanCoreLibrary extends InstanceLibrary, PhysicalDeviceLibrary, LogicalDeviceLibrary, VulkanSurfaceLibrary, FenceLibrary, VulkanSemaphoreLibrary, CommandLibrary, VulkanBufferLibrary {
	// Aggregate interface
}
