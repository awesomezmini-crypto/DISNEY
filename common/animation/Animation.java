package org.astemir.api.common.animation;

public class Animation {
   private String name;
   private int uniqueId = 0;
   private float length = 0.0F;
   private Loop loop;
   private int priority;
   private int layer;
   private float speed;
   private float smoothness;
   private boolean walkAnimation;

   public Animation(String name, float length) {
      this.loop = Animation.Loop.FALSE;
      this.priority = 0;
      this.layer = 0;
      this.speed = 1.0F;
      this.smoothness = 2.0F;
      this.walkAnimation = false;
      this.name = name;
      this.length = length;
   }

   public Animation priority(int priority) {
      this.priority = priority;
      return this;
   }

   public Animation layer(int layer) {
      this.layer = layer;
      return this;
   }

   public Animation smoothness(float smoothness) {
      this.smoothness = smoothness;
      return this;
   }

   public Animation speed(float speed) {
      this.speed = speed;
      return this;
   }

   public Animation loop(Loop loop) {
      this.loop = loop;
      return this;
   }

   public Animation loop() {
      this.loop = Animation.Loop.TRUE;
      return this;
   }

   public Animation walkAnimation() {
      this.walkAnimation = true;
      return this;
   }

   public boolean isWalkAnimation() {
      return this.walkAnimation;
   }

   public int getLayer() {
      return this.layer;
   }

   public void setUniqueId(int id) {
      this.uniqueId = id;
   }

   public String getName() {
      return this.name;
   }

   public float getSpeed() {
      return this.speed;
   }

   public float getLength() {
      return this.length;
   }

   public Loop getLoop() {
      return this.loop;
   }

   public int getPriority() {
      return this.priority;
   }

   public float getSmoothness() {
      return this.smoothness;
   }

   public int getUniqueId() {
      return this.uniqueId;
   }

   public static enum Loop {
      FALSE,
      TRUE,
      HOLD_ON_LAST_FRAME;

      public static Loop parse(String text) {
         return valueOf(text.toUpperCase());
      }

      // $FF: synthetic method
      private static Loop[] $values() {
         return new Loop[]{FALSE, TRUE, HOLD_ON_LAST_FRAME};
      }
   }
}
