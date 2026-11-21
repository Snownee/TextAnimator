package snownee.textanimator.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.font.glyphs.BakedGlyph;
import net.minecraft.network.chat.Style;

@Mixin(Font.class)
public interface FontAccess {
	@Accessor
	Font.Provider getProvider();

	@Invoker
	BakedGlyph callGetGlyph(int codepoint, Style style);
}
