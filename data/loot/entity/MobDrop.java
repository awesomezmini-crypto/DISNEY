package org.astemir.api.data.loot.entity;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.EntityPredicate.Builder;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.LootContext.EntityTarget;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.LootPoolSingletonContainer;
import net.minecraft.world.level.storage.loot.functions.LootingEnchantFunction;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.functions.SmeltItemFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemEntityPropertyCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemKilledByPlayerCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
import org.astemir.api.data.loot.ItemDrop;

public class MobDrop {
   protected static final EntityPredicate.Builder ENTITY_ON_FIRE = Builder.m_36633_().m_36642_(net.minecraft.advancements.critereon.EntityFlagsPredicate.Builder.m_33713_().m_33714_(true).m_33716_());
   private List<ItemDrop<MobDropParameters>> items = new ArrayList();
   private EntityType<?> type;

   public MobDrop(EntityType<?> type) {
      this.type = type;
   }

   public MobDrop addDrop(ItemDrop drop) {
      this.items.add(drop);
      return this;
   }

   public LootTable.Builder build(LootProviderEntities lootProviderEntities) {
      LootTable.Builder builder = LootTable.m_79147_();

      for(ItemDrop item : this.items) {
         builder = builder.m_79161_(this.buildDrop(item));
      }

      return builder;
   }

   public static ItemDrop itemDrop(Item item) {
      ItemDrop drop = new ItemDrop(item);
      return drop;
   }

   public static ItemDrop itemDrop(Item item, int min, int max) {
      ItemDrop drop = new ItemDrop(item);
      drop.count(min, max);
      return drop;
   }

   public LootPool.Builder buildDrop(ItemDrop<MobDropParameters> drop) {
      LootPool.Builder itemPoolBuilder = LootPool.m_79043_().m_165133_(ConstantValue.m_165692_(1.0F));
      LootPoolSingletonContainer.Builder itemContainerBuilder = LootItem.m_79579_(drop.getItem());
      itemContainerBuilder = itemContainerBuilder.m_79078_(SetItemCountFunction.m_165412_(UniformGenerator.m_165780_((float)drop.getCount().m_142739_(), (float)drop.getCount().m_142737_())));
      if (drop.getParameters() != null) {
         if (((MobDropParameters)drop.getParameters()).isCanBeCooked()) {
            itemContainerBuilder = itemContainerBuilder.m_79078_(SmeltItemFunction.m_81271_().m_79080_(LootItemEntityPropertyCondition.m_81864_(EntityTarget.THIS, ENTITY_ON_FIRE)));
         }

         if (((MobDropParameters)drop.getParameters()).getLooting() != null) {
            itemContainerBuilder = itemContainerBuilder.m_79078_(LootingEnchantFunction.m_165229_(UniformGenerator.m_165780_((float)((MobDropParameters)drop.getParameters()).getLooting().m_142739_(), (float)((MobDropParameters)drop.getParameters()).getLooting().m_142737_())).m_79080_(LootItemKilledByPlayerCondition.m_81901_()));
         }
      }

      itemPoolBuilder = itemPoolBuilder.m_79076_(itemContainerBuilder);
      if (drop.getParameters() != null && ((MobDropParameters)drop.getParameters()).getNeedToBeKilledBy() != null) {
         itemPoolBuilder = itemPoolBuilder.m_79080_(LootItemEntityPropertyCondition.m_81864_(EntityTarget.KILLER, Builder.m_36633_().m_36636_(((MobDropParameters)drop.getParameters()).getNeedToBeKilledBy())));
      }

      if (drop.getChance() != 1.0F) {
         itemPoolBuilder = itemPoolBuilder.m_79080_(LootItemRandomChanceCondition.m_81927_(drop.getChance()));
      }

      return itemPoolBuilder;
   }

   public EntityType<?> getType() {
      return this.type;
   }

   public List<ItemDrop<MobDropParameters>> getItems() {
      return this.items;
   }
}
