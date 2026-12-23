package com.zacmods.mobjars.client;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

import com.zacmods.mobjars.MobJarItem;
import com.zacmods.mobjars.MobJars;

/** Adds the short "how to use it" lines under each jar's name. The text is in lang/en_us.json. Only loads on players' games. */
@Mod(value = MobJars.MOD_ID, dist = Dist.CLIENT)
public final class MobJarsClient {
	public MobJarsClient() {
		NeoForge.EVENT_BUS.addListener(MobJarsClient::addTooltip);
	}

	private static void addTooltip(ItemTooltipEvent event) {
		ItemStack stack = event.getItemStack();

		if (stack.getItem() instanceof MobJarItem jar) {
			event.getToolTip().add(gray(MobJarItem.isFilled(stack) ? "tooltip.zacs_mob_jars.release" : "tooltip.zacs_mob_jars.catch"));
			event.getToolTip().add(gray(jar.isReusable() ? "tooltip.zacs_mob_jars.reusable" : "tooltip.zacs_mob_jars.single_use"));
		}
	}

	private static Component gray(String key) {
		return Component.translatable(key).withStyle(ChatFormatting.GRAY);
	}
}
