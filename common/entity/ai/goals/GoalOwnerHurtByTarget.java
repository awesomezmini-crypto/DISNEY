package org.astemir.api.common.entity.ai.goals;

import java.util.EnumSet;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import org.astemir.api.common.entity.ITamable;

public class GoalOwnerHurtByTarget<T extends Mob & ITamable> extends TargetGoal {
   private final T tameAnimal;
   private LivingEntity ownerLastHurtBy;
   private int timestamp;

   public GoalOwnerHurtByTarget(T p_26107_) {
      super(p_26107_, false);
      this.tameAnimal = p_26107_;
      this.m_7021_(EnumSet.of(Flag.TARGET));
   }

   public boolean m_8036_() {
      if (((ITamable)this.tameAnimal).isTamed() && !((ITamable)this.tameAnimal).isOrderedToSit()) {
         LivingEntity livingentity = ((ITamable)this.tameAnimal).getOwner();
         if (livingentity == null) {
            return false;
         } else {
            this.ownerLastHurtBy = livingentity.m_21188_();
            int i = livingentity.m_21213_();
            return i != this.timestamp && this.m_26150_(this.ownerLastHurtBy, TargetingConditions.f_26872_) && ((ITamable)this.tameAnimal).canAttackTarget(this.ownerLastHurtBy, livingentity);
         }
      } else {
         return false;
      }
   }

   public void m_8056_() {
      this.f_26135_.m_6710_(this.ownerLastHurtBy);
      LivingEntity livingentity = ((ITamable)this.tameAnimal).getOwner();
      if (livingentity != null) {
         this.timestamp = livingentity.m_21213_();
      }

      super.m_8056_();
   }
}
