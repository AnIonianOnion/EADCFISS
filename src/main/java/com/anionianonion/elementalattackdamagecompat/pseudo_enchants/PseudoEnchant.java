package com.anionianonion.elementalattackdamagecompat.pseudo_enchants;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import com.anionianonion.elementalattackdamagecompat.pseudo_enchants.PseudoEnchantmentHandler.ScaledPseudoAttribute;
import com.anionianonion.elementalattackdamagecompat.pseudo_enchants.PseudoEnchantmentHandler.UnscaledPseudoAttribute;

import java.util.List;

public record PseudoEnchant(
        List<ScaledPseudoAttribute> scaledAttributes,
        List<UnscaledPseudoAttribute> unscaledAttributes
) {
    public static final Codec<PseudoEnchant> CODEC =
            RecordCodecBuilder.create(instance -> instance.group(
                    ScaledPseudoAttribute.CODEC.listOf().fieldOf("scaled_attributes").forGetter(PseudoEnchant::scaledAttributes),
                    UnscaledPseudoAttribute.CODEC.listOf().fieldOf("unscaled_attributes").forGetter(PseudoEnchant::unscaledAttributes)
            ).apply(instance, PseudoEnchant::new));
}

