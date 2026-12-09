package fuzs.puzzleslib.fabric.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.mojang.blaze3d.pipeline.PipelineCache;
import fuzs.puzzleslib.fabric.impl.client.core.context.RenderPipelinesContextFabricImpl;
import net.minecraft.client.renderer.ShaderManager;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.stream.Stream;

@Mixin(RenderPipelines.class)
abstract class RenderPipelinesFabricMixin {

    @ModifyReturnValue(method = "staticPipelinesToPrecompile", at = @At("RETURN"))
    private static Stream<PipelineCache.Key> staticPipelinesToPrecompile(Stream<PipelineCache.Key> stream) {
        return Stream.concat(stream, RenderPipelinesContextFabricImpl.staticStream());
    }

    @ModifyReturnValue(method = "dynamicPipelinesToPrecompile", at = @At("RETURN"))
    private static Stream<PipelineCache.Key> dynamicPipelinesToPrecompile(Stream<PipelineCache.Key> stream, ShaderManager.PipelineCompilationContext context) {
        return Stream.concat(stream, RenderPipelinesContextFabricImpl.dynamicStream(context));
    }
}
