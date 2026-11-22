package snownee.textanimator.typewriter;

import java.util.OptionalDouble;

import org.jetbrains.annotations.Nullable;

import com.mojang.datafixers.util.Pair;

import net.minecraft.util.Mth;
import snownee.textanimator.TextAnimatorApi;
import snownee.textanimator.effect.BaseEffect;
import snownee.textanimator.effect.Effect;
import snownee.textanimator.effect.EffectSettings;
import snownee.textanimator.effect.params.Params;

public class TypewriterEffect extends BaseEffect {
	private static final float DEFAULT_AMOUNT = 4.0F;

	private final TypewriterAnimation animation;
	private final float duration;
	private final float amount;

	public TypewriterEffect(Params params) {
		super(params);
		this.animation = TypewriterAnimation.byName(params.getString("anim").orElse("none"));
		OptionalDouble durationParam = params.getDouble("d");
		float defaultDuration = animation.getDefaultDuration();
		this.duration = Mth.clamp(
				durationParam.isPresent() ? (float) durationParam.getAsDouble() : defaultDuration, 0.0F, 5000.0F);
		this.amount = Mth.clamp((float) params.getDouble("a").orElse(DEFAULT_AMOUNT), 0.0F, 20.0F);
	}

	@Nullable
	public static Pair<TypewriterEffect, Integer> find(String text) {
		if (TextAnimatorApi.isParsingSuspended()) {
			return null;
		}
		if (!text.startsWith("<typewriter")) {
			return null;
		}
		int endIndex = text.indexOf('>');
		if (endIndex == -1) {
			return null;
		}
		try {
			Effect effect = Effect.create(text.substring(1, endIndex), true);
			if (effect instanceof TypewriterEffect) {
				return Pair.of((TypewriterEffect) effect, endIndex + 1);
			}
		} catch (Exception ignored) {
		}
		return null;
	}

	@Override
	public void apply(EffectSettings settings) {
		TypewriterTrack track = settings.typewriterTrack;
		if (track == null) {
			return;
		}
		if (settings.typingIndex >= track.index) {
			settings.a = 0;
			return;
		}
		if (animation == TypewriterAnimation.NONE || duration <= 0 || settings.typingIndex < 0) {
			return;
		}
		float elapsed = track.elapsedSinceReveal(settings.typingIndex);
		if (elapsed >= duration) {
			return;
		}
		animation.apply(settings, elapsed / duration, amount);
	}

	@Override
	public String getName() {
		return "typewriter";
	}
}
