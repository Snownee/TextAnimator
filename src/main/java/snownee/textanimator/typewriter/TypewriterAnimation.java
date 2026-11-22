package snownee.textanimator.typewriter;

import net.minecraft.util.Mth;
import snownee.textanimator.effect.EffectSettings;

public enum TypewriterAnimation {
	NONE("none", 0.0F),
	FADE("fade", 200.0F),
	RISE("rise", 200.0F),
	FALL("fall", 200.0F),
	WAVE("wave", (float) (Math.PI * 200.0)),
	BOUNCE("bounce", 1000.0F),
	POP("pop", 200.0F);

	private static final TypewriterAnimation[] BY_ID = values();
	private final String id;
	private final float defaultDuration;

	TypewriterAnimation(String id, float defaultDuration) {
		this.id = id;
		this.defaultDuration = defaultDuration;
	}

	public static TypewriterAnimation byName(String name) {
		for (TypewriterAnimation animation : BY_ID) {
			if (animation.id.equalsIgnoreCase(name)) {
				return animation;
			}
		}
		return NONE;
	}

	public String getId() {
		return id;
	}

	public float getDefaultDuration() {
		return defaultDuration;
	}

	public void apply(EffectSettings settings, float progress, float amount) {
		progress = Mth.clamp(progress, 0.0F, 1.0F);
		float eased = easeOutCubic(progress);
		switch (this) {
			case NONE -> {
			}
			case FADE -> settings.a *= eased;
			case RISE -> {
				settings.y += (1.0F - eased) * amount;
				settings.a *= eased;
			}
			case FALL -> {
				settings.y -= (1.0F - eased) * amount;
				settings.a *= eased;
			}
			case WAVE -> {
				settings.y += Mth.sin(progress * Mth.TWO_PI) * amount;
				settings.a *= eased;
			}
			case BOUNCE -> {
				settings.y -= bounceOffset(progress) * amount;
				settings.a *= eased;
			}
			case POP -> {
				settings.scale *= easeOutBack(progress);
				settings.a *= eased;
			}
		}
	}

	private static float easeOutCubic(float t) {
		float f = 1.0F - t;
		return 1.0F - f * f * f;
	}

	private static float easeOutBack(float t) {
		float c1 = 1.70158F;
		float c3 = c1 + 1.0F;
		float f = t - 1.0F;
		return 1.0F + c3 * f * f * f + c1 * f * f;
	}

	/**
	 * Copies one cycle of {@link snownee.textanimator.effect.BounceEffect}.
	 */
	private static float bounceOffset(float t) {
		if (t < 0.2F) {
			return Mth.sin(t / 0.2F * Mth.HALF_PI);
		}
		if (t < 0.8F) {
			t = (t - 0.2F) / 0.6F;
			float offset;
			float n1 = 7.5625F;
			float d1 = 2.75F;
			if (t < 1.0F / d1) {
				offset = n1 * t * t;
			} else if (t < 2.0F / d1) {
				offset = n1 * (t -= 1.5F / d1) * t + 0.75F;
			} else if (t < 2.5F / d1) {
				offset = n1 * (t -= 2.25F / d1) * t + 0.9375F;
			} else {
				offset = n1 * (t -= 2.625F / d1) * t + 0.984375F;
			}
			return 1.0F - offset;
		}
		return 0.0F;
	}
}
