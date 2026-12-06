package org.astemir.api.common.animation;

import java.util.HashSet;
import java.util.Set;

public class AnimationList {
   private Set<Animation> animations = new HashSet();

   public AnimationList(Animation... animationList) {
      for(int i = 0; i < animationList.length; ++i) {
         Animation animation = animationList[i];
         animation.setUniqueId(i);
         this.animations.add(animation);
      }

   }

   public void addAnimation(Animation animation) {
      animation.setUniqueId(this.animations.size());
      this.animations.add(animation);
   }

   public Animation getAnimation(String name) {
      for(Animation animation : this.animations) {
         if (animation.getName().equals(name)) {
            return animation;
         }
      }

      return null;
   }

   public Animation getAnimation(int id) {
      for(Animation animation : this.animations) {
         if (animation.getUniqueId() == id) {
            return animation;
         }
      }

      return null;
   }

   public Set<Animation> getAnimations() {
      return this.animations;
   }
}
