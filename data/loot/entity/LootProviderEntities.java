package org.astemir.api.data.loot.entity;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.data.loot.EntityLoot;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.registries.DeferredRegister;
import org.astemir.api.data.loot.ILootProvider;

public class LootProviderEntities extends EntityLoot implements ILootProvider<EntityType<?>> {
   private List<MobDrop> mobDrops = new ArrayList();
   private DeferredRegister<EntityType<?>> registry;

   public LootProviderEntities(DeferredRegister<EntityType<?>> registry) {
      this.registry = registry;
   }

   public void addDrop(MobDrop drop) {
      this.mobDrops.add(drop);
   }

   public void addLoot() {
      for(MobDrop mobDrop : this.mobDrops) {
         this.m_124371_(mobDrop.getType(), mobDrop.build(this));
      }

   }

   protected void addTables() {
      this.addLoot();
   }

   protected Iterable<EntityType<?>> getKnownEntities() {
      return this.getKnown();
   }

   public DeferredRegister<EntityType<?>> getRegistry() {
      return this.registry;
   }
}
