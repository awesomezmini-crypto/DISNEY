package org.astemir.api.utils;

import java.awt.Color;
import java.util.function.Supplier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.ForgeSpawnEggItem;

public class ItemUtils {
   public static boolean isFood(ItemStack itemStack) {
      return itemStack.m_41720_().m_41472_();
   }

   public static boolean isMeat(LivingEntity consumer, ItemStack itemStack) {
      return itemStack.m_41720_().m_41472_() ? itemStack.m_41720_().getFoodProperties(itemStack, consumer).m_38746_() : false;
   }

   public static <T extends EntityType<? extends Mob>> ForgeSpawnEggItem spawnEgg(Supplier<T> type, Color backgroundColor, Color highlightColor, Item.Properties properties) {
      return new ForgeSpawnEggItem(type, backgroundColor.hashCode(), highlightColor.hashCode(), properties);
   }
}
