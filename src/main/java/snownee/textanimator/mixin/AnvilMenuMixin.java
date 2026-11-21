package snownee.textanimator.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.StringDecomposer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AnvilMenu;
import snownee.textanimator.TextAnimator;

@Mixin(AnvilMenu.class)
public abstract class AnvilMenuMixin {
	@WrapOperation(
			method = "setItemName", at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/world/inventory/AnvilMenu;validateName(Ljava/lang/String;)Ljava/lang/String;"))
	private String textanimator$filterEffects(String text, Operation<String> original) {
		text = original.call(text);
		if (text != null) {
			Player player = ((ItemCombinerMenuAccess) this).getPlayer();
			boolean allowEffects = player.level() instanceof ServerLevel serverLevel
					&& serverLevel.getGameRules().get(TextAnimator.ANVIL_NAMING);
			if (!allowEffects) {
				text = StringDecomposer.getPlainText(Component.literal(text));
			}
		}
		return text;
	}
}
