package snownee.textanimator.effect;

import net.minecraft.util.Util;
import snownee.textanimator.effect.params.Params;

public class ScrollEffect extends BaseEffect {
	private final float speed;

	public ScrollEffect(Params params) {
		super(params);
		this.speed = (float) params.getDouble("f").orElse(1.0);
	}

	@Override
	public void apply(EffectSettings settings) {
		float period = 40f;
		float offset = (Util.getMillis() * 0.04f * speed) % period;
		settings.x -= offset;
	}

	@Override
	public String getName() {
		return "scroll";
	}
}