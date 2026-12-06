package org.astemir.example.common.entity;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.astemir.api.common.animation.Animation;
import org.astemir.api.common.animation.AnimationFactory;
import org.astemir.api.common.animation.AnimationList;
import org.astemir.api.common.animation.IAnimated;
import org.astemir.api.common.animation.ISARendered;
import org.astemir.api.common.entity.SAEntityMonster;
import org.astemir.api.common.state.Action;
import org.astemir.api.common.state.ActionController;
import org.astemir.api.network.PacketArgument;
import org.astemir.api.utils.EntityUtils;
import org.astemir.api.utils.RandomUtils;

public class EntityExampleMinotaur extends SAEntityMonster implements IAnimated, ISARendered {
   public static Animation ANIMATION_IDLE = (new Animation("animation.model.idle", 2.4F)).loop().layer(0).smoothness(4.0F);
   public static Animation ANIMATION_WALK = (new Animation("animation.model.walk", 2.08F)).loop().layer(0).smoothness(4.0F);
   public static Animation ANIMATION_RUN = (new Animation("animation.model.run1", 0.64F)).loop().layer(0).smoothness(4.0F);
   public static Animation ANIMATION_ATTACK = (new Animation("animation.model.attack1", 0.72F)).priority(1).layer(1);
   public static Animation ANIMATION_ATTACK_2 = (new Animation("animation.model.attack2", 0.8F)).priority(1).layer(1);
   public static Animation ANIMATION_ATTACK_3 = (new Animation("animation.model.attack3", 0.92F)).priority(1).layer(1);
   public static Animation ANIMATION_FURY = (new Animation("animation.model.fury", 3.68F)).priority(1).layer(1);
   public static Animation ANIMATION_START_1 = (new Animation("animation.model.start1", 1.52F)).priority(1).layer(1);
   public static Animation ANIMATION_START_2 = (new Animation("animation.model.start2", 1.08F)).priority(1).layer(1);
   public AnimationFactory animationFactory;
   public ActionController controller;
   public static final Action ACTION_FURY = new Action(0, "fury", 3.68F);
   public static final Action ACTION_START_2 = new Action(1, "start2", 1.08F);
   public ActionController moveController;
   public static final Action ACTION_INFINITE = new Action(0, "infinite", -1);

   public EntityExampleMinotaur(EntityType<? extends Monster> p_34271_, Level p_34272_) {
      super((EntityType)ExampleModEntities.MINOTAUR.get(), p_34272_);
      this.animationFactory = new AnimationFactory(this, new AnimationList(new Animation[]{ANIMATION_IDLE, ANIMATION_WALK, ANIMATION_RUN, ANIMATION_ATTACK, ANIMATION_ATTACK_2, ANIMATION_ATTACK_3, ANIMATION_FURY, ANIMATION_START_1, ANIMATION_START_2}));
      this.controller = new ActionController(this, "actionController", new Action[]{ACTION_FURY, ACTION_START_2});
      this.moveController = new ActionController(this, "moveController", new Action[]{ACTION_INFINITE});
   }

   public void m_8119_() {
      super.m_8119_();
      if (this.controller.is(ACTION_FURY)) {
         this.animationFactory.play(ANIMATION_FURY);
      }

      if (this.controller.is(ACTION_START_2)) {
         this.animationFactory.play(ANIMATION_START_2);
      }

      if (EntityUtils.isMoving((LivingEntity)this, -0.05F, 0.05F)) {
         this.animationFactory.play(ANIMATION_WALK);
      } else {
         this.animationFactory.play(ANIMATION_IDLE);
      }

   }

   public boolean m_6573_(Player p_21418_) {
      return !this.m_21523_();
   }

   public boolean m_7327_(Entity p_34276_) {
      if (!this.animationFactory.isPlayingLayer(ANIMATION_ATTACK)) {
         if (RandomUtils.doWithChance(25.0F)) {
            this.animationFactory.play(ANIMATION_ATTACK);
         } else if (RandomUtils.doWithChance(25.0F)) {
            this.animationFactory.play(ANIMATION_ATTACK_2);
         } else if (RandomUtils.doWithChance(25.0F)) {
            this.animationFactory.play(ANIMATION_ATTACK_3);
         }
      }

      return false;
   }

   public void onActionBegin(ActionController controller, Action state) {
   }

   public void onActionEnd(ActionController controller, Action state) {
      if (state == ACTION_FURY) {
         controller.playAction(ACTION_START_2);
      }

   }

   public void onActionTick(ActionController controller, Action state, int ticks) {
   }

   public void onAnimationTick(Animation animation, int tick) {
   }

   public void onAnimationEnd(Animation animation) {
      if ((animation == ANIMATION_ATTACK || animation == ANIMATION_ATTACK_2 || animation == ANIMATION_ATTACK_3) && this.m_5448_() != null && this.m_5448_().m_20270_(this) < 5.0F) {
         this.m_5448_().m_6469_(DamageSource.m_19370_(this), 5.0F);
      }

   }

   public void onAnimationStart(Animation animation) {
   }

   public void onHandleClientEvent(int event, PacketArgument[] arguments) {
   }

   public void onHandleServerEvent(int event, PacketArgument[] arguments) {
   }

   public AnimationFactory getAnimationFactory() {
      return this.animationFactory;
   }
}
