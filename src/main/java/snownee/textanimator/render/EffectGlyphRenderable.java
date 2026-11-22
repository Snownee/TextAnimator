package snownee.textanimator.render;

import org.joml.Matrix4f;
import org.joml.Matrix4fc;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.font.TextRenderable;
import net.minecraft.client.gui.font.glyphs.BakedGlyph;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.network.chat.Style;
import snownee.textanimator.duck.TABakedGlyph;
import snownee.textanimator.effect.EffectSettings;
import snownee.textanimator.effect.NeonEffect;

/**
 * A text renderable that applies the animation transforms of a single {@link EffectSettings} pass.
 */
public final class EffectGlyphRenderable implements TextRenderable.Styled {
	private final TextRenderable.Styled delegate;
	private final TextRenderable.Styled neonDelegate;
	private final BakedGlyph glyph;
	private final NeonEffect neon;
	private final EffectSettings settings;
	private final int color;
	private final boolean bold;
	private final boolean italic;
	private final float pivotX;
	private final float depth;
	private final Style style;

	public EffectGlyphRenderable(
			TextRenderable.Styled delegate,
			TextRenderable.Styled neonDelegate,
			BakedGlyph glyph,
			NeonEffect neon,
			EffectSettings settings,
			int color,
			boolean bold,
			boolean italic,
			float pivotX,
			float depth,
			Style style) {
		this.delegate = delegate;
		this.neonDelegate = neonDelegate;
		this.glyph = glyph;
		this.neon = neon;
		this.settings = settings;
		this.color = color;
		this.bold = bold;
		this.italic = italic;
		this.pivotX = pivotX;
		this.depth = depth;
		this.style = style;
	}

	@Override
	public Style style() {
		return style;
	}

	@Override
	public void render(Matrix4fc pose, VertexConsumer buffer, int packedLightCoords, boolean flat) {
		Matrix4fc matrix = pose;
		if (settings.rot != 0) {
			matrix = rotated(pose, settings.rot, settings.x + pivotX, settings.y + 4.5F);
		} else if (settings.pendRad != 0) {
			matrix = rotated(pose, settings.pendRad, settings.x + pivotX, settings.y);
		}
		if (settings.scale != 1.0F) {
			matrix = scaled(matrix, settings.scale, settings.x + pivotX, settings.y + 4.5F);
		}
		if (depth != 0 && !flat) {
			matrix = new Matrix4f(matrix).translate(0, 0, depth);
		}
		if (neon != null && neonDelegate != null) {
			for (int i = 0; i < neon.passes; i++) {
				float angle = (float) (Math.PI * 2 * i / neon.passes);
				float dx = (float) Math.cos(angle) * neon.radius;
				float dy = (float) Math.sin(angle) * neon.radius;
				Matrix4f offset = new Matrix4f(matrix).translate(dx, dy, 0);
				neonDelegate.render(offset, buffer, packedLightCoords, flat);
			}
		}
		if ((settings.maskTop != 0 || settings.maskBottom != 0) && glyph instanceof TABakedGlyph bakedGlyph) {
			bakedGlyph.textanimator$render(
					settings.x,
					settings.y,
					color,
					bold,
					italic,
					settings.maskTop,
					settings.maskBottom,
					matrix,
					buffer,
					packedLightCoords);
		} else {
			delegate.render(matrix, buffer, packedLightCoords, flat);
		}
	}

	private static Matrix4f rotated(Matrix4fc pose, float rad, float pivotX, float pivotY) {
		Matrix4f matrix = new Matrix4f(pose);
		matrix.translate(pivotX, pivotY, 0);
		matrix.rotateZ(rad);
		matrix.translate(-pivotX, -pivotY, 0);
		return matrix;
	}

	private static Matrix4f scaled(Matrix4fc pose, float scale, float pivotX, float pivotY) {
		Matrix4f matrix = new Matrix4f(pose);
		matrix.translate(pivotX, pivotY, 0);
		matrix.scale(scale, scale, 1.0F);
		matrix.translate(-pivotX, -pivotY, 0);
		return matrix;
	}

	@Override
	public RenderType renderType(Font.DisplayMode displayMode) {
		return delegate.renderType(displayMode);
	}

	@Override
	public GpuTextureView textureView() {
		return delegate.textureView();
	}

	@Override
	public RenderPipeline guiPipeline() {
		return delegate.guiPipeline();
	}

	@Override
	public float left() {
		return delegate.left();
	}

	@Override
	public float top() {
		return delegate.top();
	}

	@Override
	public float right() {
		return delegate.right();
	}

	@Override
	public float bottom() {
		return delegate.bottom();
	}

	@Override
	public float activeRight() {
		return delegate.activeRight();
	}
}
