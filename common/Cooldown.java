package org.astemir.api.common;

public class Cooldown {
   private int delay;
   private int ticks;
   private boolean canBeUsed = true;

   public Cooldown(int delay) {
      this.delay = delay;
   }

   public void update() {
      if (!this.canBeUsed) {
         if (this.ticks < this.delay) {
            ++this.ticks;
         } else if (this.ticks == this.delay) {
            this.ticks = 0;
            this.canBeUsed = true;
            this.onCanBeUsed();
         }
      }

   }

   public void onCanBeUsed() {
   }

   public int getDelay() {
      return this.delay;
   }

   public int getTicks() {
      return this.ticks;
   }

   public boolean canUse() {
      return this.canBeUsed;
   }

   public void cooldown() {
      this.canBeUsed = false;
   }
}
