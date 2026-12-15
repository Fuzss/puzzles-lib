package fuzs.puzzleslib.common.impl.client.gui;

import com.google.common.base.Preconditions;
import fuzs.puzzleslib.common.api.client.gui.v3.tooltip.TooltipBuilder;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import org.jspecify.annotations.Nullable;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;

public final class TooltipBuilderImpl implements TooltipBuilder {
    @Nullable Component title;
    List<Component> messages = List.of();
    @Nullable Identifier style;
    Optional<TooltipComponent> component = Optional.empty();
    boolean extraSpaceAfterTitle = true;
    boolean besideCursor;
    boolean splitLines = true;
    int maxWidth = Tooltip.MAX_WIDTH;
    @Nullable Supplier<List<Component>> messagesSupplier;
    @Nullable LineProcessor lineProcessor;
    @Nullable PositionerFactory positionerFactory;

    @Override
    public TooltipBuilder title(Component title) {
        this.title = Objects.requireNonNull(title, "title is null");
        return this;
    }

    @Override
    public TooltipBuilder messages(List<Component> messages) {
        Objects.requireNonNull(messages, "tooltip messages is null");
        this.messages = List.copyOf(messages);
        return this;
    }

    @Override
    public TooltipBuilder messages(Component... messages) {
        Objects.requireNonNull(messages, "tooltip messages is null");
        return this.messages(Arrays.asList(messages));
    }

    @Override
    public TooltipBuilder messages(Supplier<List<Component>> supplier) {
        this.messagesSupplier = Objects.requireNonNull(supplier, "tooltip messages supplier is null");
        return this;
    }

    @Override
    public TooltipBuilder style(Identifier style) {
        this.style = Objects.requireNonNull(style, "tooltip style is null");
        return this;
    }

    @Override
    public TooltipBuilder component(TooltipComponent component) {
        this.component = Optional.of(Objects.requireNonNull(component, "tooltip component is null"));
        return this;
    }

    @Override
    public TooltipBuilder extraSpaceAfterTitle(boolean extraSpaceAfterTitle) {
        this.extraSpaceAfterTitle = extraSpaceAfterTitle;
        return this;
    }

    @Override
    public TooltipBuilder besideCursor(boolean besideCursor) {
        this.besideCursor = besideCursor;
        return this;
    }

    @Override
    public TooltipBuilder splitLines(boolean splitLines) {
        this.splitLines = splitLines;
        return this;
    }

    @Override
    public TooltipBuilder splitLines(int maxWidth) {
        Preconditions.checkArgument(maxWidth >= 0, "max line width is negative");
        this.splitLines = true;
        this.maxWidth = maxWidth;
        return this;
    }

    @Override
    public TooltipBuilder lineProcessor(LineProcessor processor) {
        this.lineProcessor = Objects.requireNonNull(processor, "tooltip line processor is null");
        return this;
    }

    @Override
    public TooltipBuilder positioner(ClientTooltipPositioner positioner) {
        Objects.requireNonNull(positioner, "tooltip positioner factory is null");
        this.positionerFactory = (ScreenRectangle screenRectangle, boolean isKeyboard, boolean besideCursor1) -> {
            return positioner;
        };
        return this;
    }

    @Override
    public TooltipBuilder positioner(PositionerFactory factory) {
        this.positionerFactory = Objects.requireNonNull(factory, "tooltip positioner factory is null");
        return this;
    }

    @Override
    public void build(AbstractWidget widget) {
        widget.tooltip = new WidgetTooltipHolderImpl(widget, this);
    }
}
