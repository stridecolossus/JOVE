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
public class VkPhysicalDeviceSubgroupProperties implements NativeStructure {
	public VkStructureType sType;
	public Handle pNext;
	public int subgroupSize;
	public BitField<VkShaderStageFlags> supportedStages;
	public BitField<VkSubgroupFeatureFlags> supportedOperations;
	public boolean quadOperationsInAllStages;

	@Override
	public GroupLayout layout() {
		return MemoryLayout.structLayout(
			JAVA_INT.withName("sType"),
			PADDING,
			POINTER.withName("pNext"),
			JAVA_INT.withName("subgroupSize"),
			JAVA_INT.withName("supportedStages"),
			JAVA_INT.withName("supportedOperations"),
			JAVA_INT.withName("quadOperationsInAllStages")
		);
	}
}
