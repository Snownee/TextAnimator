package snownee.textanimator.command;

import java.util.Locale;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import snownee.textanimator.effect.EffectFactory;
import snownee.textanimator.typewriter.TypewriterAnimation;

public class TestCommand {
	public static void test() {
		for (String s : EffectFactory.listTypes()) {
			String text = "<%s>  %s %s  ".formatted(s, s, s.toUpperCase(Locale.ENGLISH));
			Minecraft.getInstance().gui.getChat().addClientSystemMessage(Component.literal(text));
		}
		for (TypewriterAnimation animation : TypewriterAnimation.values()) {
			String id = animation.getId();
			String text = "<typewriter anim=%s>Typewriter: %s".formatted(id, id);
			Minecraft.getInstance().gui.getChat().addClientSystemMessage(Component.literal(text));
		}
	}
}