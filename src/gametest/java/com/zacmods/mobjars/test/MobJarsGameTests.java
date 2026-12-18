package com.zacmods.mobjars.test;

import java.util.List;
import java.util.UUID;

import com.mojang.authlib.GameProfile;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.cow.Cow;
import net.minecraft.world.entity.animal.equine.Donkey;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

import net.fabricmc.fabric.api.entity.FakePlayer;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.gametest.v1.GameTest;

import com.zacmods.mobjars.MobJarItem;
import com.zacmods.mobjars.MobJars;

/** In-game checks of the jars, run on a headless server during every build. */
public class MobJarsGameTests {
	/** An empty 12x8x12 area with a stone floor. */
	private static final String ARENA = "zacs_mob_jars_test:arena";
	private static final BlockPos MOB = new BlockPos(3, 1, 3);
	private static final BlockPos FAR_FLOOR = new BlockPos(8, 0, 8);

	private static ServerPlayer player(GameTestHelper helper, Item held, int count) {
		ServerPlayer player = FakePlayer.get(helper.getLevel(), new GameProfile(UUID.randomUUID(), "JarTest"));
		player.setPos(helper.absoluteVec(new Vec3(6, 1, 6)));
		player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(held, count));
		return player;
	}

	private static ItemStack held(ServerPlayer player) {
		return player.getMainHandItem();
	}

	/** The same thing a real right-click on a mob does, including every other mod's say in it. */
	private static void clickMob(ServerPlayer player, Entity entity) {
		UseEntityCallback.EVENT.invoker().interact(player, player.level(), InteractionHand.MAIN_HAND, entity, new EntityHitResult(entity));
	}

	/** The same thing a real right-click on top of a block does. */
	private static void clickFloor(GameTestHelper helper, ServerPlayer player, BlockPos floor) {
		player.getCooldowns().removeCooldown(player.getCooldowns().getCooldownGroup(held(player)));
		BlockPos pos = helper.absolutePos(floor);
		BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(pos).add(0, 0.5, 0), Direction.UP, pos, false);
		player.gameMode.useItemOn(player, helper.getLevel(), held(player), InteractionHand.MAIN_HAND, hit);
	}

	private static <T extends Entity> List<T> found(GameTestHelper helper, EntityType<T> type) {
		AABB arena = AABB.encapsulatingFullBlocks(helper.absolutePos(BlockPos.ZERO), helper.absolutePos(new BlockPos(11, 7, 11)));
		return helper.getLevel().getEntities(type, arena, Entity::isAlive);
	}

	private static void check(GameTestHelper helper, boolean condition, String message) {
		helper.assertTrue(condition, Component.literal(message));
	}

	private static void checkRefused(GameTestHelper helper, ServerPlayer player, Mob mob, String what) {
		clickMob(player, mob);
		check(helper, mob.isAlive() && !mob.isRemoved(), what + " should not go in the jar");
		check(helper, !MobJarItem.isFilled(held(player)), "the jar should still be empty after trying " + what);
	}

	@GameTest(structure = ARENA)
	public void amethystJarMovesAMobOnceThenShatters(GameTestHelper helper) {
		Cow cow = helper.spawnWithNoFreeWill(EntityTypes.COW, MOB);
		cow.setCustomName(Component.literal("Bessie"));
		cow.setHealth(4.0F);
		UUID id = cow.getUUID();
		ServerPlayer player = player(helper, MobJars.AMETHYST_JAR, 1);

		clickMob(player, cow);
		check(helper, cow.isRemoved(), "the cow should be gone from the world");
		check(helper, MobJarItem.isFilled(held(player)), "the jar should have the cow in it");
		check(helper, held(player).getHoverName().getString().contains("Bessie"), "the jar should say who is inside, not " + held(player).getHoverName().getString());

		clickFloor(helper, player, FAR_FLOOR);
		check(helper, held(player).isEmpty(), "an amethyst jar should be used up");
		List<Cow> cows = found(helper, EntityTypes.COW);
		check(helper, cows.size() == 1, "there should be exactly one cow, found " + cows.size());
		Cow released = cows.getFirst();
		check(helper, released.getHealth() == 4.0F && released.getUUID().equals(id) && "Bessie".equals(released.getName().getString()),
				"it should be the very same cow");
		check(helper, released.blockPosition().equals(helper.absolutePos(FAR_FLOOR.above())), "the cow should stand on the clicked block");
		helper.succeed();
	}

	@GameTest(structure = ARENA)
	public void echoJarComesBackEmptyAndWorksAgain(GameTestHelper helper) {
		ServerPlayer player = player(helper, MobJars.ECHO_JAR, 1);

		for (int round = 0; round < 3; round++) {
			Mob mob = round == 0 ? helper.spawnWithNoFreeWill(EntityTypes.COW, MOB) : found(helper, EntityTypes.COW).getFirst();
			player.getCooldowns().removeCooldown(player.getCooldowns().getCooldownGroup(held(player)));
			clickMob(player, mob);
			check(helper, MobJarItem.isFilled(held(player)), "the jar should be full in round " + round);
			clickFloor(helper, player, round % 2 == 0 ? FAR_FLOOR : MOB.below());
			check(helper, ItemStack.matches(held(player), new ItemStack(MobJars.ECHO_JAR)), "the jar should be just like a new one in round " + round);
		}

		check(helper, found(helper, EntityTypes.COW).size() == 1, "there should still be exactly one cow");
		helper.succeed();
	}

	@GameTest(structure = ARENA)
	public void oneJarFromAStackIsFilled(GameTestHelper helper) {
		ServerPlayer player = player(helper, MobJars.AMETHYST_JAR, 3);
		clickMob(player, helper.spawnWithNoFreeWill(EntityTypes.PIG, MOB));
		check(helper, held(player).getCount() == 2 && !MobJarItem.isFilled(held(player)), "two empty jars should be left");
		int filled = 0;

		for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
			ItemStack stack = player.getInventory().getItem(slot);
			filled += MobJarItem.isFilled(stack) ? stack.getCount() : 0;
		}

		check(helper, filled == 1, "there should be one filled jar, found " + filled);
		helper.succeed();
	}

	@GameTest(structure = ARENA)
	public void bossesAreRefused(GameTestHelper helper) {
		ServerPlayer player = player(helper, MobJars.ECHO_JAR, 1);
		checkRefused(helper, player, helper.spawnWithNoFreeWill(EntityTypes.WARDEN, MOB), "a warden");
		checkRefused(helper, player, helper.spawnWithNoFreeWill(EntityTypes.ELDER_GUARDIAN, new BlockPos(8, 2, 3)), "an elder guardian");
		checkRefused(helper, player, helper.spawnWithNoFreeWill(EntityTypes.WITHER, new BlockPos(3, 2, 8)), "a wither");
		helper.succeed();
	}

	@GameTest(structure = ARENA)
	public void onlyTheOwnerCanJarAPet(GameTestHelper helper) {
		Wolf dog = helper.spawnWithNoFreeWill(EntityTypes.WOLF, MOB);
		ServerPlayer owner = player(helper, MobJars.AMETHYST_JAR, 1);
		ServerPlayer stranger = player(helper, MobJars.AMETHYST_JAR, 1);
		dog.tame(owner);
		checkRefused(helper, stranger, dog, "someone else's dog");
		clickMob(owner, dog);
		check(helper, MobJarItem.isFilled(held(owner)), "the owner should be able to jar the dog");
		clickFloor(helper, owner, FAR_FLOOR);
		Wolf released = found(helper, EntityTypes.WOLF).getFirst();
		check(helper, released.isTame() && released.getOwnerReference() != null && released.getOwnerReference().getUUID().equals(owner.getUUID()),
				"the dog should still know its owner");
		checkRefused(helper, player(helper, MobJars.AMETHYST_JAR, 1), released, "someone else's dog, after a trip in a jar");
		helper.succeed();
	}

	@GameTest(structure = ARENA)
	public void donkeyIsOnlyRefusedWithAChest(GameTestHelper helper) {
		Donkey donkey = helper.spawnWithNoFreeWill(EntityTypes.DONKEY, MOB);
		ServerPlayer player = player(helper, MobJars.ECHO_JAR, 1);
		donkey.setChest(true);
		checkRefused(helper, player, donkey, "a donkey with a chest");
		donkey.setChest(false);
		clickMob(player, donkey);
		check(helper, MobJarItem.isFilled(held(player)), "a donkey without a chest should be fine");
		helper.succeed();
	}

	@GameTest(structure = ARENA)
	public void jarsCannotBeNested(GameTestHelper helper) {
		ServerPlayer player = player(helper, MobJars.ECHO_JAR, 1);
		clickMob(player, helper.spawnWithNoFreeWill(EntityTypes.COW, MOB));
		Zombie zombie = helper.spawnWithNoFreeWill(EntityTypes.ZOMBIE, new BlockPos(5, 1, 3));
		zombie.setItemSlot(EquipmentSlot.MAINHAND, held(player).copy());
		player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(MobJars.AMETHYST_JAR));
		player.getCooldowns().removeCooldown(player.getCooldowns().getCooldownGroup(held(player)));
		checkRefused(helper, player, zombie, "a zombie holding a full jar");
		helper.succeed();
	}

	@GameTest(structure = ARENA)
	public void villagerKeepsItsTrades(GameTestHelper helper) {
		Villager villager = helper.spawnWithNoFreeWill(EntityTypes.VILLAGER, MOB);
		villager.setVillagerXp(20);
		int offers = villager.getOffers().size();
		ServerPlayer player = player(helper, MobJars.AMETHYST_JAR, 1);
		clickMob(player, villager);
		check(helper, MobJarItem.isFilled(held(player)), "a villager should go in the jar");
		clickFloor(helper, player, FAR_FLOOR);
		Villager released = found(helper, EntityTypes.VILLAGER).getFirst();
		check(helper, released.getVillagerXp() == 20 && released.getOffers().size() == offers, "the villager should keep its experience and trades");
		helper.succeed();
	}

	@GameTest(structure = ARENA)
	public void releasedMonstersDoNotDespawn(GameTestHelper helper) {
		ServerPlayer player = player(helper, MobJars.AMETHYST_JAR, 1);
		clickMob(player, helper.spawnWithNoFreeWill(EntityTypes.CREEPER, MOB));
		clickFloor(helper, player, FAR_FLOOR);
		Creeper creeper = found(helper, EntityTypes.CREEPER).getFirst();
		check(helper, creeper.isPersistenceRequired(), "a released creeper should stay around");
		helper.succeed();
	}

	@GameTest(structure = ARENA)
	public void mobStaysInTheJarWhenThereIsNoRoom(GameTestHelper helper) {
		ServerPlayer player = player(helper, MobJars.AMETHYST_JAR, 1);
		clickMob(player, helper.spawnWithNoFreeWill(EntityTypes.COW, MOB));
		helper.setBlock(FAR_FLOOR.above(2), Blocks.STONE);
		clickFloor(helper, player, FAR_FLOOR);
		check(helper, MobJarItem.isFilled(held(player)) && found(helper, EntityTypes.COW).isEmpty(), "the cow should still be in the jar");
		helper.succeed();
	}

	@GameTest(structure = ARENA)
	public void copiedJarMakesASecondAnimal(GameTestHelper helper) {
		ServerPlayer player = player(helper, MobJars.AMETHYST_JAR, 1);
		clickMob(player, helper.spawnWithNoFreeWill(EntityTypes.COW, MOB));
		ItemStack copy = held(player).copy();
		clickFloor(helper, player, FAR_FLOOR);
		player.setItemInHand(InteractionHand.MAIN_HAND, copy);
		clickFloor(helper, player, MOB.below());
		check(helper, found(helper, EntityTypes.COW).size() == 2, "both jars should let out a cow");
		helper.succeed();
	}

	@GameTest(structure = ARENA)
	public void recipesWork(GameTestHelper helper) {
		ItemStack shard = new ItemStack(Items.AMETHYST_SHARD);
		ItemStack none = ItemStack.EMPTY;
		ItemStack amethyst = craft(helper, 3, 3, List.of(none, shard, none, shard, new ItemStack(Items.GLASS_BOTTLE), shard, none, shard, none));
		check(helper, amethyst.is(MobJars.AMETHYST_JAR), "four shards around a bottle should make an Amethyst Jar, got " + amethyst);
		check(helper, craft(helper, 2, 1, List.of(amethyst, new ItemStack(Items.ECHO_SHARD))).is(MobJars.ECHO_JAR), "an echo shard should make an Echo Jar");

		// Upgrading a jar that already has a mob in it must not lose the mob.
		ServerPlayer player = player(helper, MobJars.AMETHYST_JAR, 1);
		clickMob(player, helper.spawnWithNoFreeWill(EntityTypes.COW, MOB));
		ItemStack upgraded = craft(helper, 2, 1, List.of(held(player).copy(), new ItemStack(Items.ECHO_SHARD)));
		check(helper, upgraded.is(MobJars.ECHO_JAR) && MobJarItem.isFilled(upgraded), "the cow should move to the Echo Jar");
		helper.succeed();
	}

	private static ItemStack craft(GameTestHelper helper, int width, int height, List<ItemStack> items) {
		ServerLevel level = helper.getLevel();
		CraftingInput input = CraftingInput.of(width, height, items);
		return level.recipeAccess().getRecipeFor(RecipeType.CRAFTING, input, level)
				.map(recipe -> recipe.value().assemble(input))
				.orElse(ItemStack.EMPTY);
	}
}
