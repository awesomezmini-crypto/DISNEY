package org.astemir.api.utils;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.trading.Merchant;
import net.minecraft.world.item.trading.MerchantOffers;
import org.astemir.api.common.entity.ai.goals.GoalLookAtTradingPlayer;
import org.astemir.api.common.entity.ai.goals.GoalTradeWithPlayer;

public class TradeUtils {
   public static <T extends Mob & Merchant & ISpecialTrader> void loadOffers(T mob, CompoundTag tag) {
      if (tag.m_128425_("Offers", 10)) {
         ((ISpecialTrader)mob).setOffers(new MerchantOffers(tag.m_128469_("Offers")));
      }

   }

   public static <T extends Mob & Merchant & ISpecialTrader> void saveOffers(T mob, CompoundTag tag) {
      MerchantOffers offers = ((Merchant)mob).m_6616_();
      if (!offers.isEmpty()) {
         tag.m_128365_("Offers", offers.m_45388_());
      }

   }

   public static <T extends Mob & Merchant & ISpecialTrader> void addDefaultTraderGoals(T mob) {
      mob.f_21345_.m_25352_(1, new GoalTradeWithPlayer(mob));
      mob.f_21345_.m_25352_(1, new GoalLookAtTradingPlayer(mob));
   }

   public static <T extends Mob & Merchant & ISpecialTrader> InteractionResult interactWithTrader(T mob, Player player) {
      if (((Merchant)mob).m_7962_() == null) {
         if (((Merchant)mob).m_6616_().isEmpty()) {
            return InteractionResult.m_19078_(mob.f_19853_.f_46443_);
         }

         if (!mob.f_19853_.f_46443_) {
            startTrading(mob, player);
            return InteractionResult.m_19078_(mob.f_19853_.f_46443_);
         }
      }

      return InteractionResult.FAIL;
   }

   public static <T extends Mob & Merchant & ISpecialTrader> void startTrading(T mob, Player player) {
      setTradingPlayer(mob, player);
      ((Merchant)mob).m_45301_(player, mob.m_5446_(), 1);
   }

   public static <T extends Mob & Merchant & ISpecialTrader> void setTradingPlayer(T mob, Player player) {
      boolean flag = ((Merchant)mob).m_7962_() != null && player == null;
      ((ISpecialTrader)mob).setSpecialTradingPlayer(player);
      if (flag) {
         stopTrading(mob);
      }

   }

   public static <T extends Mob & Merchant & ISpecialTrader> void stopTrading(T mob) {
      ((Merchant)mob).m_7189_((Player)null);
   }

   public interface ISpecialTrader {
      /** @deprecated */
      @Deprecated
      void setSpecialTradingPlayer(Player var1);

      /** @deprecated */
      @Deprecated
      void setOffers(MerchantOffers var1);
   }
}
