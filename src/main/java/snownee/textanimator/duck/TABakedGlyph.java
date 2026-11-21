package snownee.textanimator.duck;

import org.joml.Matrix4fc;

import com.mojang.blaze3d.vertex.VertexConsumer;

/**
 * Renders a baked sheet glyph with full control over position, color and vertical masking.
 */
public interface TABakedGlyph {
	void textanimator$render(
			float x,
			float y,
			int color,
			boolean bold,
			boolean italic,
			float maskTop,
			float maskBottom,
			Matrix4fc pose,
			VertexConsumer buffer,
			int packedLightCoords);
}
