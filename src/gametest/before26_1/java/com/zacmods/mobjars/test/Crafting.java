package com.zacmods.mobjars.test;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;

/**
 * What a crafting grid makes, using the world's recipes. This copy is for Minecraft 1.21.11 and older, where making
 * the result also needs the world's registries.
 */
final class Crafting {
	private Crafting() {
	}

	static ItemStack result(ServerLevel level, CraftingInput input) {
		return level.recipeAccess().getRecipeFor(RecipeType.CRAFTING, input, level)
				.map(recipe -> recipe.value().assemble(input, level.registryAccess()))
				.orElse(ItemStack.EMPTY);
	}
}
