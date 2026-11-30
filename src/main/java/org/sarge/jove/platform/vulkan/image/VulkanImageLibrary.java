package org.sarge.jove.platform.vulkan.image;

import org.sarge.jove.platform.vulkan.image.Image.ImageLibrary;
import org.sarge.jove.platform.vulkan.image.Sampler.SamplerLibrary;
import org.sarge.jove.platform.vulkan.image.View.ViewLibrary;

/**
 * Vulkan image API.
 * @author Sarge
 */
public interface VulkanImageLibrary extends ImageLibrary, ViewLibrary, SamplerLibrary {
	// Aggregate interface
}
