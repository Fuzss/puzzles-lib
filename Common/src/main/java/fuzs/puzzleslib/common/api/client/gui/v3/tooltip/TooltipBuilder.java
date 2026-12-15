package fuzs.puzzleslib.common.api.client.gui.v3.tooltip;

import fuzs.puzzleslib.common.impl.client.gui.TooltipBuilderImpl;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * A builder for creating {@link net.minecraft.client.gui.components.Tooltip} instances for widgets, mirroring the
 * vanilla tooltip properties.
 * <p>
 * Unset properties fall back to the defaults of a plain text tooltip: no title, no image component, no line processor,
 * the default style, widget-relative placement, and line splitting at vanilla's maximum width. Unlike vanilla's plain
 * tooltip, extra space after the title is enabled by default, matching vanilla's item tooltips.
 */
public interface TooltipBuilder {

    /**
     * Creates a new builder instance.
     *
     * @return the builder instance
     */
    static TooltipBuilder create() {
        return new TooltipBuilderImpl();
    }

    /**
     * Creates a builder for an item tooltip, mirroring vanilla's item tooltip construction. The tooltip lines are
     * gathered via {@link Screen#getTooltipFromItem(Minecraft, ItemStack)}.
     *
     * @param itemStack the item stack to retrieve the tooltip lines, style, image component and line splitting from
     * @return a builder configured like vanilla's item tooltips
     *
     * @see #item(List, ItemStack)
     */
    static TooltipBuilder item(ItemStack itemStack) {
        Objects.requireNonNull(itemStack, "item stack is null");
        List<Component> tooltipFromItem = Screen.getTooltipFromItem(Minecraft.getInstance(), itemStack);
        return item(tooltipFromItem, itemStack);
    }

    /**
     * Creates a builder for an item tooltip, mirroring vanilla's item tooltip construction.
     *
     * @param lines     the tooltip lines, the first line is used as the title
     * @param itemStack the item stack to retrieve the tooltip style, image component and line splitting from
     * @return a builder configured like vanilla's item tooltips
     *
     * @see net.minecraft.client.gui.components.Tooltip#createForItem(List, Component, ItemStack)
     */
    static TooltipBuilder item(List<Component> lines, ItemStack itemStack) {
        Objects.requireNonNull(lines, "tooltip lines is null");
        Objects.requireNonNull(itemStack, "item stack is null");
        TooltipBuilder builder = create();
        if (!lines.isEmpty()) {
            builder.title(lines.getFirst()).messages(List.copyOf(lines.subList(1, lines.size())));
        }

        Identifier style = itemStack.get(DataComponents.TOOLTIP_STYLE);
        if (style != null) {
            builder.style(style);
        }

        itemStack.getTooltipImage().ifPresent(builder::component);
        TooltipDisplay tooltipDisplay = itemStack.getOrDefault(DataComponents.TOOLTIP_DISPLAY, TooltipDisplay.DEFAULT);
        return builder.splitLines(tooltipDisplay.splitLines()).extraSpaceAfterTitle(true).besideCursor(true);
    }

    /**
     * Set the title displayed above the tooltip messages.
     *
     * @param title the tooltip title
     * @return the builder instance
     */
    TooltipBuilder title(Component title);

    /**
     * Replace the text messages of the tooltip.
     *
     * @param messages the tooltip messages
     * @return the builder instance
     */
    TooltipBuilder messages(List<Component> messages);

    /**
     * Replace the text messages of the tooltip.
     *
     * @param messages the tooltip messages
     * @return the builder instance
     */
    TooltipBuilder messages(Component... messages);

    /**
     * Set a supplier for the tooltip messages.
     * <p>
     * This allows for dynamically updating the tooltip.
     * <p>
     * Messages are cached internally if they do not change from invoking the supplier.
     *
     * @param supplier the tooltip messages
     * @return the builder instance
     */
    TooltipBuilder messages(Supplier<List<Component>> supplier);

    /**
     * Set the style for the tooltip background and frame sprites.
     *
     * @param style the tooltip style
     * @return the builder instance
     */
    TooltipBuilder style(Identifier style);

    /**
     * Set the image component rendered inside the tooltip, just like vanilla does for the bundle item.
     *
     * @param component the tooltip image component
     * @return the builder instance
     */
    TooltipBuilder component(TooltipComponent component);

    /**
     * Insert extra space after the title when the tooltip continues with messages, just like vanilla does for item
     * tooltips.
     *
     * @param extraSpaceAfterTitle whether to insert extra space after the title
     * @return the builder instance
     */
    TooltipBuilder extraSpaceAfterTitle(boolean extraSpaceAfterTitle);

    /**
     * Position the tooltip next to the cursor instead of next to the widget.
     * <p>
     * This matches vanilla's item tooltips, whereas widget tooltips are placed relative to the widget itself.
     *
     * @param besideCursor whether to position the tooltip next to the cursor
     * @return the builder instance
     */
    TooltipBuilder besideCursor(boolean besideCursor);

    /**
     * Split text lines on the tooltip, just like vanilla.
     *
     * @param splitLines whether to split text lines exceeding the maximum width
     * @return the builder instance
     */
    TooltipBuilder splitLines(boolean splitLines);

    /**
     * Split text lines on the tooltip by the specified width. This also enables line splitting.
     *
     * @param maxWidth the width to split lines at
     * @return the builder instance
     */
    TooltipBuilder splitLines(int maxWidth);

    /**
     * Replace the entire line conversion of the tooltip.
     * <p>
     * The processor receives the title (if one is set) followed by the messages, and must return the rendered lines.
     * This is useful for tooltip text that needs its own decomposition, for example rendering legacy formatting codes
     * literally.
     * <p>
     * While a processor is set, the split lines flag and the maximum split width have no effect, and no extra space is
     * inserted after the title as its rendered line count is not computed: set
     * {@link #extraSpaceAfterTitle(boolean) extraSpaceAfterTitle(false)}, or handle the spacing in the processor.
     * Messages supplied via {@link #messages(Supplier)} are re-read every render pass and the processor is re-applied
     * when they change.
     *
     * @param processor the line processor
     * @return the builder instance
     */
    TooltipBuilder lineProcessor(LineProcessor processor);

    /**
     * Set a handler for positioning the tooltip around a widget.
     *
     * @param positioner the positioner
     * @return the builder instance
     *
     * @see net.minecraft.client.gui.screens.inventory.tooltip.DefaultTooltipPositioner
     * @see net.minecraft.client.gui.screens.inventory.tooltip.BelowOrAboveWidgetTooltipPositioner
     * @see net.minecraft.client.gui.screens.inventory.tooltip.MenuTooltipPositioner
     */
    TooltipBuilder positioner(ClientTooltipPositioner positioner);

    /**
     * Set a custom factory for positioning the tooltip around a widget.
     * <p>
     * The factory replaces vanilla's positioning entirely and takes precedence over {@link #besideCursor(boolean)}. It
     * receives the widget bounds, whether the tooltip was triggered by keyboard navigation, and the beside-cursor
     * setting; see {@link PositionerFactory#create}.
     *
     * @param factory the factory
     * @return the builder instance
     */
    TooltipBuilder positioner(PositionerFactory factory);

    /**
     * Builds the tooltip instance and attaches it to a widget.
     * <p>
     * Can be called multiple times for different widgets.
     *
     * @param widget the widget to attach the built tooltip to
     */
    void build(AbstractWidget widget);

    /**
     * Converts the tooltip title and messages into the lines rendered on the tooltip.
     *
     * @see #lineProcessor(LineProcessor)
     */
    @FunctionalInterface
    interface LineProcessor extends Function<List<Component>, List<FormattedCharSequence>> {
    }

    /**
     * Creates the positioner that decides where the tooltip is placed.
     *
     * @see #positioner(PositionerFactory)
     */
    @FunctionalInterface
    interface PositionerFactory {
        /**
         * Create the tooltip positioner.
         *
         * @param screenRectangle the bounds of the widget the tooltip belongs to
         * @param isKeyboard      whether the tooltip was triggered by keyboard navigation instead of the widget being
         *                        hovered
         * @param besideCursor    whether the tooltip should be placed next to the cursor
         * @return the tooltip positioner
         */
        ClientTooltipPositioner create(ScreenRectangle screenRectangle, boolean isKeyboard, boolean besideCursor);
    }
}
