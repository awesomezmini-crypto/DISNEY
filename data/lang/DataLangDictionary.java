package org.astemir.api.data.lang;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.block.Block;

public class DataLangDictionary {
   private Map<String, String> translations = new HashMap();

   public Map<String, String> getTranslations() {
      return this.translations;
   }

   public void addBlock(Supplier<? extends Block> key, String name) {
      this.add((Block)key.get(), name);
   }

   public void add(Block key, String name) {
      this.add(key.m_7705_(), name);
   }

   public void addItem(Supplier<? extends Item> key, String name) {
      this.add((Item)key.get(), name);
   }

   public void add(Item key, String name) {
      this.add(key.m_5524_(), name);
   }

   public void addItemStack(Supplier<ItemStack> key, String name) {
      this.add((ItemStack)key.get(), name);
   }

   public void add(ItemStack key, String name) {
      this.add(key.m_41778_(), name);
   }

   public void addEnchantment(Supplier<? extends Enchantment> key, String name) {
      this.add((Enchantment)key.get(), name);
   }

   public void add(Enchantment key, String name) {
      this.add(key.m_44704_(), name);
   }

   public void addEffect(Supplier<? extends MobEffect> key, String name) {
      this.add((MobEffect)key.get(), name);
   }

   public void add(MobEffect key, String name) {
      this.add(key.m_19481_(), name);
   }

   public void addEntityType(Supplier<? extends EntityType<?>> key, String name) {
      this.add((EntityType)key.get(), name);
   }

   public void add(EntityType<?> key, String name) {
      this.add(key.m_20675_(), name);
   }

   public void add(String key, String value) {
      if (this.translations.put(key, value) != null) {
         throw new IllegalStateException("Duplicate translation key " + key);
      }
   }
}
