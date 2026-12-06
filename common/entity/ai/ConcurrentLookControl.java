package org.astemir.api.common.entity.ai;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.control.LookControl;
import net.minecraft.world.phys.Vec3;
import org.astemir.api.math.Vector3;

public class ConcurrentLookControl extends LookControl {
   private ConcurrentLookTask lookTask;

   public ConcurrentLookControl(Mob p_24983_) {
      super(p_24983_);
   }

   public void m_24950_(double x, double y, double z, float yMaxRotSpeed, float xMaxRotAngle) {
      if (this.lookTask == null) {
         super.m_24950_(x, y, z, yMaxRotSpeed, xMaxRotAngle);
      }

   }

   public void setLookAtConcurrent(double x, double y, double z, float yMaxRotSpeed, float xMaxRotAngle, int cooldown) {
      this.lookTask = new ConcurrentLookTask(new Vec3(x, y, z), yMaxRotSpeed, xMaxRotAngle, cooldown);
      super.m_24950_(this.lookTask.getPosition().f_82479_, this.lookTask.getPosition().f_82480_, this.lookTask.getPosition().f_82481_, this.lookTask.getyMaxRotSpeed(), this.lookTask.getxMaxRotAngle());
      this.f_186068_ = this.lookTask.getCooldown();
   }

   public void setLookAtConcurrent(double x, double y, double z, int cooldown) {
      this.lookTask = new ConcurrentLookTask(new Vec3(x, y, z), this.f_24938_, this.f_24939_, cooldown);
      super.m_24950_(this.lookTask.getPosition().f_82479_, this.lookTask.getPosition().f_82480_, this.lookTask.getPosition().f_82481_, (float)this.f_24937_.m_21529_(), (float)this.f_24937_.m_8132_());
      this.f_186068_ = this.lookTask.getCooldown();
   }

   public void setLookAtConcurrent(Entity p_148052_, int cooldown) {
      this.setLookAtConcurrent(p_148052_.m_20185_(), getWantedY(p_148052_), p_148052_.m_20189_(), cooldown);
   }

   public void m_8128_() {
      if (this.lookTask != null) {
         Vector3 concurrentDirection = Vector3.from((float)this.f_24937_.m_20185_(), (float)this.f_24937_.m_20188_(), (float)this.f_24937_.m_20189_()).direction(Vector3.from(this.lookTask.position));
         Vector3 wantedDirection = Vector3.fromYawPitch(this.f_24937_.f_20885_, this.f_24937_.m_146909_());
         if (concurrentDirection.distanceTo(wantedDirection) < 0.1F) {
            this.lookTask = null;
         }
      }

      super.m_8128_();
   }

   private static double getWantedY(Entity p_24967_) {
      return p_24967_ instanceof LivingEntity ? p_24967_.m_20188_() : (p_24967_.m_20191_().f_82289_ + p_24967_.m_20191_().f_82292_) / (double)2.0F;
   }

   private class ConcurrentLookTask {
      private Vec3 position;
      private float yMaxRotSpeed;
      private float xMaxRotAngle;
      private int cooldown = 2;

      public ConcurrentLookTask(Vec3 position, float yMaxRotSpeed, float xMaxRotAngle) {
         this.position = position;
         this.yMaxRotSpeed = yMaxRotSpeed;
         this.xMaxRotAngle = xMaxRotAngle;
      }

      public ConcurrentLookTask(Vec3 position, float yMaxRotSpeed, float xMaxRotAngle, int cooldown) {
         this.position = position;
         this.yMaxRotSpeed = yMaxRotSpeed;
         this.xMaxRotAngle = xMaxRotAngle;
         this.cooldown = cooldown;
      }

      public int getCooldown() {
         return this.cooldown;
      }

      public Vec3 getPosition() {
         return this.position;
      }

      public float getyMaxRotSpeed() {
         return this.yMaxRotSpeed;
      }

      public float getxMaxRotAngle() {
         return this.xMaxRotAngle;
      }
   }
}
