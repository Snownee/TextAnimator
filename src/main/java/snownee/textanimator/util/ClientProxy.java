package snownee.textanimator.util;

import java.util.function.Function;

import net.minecraft.commands.Commands;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import snownee.textanimator.TextAnimatorClient;
import snownee.textanimator.command.TestCommand;
import snownee.textanimator.effect.Effect;
import snownee.textanimator.effect.params.Params;

@EventBusSubscriber(modid = CommonProxy.MOD_ID, value = Dist.CLIENT)
public final class ClientProxy {
	private ClientProxy() {
	}

	public static void onEffectTypeRegistered(String type, Function<Params, Effect> factory) {
	}

	@SubscribeEvent
	public static void onClientSetup(FMLClientSetupEvent event) {
		event.enqueueWork(TextAnimatorClient::init);
	}

	@SubscribeEvent
	public static void onRegisterClientCommands(RegisterClientCommandsEvent event) {
		event.getDispatcher().register(Commands.literal("ta_test").executes(ctx -> {
			TestCommand.test();
			return 0;
		}));
	}
}
