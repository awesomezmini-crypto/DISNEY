package org.astemir.api.common.entity.ai.goals;

import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import org.astemir.api.common.entity.ITamable;

public class GoalFollowOwner<T extends Mob & ITamable> extends Goal {
   private final T tamable;
   private LivingEntity owner;
   private final LevelReader level;
   private final double speedModifier;
   private final PathNavigation navigation;
   private int timeToRecalcPath;
   private final float stopDistance;
   private final float startDistance;
   private float oldWaterCost;
   private final boolean canFly;

   public GoalFollowOwner(T p_25294_, double p_25295_, float p_25296_, float p_25297_, boolean p_25298_) {
      this.tamable = p_25294_;
      this.level = p_25294_.f_19853_;
      this.speedModifier = p_25295_;
      this.navigation = p_25294_.m_21573_();
      this.startDistance = p_25296_;
      this.stopDistance = p_25297_;
      this.canFly = p_25298_;
      this.m_7021_(EnumSet.of(Flag.MOVE, Flag.LOOK));
      if (!(p_25294_.m_21573_() instanceof GroundPathNavigation) && !(p_25294_.m_21573_() instanceof FlyingPathNavigation)) {
         throw new IllegalArgumentException("Unsupported mob type for FollowOwnerGoal");
      }
   }

   public boolean m_8036_() {
      LivingEntity livingentity = ((ITamable)this.tamable).getOwner();
      if (livingentity == null) {
         return false;
      } else if (livingentity.m_5833_()) {
         return false;
      } else if (((ITamable)this.tamable).isOrderedToSit()) {
         return false;
      } else if (this.tamable.m_20280_(livingentity) < (double)(this.startDistance * this.startDistance)) {
         return false;
      } else {
         this.owner = livingentity;
         return true;
      }
   }

   public boolean m_8045_() {
      if (this.navigation.m_26571_()) {
         return false;
      } else if (((ITamable)this.tamable).isOrderedToSit()) {
         return false;
      } else {
         return !(this.tamable.m_20280_(this.owner) <= (double)(this.stopDistance * this.stopDistance));
      }
   }

   public void m_8056_() {
      this.timeToRecalcPath = 0;
      this.oldWaterCost = this.tamable.m_21439_(BlockPathTypes.WATER);
      this.tamable.m_21441_(BlockPathTypes.WATER, 0.0F);
   }

   public void m_8041_() {
      this.owner = null;
      this.navigation.m_26573_();
      this.tamable.m_21441_(BlockPathTypes.WATER, this.oldWaterCost);
   }

   public void m_8037_() {
      this.tamable.m_21563_().m_24960_(this.owner, 10.0F, (float)this.tamable.m_8132_());
      if (--this.timeToRecalcPath <= 0) {
         this.timeToRecalcPath = this.m_183277_(10);
         if (!this.tamable.m_21523_() && !this.tamable.m_20159_()) {
            if (this.tamable.m_20280_(this.owner) >= (double)144.0F) {
               this.teleportToOwner();
            } else {
               this.navigation.m_5624_(this.owner, this.speedModifier);
            }
         }
      }

   }

   private void teleportToOwner() {
      BlockPos blockpos = this.owner.m_20183_();

      for(int i = 0; i < 10; ++i) {
         int j = this.randomIntInclusive(-3, 3);
         int k = this.randomIntInclusive(-1, 1);
         int l = this.randomIntInclusive(-3, 3);
         boolean flag = this.maybeTeleportTo(blockpos.m_123341_() + j, blockpos.m_123342_() + k, blockpos.m_123343_() + l);
         if (flag) {
            return;
         }
      }

   }

   private boolean maybeTeleportTo(int p_25304_, int p_25305_, int p_25306_) {
      if (Math.abs((double)p_25304_ - this.owner.m_20185_()) < (double)2.0F && Math.abs((double)p_25306_ - this.owner.m_20189_()) < (double)2.0F) {
         return false;
      } else if (!this.canTeleportTo(new BlockPos(p_25304_, p_25305_, p_25306_))) {
         return false;
      } else {
         this.tamable.m_7678_((double)p_25304_ + (double)0.5F, (double)p_25305_, (double)p_25306_ + (double)0.5F, this.tamable.m_146908_(), this.tamable.m_146909_());
         this.navigation.m_26573_();
         return true;
      }
   }

   private boolean canTeleportTo(BlockPos p_25308_) {
      BlockPathTypes blockpathtypes = WalkNodeEvaluator.m_77604_(this.level, p_25308_.m_122032_());
      if (blockpathtypes != BlockPathTypes.WALKABLE) {
         return false;
      } else {
         BlockState blockstate = this.level.m_8055_(p_25308_.m_7495_());
         if (!this.canFly && blockstate.m_60734_() instanceof LeavesBlock) {
            return false;
         } else {
            BlockPos blockpos = p_25308_.m_121996_(this.tamable.m_20183_());
            return this.level.m_45756_(this.tamable, this.tamable.m_20191_().m_82338_(blockpos));
         }
      }
   }

   private int randomIntInclusive(int p_25301_, int p_25302_) {
      return this.tamable.m_217043_().m_188503_(p_25302_ - p_25301_ + 1) + p_25301_;
   }
}
