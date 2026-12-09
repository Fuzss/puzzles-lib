package fuzs.puzzleslib.common.api.client.core.v1.context;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.pipeline.RenderPassLayout;
import net.minecraft.client.renderer.oit.OitStage;
import org.jspecify.annotations.Nullable;

import java.util.function.Function;

/**
 * Register new render pipelines to {@link net.minecraft.client.renderer.pipeline.RenderPipelines}.
 * <p>
 * Registering is only a precompilation hint: pipelines work without being registered and are compiled lazily on their
 * first draw, registering them merely makes sure they are compiled as part of the next shader reload.
 */
public interface RenderPipelinesContext {
    /**
     * Precompile the pipeline for {@link net.minecraft.client.renderer.RenderPassLayouts#COLOR_DEPTH}.
     *
     * @param pipeline the render pipeline
     */
    void registerPipeline(RenderPipeline pipeline);

    /**
     * Precompile the pipeline for each given render pass layout, the layouts must not be empty.
     *
     * @param pipeline the render pipeline
     * @param layouts  the render pass layouts
     */
    void registerPipeline(RenderPipeline pipeline, RenderPassLayout... layouts);

    /**
     * @param factory the factory for the per-stage OIT pipelines
     */
    void registerOitPipeline(OitPipelineFactory factory);

    /**
     * Precompile the per-stage OIT pipelines of a render type.
     */
    @FunctionalInterface
    interface OitPipelineFactory extends Function<@Nullable OitStage, RenderPipeline> {
    }
}
