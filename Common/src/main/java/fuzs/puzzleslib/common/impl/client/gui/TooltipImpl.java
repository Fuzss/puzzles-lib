package fuzs.puzzleslib.common.impl.client.gui;

import fuzs.puzzleslib.common.api.client.gui.v2.tooltip.TooltipBuilder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

public final class TooltipImpl extends Tooltip {
    private final int maxWidth;
    @Nullable
    private final Supplier<List<Component>> messagesSupplier;
    private final TooltipBuilder.@Nullable LineProcessor lineProcessor;

    public TooltipImpl(TooltipBuilderImpl tooltip) {
        super(tooltip.title,
                List.copyOf(tooltip.messages),
                null,
                tooltip.component,
                tooltip.style,
                tooltip.extraSpaceAfterTitle,
                tooltip.besideCursor,
                tooltip.splitLines);
        this.maxWidth = tooltip.maxWidth;
        this.messagesSupplier = tooltip.messagesSupplier;
        this.lineProcessor = tooltip.lineProcessor;
    }

    /**
     * @see net.minecraft.client.gui.components.Tooltip#toCharSequence(Minecraft)
     */
    @Override
    public List<FormattedCharSequence> toCharSequence(Minecraft minecraft) {
        if (this.messagesSupplier != null) {
            List<Component> messages = this.messagesSupplier.get();
            if (messages != null && !Objects.equals(messages, this.messages)) {
                this.messages = messages;
                this.cachedTooltip = null;
            }
        }

        Language currentLanguage = Language.getInstance();
        if (this.cachedTooltip == null || currentLanguage != this.splitWithLanguage) {
            if (this.lineProcessor != null) {
                this.cachedTooltip = this.processTooltipLines(this.lineProcessor);
            } else {
                List<FormattedCharSequence> lines = new ArrayList<>();
                if (this.splitLines) {
                    if (this.title != null) {
                        lines.addAll(this.splitTooltipLines(minecraft, this.title));
                    }

                    this.cachedTitleLineCount = lines.size();
                    lines.addAll(this.splitTooltipLines(minecraft, CommonComponents.joinLines(this.messages)));
                } else {
                    if (this.title != null) {
                        lines.add(this.title.getVisualOrderText());
                    }

                    this.cachedTitleLineCount = 1;

                    for (Component message : this.messages) {
                        lines.add(message.getVisualOrderText());
                    }
                }

                this.cachedTooltip = lines;
            }

            this.splitWithLanguage = currentLanguage;
        }

        return this.cachedTooltip;
    }

    private List<FormattedCharSequence> processTooltipLines(TooltipBuilder.LineProcessor lineProcessor) {
        List<Component> lines = new ArrayList<>(this.messages.size() + 1);
        if (this.title != null) {
            lines.add(this.title);
        }

        lines.addAll(this.messages);
        return lines.isEmpty() ? List.of() : lineProcessor.apply(lines);
    }

    /**
     * @see net.minecraft.client.gui.components.Tooltip#splitTooltip(Minecraft, Component)
     */
    private List<FormattedCharSequence> splitTooltipLines(Minecraft minecraft, Component message) {
        return minecraft.font.split(message, this.maxWidth);
    }
}
