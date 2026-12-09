package fuzs.puzzleslib.fabric.impl.client.core.context;

import com.google.common.base.Preconditions;
import com.mojang.blaze3d.pipeline.PipelineCache;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.pipeline.RenderPassLayout;
import fuzs.puzzleslib.common.api.client.core.v1.context.RenderPipelinesContext;
import net.minecraft.client.renderer.RenderPassLayouts;
import net.minecraft.client.renderer.ShaderManager;
import net.minecraft.client.renderer.oit.OitStage;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

public final class RenderPipelinesContextFabricImpl implements RenderPipelinesContext {
    private static final List<PipelineCache.Key> STATIC_PIPELINES = new ArrayList<>();
    private static final List<RenderPipelinesContext.OitPipelineFactory> OIT_PIPELINES = new ArrayList<>();
    private static final OitStage[] OIT_STAGES = OitStage.values();

    // Registration happens on the client thread before the shader manager exists, so the first read can freeze it.
    private static volatile @Nullable List<PipelineCache.Key> staticPipelines;
    private static volatile @Nullable List<RenderPipelinesContext.OitPipelineFactory> oitPipelines;

    public static Stream<PipelineCache.Key> staticStream() {
        if (staticPipelines == null) {
            staticPipelines = List.copyOf(STATIC_PIPELINES);
        }

        return staticPipelines.stream();
    }

    public static Stream<PipelineCache.Key> dynamicStream(ShaderManager.PipelineCompilationContext context) {
        if (oitPipelines == null) {
            oitPipelines = List.copyOf(OIT_PIPELINES);
        }

        List<PipelineCache.Key> dynamicPipelines = new ArrayList<>();
        for (RenderPipelinesContext.OitPipelineFactory factory : oitPipelines) {
            if (context.options().improvedTransparency) {
                for (OitStage oitStage : OIT_STAGES) {
                    dynamicPipelines.add(new PipelineCache.Key(factory.apply(oitStage), oitStage.subpass()));
                }
            }

            dynamicPipelines.add(new PipelineCache.Key(factory.apply(null), RenderPassLayouts.COLOR_DEPTH.subpass(0)));
        }

        return dynamicPipelines.stream();
    }

    @Override
    public void registerPipeline(RenderPipeline pipeline) {
        this.registerPipeline(pipeline, RenderPassLayouts.COLOR_DEPTH);
    }

    @Override
    public void registerPipeline(RenderPipeline pipeline, RenderPassLayout... layouts) {
        Objects.requireNonNull(pipeline, "pipeline is null");
        Preconditions.checkState(layouts.length > 0, "layouts is empty");
        for (RenderPassLayout layout : layouts) {
            STATIC_PIPELINES.add(new PipelineCache.Key(pipeline, layout.subpass(0)));
        }
    }

    @Override
    public void registerOitPipeline(OitPipelineFactory factory) {
        Objects.requireNonNull(factory, "oit pipeline factory is null");
        OIT_PIPELINES.add(factory);
    }
}
