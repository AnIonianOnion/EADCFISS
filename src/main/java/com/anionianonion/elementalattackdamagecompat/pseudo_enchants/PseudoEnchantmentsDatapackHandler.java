package com.anionianonion.elementalattackdamagecompat.pseudo_enchants;

import com.anionianonion.elementalattackdamagecompat.ElementalAttackDamageCompatMod;
import com.anionianonion.elementalattackdamagecompat.util.EADC_DefaultSystemInitializer;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.mojang.serialization.JsonOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;

public class PseudoEnchantmentsDatapackHandler extends SimpleJsonResourceReloadListener {

    //data/<mod_id>/<FOLDER>
    public static final String FOLDER = "eadc_attributized_enchantments";

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public PseudoEnchantmentsDatapackHandler() {
        super(GSON, FOLDER);
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> jsonMap,
                         @NotNull ResourceManager resourceManager,
                         @NotNull ProfilerFiller profiler) {

        Map<ResourceLocation, PseudoEnchant> loaded = new HashMap<>();

        for (var entry : jsonMap.entrySet()) {
            ResourceLocation id = entry.getKey();
            JsonElement json = entry.getValue();

            var result = PseudoEnchant.CODEC.parse(JsonOps.INSTANCE, json);

            result.resultOrPartial(error -> {
                ElementalAttackDamageCompatMod.LOGGER.error("Failed to parse PseudoEnchantment {}: {}", id, error);
            }).ifPresent(parsed -> {
                loaded.put(id, parsed);
                ElementalAttackDamageCompatMod.LOGGER.info("Loaded PseudoEnchantment {}", id);
            });
        }

        PseudoEnchantmentDatapackRegistry.load(loaded);

        ElementalAttackDamageCompatMod.LOGGER.info("Loaded {} PseudoEnchantments", loaded.size());

        //update: put this after datapacks' reload event
        //Enchantments and other Minecraft or mod things must be enqueued, otherwise they will be null when Minecraft first boots up
        EADC_DefaultSystemInitializer.delayedInitialization();
    }
}
