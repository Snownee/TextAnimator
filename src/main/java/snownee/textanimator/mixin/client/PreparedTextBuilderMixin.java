package snownee.textanimator.mixin.client;

import java.util.List;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.google.common.collect.Lists;
import com.mojang.blaze3d.font.GlyphInfo;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.font.EmptyArea;
import net.minecraft.client.gui.font.TextRenderable;
import net.minecraft.client.gui.font.glyphs.BakedGlyph;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import snownee.textanimator.TextAnimationMode;
import snownee.textanimator.TextAnimatorClient;
import snownee.textanimator.duck.TAStyle;
import snownee.textanimator.effect.Effect;
import snownee.textanimator.effect.EffectSettings;
import snownee.textanimator.effect.NeonEffect;
import snownee.textanimator.render.EffectGlyphRenderable;

@Mixin(targets = "net.minecraft.client.gui.Font$PreparedTextBuilder")
public abstract class PreparedTextBuilderMixin {
	@Shadow
	@Final
	private Font this$0;
	@Shadow
	@Final
	private boolean drawShadow;
	@Shadow
	@Final
	private int color;
	@Shadow
	@Final
	private boolean includeEmpty;
	@Shadow
	@Final
	private List<TextRenderable.Styled> glyphs;
	@Shadow
	private float x;
	@Shadow
	private float y;

	@Shadow
	private int getTextColor(TextColor textColor) {
		throw new AssertionError();
	}

	@Shadow
	private int getShadowColor(Style style, int textColor) {
		throw new AssertionError();
	}

	@Shadow
	private void addGlyph(TextRenderable.Styled glyph) {
		throw new AssertionError();
	}

	@Shadow
	private void addEffect(TextRenderable effect) {
		throw new AssertionError();
	}

	@Shadow
	private void addEmptyGlyph(EmptyArea emptyArea) {
		throw new AssertionError();
	}

	@Shadow
	private void markBackground(float x, float y, float advance) {
		throw new AssertionError();
	}

	@Inject(method = "accept(ILnet/minecraft/network/chat/Style;I)Z", at = @At("HEAD"), cancellable = true)
	private void textanimator$accept(int position, Style style, int codepoint, CallbackInfoReturnable<Boolean> cir) {
		TAStyle taStyle = TAStyle.of(style);
		if (taStyle.textanimator$getEffects().isEmpty()) {
			return;
		}
		FontAccess font = (FontAccess) this$0;
		BakedGlyph glyph = font.callGetGlyph(codepoint, style);
		GlyphInfo glyphInfo = glyph.info();
		int textColor = this.getTextColor(style.getColor());
		int shadowColor = this.getShadowColor(style, textColor);
		float advance = glyphInfo.getAdvance(style.isBold());
		float boldOffset = style.isBold() ? glyphInfo.getBoldOffset() : 0.0F;
		float shadowOffset = this.drawShadow ? glyphInfo.getShadowOffset() : 0.0F;
		int typingIndex = taStyle.textanimator$getTypewriterIndex();
		int index = position + Math.max(typingIndex, 0);
		if (shadowColor != 0 && ARGB.alpha(shadowColor) != 0) {
			textanimator$addPass(
					codepoint,
					style,
					taStyle,
					glyph,
					this.x + shadowOffset,
					this.y + shadowOffset,
					shadowColor,
					true,
					index,
					typingIndex,
					advance,
					boldOffset,
					shadowOffset);
		}
		textanimator$addPass(codepoint, style, taStyle, glyph, this.x, this.y, textColor, false, index, typingIndex, advance, boldOffset, shadowOffset);
		float effectX0 = position == 0 ? this.x - 1.0F : this.x;
		if (style.isUnderlined()) {
			this.addEffect(font.getProvider()
					.effect()
					.createEffect(effectX0, this.y + 9.0F - 1.0F, this.x + advance, this.y + 9.0F, 0.01F, textColor, shadowColor, shadowOffset));
		}
		if (style.isStrikethrough()) {
			this.addEffect(font.getProvider()
					.effect()
					.createEffect(effectX0, this.y + 4.5F - 1.0F, this.x + advance, this.y + 4.5F, 0.01F, textColor, shadowColor, shadowOffset));
		}
		this.markBackground(this.x, this.y, advance);
		this.x += advance;
		cir.setReturnValue(true);
	}

	@Unique
	private void textanimator$addPass(
			int codepoint,
			Style style,
			TAStyle taStyle,
			BakedGlyph glyph,
			float x,
			float y,
			int color,
			boolean isShadow,
			int index,
			int typingIndex,
			float advance,
			float boldOffset,
			float shadowOffset) {
		EffectSettings settings = new EffectSettings(
				codepoint,
				index,
				isShadow,
				taStyle.textanimator$getTypewriterTrack(),
				typingIndex);
		settings.x = x;
		settings.y = y;
		settings.r = ARGB.redFloat(color);
		settings.g = ARGB.greenFloat(color);
		settings.b = ARGB.blueFloat(color);
		settings.a = ARGB.alphaFloat(color);
		settings.shadowOffset = shadowOffset;
		settings.siblings = Lists.newArrayList(settings);
		TextAnimationMode mode = TextAnimatorClient.getTextAnimationMode();
		List<Effect> effects = taStyle.textanimator$getEffects();
		for (int i = effects.size() - 1; i >= 0; i--) {
			Effect effect = effects.get(i);
			if (!mode.shouldApply(effect)) {
				continue;
			}
			int size = settings.siblings.size();
			for (int j = 0; j < size; j++) {
				effect.apply(settings.siblings.get(j));
			}
		}
		NeonEffect neon = null;
		for (Effect effect : effects) {
			if (effect instanceof NeonEffect neonEffect && mode.shouldApply(effect)) {
				neon = neonEffect;
			}
		}
		boolean bold = style.isBold();
		boolean italic = style.isItalic();
		float pivotX = advance / 2.0F;
		for (EffectSettings sibling : settings.siblings) {
			if (sibling.a <= 0) {
				continue;
			}
			int argb = ARGB.colorFromFloat(
					Mth.clamp(sibling.a, 0.0F, 1.0F),
					Mth.clamp(sibling.r, 0.0F, 1.0F),
					Mth.clamp(sibling.g, 0.0F, 1.0F),
					Mth.clamp(sibling.b, 0.0F, 1.0F));
			TextRenderable.Styled delegate = glyph.createGlyph(sibling.x, sibling.y, argb, 0, style, boldOffset, 0.0F);
			if (delegate == null) {
				if (!isShadow && includeEmpty) {
					this.addEmptyGlyph(new EmptyArea(this.x, this.y, advance, 7.0F, 9.0F, style));
				}
				continue;
			}
			TextRenderable.Styled neonDelegate = null;
			if (neon != null && !isShadow) {
				int neonColor = ARGB.colorFromFloat(
						Mth.clamp(sibling.a * neon.alphaMul, 0.0F, 1.0F),
						Mth.clamp(sibling.r, 0.0F, 1.0F),
						Mth.clamp(sibling.g, 0.0F, 1.0F),
						Mth.clamp(sibling.b, 0.0F, 1.0F));
				neonDelegate = glyph.createGlyph(sibling.x, sibling.y, neonColor, 0, style, boldOffset, 0.0F);
			}
			this.addGlyph(new EffectGlyphRenderable(
					delegate,
					neonDelegate,
					glyph,
					neon,
					sibling,
					argb,
					bold,
					italic,
					pivotX,
					isShadow ? 0.0F : Font.SHADOW_DEPTH,
					style));
		}
	}
}
