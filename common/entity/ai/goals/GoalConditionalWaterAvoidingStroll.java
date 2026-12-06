package org.astemir.api.common.entity.ai.goals;

import java.util.function.BooleanSupplier;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;

public class GoalConditionalWaterAvoidingStroll extends WaterAvoidingRandomStrollGoal {
   private BooleanSupplier condition;

   public GoalConditionalWaterAvoidingStroll(PathfinderMob p_25987_, double p_25988_, BooleanSupplier condition) {
      super(p_25987_, p_25988_);
      this.condition = condition;
   }

   public GoalConditionalWaterAvoidingStroll(PathfinderMob p_25990_, double p_25991_, float p_25992_, BooleanSupplier condition) {
      super(p_25990_, p_25991_, p_25992_);
      this.condition = condition;
   }

   public boolean m_8036_() {
      return super.m_8036_() && this.condition.getAsBoolean();
   }

   public boolean m_8045_() {
      return super.m_8045_() && this.condition.getAsBoolean();
   }
}
