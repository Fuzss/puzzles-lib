package fuzs.puzzleslib.neoforge.impl.client.core.context;

import com.google.common.base.Preconditions;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.pipeline.RenderPassLayout;
import fuzs.puzzleslib.common.api.client.core.v1.context.RenderPipelinesContext;
import net.minecraft.client.renderer.RenderPassLayouts;
import net.minecraft.client.renderer.ShaderManager;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;

import java.util.Objects;

public record RenderPipelinesContextNeoForgeImpl(RegisterRenderPipelinesEvent event) implements RenderPipelinesContext {
    @Override
    public void registerPipeline(RenderPipeline pipeline) {
        this.registerPipeline(pipeline, RenderPassLayouts.COLOR_DEPTH);
    }

    @Override
    public void registerPipeline(RenderPipeline pipeline, RenderPassLayout... layouts) {
        Objects.requireNonNull(pipeline, "pipeline is null");
        Preconditions.checkState(layouts.length > 0, "layouts is empty");
        this.event.registerStaticPipeline(pipeline, layouts);
    }

    @Override
    public void registerOitPipeline(OitPipelineFactory factory) {
        Objects.requireNonNull(factory, "oit pipeline factory is null");
        this.event.registerDynamicPipelines((RegisterRenderPipelinesEvent.DynamicPipelineRegistrar registrar, ShaderManager.PipelineCompilationContext context) -> {
            registrar.register(factory.apply(null), RenderPassLayouts.COLOR_DEPTH);
            registrar.registerOit(factory);
        });
    }
}
