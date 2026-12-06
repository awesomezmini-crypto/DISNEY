package org.astemir.api.common.entity.ai.goals;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.trading.Merchant;

public class GoalLookAtTradingPlayer<T extends Mob & Merchant> extends LookAtPlayerGoal {
   private final T mob;

   public GoalLookAtTradingPlayer(T p_25538_) {
      super(p_25538_, Player.class, 8.0F);
      this.mob = p_25538_;
   }

   public boolean m_8036_() {
      if (this.mob.m_5448_() != null) {
         return false;
      } else if (((Merchant)this.mob).m_7962_() != null) {
         this.f_25513_ = ((Merchant)this.mob).m_7962_();
         return true;
      } else {
         return false;
      }
   }
}
