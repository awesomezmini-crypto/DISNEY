package org.astemir.api.common.entity.ai;

import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.world.entity.Entity;

public class EntityTaskHandler {
   private ConcurrentHashMap<String, EntityTask> tasks = new ConcurrentHashMap();
   private Entity entity;

   public EntityTaskHandler(Entity entity) {
      this.entity = entity;
   }

   public void update() {
      for(EntityTask task : this.tasks.values()) {
         task.update();
      }

   }

   public void stop(String taskName) {
      ((EntityTask)this.tasks.get(taskName)).stop();
   }

   public void stopAll() {
      this.tasks.forEach((name, task) -> task.stop());
   }

   public EntityTask runRepeatingTask(final String taskName, final Runnable runnable, int delay, final boolean removeOnStop) {
      return !this.tasks.containsKey(taskName) ? (EntityTask)this.tasks.put(taskName, new EntityTask(this.entity, delay) {
         public void run() {
            runnable.run();
         }

         public void end() {
            if (removeOnStop) {
               EntityTaskHandler.this.tasks.remove(taskName);
            }

         }
      }) : (EntityTask)this.tasks.get(taskName);
   }

   public EntityTask runRepeatingTask(String taskName, Runnable runnable, int delay) {
      return this.runRepeatingTask(taskName, runnable, delay, false);
   }

   public EntityTask runDelayedTask(String taskName, Runnable runnable, int delay) {
      return this.runRepeatingTask(taskName, runnable, delay, true).shouldStopAfterRun();
   }
}
