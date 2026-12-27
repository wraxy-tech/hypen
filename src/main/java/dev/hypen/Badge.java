package dev.hypen;

import net.minecraft.text.Style;
import net.minecraft.text.StyleSpriteSource;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;

/** İsmin başına küçük Hypen logosu ekler. */
public final class Badge {
    private static final Style FONT = Style.EMPTY
            .withFont(new StyleSpriteSource.Font(Identifier.of("hypen", "badge")))
            .withColor(Formatting.WHITE);

    public static Text prefix(Text name) {
        return Text.empty()
                .append(Text.literal("\uE000").setStyle(FONT))
                .append(Text.literal(" "))
                .append(name);
    }
}
