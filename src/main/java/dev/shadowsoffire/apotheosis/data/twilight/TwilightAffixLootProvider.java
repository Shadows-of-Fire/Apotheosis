package dev.shadowsoffire.apotheosis.data.twilight;

import java.util.concurrent.CompletableFuture;

import dev.shadowsoffire.apotheosis.Apotheosis;
import dev.shadowsoffire.apotheosis.data.AffixLootEntryProvider;
import dev.shadowsoffire.apotheosis.loot.AffixLootEntry;
import dev.shadowsoffire.apotheosis.tiers.TieredWeights;
import dev.shadowsoffire.apotheosis.tiers.WorldTier;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStackTemplate;
import net.neoforged.neoforge.common.conditions.ModLoadedCondition;
import twilightforest.init.TFItems;

public class TwilightAffixLootProvider extends AffixLootEntryProvider {

    protected static final TieredWeights IRONWOOD = TieredWeights.builder()
        .with(WorldTier.FRONTIER, 25, 1)
        .with(WorldTier.ASCENT, 10, 0)
        .with(WorldTier.SUMMIT, 10, 0)
        .build();
    protected static final TieredWeights STEELEAF = TieredWeights.builder()
        .with(WorldTier.FRONTIER, 25, 1)
        .with(WorldTier.ASCENT, 10, 0)
        .with(WorldTier.SUMMIT, 10, 0)
        .build();
    protected static final TieredWeights KNIGHTMETAL = TieredWeights.builder()
        .with(WorldTier.ASCENT, 25, 0)
        .with(WorldTier.SUMMIT, 25, 0)
        .with(WorldTier.PINNACLE, 5, 0)
        .build();
    protected static final TieredWeights ARCTIC_FIERY = TieredWeights.builder()
        .with(WorldTier.ASCENT, 25, 0)
        .with(WorldTier.SUMMIT, 25, 0)
        .with(WorldTier.PINNACLE, 5, 0)
        .build();
    protected static final TieredWeights YETI = TieredWeights.builder()
        .with(WorldTier.SUMMIT, 5, 1)
        .with(WorldTier.PINNACLE, 25, 2)
        .build();
    protected static final TieredWeights BOWS = TieredWeights.builder()
        .with(WorldTier.SUMMIT, 7, 1)
        .with(WorldTier.PINNACLE, 7, 1)
        .build();

    public TwilightAffixLootProvider(PackOutput output, CompletableFuture<Provider> registries) {
        super(output, registries);
    }

    @Override
    public String getName() {
        return "Twilight Affix Loot Entries";
    }

    @Override
    public void generate() {
        this.addTools(IRONWOOD, TFItems.IRONWOOD_SWORD.get(), TFItems.IRONWOOD_AXE.get(), TFItems.IRONWOOD_PICKAXE.get(), TFItems.IRONWOOD_SHOVEL.get());
        this.addTools(STEELEAF, TFItems.STEELEAF_SWORD.get(), TFItems.STEELEAF_AXE.get(), TFItems.STEELEAF_PICKAXE.get(), TFItems.STEELEAF_SHOVEL.get());
        this.addTools(KNIGHTMETAL, TFItems.KNIGHTMETAL_SWORD.get(), TFItems.KNIGHTMETAL_AXE.get(), TFItems.KNIGHTMETAL_PICKAXE.get());
        this.addTools(ARCTIC_FIERY, TFItems.ICE_SWORD.get(), TFItems.FIERY_SWORD.get(), TFItems.FIERY_PICKAXE.get());
        this.addTools(YETI, TFItems.GIANT_SWORD.get(), TFItems.GIANT_PICKAXE.get(), TFItems.GLASS_SWORD.get());

        this.addArmor(IRONWOOD, TFItems.IRONWOOD_HELMET.get(), TFItems.IRONWOOD_CHESTPLATE.get(), TFItems.IRONWOOD_LEGGINGS.get(), TFItems.IRONWOOD_BOOTS.get());
        this.addArmor(STEELEAF, TFItems.STEELEAF_HELMET.get(), TFItems.STEELEAF_CHESTPLATE.get(), TFItems.STEELEAF_LEGGINGS.get(), TFItems.STEELEAF_BOOTS.get());
        this.addArmor(KNIGHTMETAL, TFItems.KNIGHTMETAL_HELMET.get(), TFItems.KNIGHTMETAL_CHESTPLATE.get(), TFItems.KNIGHTMETAL_LEGGINGS.get(), TFItems.KNIGHTMETAL_BOOTS.get());
        this.addArmor(ARCTIC_FIERY, TFItems.ARCTIC_HELMET.get(), TFItems.ARCTIC_CHESTPLATE.get(), TFItems.ARCTIC_LEGGINGS.get(), TFItems.ARCTIC_BOOTS.get());
        this.addArmor(ARCTIC_FIERY, TFItems.FIERY_HELMET.get(), TFItems.FIERY_CHESTPLATE.get(), TFItems.FIERY_LEGGINGS.get(), TFItems.FIERY_BOOTS.get());
        this.addArmor(YETI, TFItems.YETI_HELMET.get(), TFItems.YETI_CHESTPLATE.get(), TFItems.YETI_LEGGINGS.get(), TFItems.YETI_BOOTS.get());

        this.addEntry(new AffixLootEntry(BOWS, new ItemStackTemplate(TFItems.ENDER_BOW.get())));
        this.addEntry(new AffixLootEntry(BOWS, new ItemStackTemplate(TFItems.ICE_BOW.get())));
        this.addEntry(new AffixLootEntry(BOWS, new ItemStackTemplate(TFItems.SEEKER_BOW.get())));
        this.addEntry(new AffixLootEntry(BOWS, new ItemStackTemplate(TFItems.TRIPLE_BOW.get())));
        this.addEntry(new AffixLootEntry(TieredWeights.forTiersAbove(WorldTier.ASCENT, 5, 1), new ItemStackTemplate(TFItems.KNIGHTMETAL_SHIELD.get())));
    }

    @Override
    protected void addEntry(AffixLootEntry entry) {
        Identifier key = Apotheosis.loc("twilight/" + BuiltInRegistries.ITEM.getKey(entry.stackTemplate().item().value()).getPath());
        this.addConditionally(key, entry, new ModLoadedCondition("twilightforest"));
    }

}
