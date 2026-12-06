package org.astemir.api.common.state;

import org.astemir.api.common.animation.Animation;

public class Action {
   private int id;
   private String name;
   private int length;
   private boolean canOverrideSelf;
   private Animation animation;

   public Action(int id, String name, int length) {
      this.id = 0;
      this.length = 0;
      this.canOverrideSelf = false;
      this.id = id;
      this.name = name;
      this.length = length;
   }

   public Action(int id, String name, float length) {
      this.id = 0;
      this.length = 0;
      this.canOverrideSelf = false;
      double time = (double)(length * 20.0F);
      int ticks = (int)time;
      this.id = id;
      this.name = name;
      this.length = ticks;
   }

   public Action(int id, String name, Animation animation) {
      this(id, name, animation.getLength());
      this.animation = animation;
   }

   public Action canOverrideSelf() {
      this.canOverrideSelf = true;
      return this;
   }

   public int getId() {
      return this.id;
   }

   public String getName() {
      return this.name;
   }

   public int getLength() {
      return this.length;
   }

   public boolean isCanOverrideSelf() {
      return this.canOverrideSelf;
   }

   public Animation getAnimation() {
      return this.animation;
   }

   public String toString() {
      StringBuilder builder = new StringBuilder();
      builder = builder.append("[").append(this.name).append(" ").append(this.id).append("]");
      return builder.toString();
   }
}
