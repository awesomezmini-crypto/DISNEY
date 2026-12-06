package org.astemir.api.common.entity.ai;

import net.minecraft.world.entity.Entity;

public abstract class EntityTask {
   private Entity entity;
   private int delay = 0;
   private int ticksBegin = 0;
   private boolean shouldStopAfterRun = false;
   private boolean cancelled = false;

   public EntityTask(Entity entity, int delay) {
      this.entity = entity;
      this.delay = delay;
      this.ticksBegin = entity.f_19797_;
   }

   public void update() {
      if (this.entity.f_19797_ >= this.ticksBegin + this.delay && !this.cancelled) {
         this.ticksBegin = this.entity.f_19797_;
         this.run();
         if (this.shouldStopAfterRun) {
            this.cancelled = true;
            this.end();
         }
      }

   }

   public void stop() {
      this.cancelled = true;
      this.end();
   }

   public boolean isCancelled() {
      return this.cancelled;
   }

   public void wakeUp() {
      this.cancelled = false;
      this.ticksBegin = this.entity.f_19797_;
   }

   public EntityTask sleep() {
      this.cancelled = true;
      return this;
   }

   public EntityTask shouldStopAfterRun() {
      this.shouldStopAfterRun = true;
      return this;
   }

   public int getDelay() {
      return this.delay;
   }

   public void setDelay(int delay) {
      this.delay = delay;
   }

   public abstract void run();

   public void end() {
   }
}
