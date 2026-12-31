package com.titammods.hephaestus_ranged_weapons.ranged;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/** Stored quiver contents for a ranged weapon. */
public record QuiverData(ItemStack bulk, List<ItemStack> trick, int selected) {

    public static final int TRICK_SLOTS = 3;
    public static final int TRICK_LIMIT = 32;

    public static final QuiverData EMPTY = new QuiverData(ItemStack.EMPTY, emptyTrick(), 0);

    public static final Codec<QuiverData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ItemStack.OPTIONAL_CODEC.optionalFieldOf("bulk", ItemStack.EMPTY).forGetter(QuiverData::bulk),
            ItemStack.OPTIONAL_CODEC.listOf().optionalFieldOf("trick", emptyTrick()).forGetter(QuiverData::trick),
            Codec.INT.optionalFieldOf("selected", 0).forGetter(QuiverData::selected)
    ).apply(instance, QuiverData::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, QuiverData> STREAM_CODEC = StreamCodec.composite(
            ItemStack.OPTIONAL_STREAM_CODEC, QuiverData::bulk,
            ItemStack.OPTIONAL_STREAM_CODEC.apply(ByteBufCodecs.list()), QuiverData::trick,
            ByteBufCodecs.VAR_INT, QuiverData::selected,
            QuiverData::new
    );

    public QuiverData {
        bulk = bulk == null ? ItemStack.EMPTY : bulk.copy();
        trick = normalizeTrick(trick);
        selected = Math.max(0, Math.min(TRICK_SLOTS, selected));
    }

    public static List<ItemStack> emptyTrick() {
        return List.of(ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY);
    }

    public static List<ItemStack> normalizeTrick(List<ItemStack> input) {
        ItemStack[] out = {ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY};
        if (input != null) {
            for (int i = 0; i < TRICK_SLOTS && i < input.size(); i++) {
                ItemStack stack = input.get(i);
                if (stack != null && !stack.isEmpty()) out[i] = stack.copy();
            }
        }
        return List.of(out[0], out[1], out[2]);
    }

    public QuiverData withBulk(ItemStack newBulk) {
        return new QuiverData(newBulk, trick, selected);
    }

    public QuiverData withTrick(List<ItemStack> newTrick) {
        return new QuiverData(bulk, newTrick, selected);
    }

    public QuiverData withSelected(int newSelected) {
        return new QuiverData(bulk, trick, newSelected);
    }

    public boolean isEmpty() {
        return bulk.isEmpty() && trick.stream().allMatch(ItemStack::isEmpty);
    }
}
