package com.titammods.hephaestus_ranged_weapons.item;

import com.titammods.hephaestus_tools.materials.MaterialId;
import com.titammods.hephaestus_tools.materials.MaterialManager;
import com.titammods.hephaestus_tools.materials.MaterialStats;
import com.titammods.hephaestus_tools.tools.part.ToolPartItem;
import net.minecraft.world.item.Item;

import java.util.Set;

/** Dedicated ranged part types with material rules. */
public final class RangedParts {

    private RangedParts() {}

    private static final Set<String> BOWSTRING_MATERIALS = Set.of(
            "string", "leather", "vine", "weeping_vine", "twisting_vine", "slime", "slimeskin",
            "darkthread", "silk", "wool", "web", "thread", "cloth", "fiber", "hide", "ancient_hide", "jeweled_hide");
    private static final Set<String> FLETCHING_MATERIALS = Set.of(
            "feather", "leaf", "paper", "wool", "slime", "string", "leather", "bone", "wood", "bamboo",
            "cloth", "silk", "hide", "ancient_hide", "jeweled_hide");

    private static boolean pathIn(MaterialId id, Set<String> names) {
        if (id == null || id.isEmpty()) return false;
        String path = id.id().getPath();
        if (names.contains(path)) return true;
        for (String name : names) if (path.endsWith("_" + name) || path.startsWith(name + "_")) return true;
        return false;
    }

    private static boolean structural(MaterialId id) {
        if (id == null || id.isEmpty()) return false;
        MaterialStats stats = MaterialManager.getInstance().getStats(id);
        return stats != null && !stats.equals(MaterialStats.EMPTY);
    }

    public static class ArrowHeadPartItem extends ToolPartItem {
        public ArrowHeadPartItem(Item.Properties props, int slot) { super(props, slot); }

        @Override
        public boolean accepts(MaterialId id) {
            return structural(id);
        }
    }

    public static class BowLimbPartItem extends ToolPartItem {
        public BowLimbPartItem(Item.Properties props, int slot) { super(props, slot); }

        @Override
        public boolean accepts(MaterialId id) {
            return structural(id);
        }
    }

    public static class BowstringPartItem extends ToolPartItem {
        public BowstringPartItem(Item.Properties props, int slot) { super(props, slot); }

        @Override
        public boolean accepts(MaterialId id) {
            return pathIn(id, BOWSTRING_MATERIALS);
        }
    }

    public static class FletchingPartItem extends ToolPartItem {
        public FletchingPartItem(Item.Properties props, int slot) { super(props, slot); }

        @Override
        public boolean accepts(MaterialId id) {
            return pathIn(id, FLETCHING_MATERIALS);
        }
    }
}
