package com.anionianonion.elementalattackdamagecompat.pseudo_enchants;

import net.minecraft.resources.ResourceLocation;

import java.util.*;

public final class PseudoEnchantmentDatapackRegistry {

    private static final Map<ResourceLocation, PseudoEnchant> REGISTRY = new HashMap<>();

    private PseudoEnchantmentDatapackRegistry() {}

    /**
     * Called by the datapack handler after parsing JSON.
     */
    public static void load(Map<ResourceLocation, PseudoEnchant> data) {

        REGISTRY.clear();
        REGISTRY.putAll(data);
    }

    public static boolean contains(ResourceLocation id) {
        return REGISTRY.containsKey(id);
    }

    public static PseudoEnchant get(ResourceLocation id) {
        return REGISTRY.get(id);
    }

    public static PseudoEnchant getOrDefault(ResourceLocation id, PseudoEnchant fallback) {
        return REGISTRY.getOrDefault(id, fallback);
    }

    public static Map<ResourceLocation, PseudoEnchant> getRegistry() {
        return REGISTRY;
    }

    public static int size() {
        return REGISTRY.size();
    }
}
