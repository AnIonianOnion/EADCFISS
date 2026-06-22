package com.anionianonion.elementalattackdamagecompat.ailments;

import com.anionianonion.elementalattackdamagecompat.ElementalAttackDamageCompatMod;
import com.anionianonion.elementalattackdamagecompat.api.DamageSourceBuilder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;


public class ModDamageSources {

    public static DamageSource ignite(ServerLevel level, Entity attacker) {
        return DamageSourceBuilder.ofDoT(level, attacker, ElementalAttackDamageCompatMod.MOD_ID, "ignite");
    }

    public static DamageSource bleed(ServerLevel level, Entity attacker) {
        return DamageSourceBuilder.ofDoT(level, attacker, ElementalAttackDamageCompatMod.MOD_ID, "bleed");
    }

    public static DamageSource poison(ServerLevel level, Entity attacker) {
        return DamageSourceBuilder.ofDoT(level, attacker, ElementalAttackDamageCompatMod.MOD_ID, "poison");
    }
}
