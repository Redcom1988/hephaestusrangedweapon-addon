package com.titammods.hephaestus_ranged_weapons.item;

public class ModularLongbowItem extends ModularBowItem {

    public ModularLongbowItem(Properties properties) {
        super(properties);
    }

    @Override
    protected boolean supportsBallista() {
        return true;
    }

    @Override
    protected float minDrawSpeed() {
        return 0.25f;
    }

    @Override
    protected float damageFactor() {
        return 1.0f;
    }

    @Override
    protected float velocity() {
        return 3.2f;
    }
}
