package org.astemir.api.common.entity.ai.goals;

import java.util.function.BooleanSupplier;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;

public class GoalConditionalMeleeAttack extends MeleeAttackGoal {
   private BooleanSupplier condition;

   public GoalConditionalMeleeAttack(PathfinderMob p_25552_, double p_25553_, boolean p_25554_, BooleanSupplier predicate) {
      super(p_25552_, p_25553_, p_25554_);
      this.condition = predicate;
   }

   public boolean m_8036_() {
      return super.m_8036_() && this.condition.getAsBoolean();
   }

   public boolean m_8045_() {
      return super.m_8045_() && this.condition.getAsBoolean();
   }
}
