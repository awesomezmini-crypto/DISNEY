package org.astemir.api.common.entity.ai.goals;

import java.util.EnumSet;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import org.astemir.api.common.entity.ITamable;

public class GoalOwnerHurtTarget<T extends Mob & ITamable> extends TargetGoal {
   private final T tameAnimal;
   private LivingEntity ownerLastHurt;
   private int timestamp;

   public GoalOwnerHurtTarget(T p_26114_) {
      super(p_26114_, false);
      this.tameAnimal = p_26114_;
      this.m_7021_(EnumSet.of(Flag.TARGET));
   }

   public boolean m_8036_() {
      if (((ITamable)this.tameAnimal).isTamed() && !((ITamable)this.tameAnimal).isOrderedToSit()) {
         LivingEntity livingentity = ((ITamable)this.tameAnimal).getOwner();
         if (livingentity == null) {
            return false;
         } else {
            this.ownerLastHurt = livingentity.m_21214_();
            int i = livingentity.m_21215_();
            return i != this.timestamp && this.m_26150_(this.ownerLastHurt, TargetingConditions.f_26872_) && ((ITamable)this.tameAnimal).canAttackTarget(this.ownerLastHurt, livingentity);
         }
      } else {
         return false;
      }
   }

   public void m_8056_() {
      this.f_26135_.m_6710_(this.ownerLastHurt);
      LivingEntity livingentity = ((ITamable)this.tameAnimal).getOwner();
      if (livingentity != null) {
         this.timestamp = livingentity.m_21215_();
      }

      super.m_8056_();
   }
}
