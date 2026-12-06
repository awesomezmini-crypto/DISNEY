package org.astemir.api.common;

import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.world.entity.Entity;
import org.astemir.api.common.entity.ai.EntityTask;

public class GlobalTaskHandler {
   public static GlobalTaskHandler INSTANCE = new GlobalTaskHandler();
   private CopyOnWriteArrayList<EntityTask> tasks = new CopyOnWriteArrayList();

   public void runTaskLater(Entity entity, Runnable runnable, int time) {
      this.runRepeatTask(entity, runnable, time, 1);
   }

   public void runRepeatTask(Entity entity, final Runnable runnable, int time, final int count) {
      this.tasks.add(new EntityTask(entity, time) {
         int i = 0;

         public void run() {
            if (this.i < count) {
               runnable.run();
               ++this.i;
            } else {
               this.stop();
            }

         }

         public void end() {
            GlobalTaskHandler.this.tasks.remove(this);
         }
      });
   }

   public void update() {
      for(EntityTask task : this.tasks) {
         task.update();
      }

   }

   public static GlobalTaskHandler getInstance() {
      return INSTANCE;
   }
}
