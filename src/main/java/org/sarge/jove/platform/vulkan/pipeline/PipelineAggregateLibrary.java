package org.sarge.jove.platform.vulkan.pipeline;

import org.sarge.jove.platform.vulkan.pipeline.Pipeline.PipelineLibrary;
import org.sarge.jove.platform.vulkan.pipeline.PipelineLayout.PipelineLayoutLibrary;
import org.sarge.jove.platform.vulkan.pipeline.Shader.ShaderLibrary;

/**
 * Aggregated pipeline API.
 * @author Sarge
 */
public interface PipelineAggregateLibrary extends PipelineLibrary, PipelineLayoutLibrary, /* PipelineCache.Library, DynamicStateStage.Library,*/ ShaderLibrary {
	// Aggregate interface
}
