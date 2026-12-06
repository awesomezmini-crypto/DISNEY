package org.astemir.api.common.animation;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import org.astemir.api.network.messages.ClientMessageAnimation;

public class AnimationFactory {
   private ConcurrentHashMap<Animation, Integer> animationTicks = new ConcurrentHashMap();
   private AnimationList animationList = new AnimationList(new Animation[0]);
   private IAnimated animated;

   public AnimationFactory(IAnimated animated, AnimationList animations) {
      this.animated = animated;
      this.animationList = animations;
   }

   public void play(Animation animation) {
      if (!this.isPlaying(animation)) {
         for(Animation playingAnimation : this.getPlayingAnimations()) {
            if (playingAnimation.getLayer() == animation.getLayer()) {
               this.stop(playingAnimation);
            }
         }

         this.sendAnimation(animation, 0);
      }

   }

   public void sendAnimation(Animation animation, int tick) {
      AnimationHandler.INSTANCE.sendAnimationMessage(this, animation, new HolderKey(this.animated), ClientMessageAnimation.Action.START, tick);
   }

   public void syncClient() {
      AnimationHandler.INSTANCE.sendClientSyncMessage(this, new HolderKey(this.animated));
   }

   public void stop(Animation animation) {
      if (this.isPlaying(animation)) {
         AnimationHandler.INSTANCE.sendAnimationMessage(this, animation, new HolderKey(this.animated), ClientMessageAnimation.Action.STOP, 0);
      }

   }

   public void stopAll() {
      for(Animation playingAnimation : this.getPlayingAnimations()) {
         this.stop(playingAnimation);
      }

   }

   /** @deprecated */
   @Deprecated
   public void addAnimation(Animation animation) {
      if (!this.animationTicks.contains(animation)) {
         this.animationTicks.put(animation, 0);
      }

   }

   /** @deprecated */
   @Deprecated
   public void setAnimation(Animation animation, int tick) {
      if (!this.animationTicks.contains(animation)) {
         this.animationTicks.put(animation, tick);
      }

   }

   public int getAnimationTick(Animation animation) {
      return this.isPlaying(animation) ? (Integer)this.animationTicks.get(animation) : 0;
   }

   public boolean isPlayingLayer(Animation animation) {
      for(Animation anim : this.animationTicks.keySet()) {
         if (!anim.getName().equals(animation.getName()) && anim.getLayer() == animation.getLayer()) {
            return true;
         }
      }

      return false;
   }

   public boolean isPlaying(Animation animation) {
      for(Animation anim : this.animationTicks.keySet()) {
         if (anim.getName().equals(animation.getName())) {
            return true;
         }
      }

      return false;
   }

   public boolean isPlaying(Animation... animations) {
      for(Animation animation : animations) {
         if (this.isPlaying(animation)) {
            return true;
         }
      }

      return false;
   }

   public void updateAnimations() {
      AnimationHandler.INSTANCE.updateAnimations(this);
   }

   /** @deprecated */
   @Deprecated
   public void removeAnimation(Animation animation) {
      this.animationTicks.remove(animation);
   }

   public IAnimated getAnimated() {
      return this.animated;
   }

   public AnimationList getAnimationList() {
      return this.animationList;
   }

   public ConcurrentHashMap<Animation, Integer> getAnimationTicks() {
      return this.animationTicks;
   }

   public List<Animation> getPlayingAnimations() {
      List<Animation> res = new ArrayList();

      for(Animation animation : this.animationTicks.keySet()) {
         res.add(animation);
      }

      res.sort(Comparator.comparing(Animation::getPriority));
      return res;
   }
}
