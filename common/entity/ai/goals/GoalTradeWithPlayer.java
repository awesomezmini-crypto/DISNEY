package org.astemir.api.common.entity.ai.goals;

import java.util.EnumSet;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.trading.Merchant;

public class GoalTradeWithPlayer<T extends Mob & Merchant> extends Goal {
   private final T mob;

   public GoalTradeWithPlayer(T p_25958_) {
      this.mob = p_25958_;
      this.m_7021_(EnumSet.of(Flag.JUMP, Flag.MOVE));
   }

   public boolean m_8036_() {
      if (!this.mob.m_6084_()) {
         return false;
      } else if (this.mob.m_20069_()) {
         return false;
      } else if (!this.mob.m_20096_()) {
         return false;
      } else if (this.mob.f_19864_) {
         return false;
      } else if (this.mob.m_5448_() != null) {
         return false;
      } else {
         Player player = ((Merchant)this.mob).m_7962_();
         if (player == null) {
            return false;
         } else if (this.mob.m_20280_(player) > (double)16.0F) {
            return false;
         } else {
            return player.f_36096_ != null;
         }
      }
   }

   public void m_8056_() {
      this.mob.m_21573_().m_26573_();
   }

   public void m_8041_() {
      ((Merchant)this.mob).m_7189_((Player)null);
   }
}
