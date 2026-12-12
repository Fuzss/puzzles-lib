package fuzs.puzzleslib.common.impl.client.gui;

import fuzs.puzzleslib.common.api.client.gui.v3.tooltip.TooltipBuilder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.WidgetTooltipHolder;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import org.jspecify.annotations.Nullable;

public final class WidgetTooltipHolderImpl extends WidgetTooltipHolder {
    private final AbstractWidget widget;
    private final TooltipBuilder.@Nullable PositionerFactory positionerFactory;

    public WidgetTooltipHolderImpl(AbstractWidget widget, TooltipBuilderImpl tooltip) {
        this.widget = widget;
        this.positionerFactory = tooltip.positionerFactory;
        super.set(new TooltipImpl(tooltip));
    }

    @Override
    public void set(@Nullable Tooltip tooltip) {
        // Our tooltip implementation is immutable; when something tries to change it reset to vanilla.
        WidgetTooltipHolder holder = new WidgetTooltipHolder();
        this.widget.tooltip = holder;
        holder.set(tooltip);
    }

    @Override
    public ClientTooltipPositioner createTooltipPositioner(ScreenRectangle screenRectangle, boolean isHovered, boolean isFocused, boolean besideCursor) {
        if (this.positionerFactory != null) {
            boolean isKeyboard = !isHovered && isFocused && Minecraft.getInstance().getLastInputType().isKeyboard();
            return this.positionerFactory.create(screenRectangle, isKeyboard, besideCursor);
        } else {
            return super.createTooltipPositioner(screenRectangle, isHovered, isFocused, besideCursor);
        }
    }
}
