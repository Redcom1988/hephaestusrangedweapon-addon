package com.titammods.hephaestus_ranged_weapons.ranged;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/** Stored quiver contents for a ranged weapon. */
public record QuiverData(List<ItemStack> bulk, List<ItemStack> trick, int selected) {

    public static final int MAX_BULK_SLOTS = 6;
    public static final int BULK_LIMIT = 64;
    public static final int TRICK_SLOTS = 3;
    public static final int TRICK_LIMIT = 32;

    public static final QuiverData EMPTY = new QuiverData(fixedEmpty(MAX_BULK_SLOTS), fixedEmpty(TRICK_SLOTS), 0);

    public static final Codec<QuiverData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ItemStack.OPTIONAL_CODEC.listOf().optionalFieldOf("bulk", fixedEmpty(MAX_BULK_SLOTS)).forGetter(QuiverData::bulk),
            ItemStack.OPTIONAL_CODEC.listOf().optionalFieldOf("trick", fixedEmpty(TRICK_SLOTS)).forGetter(QuiverData::trick),
            Codec.INT.optionalFieldOf("selected", 0).forGetter(QuiverData::selected)
    ).apply(instance, QuiverData::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, QuiverData> STREAM_CODEC = StreamCodec.composite(
            ItemStack.OPTIONAL_STREAM_CODEC.apply(ByteBufCodecs.list()), QuiverData::bulk,
            ItemStack.OPTIONAL_STREAM_CODEC.apply(ByteBufCodecs.list()), QuiverData::trick,
            ByteBufCodecs.VAR_INT, QuiverData::selected,
            QuiverData::new
    );

    public QuiverData {
        bulk = normalize(bulk, MAX_BULK_SLOTS);
        trick = normalize(trick, TRICK_SLOTS);
        selected = Math.max(0, Math.min(TRICK_SLOTS, selected));
    }

    public static List<ItemStack> fixedEmpty(int size) {
        ItemStack[] out = new ItemStack[size];
        java.util.Arrays.fill(out, ItemStack.EMPTY);
        return List.of(out);
    }

    public static List<ItemStack> normalize(List<ItemStack> input, int size) {
        ItemStack[] out = new ItemStack[size];
        for (int i = 0; i < size; i++) {
            ItemStack stack = input != null && i < input.size() ? input.get(i) : ItemStack.EMPTY;
            out[i] = stack == null ? ItemStack.EMPTY : stack.copy();
        }
        return List.of(out);
    }

    public QuiverData withBulk(List<ItemStack> newBulk) {
        return new QuiverData(newBulk, trick, selected);
    }

    public QuiverData withTrick(List<ItemStack> newTrick) {
        return new QuiverData(bulk, newTrick, selected);
    }

    public QuiverData withSelected(int newSelected) {
        return new QuiverData(bulk, trick, newSelected);
    }

    public boolean isEmpty() {
        return bulk.stream().allMatch(ItemStack::isEmpty) && trick.stream().allMatch(ItemStack::isEmpty);
    }
}
