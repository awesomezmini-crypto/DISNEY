package org.astemir.api.data.loot;

import com.mojang.datafixers.util.Pair;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSet;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import org.astemir.api.data.IProvider;
import org.astemir.api.data.loot.block.LootProviderBlocks;
import org.astemir.api.data.loot.entity.LootProviderEntities;

public class SALootTableProvider extends LootTableProvider implements IProvider {
   private List<Pair<Supplier<Consumer<BiConsumer<ResourceLocation, LootTable.Builder>>>, LootContextParamSet>> lootProviders = new ArrayList();

   public SALootTableProvider(DataGenerator p_124437_) {
      super(p_124437_);
   }

   protected List<Pair<Supplier<Consumer<BiConsumer<ResourceLocation, LootTable.Builder>>>, LootContextParamSet>> getTables() {
      return this.lootProviders;
   }

   public void loadEntityDrops(LootProviderEntities entitiesProvider) {
      this.addLootProvider(() -> entitiesProvider, LootContextParamSets.f_81415_);
   }

   public void loadBlockDrops(LootProviderBlocks blocksProvider) {
      this.addLootProvider(() -> blocksProvider, LootContextParamSets.f_81421_);
   }

   public void addLootProvider(Supplier<Consumer<BiConsumer<ResourceLocation, LootTable.Builder>>> provider, LootContextParamSet paramSet) {
      this.lootProviders.add(Pair.of(provider, paramSet));
   }

   protected void validate(Map<ResourceLocation, LootTable> map, ValidationContext validationtracker) {
   }

   public void register(DataGenerator gen) {
      gen.m_236039_(true, this);
   }
}
