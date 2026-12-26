package com.example;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.item.ItemStack;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ExampleMod implements ModInitializer {
	public static final String MOD_ID = "modid";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
			// Khong dat .requires(...) de dung duoc ngay ca khi tat cheats trong Singleplayer
			dispatcher.register(CommandManager.literal("dupe")
				.executes(context -> executeDupe(context, -1))
				.then(CommandManager.argument("amount", IntegerArgumentType.integer(1, 64))
					.executes(context -> executeDupe(context, IntegerArgumentType.getInteger(context, "amount")))
				)
			);
		});

		LOGGER.info("SimpleDupeMod initialized!");
	}

	private static int executeDupe(CommandContext<ServerCommandSource> context, int requestedAmount) {
		ServerCommandSource source = context.getSource();
		ServerPlayerEntity player = source.getPlayer();

		if (player == null) {
			source.sendError(Text.literal("Lenh nay chi dung duoc trong game boi nguoi choi!"));
			return 0;
		}

		ItemStack held = player.getMainHandStack();
		if (held.isEmpty()) {
			source.sendError(Text.literal("Ban can cam mot vat pham tren tay!"));
			return 0;
		}

		int copyCount = requestedAmount > 0 ? requestedAmount : held.getCount();
		ItemStack duplicate = held.copy();
		duplicate.setCount(Math.min(copyCount, duplicate.getMaxCount()));

		if (!player.getInventory().insertStack(duplicate)) {
			player.dropItem(duplicate, false);
		}

		source.sendFeedback(
			() -> Text.literal("Da dupe x" + duplicate.getCount() + " " + duplicate.getName().getString()),
			false
		);
		return 1;
	}
}
