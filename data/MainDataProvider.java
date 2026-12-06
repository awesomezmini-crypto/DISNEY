package org.astemir.api.data;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.Registry;
import net.minecraft.data.DataGenerator;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.registries.DeferredRegister;
import org.astemir.api.data.blockstate.SABlockStateProvider;
import org.astemir.api.data.lang.SALangProvider;
import org.astemir.api.data.loot.SALootTableProvider;
import org.astemir.api.data.loot.block.LootProviderBlocks;
import org.astemir.api.data.model.SAItemModelProvider;
import org.astemir.api.data.recipe.SARecipeProvider;
import org.astemir.api.data.samples.block.BlockDataSample;
import org.astemir.api.data.sound.SASoundProvider;
import org.astemir.api.data.tag.SATagProvider;

public class MainDataProvider {
   private DataGenerator generator;
   private ExistingFileHelper existingFileHelper;
   private String modId;
   private SABlockStateProvider blockStateProvider;
   private SAItemModelProvider itemModelProvider;
   private SALangProvider langProvider;
   private SARecipeProvider recipeProvider;
   private SALootTableProvider lootTableProvider;
   private SASoundProvider soundProvider;
   private SATagProvider<Block> blockTagProvider;
   private SATagProvider<Item> itemTagProvider;
   private Map<DeferredRegister<Block>, List<BlockDataSample>> blockSamples = new HashMap();

   public MainDataProvider(String modId, DataGenerator generator, ExistingFileHelper exFileHelper) {
      this.modId = modId;
      this.generator = generator;
      this.existingFileHelper = exFileHelper;
   }

   public SABlockStateProvider blockStateProvider() {
      if (this.blockStateProvider == null) {
         this.blockStateProvider = new SABlockStateProvider(this.generator, this.modId, this.existingFileHelper);
      }

      return this.blockStateProvider;
   }

   public SAItemModelProvider itemModelProvider() {
      if (this.itemModelProvider == null) {
         this.itemModelProvider = new SAItemModelProvider(this.generator, this.modId, this.existingFileHelper);
      }

      return this.itemModelProvider;
   }

   public SALangProvider langProvider() {
      if (this.langProvider == null) {
         this.langProvider = new SALangProvider(this.modId);
      }

      return this.langProvider;
   }

   public SARecipeProvider recipeProvider() {
      if (this.recipeProvider == null) {
         this.recipeProvider = new SARecipeProvider(this.generator);
      }

      return this.recipeProvider;
   }

   public SALootTableProvider lootTableProvider() {
      if (this.lootTableProvider == null) {
         this.lootTableProvider = new SALootTableProvider(this.generator);
      }

      return this.lootTableProvider;
   }

   public SASoundProvider soundProvider() {
      if (this.soundProvider == null) {
         this.soundProvider = new SASoundProvider(this.generator, this.modId, this.existingFileHelper);
      }

      return this.soundProvider;
   }

   public SATagProvider itemTagProvider() {
      if (this.itemTagProvider == null) {
         this.itemTagProvider = new SATagProvider<Item>(this.generator, Registry.f_122827_, this.modId, this.existingFileHelper);
      }

      return this.itemTagProvider;
   }

   public SATagProvider blockTagProvider() {
      if (this.blockTagProvider == null) {
         this.blockTagProvider = new SATagProvider<Block>(this.generator, Registry.f_122824_, this.modId, this.existingFileHelper);
      }

      return this.blockTagProvider;
   }

   private void registerProvider(IProvider provider) {
      if (provider != null) {
         provider.register(this.generator);
      }

   }

   public void register() {
      this.registerProvider(this.blockStateProvider);
      this.registerProvider(this.itemModelProvider);
      this.registerProvider(this.langProvider);
      this.registerProvider(this.recipeProvider);
      this.registerProvider(this.lootTableProvider);
      this.registerProvider(this.soundProvider);
      this.registerProvider(this.itemTagProvider);
      this.registerProvider(this.blockTagProvider);
   }

   public void addBlock(DeferredRegister<Block> registry, BlockDataSample blockDataSample) {
      List<BlockDataSample> samples = (List)this.blockSamples.getOrDefault(registry, new ArrayList());
      samples.add(blockDataSample);
      this.blockSamples.put(registry, samples);
   }

   public void load() {
      for(Map.Entry<DeferredRegister<Block>, List<BlockDataSample>> entry : this.blockSamples.entrySet()) {
         for(BlockDataSample blockDataSample : (List)entry.getValue()) {
            for(Map.Entry<String, String> translationEntry : blockDataSample.getTranslations().entrySet()) {
               this.langProvider.getOrAddLang((String)translationEntry.getKey()).add((Block)blockDataSample.getInstance(), (String)translationEntry.getValue());
            }

            for(TagKey tag : blockDataSample.getTags()) {
               this.blockTagProvider.addTag((Block)blockDataSample.getInstance(), tag);
            }

            this.blockStateProvider.addState(blockDataSample.getBlockState());
         }

         LootProviderBlocks lootProviderBlocks = new LootProviderBlocks((DeferredRegister)entry.getKey());
         this.lootTableProvider.loadBlockDrops(lootProviderBlocks);
      }

   }
}
