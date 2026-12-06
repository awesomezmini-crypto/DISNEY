package org.astemir.api.utils;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class PlayerUtils {
   public static boolean isEquipped(Entity entity, Item item, EquipmentSlot slot) {
      if (entity instanceof Player player) {
         return player.m_6844_(slot).m_150930_(item);
      } else {
         return false;
      }
   }

   public static void cooldownItem(Entity entity, Item item, int time) {
      if (entity instanceof Player player) {
         player.m_36335_().m_41524_(item, time);
      }

   }

   public static boolean isOnCooldown(Entity entity, Item item) {
      if (entity instanceof Player player) {
         return player.m_36335_().m_41519_(item);
      } else {
         return false;
      }
   }

   public static ItemStack getRandomItem(Player player, int maxAttempts) {
      ItemStack random = ItemStack.f_41583_;

      for(int i = 0; random.m_41619_() && i < maxAttempts; ++i) {
         random = player.m_150109_().m_8020_(RandomUtils.randomInt(player.m_150109_().f_35974_.size()));
      }

      return random;
   }
}
