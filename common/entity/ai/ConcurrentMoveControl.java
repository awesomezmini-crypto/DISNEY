package org.astemir.api.common.entity.ai;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.phys.Vec3;

public class ConcurrentMoveControl extends MoveControl {
   private ConcurrentMoveTask moveTask;

   public ConcurrentMoveControl(Mob p_24983_) {
      super(p_24983_);
   }

   public void m_6849_(double x, double y, double z, double speedModifier) {
      if (this.moveTask == null) {
         super.m_6849_(x, y, z, speedModifier);
      } else {
         super.m_6849_(this.moveTask.getPosition().f_82479_, this.moveTask.getPosition().f_82480_, this.moveTask.getPosition().f_82481_, this.moveTask.getSpeed());
      }

   }

   public void setWantedPositionConcurrent(double x, double y, double z, double speedModifier) {
      this.moveTask = new ConcurrentMoveTask(new Vec3(x, y, z), speedModifier);
   }

   public void m_8126_() {
      super.m_8126_();
      if (this.moveTask != null && this.f_24974_.m_20182_().m_82554_(this.moveTask.position) < (double)0.1F) {
         this.moveTask = null;
      }

   }

   private class ConcurrentMoveTask {
      private Vec3 position;
      private double speed;

      public ConcurrentMoveTask(Vec3 position, double speed) {
         this.position = position;
         this.speed = speed;
      }

      public Vec3 getPosition() {
         return this.position;
      }

      public double getSpeed() {
         return this.speed;
      }
   }
}
