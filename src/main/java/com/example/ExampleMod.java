package com.example;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ExampleMod implements ModInitializer {
	public static final String MOD_ID = "modid";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
			// Khong dat .requires(...) de dung duoc ngay ca khi tat cheats trong Singleplayer
			dispatcher.register(Commands.literal("dupe")
				.executes(context -> executeDupe(context, -1))
				.then(Commands.argument("amount", IntegerArgumentType.integer(1, 2304))
					.executes(context -> executeDupe(context, IntegerArgumentType.getInteger(context, "amount")))
				)
			);
		});

		LOGGER.info("SimpleDupeMod initialized!");
	}

	private static int executeDupe(CommandContext<CommandSourceStack> context, int requestedAmount) {
		CommandSourceStack source = context.getSource();
		ServerPlayer player = source.getPlayer();

		if (player == null) {
			source.sendFailure(Component.literal("Lenh nay chi dung duoc trong game boi nguoi choi!"));
			return 0;
		}

		ItemStack held = player.getMainHandItem();
		if (held.isEmpty()) {
			source.sendFailure(Component.literal("Ban can cam mot vat pham tren tay!"));
			return 0;
		}

		int totalToGive = requestedAmount > 0 ? requestedAmount : held.getCount();
		int maxStack = held.getMaxStackSize();
		String dupedName = held.getHoverName().getString();
		int remaining = totalToGive;

		while (remaining > 0) {
			int giveCount = Math.min(remaining, maxStack);
			ItemStack stack = held.copy();
			stack.setCount(giveCount);

			if (!player.getInventory().add(stack)) {
				player.drop(stack, false);
			}
			remaining -= giveCount;
		}

		source.sendSuccess(
			() -> Component.literal("Da dupe x" + totalToGive + " " + dupedName),
			false
		);
		return 1;
	}
}
