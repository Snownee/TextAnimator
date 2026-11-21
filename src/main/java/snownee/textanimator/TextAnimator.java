package snownee.textanimator;

import org.slf4j.Logger;

import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRuleCategory;
import net.minecraft.world.level.gamerules.GameRuleType;
import net.minecraft.world.level.gamerules.GameRuleTypeVisitor;
import net.neoforged.neoforge.registries.RegisterEvent;
import snownee.textanimator.effect.BounceEffect;
import snownee.textanimator.effect.EffectFactory;
import snownee.textanimator.effect.FadeEffect;
import snownee.textanimator.effect.GlitchEffect;
import snownee.textanimator.effect.GradientEffect;
import snownee.textanimator.effect.NeonEffect;
import snownee.textanimator.effect.PendulumEffect;
import snownee.textanimator.effect.PulseColorEffect;
import snownee.textanimator.effect.RainbowEffect;
import snownee.textanimator.effect.ShadowEffect;
import snownee.textanimator.effect.ShakeEffect;
import snownee.textanimator.effect.SwingEffect;
import snownee.textanimator.effect.TurbulenceEffect;
import snownee.textanimator.effect.WaveEffect;
import snownee.textanimator.effect.WiggleEffect;
import snownee.textanimator.typewriter.TypewriterEffect;

public class TextAnimator {
	public static final Logger LOGGER = LogUtils.getLogger();
	public static final Identifier ANVIL_NAMING_ID = Identifier.parse("textanimator:anvil_naming");

	public static final GameRule<Boolean> ANVIL_NAMING = new GameRule<>(
			GameRuleCategory.PLAYER,
			GameRuleType.BOOL,
			BoolArgumentType.bool(),
			GameRuleTypeVisitor::visitBoolean,
			Codec.BOOL,
			value -> value ? 1 : 0,
			false,
			FeatureFlagSet.of());

	public static void onRegisterGameRules(RegisterEvent event) {
		register(event, Registries.GAME_RULE, ANVIL_NAMING_ID, ANVIL_NAMING);
	}

	private static <T> void register(RegisterEvent event, ResourceKey<Registry<T>> registryKey, Identifier id, T value) {
		event.register(registryKey, id, () -> value);
	}

	public static void init() {
		EffectFactory.register(TypewriterEffect::new);
		EffectFactory.register(ShakeEffect::new);
		EffectFactory.register(WaveEffect::new);
		EffectFactory.register(RainbowEffect::new);
		EffectFactory.register(WiggleEffect::new);
		EffectFactory.register(PulseColorEffect::new);
		EffectFactory.register(BounceEffect::new);
		EffectFactory.register(SwingEffect::new);
		EffectFactory.register(ShadowEffect::new);
		EffectFactory.register(FadeEffect::new);
		EffectFactory.register(PendulumEffect::new);
//		EffectFactory.register(ScrollEffect::new);
		EffectFactory.register(TurbulenceEffect::new);
		EffectFactory.register(GlitchEffect::new);
		EffectFactory.register(NeonEffect::new);
		EffectFactory.register(GradientEffect::new);
	}
}
