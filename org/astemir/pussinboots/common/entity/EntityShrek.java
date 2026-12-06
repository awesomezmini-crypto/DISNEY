package org.astemir.pussinboots.common.entity;

import net.minecraft.world.damagesource.DamageSource;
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
import org.astemir.api.common.entity.SAEntityCreature;
import org.astemir.api.common.state.Action;
import org.astemir.api.common.state.ActionController;
import org.astemir.api.network.PacketArgument;
import org.astemir.api.utils.EntityUtils;

public class EntityShrek extends SAEntityCreature {
   public static Animation ANIMATION_M6 = (new Animation("animation.model.m6", 1.44F)).loop().smoothness(1.0F);
   public static Animation ANIMATION_IDLE = (new Animation("animation.model.idle", 2.08F)).layer(0).loop().smoothness(1.0F);
   public static Animation ANIMATION_M3 = (new Animation("animation.model.m3", 1.44F)).loop().smoothness(1.0F);
   public static Animation ANIMATION_M4 = (new Animation("animation.model.m4", 2.08F)).loop().smoothness(1.0F);
   public static Animation ANIMATION_M5 = (new Animation("animation.model.m5", 1.28F)).loop().smoothness(1.0F);
   public static Animation ANIMATION_POSING = (new Animation("animation.model.posing", 3.0F)).smoothness(1.0F);
   public static Animation ANIMATION_ASS = (new Animation("animation.model.ass", 2.0F)).smoothness(1.0F);
   public static Animation ANIMATION_WALK = (new Animation("animation.model.walk", 1.56F)).layer(0).loop().smoothness(1.0F);
   public static Animation ANIMATION_CHOKE = (new Animation("animation.model.choke", 5.2F)).layer(0).smoothness(1.0F);
   public AnimationFactory animationFactory;

   protected EntityShrek(EntityType<? extends PathfinderMob> pEntityType, Level pLevel) {
      super(pEntityType, pLevel);
      this.animationFactory = new AnimationFactory(this, new AnimationList(new Animation[]{ANIMATION_M6, ANIMATION_IDLE, ANIMATION_CHOKE, ANIMATION_M3, ANIMATION_M4, ANIMATION_M5, ANIMATION_POSING, ANIMATION_ASS, ANIMATION_WALK}));
   }

   protected void m_8099_() {
      super.m_8099_();
      this.f_21345_.m_25352_(3, new WaterAvoidingRandomStrollGoal(this, (double)0.6F));
      this.f_21345_.m_25352_(7, new LookAtPlayerGoal(this, Player.class, 6.0F));
      this.f_21345_.m_25352_(8, new RandomLookAroundGoal(this));
   }

   public void m_8107_() {
      super.m_8107_();
      if (!this.animationFactory.isPlaying(ANIMATION_CHOKE)) {
         EntityDeath death = (EntityDeath)EntityUtils.getEntity(EntityDeath.class, this.f_19853_, this.m_20183_(), 1.0F);
         if (death != null) {
            this.animationFactory.play(ANIMATION_CHOKE);
            death.m_146870_();
         }

         if (!this.animationFactory.isPlaying(ANIMATION_CHOKE)) {
            if (EntityUtils.isMoving(this, -0.1F, 0.1F)) {
               this.animationFactory.play(ANIMATION_WALK);
            } else {
               this.animationFactory.play(ANIMATION_IDLE);
            }
         }
      } else {
         this.f_21344_.m_26573_();
      }

   }

   public boolean m_6469_(DamageSource pSource, float pAmount) {
      return pSource.m_7639_() != null ? false : super.m_6469_(pSource, pAmount);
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
}
