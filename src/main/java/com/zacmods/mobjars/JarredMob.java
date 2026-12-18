package com.zacmods.mobjars;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;

/**
 * Everything needed to bring a mob back exactly as it was.
 *
 * <p>The type is kept as plain text, so a jar holding a mob from a mod that has since been removed keeps its
 * contents until that mod is installed again. {@code data} must never be changed in place; copy it first.
 *
 * @param type the kind of mob, such as {@code minecraft:cow}
 * @param name what to call it: its name tag, or the kind of mob ("Cow", "Librarian")
 * @param data the mob's full save data
 */
public record JarredMob(Identifier type, Component name, CompoundTag data) {
	public static final Codec<JarredMob> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Identifier.CODEC.fieldOf("type").forGetter(JarredMob::type),
			ComponentSerialization.CODEC.fieldOf("name").forGetter(JarredMob::name),
			CompoundTag.CODEC.fieldOf("data").forGetter(JarredMob::data)
	).apply(instance, JarredMob::new));

	public static final StreamCodec<RegistryFriendlyByteBuf, JarredMob> STREAM_CODEC = StreamCodec.composite(
			Identifier.STREAM_CODEC, JarredMob::type,
			ComponentSerialization.STREAM_CODEC, JarredMob::name,
			ByteBufCodecs.COMPOUND_TAG, JarredMob::data,
			JarredMob::new);
}
