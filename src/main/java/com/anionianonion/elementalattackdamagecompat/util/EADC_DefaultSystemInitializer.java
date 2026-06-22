package com.anionianonion.elementalattackdamagecompat.util;

import com.anionianonion.elementalattackdamagecompat.ElementalAttackDamageCompatMod;
import com.anionianonion.elementalattackdamagecompat.ailments.AilmentStackingMode;
import com.anionianonion.elementalattackdamagecompat.ailments.NonDamagingAilmentEffect;
import com.anionianonion.elementalattackdamagecompat.ailments.NonDamagingAilmentEffectBuilder;
import com.anionianonion.elementalattackdamagecompat.ailments.ailment_effects.*;
import com.anionianonion.elementalattackdamagecompat.api.API;
import com.anionianonion.elementalattackdamagecompat.enchants.ModEnchantments;
import com.anionianonion.elementalattackdamagecompat.pseudo_enchants.PseudoEnchant;
import com.anionianonion.elementalattackdamagecompat.pseudo_enchants.PseudoEnchantmentHandler.*;
import dev.shadowsoffire.apotheosis.adventure.loot.LootCategory;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class EADC_DefaultSystemInitializer {

    public static void initialize() {
        API api = new API();

        /// Registering Elements
        //api.createElement("physical"); //throws bug, because there is no physical school in ISS
        api.createElement("fire");
        api.createElement("ice");
        api.createElement("lightning");
        api.createElement("holy");
        api.createElement("ender");
        api.createElement("blood");
        api.createElement("nature");
        api.createElement("evocation");
        api.createElement("eldritch");
        api.createElement("sound");
        api.createElement("geo");
        api.createElement("aqua");
        api.createElement("technomancy");
        api.createElement("abyssal");

        /// Registering & Assigning Ailments
        api.createDamagingAilment("ignite");
        api.addDefaultAilmentToElement("fire", "ignite");
        api.addDamagingAilmentEffect("ignite", new IgniteEffect());

        api.createNonDamagingAilment("chill");
        api.addDefaultAilmentToElement("ice", "chill");
        api.addNonDamagingAilmentEffect("chill", new ChillEffect());

        api.createNonDamagingAilment("freeze");
        api.addDefaultAilmentToElement("ice", "freeze");
        api.addNonDamagingAilmentEffect("freeze", new FreezeEffect());

        api.createNonDamagingAilment("shock");
        api.addDefaultAilmentToElement("lightning", "shock");
        api.addNonDamagingAilmentEffect("shock", new ShockEffect());

        api.createDamagingAilment("poison");
        api.addDefaultAilmentToElement("nature", "poison");
        api.addDamagingAilmentEffect("poison", new PoisonEffect());

        api.createDamagingAilment("bleed");
        api.addDefaultAilmentToElement("physical", "bleed");
        api.addDamagingAilmentEffect("bleed", new BleedEffect());

        /// Non-default Ailments (to be used as alternatives to Ignite/Freeze/Shock)
        api.createNonDamagingAilment("scorch");
        api.addNonDamagingAilmentEffect("scorch", new ScorchEffect());

        api.createNonDamagingAilment("brittle");
        api.addNonDamagingAilmentEffect("brittle", new BrittleEffect());

        api.createNonDamagingAilment("sap");
        api.addNonDamagingAilmentEffect("sap", new SapEffect());

        /// Ailment Builder system
        api.createNonDamagingAilment("viral");
        api.addDefaultAilmentToElement("blood", "viral");
        api.addNonDamagingAilmentEffect("viral", new NonDamagingAilmentEffectBuilder()
                .setNamespace(ElementalAttackDamageCompatMod.MOD_ID)
                .setId("viral")
                .doesVaryEffectDuration(false)
                .doesVaryEffectDuration(false)
                .setBaseDurationInSeconds(3)
                .setEffectStrength(0.5f)
                .stackingMode(new ArrayList<>(List.of(AilmentStackingMode.STACKING_THEN_STRONGEST_INTENSITY, AilmentStackingMode.REFRESH_DURATION)))
                .setMaxStacks(6)
                .createStackPayload((defender, instance) -> {
                    var attr = defender.getAttribute(Attributes.MAX_HEALTH);
                    if (attr == null) return null;

                    UUID uuid = UUID.randomUUID();

                    AttributeModifier mod = new AttributeModifier(
                            uuid,
                            "viral_debuff",
                            -0.5,
                            AttributeModifier.Operation.MULTIPLY_TOTAL
                    );

                    attr.addPermanentModifier(mod);

                    // in createStackPayload
                    System.out.println("[VIRAL] APPLY stack, uuid=" + uuid + ", maxHP=" + defender.getMaxHealth());

                    return uuid; // payload
                })
                .onStackExpire((defender, instance, stack) -> {
                    if (stack.payload instanceof UUID uuid) {
                        var attr = defender.getAttribute(Attributes.MAX_HEALTH);
                        if (attr != null) attr.removeModifier(uuid);

                        if (defender.getHealth() > defender.getMaxHealth()) {
                            defender.setHealth(defender.getMaxHealth());
                        }
                        // in onStackExpire
                        System.out.println("[VIRAL] EXPIRE stack, payload=" + stack.payload + ", maxHP(before)=" + defender.getMaxHealth());
                    }
                })
                .build());

        //todo: doesn't work 'til there are 50 stacks
        NonDamagingAilmentEffect OATH_OF_SPRING_SHOCK =
                new NonDamagingAilmentEffectBuilder()
                        .setNamespace(ElementalAttackDamageCompatMod.MOD_ID)
                        .setId("oath_of_spring_shock")
                        .doesVaryEffectStrength(true)
                        .doesVaryEffectDuration(false)
                        .setIfDiscardIfBelowMinimumEffectStrength(true)
                        .setEffectStrengthCoefficient(1f)
                        .setMinEffectStrengthToKeep(0.05f)
                        .setBaseDurationInSeconds(40)
                        .stackingMode(new ArrayList<>(List.of(AilmentStackingMode.STACKING_THEN_STRONGEST_INTENSITY, AilmentStackingMode.REFRESH_DURATION)))
                        .setMaxStacks(50)
                        .createStackPayload((defender, instance) -> {

                            return null;
                        })
                        .build();

        api.createNonDamagingAilment("oath_of_spring_shock");
        api.addNonDamagingAilmentEffect("oath_of_spring_shock", OATH_OF_SPRING_SHOCK);
    }

    public static void delayedInitialization() {
        API api = new API();

        api.clearAttributizedEnchantments();

        for (var entry : api.getPseudoEnchantmentsDatapackRegistry().entrySet()) {
            ResourceLocation rl = entry.getKey();
                String enchantmentKey = rl.toString();
            PseudoEnchant data = entry.getValue();
                List<ScaledPseudoAttribute> scaled = data.scaledAttributes();
                List<UnscaledPseudoAttribute> unscaled = data.unscaledAttributes();


            Enchantment toRegister = ModEnchantments.getEnchantment(enchantmentKey);

            if(toRegister == null) {
                ElementalAttackDamageCompatMod.LOGGER.error("[PseudoAttributes] No enchantment found for key {}. This pseudo-enchant will be skipped.", enchantmentKey);
                continue;
            }

            api.attributizeEnchantment(toRegister,
                    //rl.getPath(),
                    enchantmentKey,
                    scaled, unscaled);
        }



        //Handling Apotheosis gems ourselves. Gems buff levels of enchantments, but we must take into account enchantments that we have Attributized.
        //Each gem has different effects depending on the weapon or armor, so we must specify the one we need.
        api.registerNewApotheosisGemEnchantmentBuff("apotheosis:core/ruby", LootCategory.SWORD, Enchantments.FIRE_ASPECT, rarity -> switch (rarity) {
            case "apotheosis:epic", "apotheosis:mythic" -> 1;
            case "apotheosis:ancient" -> 2;
            default -> 0;
        });
    }
}
