package snownee.textanimator.duck;

import com.google.common.collect.ImmutableList;

import net.minecraft.network.chat.Style;
import snownee.textanimator.effect.Effect;
import snownee.textanimator.typewriter.TypewriterTrack;

public interface TAStyle {
	static TAStyle of(Style style) {
		return (TAStyle) (Object) style;
	}

	ImmutableList<Effect> textanimator$getEffects();

	void textanimator$setEffects(ImmutableList<Effect> effects);

	void textanimator$addEffect(Effect effect);

	TypewriterTrack textanimator$getTypewriterTrack();

	void textanimator$setTypewriterTrack(TypewriterTrack track);

	int textanimator$getTypewriterIndex();

	void textanimator$setTypewriterIndex(int index);

	void textanimator$clear();
}
