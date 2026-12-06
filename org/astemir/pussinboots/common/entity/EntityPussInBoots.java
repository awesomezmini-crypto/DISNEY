package org.astemir.pussinboots.common.entity;

import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;
import org.astemir.api.common.animation.Animation;
import org.astemir.api.common.animation.AnimationFactory;
import org.astemir.api.common.animation.AnimationList;
import org.astemir.api.common.animation.IAnimated;
import org.astemir.api.common.animation.ISARendered;
import org.astemir.api.common.animation.Animation.Loop;
import org.astemir.api.common.entity.EntityData;
import org.astemir.api.common.entity.SAEntityCreature;
import org.astemir.api.common.state.Action;
import org.astemir.api.common.state.ActionController;
import org.astemir.api.network.PacketArgument;
import org.astemir.api.utils.EntityUtils;
import org.astemir.api.utils.MathUtils;
import org.astemir.api.utils.RandomUtils;
import org.astemir.pussinboots.common.item.PIBItems;
import org.jetbrains.annotations.Nullable;

public class EntityPussInBoots extends SAEntityCreature implements IAnimated, ISARendered {
   public static EntityData<Boolean> HAS_WEAPON;
   public static Animation ANIMATION_IDLE1;
   public static Animation ANIMATION_IDLE2;
   public static Animation ANIMATION_WALK1;
   public static Animation ANIMATION_WALK2;
   public static Animation ANIMATION_RUN;
   public static Animation ANIMATION_LIE;
   public static Animation ANIMATION_CAT_IDLE;
   public static Animation ANIMATION_CAT_LICKED;
   public static Animation ANIMATION_ATTACK1;
   public static Animation ANIMATION_ATTACK2;
   public static Animation ANIMATION_ATTACK_GUITAR;
   public static Animation ANIMATION_ATTACK_CLAWS;
   public static Animation ANIMATION_POSE;
   public static Animation ANIMATION_DANCE;
   public static Animation ANIMATION_POSE_IDLE;
   public static Animation ANIMATION_EYES;
   public static Animation ANIMATION_CAT_WALK;
   public AnimationFactory animationFactory;
   public ActionController moveController;
   public static Action ACTION_RUN;
   public static Action ACTION_CAT;
   public static Action ACTION_DANCE;
   public static Action ACTION_EYES;
   public static Action ACTION_POSE;
   public static Action ACTION_LICK;
   public static Action ACTION_LIE;

   public EntityPussInBoots(EntityType<? extends SAEntityCreature> p_34271_, Level p_34272_) {
      super((EntityType)PIBEntities.PUSS_IN_BOOTS.get(), p_34272_);
      this.animationFactory = new AnimationFactory(this, new AnimationList(new Animation[]{ANIMATION_IDLE1, ANIMATION_IDLE2, ANIMATION_WALK1, ANIMATION_WALK2, ANIMATION_RUN, ANIMATION_LIE, ANIMATION_CAT_IDLE, ANIMATION_CAT_LICKED, ANIMATION_ATTACK1, ANIMATION_ATTACK2, ANIMATION_ATTACK_GUITAR, ANIMATION_ATTACK_CLAWS, ANIMATION_POSE, ANIMATION_DANCE, ANIMATION_POSE_IDLE, ANIMATION_EYES, ANIMATION_CAT_WALK}));
      this.moveController = new ActionController(this, "moveController", new Action[]{ACTION_RUN, ACTION_CAT, ACTION_DANCE, ACTION_EYES, ACTION_POSE, ACTION_LICK, ACTION_LIE});
      this.f_21342_ = new MoveControl(this) {
         public void m_6849_(double pX, double pY, double pZ, double pSpeed) {
            if (!EntityPussInBoots.this.animationFactory.isPlaying(EntityPussInBoots.ANIMATION_POSE)) {
               super.m_6849_(pX, pY, pZ, pSpeed);
            }

         }
      };
   }

   public boolean m_6469_(DamageSource pSource, float pAmount) {
      return RandomUtils.doWithChance(25.0F) ? super.m_6469_(pSource, pAmount) : false;
   }

   protected void m_8099_() {
      super.m_8099_();
      this.f_21345_.m_25352_(1, new MeleeAttackGoal(this, (double)0.6F, true) {
         public void m_8056_() {
            if (!(Boolean)EntityPussInBoots.HAS_WEAPON.get(EntityPussInBoots.this)) {
               EntityPussInBoots.this.animationFactory.play(EntityPussInBoots.ANIMATION_POSE);
            }

            EntityPussInBoots.this.moveController.playAction(EntityPussInBoots.ACTION_RUN);
            super.m_8056_();
         }

         public void m_8041_() {
            EntityPussInBoots.this.moveController.setNoState();
            super.m_8041_();
         }
      });
      this.f_21345_.m_25352_(3, new WaterAvoidingRandomStrollGoal(this, (double)0.6F));
      this.f_21345_.m_25352_(7, new LookAtPlayerGoal(this, Player.class, 6.0F));
      this.f_21345_.m_25352_(8, new RandomLookAroundGoal(this));
      this.f_21346_.m_25352_(1, new NearestAttackableTargetGoal(this, Monster.class, false));
      this.f_21346_.m_25352_(2, new NearestAttackableTargetGoal(this, EntityDeath.class, false));
      this.f_21346_.m_25352_(3, new HurtByTargetGoal(this, new Class[0]));
   }

   protected void m_8097_() {
      super.m_8097_();
      HAS_WEAPON.register(this);
   }

   public void m_7380_(CompoundTag p_21484_) {
      super.m_7380_(p_21484_);
      HAS_WEAPON.save(this, p_21484_);
   }

   public void m_7378_(CompoundTag p_21450_) {
      super.m_7378_(p_21450_);
      HAS_WEAPON.load(this, p_21450_);
   }

   public void m_8107_() {
      super.m_8107_();
      this.animate();
   }

   public void animate() {
      if (this.moveController.is(ACTION_LIE)) {
         this.animationFactory.play(ANIMATION_LIE);
      } else if (this.moveController.is(ACTION_DANCE)) {
         this.animationFactory.play(ANIMATION_DANCE);
      } else if (this.moveController.is(ACTION_EYES)) {
         this.animationFactory.play(ANIMATION_EYES);
      } else if (this.moveController.is(ACTION_POSE)) {
         this.animationFactory.play(ANIMATION_POSE_IDLE);
      } else {
         if (EntityUtils.isMoving(this, -0.1F, 0.1F)) {
            if (this.moveController.is(ACTION_CAT)) {
               this.animationFactory.play(ANIMATION_CAT_WALK);
               return;
            }

            if (this.moveController.is(ACTION_RUN)) {
               this.animationFactory.play(ANIMATION_RUN);
            } else if ((Boolean)HAS_WEAPON.get(this)) {
               this.animationFactory.play(ANIMATION_WALK2);
            } else {
               this.animationFactory.play(ANIMATION_WALK1);
            }
         } else {
            if (this.moveController.is(ACTION_LICK)) {
               this.animationFactory.play(ANIMATION_CAT_LICKED);
               return;
            }

            if (this.moveController.is(ACTION_CAT)) {
               this.animationFactory.play(ANIMATION_CAT_IDLE);
               return;
            }

            if ((Boolean)HAS_WEAPON.get(this)) {
               this.animationFactory.play(ANIMATION_IDLE2);
            } else {
               this.animationFactory.play(ANIMATION_IDLE1);
            }
         }

      }
   }

   public boolean m_7327_(Entity pEntity) {
      if (!this.animationFactory.isPlaying(new Animation[]{ANIMATION_ATTACK1, ANIMATION_ATTACK2})) {
         if (RandomUtils.doWithChance(50.0F)) {
            this.animationFactory.play(ANIMATION_ATTACK1);
         } else {
            this.animationFactory.play(ANIMATION_ATTACK2);
         }
      }

      return false;
   }

   public void onActionBegin(ActionController controller, Action state) {
   }

   public void onActionEnd(ActionController controller, Action state) {
   }

   public void onActionTick(ActionController controller, Action state, int ticks) {
   }

   public void onAnimationStart(Animation animation) {
   }

   public void onAnimationTick(Animation animation, int tick) {
      if (animation == ANIMATION_ATTACK1 && tick == 6) {
         if (this.m_5448_() != null) {
            EntityUtils.damageEntity(this, this.m_5448_(), 1.0F, true);
         }

         this.f_19853_.m_5594_((Player)null, new BlockPos(this.m_20182_()), SoundEvents.f_11669_, SoundSource.HOSTILE, 0.5F, RandomUtils.randomFloat(1.9F, 2.0F));
      }

      if (animation == ANIMATION_ATTACK2 && tick == 6) {
         if (this.m_5448_() != null) {
            EntityUtils.damageEntity(this, this.m_5448_(), 1.0F, true);
         }

         this.f_19853_.m_5594_((Player)null, new BlockPos(this.m_20182_()), SoundEvents.f_11669_, SoundSource.HOSTILE, 0.5F, RandomUtils.randomFloat(1.9F, 2.0F));
      }

   }

   public void onAnimationEnd(Animation animation) {
      if (animation == ANIMATION_POSE) {
         HAS_WEAPON.set(this, true);
      }

   }

   public void onHandleClientEvent(int event, PacketArgument[] arguments) {
   }

   public void onHandleServerEvent(int event, PacketArgument[] arguments) {
   }

   public AnimationFactory getAnimationFactory() {
      return this.animationFactory;
   }

   public boolean m_6573_(Player p_21418_) {
      return !this.m_21523_();
   }

   protected void m_7472_(DamageSource pSource, int pLooting, boolean pRecentlyHit) {
      super.m_7472_(pSource, pLooting, pRecentlyHit);
      this.m_19998_((ItemLike)PIBItems.RAPIER.get());
   }

   protected @Nullable SoundEvent m_7515_() {
      return SoundEvents.f_11785_;
   }

   protected @Nullable SoundEvent m_7975_(DamageSource pDamageSource) {
      return SoundEvents.f_11791_;
   }

   protected @Nullable SoundEvent m_5592_() {
      return SoundEvents.f_11787_;
   }

   static {
      HAS_WEAPON = new EntityData(EntityDeath.class, "HasWeapon", EntityDataSerializers.f_135035_, false);
      ANIMATION_IDLE1 = (new Animation("animation.model.idle1", 2.08F)).layer(0).loop().smoothness(2.0F);
      ANIMATION_IDLE2 = (new Animation("animation.model.idle2", 2.08F)).layer(0).loop().smoothness(2.0F);
      ANIMATION_WALK1 = (new Animation("animation.model.walk", 1.12F)).layer(0).loop().smoothness(2.0F);
      ANIMATION_WALK2 = (new Animation("animation.model.walk2", 1.12F)).layer(0).loop().smoothness(2.0F);
      ANIMATION_RUN = (new Animation("animation.model.run", 0.52F)).layer(0).loop().smoothness(2.0F);
      ANIMATION_LIE = (new Animation("animation.model.lie", 0.76F)).layer(0).loop(Loop.HOLD_ON_LAST_FRAME).smoothness(1.0F);
      ANIMATION_CAT_IDLE = (new Animation("animation.model.cat_idle", 2.08F)).layer(0).loop().smoothness(1.0F);
      ANIMATION_CAT_LICKED = (new Animation("animation.model.cat_licked", 1.88F)).layer(0).loop().smoothness(1.0F);
      ANIMATION_ATTACK1 = (new Animation("animation.model.attack1", 0.6F)).layer(1).priority(1).smoothness(1.0F);
      ANIMATION_ATTACK2 = (new Animation("animation.model.attack2", 0.6F)).layer(1).priority(1).smoothness(1.0F);
      ANIMATION_ATTACK_GUITAR = (new Animation("animation.model.attack_guitar", 1.08F)).layer(1).priority(1).smoothness(1.0F);
      ANIMATION_ATTACK_CLAWS = (new Animation("animation.model.attack_claws", 0.44F)).layer(1).priority(1).smoothness(1.0F);
      ANIMATION_POSE = (new Animation("animation.model.pose", 1.0F)).layer(1).priority(1).loop(Loop.FALSE).smoothness(1.0F);
      ANIMATION_DANCE = (new Animation("animation.model.dance", 0.52F)).layer(0).loop().smoothness(1.0F);
      ANIMATION_POSE_IDLE = (new Animation("animation.model.pose_idle", 2.08F)).layer(0).loop().smoothness(1.0F);
      ANIMATION_EYES = (new Animation("animation.model.eyes", 2.6F)).layer(0).loop().smoothness(1.0F);
      ANIMATION_CAT_WALK = (new Animation("animation.model.cat_walk", 1.24F)).layer(0).loop().smoothness(1.0F);
      ACTION_RUN = new Action(0, "run", -1);
      ACTION_CAT = new Action(1, "cat", -1);
      ACTION_DANCE = new Action(2, "dance", -1);
      ACTION_EYES = new Action(3, "eyes", -1);
      ACTION_POSE = new Action(4, "pose", -1);
      ACTION_LICK = new Action(5, "lick", -1);
      ACTION_LIE = new Action(6, "lie", -1);
   }

   public class MeleeAttackGoal extends Goal {
      protected final PathfinderMob mob;
      private final double speedModifier;
      private final boolean followingTargetEvenIfNotSeen;
      private Path path;
      private double pathedTargetX;
      private double pathedTargetY;
      private double pathedTargetZ;
      private int ticksUntilNextPathRecalculation;
      private int ticksUntilNextAttack;
      private long lastCanUseCheck;
      private int failedPathFindingPenalty = 0;
      private boolean canPenalize = false;

      public MeleeAttackGoal(PathfinderMob pMob, double pSpeedModifier, boolean pFollowingTargetEvenIfNotSeen) {
         this.mob = pMob;
         this.speedModifier = pSpeedModifier;
         this.followingTargetEvenIfNotSeen = pFollowingTargetEvenIfNotSeen;
         this.m_7021_(EnumSet.of(Flag.MOVE, Flag.LOOK));
      }

      public boolean m_8036_() {
         long i = this.mob.f_19853_.m_46467_();
         if (i - this.lastCanUseCheck < 20L) {
            return false;
         } else {
            this.lastCanUseCheck = i;
            LivingEntity livingentity = this.mob.m_5448_();
            if (livingentity == null) {
               return false;
            } else if (!livingentity.m_6084_()) {
               return false;
            } else if (this.canPenalize) {
               if (--this.ticksUntilNextPathRecalculation <= 0) {
                  this.path = this.mob.m_21573_().m_6570_(livingentity, 0);
                  this.ticksUntilNextPathRecalculation = 4 + this.mob.m_217043_().m_188503_(7);
                  return this.path != null;
               } else {
                  return true;
               }
            } else {
               this.path = this.mob.m_21573_().m_6570_(livingentity, 0);
               if (this.path != null) {
                  return true;
               } else {
                  return this.getAttackReachSqr(livingentity) >= this.mob.m_20275_(livingentity.m_20185_(), livingentity.m_20186_(), livingentity.m_20189_());
               }
            }
         }
      }

      public boolean m_8045_() {
         LivingEntity livingentity = this.mob.m_5448_();
         if (livingentity == null) {
            return false;
         } else if (!livingentity.m_6084_()) {
            return false;
         } else if (!this.followingTargetEvenIfNotSeen) {
            return !this.mob.m_21573_().m_26571_();
         } else if (!this.mob.m_21444_(livingentity.m_20183_())) {
            return false;
         } else {
            return !(livingentity instanceof Player) || !livingentity.m_5833_() && !((Player)livingentity).m_7500_();
         }
      }

      public void m_8056_() {
         this.mob.m_21573_().m_26536_(this.path, this.speedModifier);
         this.mob.m_21561_(true);
         this.ticksUntilNextPathRecalculation = 0;
         this.ticksUntilNextAttack = 0;
      }

      public void m_8041_() {
         LivingEntity livingentity = this.mob.m_5448_();
         if (!EntitySelector.f_20406_.test(livingentity)) {
            this.mob.m_6710_((LivingEntity)null);
         }

         this.mob.m_21561_(false);
         this.mob.m_21573_().m_26573_();
      }

      public boolean m_183429_() {
         return true;
      }

      public void m_8037_() {
         LivingEntity livingentity = this.mob.m_5448_();
         if (livingentity != null) {
            this.mob.m_21563_().m_24960_(livingentity, 30.0F, 30.0F);
            double d0 = this.mob.m_20275_(livingentity.m_20185_(), livingentity.m_20186_(), livingentity.m_20189_());
            if (d0 < (double)6.0F && EntityPussInBoots.this.m_21223_() / EntityPussInBoots.this.m_21233_() < 0.5F) {
               EntityPussInBoots.this.m_6478_(MoverType.SELF, new Vec3((double)(MathUtils.cos((float)EntityPussInBoots.this.f_19797_ / 4.0F) / 4.0F), (double)0.0F, (double)(MathUtils.sin((float)EntityPussInBoots.this.f_19797_ / 4.0F) / 4.0F)));
            }

            this.ticksUntilNextPathRecalculation = Math.max(this.ticksUntilNextPathRecalculation - 1, 0);
            if ((this.followingTargetEvenIfNotSeen || this.mob.m_21574_().m_148306_(livingentity)) && this.ticksUntilNextPathRecalculation <= 0 && (this.pathedTargetX == (double)0.0F && this.pathedTargetY == (double)0.0F && this.pathedTargetZ == (double)0.0F || livingentity.m_20275_(this.pathedTargetX, this.pathedTargetY, this.pathedTargetZ) >= (double)1.0F || this.mob.m_217043_().m_188501_() < 0.05F)) {
               this.pathedTargetX = livingentity.m_20185_();
               this.pathedTargetY = livingentity.m_20186_();
               this.pathedTargetZ = livingentity.m_20189_();
               this.ticksUntilNextPathRecalculation = 4 + this.mob.m_217043_().m_188503_(7);
               if (this.canPenalize) {
                  this.ticksUntilNextPathRecalculation += this.failedPathFindingPenalty;
                  if (this.mob.m_21573_().m_26570_() != null) {
                     Node finalPathPoint = this.mob.m_21573_().m_26570_().m_77395_();
                     if (finalPathPoint != null && livingentity.m_20275_((double)finalPathPoint.f_77271_, (double)finalPathPoint.f_77272_, (double)finalPathPoint.f_77273_) < (double)1.0F) {
                        this.failedPathFindingPenalty = 0;
                     } else {
                        this.failedPathFindingPenalty += 10;
                     }
                  } else {
                     this.failedPathFindingPenalty += 10;
                  }
               }

               if (d0 > (double)1024.0F) {
                  this.ticksUntilNextPathRecalculation += 10;
               } else if (d0 > (double)256.0F) {
                  this.ticksUntilNextPathRecalculation += 5;
               }

               if (!this.mob.m_21573_().m_5624_(livingentity, this.speedModifier)) {
                  this.ticksUntilNextPathRecalculation += 15;
               }

               this.ticksUntilNextPathRecalculation = this.m_183277_(this.ticksUntilNextPathRecalculation);
            }

            this.ticksUntilNextAttack = Math.max(this.ticksUntilNextAttack - 1, 0);
            this.checkAndPerformAttack(livingentity, d0);
         }

      }

      protected void checkAndPerformAttack(LivingEntity pEnemy, double pDistToEnemySqr) {
         double d0 = this.getAttackReachSqr(pEnemy);
         if (pDistToEnemySqr <= d0 && this.ticksUntilNextAttack <= 0) {
            this.resetAttackCooldown();
            this.mob.m_6674_(InteractionHand.MAIN_HAND);
            this.mob.m_7327_(pEnemy);
         }

      }

      protected void resetAttackCooldown() {
         this.ticksUntilNextAttack = this.m_183277_(5);
      }

      protected double getAttackReachSqr(LivingEntity pAttackTarget) {
         return (double)(this.mob.m_20205_() * 2.0F * this.mob.m_20205_() * 2.0F + pAttackTarget.m_20205_());
      }
   }
}
