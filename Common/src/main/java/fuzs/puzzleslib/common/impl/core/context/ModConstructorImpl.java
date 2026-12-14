package fuzs.puzzleslib.common.impl.core.context;

import fuzs.puzzleslib.common.impl.PuzzlesLib;
import fuzs.puzzleslib.common.impl.core.ModContext;
import net.minecraft.resources.Identifier;
import org.apache.commons.lang3.function.Consumers;

import java.util.function.Consumer;
import java.util.function.Supplier;

public interface ModConstructorImpl<T> {

    void construct(ModContext context, T constructor);

    static <T> void construct(Identifier id, Supplier<T> modConstructorSupplier, Supplier<ModConstructorImpl<T>> constructionSupplier) {
        construct(id, modConstructorSupplier, constructionSupplier, Consumers.nop());
    }

    static <T> void construct(Identifier id, Supplier<T> modConstructorSupplier, Supplier<ModConstructorImpl<T>> constructionSupplier, Consumer<ModContext> runBeforeConstruction) {
        PuzzlesLib.LOGGER.info("Constructing components for {}", id);
        // Build first to force the class being loaded for executing buildable elements.
        T constructor = modConstructorSupplier.get();
        ModContext context = ModContext.get(id.getNamespace());
        runBeforeConstruction.accept(context);
        constructionSupplier.get().construct(context, constructor);
    }
}
