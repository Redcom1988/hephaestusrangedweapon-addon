package com.titammods.hephaestus_ranged_weapons.item;

public class ModularShortbowItem extends ModularBowItem {

    public ModularShortbowItem(Properties properties) {
        super(properties);
    }

    @Override
    protected float minDrawSpeed() {
        return 0.35f;
    }

    @Override
    protected float damageFactor() {
        return 0.65f;
    }

    @Override
    protected float velocity() {
        return 2.8f;
    }
}
