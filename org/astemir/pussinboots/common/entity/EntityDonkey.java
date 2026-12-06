package org.astemir.pussinboots.common.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.astemir.api.common.animation.Animation;
import org.astemir.api.common.animation.AnimationFactory;
import org.astemir.api.common.animation.AnimationList;
import org.astemir.api.common.animation.Animation.Loop;
import org.astemir.api.common.entity.SAEntityCreature;
import org.astemir.api.common.state.Action;
import org.astemir.api.common.state.ActionController;
import org.astemir.api.network.PacketArgument;
import org.astemir.api.utils.EntityUtils;

public class EntityDonkey extends SAEntityCreature {
   public static Animation ANIMATION_IDLE = (new Animation("animation.model.idle", 2.08F)).loop().layer(0).smoothness(2.0F);
   public static Animation ANIMATION_RUN = (new Animation("animation.model.run", 0.52F)).loop().layer(0).smoothness(2.0F);
   public static Animation ANIMATION_RUN_BALL = (new Animation("animation.model.run_ball", 0.52F)).layer(0).loop().smoothness(2.0F);
   public static Animation ANIMATION_WALK = (new Animation("animation.model.walk", 1.52F)).layer(0).layer(0).loop().smoothness(2.0F);
   public static Animation ANIMATION_SIT_IDLE = (new Animation("animation.model.sit_idle", 2.08F)).loop().smoothness(1.0F);
   public static Animation ANIMATION_JUMP = (new Animation("animation.model.jump", 0.64F)).loop().smoothness(1.0F);
   public static Animation ANIMATION_SMILE;
   public static Animation ANIMATION_SIT;
   public static Animation ANIMATION_SIT_PLAY;
   public static Animation ANIMATION_SPEAK;
   public AnimationFactory animationFactory;

   protected EntityDonkey(EntityType<? extends PathfinderMob> pEntityType, Level pLevel) {
      super(pEntityType, pLevel);
      this.animationFactory = new AnimationFactory(this, new AnimationList(new Animation[]{ANIMATION_IDLE, ANIMATION_RUN, ANIMATION_RUN_BALL, ANIMATION_WALK, ANIMATION_SIT_IDLE, ANIMATION_JUMP, ANIMATION_SMILE, ANIMATION_SIT, ANIMATION_SIT_PLAY, ANIMATION_SPEAK}));
   }

   protected void m_8099_() {
      super.m_8099_();
      this.f_21345_.m_25352_(3, new WaterAvoidingRandomStrollGoal(this, (double)0.6F));
      this.f_21345_.m_25352_(7, new LookAtPlayerGoal(this, Player.class, 6.0F));
      this.f_21345_.m_25352_(8, new RandomLookAroundGoal(this));
   }

   public void m_8107_() {
      super.m_8107_();
      if (EntityUtils.isMoving(this, -0.1F, 0.1F)) {
         this.animationFactory.play(ANIMATION_WALK);
      } else if (this.f_19797_ % 100 > 50) {
         this.animationFactory.stop(ANIMATION_SIT);
         this.animationFactory.play(ANIMATION_IDLE);
      } else {
         this.animationFactory.play(ANIMATION_SIT);
      }

   }

   public void onAnimationTick(Animation animation, int tick) {
   }

   public void onAnimationEnd(Animation animation) {
   }

   public void onAnimationStart(Animation animation) {
   }

   public void onHandleServerEvent(int event, PacketArgument[] arguments) {
   }

   public void onHandleClientEvent(int event, PacketArgument[] arguments) {
   }

   public void onActionBegin(ActionController controller, Action state) {
   }

   public void onActionEnd(ActionController controller, Action state) {
   }

   public void onActionTick(ActionController controller, Action state, int ticks) {
   }

   public AnimationFactory getAnimationFactory() {
      return this.animationFactory;
   }

   static {
      ANIMATION_SMILE = (new Animation("animation.model.smile", 5.2F)).loop(Loop.HOLD_ON_LAST_FRAME).smoothness(1.0F);
      ANIMATION_SIT = (new Animation("animation.model.sit", 1.04F)).loop(Loop.HOLD_ON_LAST_FRAME).smoothness(1.0F);
      ANIMATION_SIT_PLAY = (new Animation("animation.model.sit_play", 2.08F)).loop().smoothness(1.0F);
      ANIMATION_SPEAK = (new Animation("animation.model.speak", 2.36F)).loop().smoothness(1.0F);
   }
}
