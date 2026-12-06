package org.astemir.pussinboots.common.entity;

import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.IndirectEntityDamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.GameEvent.Context;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.event.entity.EntityTeleportEvent;
import org.astemir.api.common.animation.Animation;
import org.astemir.api.common.animation.AnimationFactory;
import org.astemir.api.common.animation.AnimationList;
import org.astemir.api.common.animation.Animation.Loop;
import org.astemir.api.common.entity.EntityData;
import org.astemir.api.common.entity.SAEntityCreature;
import org.astemir.api.common.state.Action;
import org.astemir.api.common.state.ActionController;
import org.astemir.api.network.PacketArgument;
import org.astemir.api.utils.EntityUtils;
import org.astemir.api.utils.RandomUtils;
import org.astemir.pussinboots.common.item.PIBItems;

public class EntityDeath extends SAEntityCreature {
   public static Animation ANIMATION_IDLE1 = (new Animation("animation.model.idle1", 3.12F)).loop().layer(0).smoothness(4.0F);
   public static Animation ANIMATION_IDLE2 = (new Animation("animation.model.idle2", 3.12F)).loop().layer(0).smoothness(4.0F);
   public static Animation ANIMATION_WALK1 = (new Animation("animation.model.walk1", 2.08F)).loop().layer(0).smoothness(4.0F);
   public static Animation ANIMATION_WALK2 = (new Animation("animation.model.walk2", 2.08F)).loop().layer(0).smoothness(4.0F);
   public static Animation ANIMATION_RUN1 = (new Animation("animation.model.run1", 0.64F)).loop().layer(0).smoothness(2.0F);
   public static Animation ANIMATION_RUN2 = (new Animation("animation.model.run2", 0.64F)).loop().layer(0).smoothness(2.0F);
   public static Animation ANIMATION_SCYTHE = (new Animation("animation.model.scythe", 1.68F)).layer(0).smoothness(1.0F);
   public static Animation ANIMATION_TWIST_WALK = (new Animation("animation.model.twist", 3.12F)).loop().layer(0).smoothness(4.0F);
   public static Animation ANIMATION_WHISTLE = (new Animation("animation.model.whistle", 4.16F)).loop().layer(0).smoothness(2.0F);
   public static Animation ANIMATION_ATTACK1 = (new Animation("animation.model.attack1", 0.84F)).layer(1).priority(1).smoothness(1.0F);
   public static Animation ANIMATION_ATTACK2 = (new Animation("animation.model.attack2", 0.76F)).layer(1).priority(1).smoothness(1.0F);
   public static Animation ANIMATION_ATTACK3 = (new Animation("animation.model.attack3", 0.84F)).layer(1).priority(1).smoothness(1.0F);
   public static Animation ANIMATION_ATTACK4 = (new Animation("animation.model.attack4", 1.2F)).layer(1).priority(1).smoothness(1.0F);
   public static Animation ANIMATION_FIRE = (new Animation("animation.model.fire", 1.4F)).layer(2).priority(2).smoothness(1.0F);
   public static Animation ANIMATION_PLATE;
   public static EntityData<Boolean> DOUBLE_SCYTHE;
   public static EntityData<Boolean> SUMMONED_FIRE;
   public static EntityData<Boolean> HOODED;
   public static EntityData<Float> DAMAGE_TAKEN;
   public AnimationFactory animationFactory;
   public ActionController actionController;
   public static Action ACTION_SCYTHE;
   public static Action ACTION_VANISH;
   public ActionController moveController;
   public static Action ACTION_WHISTLE;
   public static Action ACTION_TWIST;
   public static Action ACTION_RUN;

   public EntityDeath(EntityType<? extends SAEntityCreature> p_34271_, Level p_34272_) {
      super((EntityType)PIBEntities.DEATH.get(), p_34272_);
      this.animationFactory = new AnimationFactory(this, new AnimationList(new Animation[]{ANIMATION_IDLE1, ANIMATION_PLATE, ANIMATION_IDLE2, ANIMATION_WALK1, ANIMATION_WALK2, ANIMATION_RUN1, ANIMATION_RUN2, ANIMATION_SCYTHE, ANIMATION_TWIST_WALK, ANIMATION_WHISTLE, ANIMATION_ATTACK1, ANIMATION_ATTACK2, ANIMATION_ATTACK3, ANIMATION_ATTACK4, ANIMATION_FIRE}));
      this.actionController = new ActionController(this, "actionController", new Action[]{ACTION_SCYTHE, ACTION_VANISH});
      this.moveController = new ActionController(this, "moveController", new Action[]{ACTION_WHISTLE, ACTION_TWIST, ACTION_RUN});
      this.f_21342_ = new MoveControl(this) {
         public void m_6849_(double pX, double pY, double pZ, double pSpeed) {
            if (!EntityDeath.this.animationFactory.isPlaying(EntityDeath.ANIMATION_FIRE) && !EntityDeath.this.actionController.is(new Action[]{EntityDeath.ACTION_SCYTHE, EntityDeath.ACTION_VANISH}) && !EntityDeath.this.moveController.is(EntityDeath.ACTION_WHISTLE)) {
               super.m_6849_(pX, pY, pZ, pSpeed);
            }

         }
      };
   }

   protected void m_8099_() {
      super.m_8099_();
      this.f_21345_.m_25352_(1, new MeleeAttackGoal(this, true));
      this.f_21345_.m_25352_(3, new WaterAvoidingRandomStrollGoal(this, (double)0.6F));
      this.f_21345_.m_25352_(7, new LookAtPlayerGoal(this, Player.class, 6.0F));
      this.f_21345_.m_25352_(8, new RandomLookAroundGoal(this));
      this.f_21346_.m_25352_(1, new NearestAttackableTargetGoal(this, LivingEntity.class, false));
   }

   protected void m_8097_() {
      super.m_8097_();
      DOUBLE_SCYTHE.register(this);
      HOODED.register(this);
      DAMAGE_TAKEN.register(this);
      SUMMONED_FIRE.register(this);
   }

   public void m_7378_(CompoundTag p_21450_) {
      super.m_7378_(p_21450_);
      DOUBLE_SCYTHE.load(this, p_21450_);
      HOODED.load(this, p_21450_);
      DAMAGE_TAKEN.load(this, p_21450_);
      SUMMONED_FIRE.load(this, p_21450_);
   }

   public void m_7380_(CompoundTag p_21484_) {
      super.m_7380_(p_21484_);
      DOUBLE_SCYTHE.save(this, p_21484_);
      HOODED.save(this, p_21484_);
      DAMAGE_TAKEN.save(this, p_21484_);
      SUMMONED_FIRE.save(this, p_21484_);
   }

   public void m_8107_() {
      super.m_8107_();
      this.animate();
   }

   public void animate() {
      boolean doubleScythe = (Boolean)DOUBLE_SCYTHE.get(this);
      if (this.moveController.is(ACTION_WHISTLE)) {
         this.animationFactory.play(ANIMATION_WHISTLE);
      } else if (!this.actionController.is(ACTION_SCYTHE) && !this.animationFactory.isPlaying(ANIMATION_FIRE)) {
         if (EntityUtils.isMoving(this, -0.1F, 0.1F)) {
            if (doubleScythe) {
               if (this.moveController.is(ACTION_RUN)) {
                  this.animationFactory.play(ANIMATION_RUN2);
               } else {
                  this.animationFactory.play(ANIMATION_WALK2);
               }
            } else if (this.moveController.is(ACTION_RUN)) {
               this.animationFactory.play(ANIMATION_RUN1);
            } else {
               this.animationFactory.play(ANIMATION_WALK1);
            }
         } else if (doubleScythe) {
            this.animationFactory.play(ANIMATION_IDLE2);
         } else {
            this.animationFactory.play(ANIMATION_IDLE1);
         }

      }
   }

   public boolean m_7327_(Entity pEntity) {
      if (!this.animationFactory.isPlaying(new Animation[]{ANIMATION_ATTACK1, ANIMATION_ATTACK2, ANIMATION_ATTACK3})) {
         if ((Boolean)DOUBLE_SCYTHE.get(this)) {
            this.animationFactory.play(ANIMATION_ATTACK3);
         } else if (RandomUtils.doWithChance(50.0F)) {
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
      if (state == ACTION_VANISH) {
         this.m_19998_((ItemLike)PIBItems.SCYTHE.get());
         this.m_19998_((ItemLike)PIBItems.SCYTHE.get());

         for(EntityDeathFire entity : EntityUtils.getEntities(EntityDeathFire.class, this.f_19853_, this.m_20183_(), 60.0F)) {
            entity.m_146870_();
         }

         this.m_146870_();
      }

   }

   public boolean m_6469_(DamageSource pSource, float pAmount) {
      if (!RandomUtils.doWithChance(10.0F) && pSource.m_7639_() != null) {
         float damage = (Float)DAMAGE_TAKEN.get(this);
         DAMAGE_TAKEN.set(this, damage + pAmount);
         if (damage >= 150.0F && !(Boolean)DOUBLE_SCYTHE.get(this)) {
            this.actionController.playAction(ACTION_SCYTHE);
            DOUBLE_SCYTHE.set(this, true);
         } else if (damage >= 300.0F && !(Boolean)SUMMONED_FIRE.get(this)) {
            this.animationFactory.play(ANIMATION_FIRE);
            SUMMONED_FIRE.set(this, true);
         }

         if (damage >= 600.0F) {
            this.actionController.playAction(ACTION_VANISH);
         }

         this.m_5634_(pAmount);
         if (this.m_6673_(pSource)) {
            return false;
         } else if (pSource instanceof IndirectEntityDamageSource) {
            for(int i = 0; i < 128; ++i) {
               if (this.teleport()) {
                  return true;
               }
            }

            return false;
         } else {
            return super.m_6469_(pSource, pAmount);
         }
      } else {
         return false;
      }
   }

   protected boolean teleport() {
      this.playClientEvent(0, new PacketArgument[0]);
      if (!this.f_19853_.m_5776_() && this.m_6084_()) {
         double d0 = this.m_20185_() + (this.f_19796_.m_188500_() - (double)0.5F) * (double)32.0F;
         double d1 = this.m_20186_() + (double)(this.f_19796_.m_188503_(32) - 16);
         double d2 = this.m_20189_() + (this.f_19796_.m_188500_() - (double)0.5F) * (double)32.0F;
         return this.teleport(d0, d1, d2);
      } else {
         return false;
      }
   }

   private boolean teleport(double pX, double pY, double pZ) {
      BlockPos.MutableBlockPos blockpos$mutableblockpos = new BlockPos.MutableBlockPos(pX, pY, pZ);

      while(blockpos$mutableblockpos.m_123342_() > this.f_19853_.m_141937_() && !this.f_19853_.m_8055_(blockpos$mutableblockpos).m_60767_().m_76334_()) {
         blockpos$mutableblockpos.m_122173_(Direction.DOWN);
      }

      BlockState blockstate = this.f_19853_.m_8055_(blockpos$mutableblockpos);
      boolean flag = blockstate.m_60767_().m_76334_();
      boolean flag1 = blockstate.m_60819_().m_205070_(FluidTags.f_13131_);
      if (flag && !flag1) {
         EntityTeleportEvent.EnderEntity event = ForgeEventFactory.onEnderTeleport(this, pX, pY, pZ);
         if (event.isCanceled()) {
            return false;
         } else {
            Vec3 vec3 = this.m_20182_();
            boolean flag2 = this.m_20984_(event.getTargetX(), event.getTargetY(), event.getTargetZ(), false);
            if (flag2) {
               this.f_19853_.m_214171_(GameEvent.f_238175_, vec3, Context.m_223717_(this));
            }

            return flag;
         }
      } else {
         return false;
      }
   }

   public void onActionTick(ActionController controller, Action state, int ticks) {
      if (state == ACTION_VANISH) {
         this.playClientEvent(0, new PacketArgument[0]);
      }

   }

   public void onAnimationStart(Animation animation) {
      if (animation == ANIMATION_FIRE) {
         this.animationFactory.stop(ANIMATION_IDLE1);
         this.animationFactory.stop(ANIMATION_IDLE2);
         this.animationFactory.stop(ANIMATION_WALK1);
         this.animationFactory.stop(ANIMATION_WALK2);
         this.animationFactory.stop(ANIMATION_RUN1);
         this.animationFactory.stop(ANIMATION_RUN2);
         this.animationFactory.stop(ANIMATION_WHISTLE);
      }

   }

   public void onAnimationTick(Animation animation, int tick) {
      if (animation == ANIMATION_ATTACK1 && (tick == 3 || tick == 10)) {
         if (this.m_5448_() != null) {
            EntityUtils.damageEntity(this, this.m_5448_(), 1.0F, true);
         }

         this.f_19853_.m_5594_((Player)null, new BlockPos(this.m_20182_()), SoundEvents.f_11669_, SoundSource.HOSTILE, 0.5F, RandomUtils.randomFloat(1.9F, 2.0F));
      }

      if ((animation == ANIMATION_ATTACK3 || animation == ANIMATION_ATTACK2) && tick == 8) {
         if (this.m_5448_() != null) {
            EntityUtils.damageEntity(this, this.m_5448_(), 1.0F, true);
         }

         this.f_19853_.m_5594_((Player)null, new BlockPos(this.m_20182_()), SoundEvents.f_11669_, SoundSource.HOSTILE, 0.5F, RandomUtils.randomFloat(1.9F, 2.0F));
      }

      if (animation == ANIMATION_FIRE && tick == 18) {
         float radius = 20.0F;
         this.f_19853_.m_5594_((Player)null, new BlockPos(this.m_20182_()), SoundEvents.f_11705_, SoundSource.HOSTILE, 0.5F, 0.5F);

         for(double totalTick = (double)0.0F; totalTick < (Math.PI * 2D); totalTick += 0.07853981633974483) {
            EntityDeathFire fire = (EntityDeathFire)((EntityType)PIBEntities.DEATH_FIRE.get()).m_20615_(this.f_19853_);
            Vec3 pos = new Vec3(this.m_20182_().f_82479_ + Math.cos(totalTick) * (double)radius + (double)RandomUtils.randomFloat(-1.0F, 2.0F), this.m_20182_().f_82480_ + (double)RandomUtils.randomFloat(0.0F, 2.0F), this.m_20182_().f_82481_ + Math.sin(totalTick) * (double)radius + (double)RandomUtils.randomFloat(-1.0F, 2.0F));
            fire.m_146884_(pos);
            this.f_19853_.m_7967_(fire);
         }
      }

   }

   public void onAnimationEnd(Animation animation) {
   }

   public void onHandleClientEvent(int event, PacketArgument[] arguments) {
      if (event == 0) {
         for(int i = 0; i < 100; ++i) {
            this.f_19853_.m_7106_(ParticleTypes.f_123765_, this.m_20185_() + (double)RandomUtils.randomFloat(-0.5F, 0.5F), this.m_20186_() + (double)RandomUtils.randomFloat(0.0F, 2.5F), this.m_20189_() + (double)RandomUtils.randomFloat(-0.5F, 0.5F), (double)0.0F, (double)0.0F, (double)0.0F);
         }
      }

   }

   public void onHandleServerEvent(int event, PacketArgument[] arguments) {
   }

   public AnimationFactory getAnimationFactory() {
      return this.animationFactory;
   }

   public boolean m_6573_(Player p_21418_) {
      return !this.m_21523_();
   }

   static {
      ANIMATION_PLATE = (new Animation("animation.model.plate", 0.28F)).layer(0).loop(Loop.HOLD_ON_LAST_FRAME).smoothness(1.0F);
      DOUBLE_SCYTHE = new EntityData(EntityDeath.class, "IsDoubleScythe", EntityDataSerializers.f_135035_, false);
      SUMMONED_FIRE = new EntityData(EntityDeath.class, "IsSummonedFire", EntityDataSerializers.f_135035_, false);
      HOODED = new EntityData(EntityDeath.class, "IsHooded", EntityDataSerializers.f_135035_, true);
      DAMAGE_TAKEN = new EntityData(EntityDeath.class, "DamageTaken", EntityDataSerializers.f_135029_, 0.0F);
      ACTION_SCYTHE = new Action(0, "scythe", ANIMATION_SCYTHE);
      ACTION_VANISH = new Action(1, "vanish", 20);
      ACTION_WHISTLE = new Action(0, "whistle", -1);
      ACTION_TWIST = new Action(1, "twist", -1);
      ACTION_RUN = new Action(2, "run", -1);
   }

   public class MeleeAttackGoal extends Goal {
      protected final PathfinderMob mob;
      private final boolean followingTargetEvenIfNotSeen;
      private Path path;
      private double pathedTargetX;
      private double pathedTargetY;
      private double pathedTargetZ;
      private int ticksUntilNextPathRecalculation;
      private int ticksUntilNextAttack;
      private final int attackInterval = 20;
      private long lastCanUseCheck;
      private static final long COOLDOWN_BETWEEN_CAN_USE_CHECKS = 20L;
      private int failedPathFindingPenalty = 0;
      private boolean canPenalize = false;

      public MeleeAttackGoal(PathfinderMob pMob, boolean pFollowingTargetEvenIfNotSeen) {
         this.mob = pMob;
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
         float speed = 0.8F;
         if (EntityDeath.this.m_5448_() != null) {
            if (EntityDeath.this.m_20270_(EntityDeath.this.m_5448_()) > 40.0F) {
               EntityDeath.this.moveController.playAction(EntityDeath.ACTION_RUN);
               speed = 2.0F;
            } else if (EntityDeath.this.moveController.is(EntityDeath.ACTION_RUN)) {
               EntityDeath.this.moveController.setNoState();
            }
         }

         this.mob.m_21573_().m_26536_(this.path, (double)speed);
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

               float speed = 0.8F;
               if (EntityDeath.this.m_5448_() != null) {
                  if (EntityDeath.this.m_20270_(EntityDeath.this.m_5448_()) > 10.0F) {
                     EntityDeath.this.moveController.playAction(EntityDeath.ACTION_RUN);
                     speed = 2.0F;
                  } else if (EntityDeath.this.moveController.is(EntityDeath.ACTION_RUN)) {
                     EntityDeath.this.moveController.setNoState();
                  }
               }

               if (!this.mob.m_21573_().m_5624_(livingentity, (double)speed)) {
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
         this.ticksUntilNextAttack = this.m_183277_(20);
      }

      protected boolean isTimeToAttack() {
         return this.ticksUntilNextAttack <= 0;
      }

      protected int getTicksUntilNextAttack() {
         return this.ticksUntilNextAttack;
      }

      protected int getAttackInterval() {
         return this.m_183277_(20);
      }

      protected double getAttackReachSqr(LivingEntity pAttackTarget) {
         return (double)(this.mob.m_20205_() * 2.0F * this.mob.m_20205_() * 2.0F + pAttackTarget.m_20205_());
      }
   }
}
