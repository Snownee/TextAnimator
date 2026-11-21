package snownee.textanimator.mixin.client;

import org.joml.Matrix4fc;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import com.mojang.blaze3d.font.GlyphInfo;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.gui.font.glyphs.BakedSheetGlyph;
import snownee.textanimator.duck.TABakedGlyph;

@Mixin(BakedSheetGlyph.class)
public class BakedSheetGlyphMixin implements TABakedGlyph {
	@Shadow
	@Final
	private GlyphInfo info;
	@Shadow
	@Final
	private float u0;
	@Shadow
	@Final
	private float u1;
	@Shadow
	@Final
	private float v0;
	@Shadow
	@Final
	private float v1;
	@Shadow
	@Final
	private float left;
	@Shadow
	@Final
	private float right;
	@Shadow
	@Final
	private float up;
	@Shadow
	@Final
	private float down;

	@Override
	public void textanimator$render(
			float x,
			float y,
			int color,
			boolean bold,
			boolean italic,
			float maskTop,
			float maskBottom,
			Matrix4fc pose,
			VertexConsumer buffer,
			int packedLightCoords) {
		float x0 = x + left;
		float x1 = x + right;
		float y0 = y + up;
		float y1 = y + down;
		float shearTop = italic ? 1.0F - 0.25F * up : 0.0F;
		float shearBottom = italic ? 1.0F - 0.25F * down : 0.0F;
		float thickness = bold ? 0.1F : 0.0F;
		float vv0 = v0;
		float vv1 = v1;
		if (maskTop != 0) {
			vv0 += (v1 - v0) * maskTop;
			y0 += (down - up) * maskTop;
		}
		if (maskBottom != 0) {
			vv1 -= (v1 - v0) * maskBottom;
			y1 -= (down - up) * maskBottom;
		}
		if (y0 >= y1) {
			return;
		}
		buffer.addVertex(pose, x0 + shearTop - thickness, y0 - thickness, 0.0F)
				.setColor(color)
				.setUv(u0, vv0)
				.setLight(packedLightCoords);
		buffer.addVertex(pose, x0 + shearBottom - thickness, y1 + thickness, 0.0F)
				.setColor(color)
				.setUv(u0, vv1)
				.setLight(packedLightCoords);
		buffer.addVertex(pose, x1 + shearBottom + thickness, y1 + thickness, 0.0F)
				.setColor(color)
				.setUv(u1, vv1)
				.setLight(packedLightCoords);
		buffer.addVertex(pose, x1 + shearTop + thickness, y0 - thickness, 0.0F)
				.setColor(color)
				.setUv(u1, vv0)
				.setLight(packedLightCoords);
	}
}
