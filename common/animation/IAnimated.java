package org.astemir.api.common.animation;

public interface IAnimated {
   long getTicks();

   void onAnimationTick(Animation var1, int var2);

   void onAnimationEnd(Animation var1);

   void onAnimationStart(Animation var1);

   AnimationFactory getAnimationFactory();
}
