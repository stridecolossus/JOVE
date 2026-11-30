package org.sarge.jove.platform.vulkan;

import static java.lang.foreign.ValueLayout.*;

import java.lang.foreign.*;

import org.sarge.jove.foreign.NativeStructure;
import org.sarge.jove.common.Handle;
import org.sarge.jove.util.BitField;
import org.sarge.jove.platform.vulkan.*;

/**
 * Vulkan structure.
 * This class has been code-generated.
 */
public class VkSubpassDependency implements NativeStructure {
	public int srcSubpass;
	public int dstSubpass;
	public BitField<VkPipelineStageFlags> srcStageMask;
	public BitField<VkPipelineStageFlags> dstStageMask;
	public BitField<VkAccessFlags> srcAccessMask;
	public BitField<VkAccessFlags> dstAccessMask;
	public BitField<VkDependencyFlags> dependencyFlags;

	@Override
	public GroupLayout layout() {
		return MemoryLayout.structLayout(
			JAVA_INT.withName("srcSubpass"),
			JAVA_INT.withName("dstSubpass"),
			JAVA_INT.withName("srcStageMask"),
			JAVA_INT.withName("dstStageMask"),
			JAVA_INT.withName("srcAccessMask"),
			JAVA_INT.withName("dstAccessMask"),
			JAVA_INT.withName("dependencyFlags")
		);
	}
}
