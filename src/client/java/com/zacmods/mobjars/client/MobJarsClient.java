package com.zacmods.mobjars.client;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;

import com.zacmods.mobjars.MobJarItem;

/** Adds the short "how to use it" lines under each jar's name. The text is in lang/en_us.json. */
public class MobJarsClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		ItemTooltipCallback.EVENT.register((stack, context, flag, lines) -> {
			if (stack.getItem() instanceof MobJarItem jar) {
				lines.add(gray(MobJarItem.isFilled(stack) ? "tooltip.zacs_mob_jars.release" : "tooltip.zacs_mob_jars.catch"));
				lines.add(gray(jar.isReusable() ? "tooltip.zacs_mob_jars.reusable" : "tooltip.zacs_mob_jars.single_use"));
			}
		});
	}

	private static Component gray(String key) {
		return Component.translatable(key).withStyle(ChatFormatting.GRAY);
	}
}
