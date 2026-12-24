package com.zacmods.mobjars.test;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;

/**
 * What a crafting grid makes, using the world's recipes. Older versions use
 * {@code src/gametest/before26_1/java/com/zacmods/mobjars/test/Crafting.java} instead, because the call changed in 26.1.
 */
final class Crafting {
	private Crafting() {
	}

	static ItemStack result(ServerLevel level, CraftingInput input) {
		return level.recipeAccess().getRecipeFor(RecipeType.CRAFTING, input, level)
				.map(recipe -> recipe.value().assemble(input))
				.orElse(ItemStack.EMPTY);
	}
}
