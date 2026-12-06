package org.astemir.example.common.entity;

import com.google.common.collect.Lists;
import com.google.common.collect.UnmodifiableIterator;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.BlockUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundPaddleBoatPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.Entity.MovementEmission;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.entity.vehicle.DismountHelper;
import net.minecraft.world.entity.vehicle.Boat.Status;
import net.minecraft.world.entity.vehicle.Boat.Type;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.WaterlilyBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.common.extensions.IForgeBoat;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.network.NetworkHooks;
import org.astemir.api.common.animation.Animation;
import org.astemir.api.common.animation.AnimationFactory;
import org.astemir.api.common.animation.AnimationList;
import org.astemir.api.common.animation.IAnimated;
import org.astemir.api.common.animation.ISARendered;
import org.astemir.api.math.InterpoleValue;
import org.astemir.api.utils.EntityUtils;
import org.astemir.api.utils.RandomUtils;

public class EntityExampleSharkBoat extends Entity implements IAnimated, ISARendered, IForgeBoat {
   public static Animation IDLE = (new Animation("animation.model.idle", 4.16F)).loop().layer(0);
   public static Animation SWIM = (new Animation("animation.model.swim", 0.36F)).loop().layer(0);
   public AnimationFactory animationFactory;
   private static final EntityDataAccessor<Integer> DATA_ID_HURT;
   private static final EntityDataAccessor<Integer> DATA_ID_HURTDIR;
   private static final EntityDataAccessor<Float> DATA_ID_DAMAGE;
   private static final EntityDataAccessor<Integer> DATA_ID_TYPE;
   private static final EntityDataAccessor<Boolean> DATA_ID_PADDLE_LEFT;
   private static final EntityDataAccessor<Boolean> DATA_ID_PADDLE_RIGHT;
   private static final EntityDataAccessor<Integer> DATA_ID_BUBBLE_TIME;
   private final float[] paddlePositions;
   private float invFriction;
   private float outOfControlTicks;
   private float deltaRotation;
   private int lerpSteps;
   private double lerpX;
   private double lerpY;
   private double lerpZ;
   private double lerpYRot;
   private double lerpXRot;
   private boolean inputLeft;
   private boolean inputRight;
   private boolean inputUp;
   private boolean inputDown;
   private double waterLevel;
   private float landFriction;
   private Boat.Status status;
   private Boat.Status oldStatus;
   private double lastYd;
   private boolean isAboveBubbleColumn;
   private boolean bubbleColumnDirectionIsDown;
   private float bubbleMultiplier;
   private float bubbleAngle;
   private float bubbleAngleO;
   public InterpoleValue boatInWaterOffset;

   public EntityExampleSharkBoat(EntityType<EntityExampleSharkBoat> p_19870_, Level p_19871_) {
      super(p_19870_, p_19871_);
      this.animationFactory = new AnimationFactory(this, new AnimationList(new Animation[]{IDLE, SWIM}));
      this.paddlePositions = new float[2];
      this.boatInWaterOffset = new InterpoleValue(0.0F, 0.4F);
      this.f_19850_ = true;
   }

   public EntityExampleSharkBoat(Level p_38293_, double p_38294_, double p_38295_, double p_38296_) {
      this((EntityType)ExampleModEntities.SHARK_BOAT.get(), p_38293_);
      this.m_6034_(p_38294_, p_38295_, p_38296_);
      this.f_19854_ = p_38294_;
      this.f_19855_ = p_38295_;
      this.f_19856_ = p_38296_;
   }

   public void onAnimationTick(Animation animation, int tick) {
   }

   public void onAnimationEnd(Animation animation) {
   }

   public void onAnimationStart(Animation animation) {
   }

   protected void m_7378_(CompoundTag p_20052_) {
   }

   protected void m_7380_(CompoundTag p_20139_) {
   }

   public Packet<?> m_5654_() {
      return NetworkHooks.getEntitySpawningPacket(this);
   }

   public AnimationFactory getAnimationFactory() {
      return this.animationFactory;
   }

   public long getTicks() {
      return (long)this.f_19797_;
   }

   protected float m_6380_(Pose p_38327_, EntityDimensions p_38328_) {
      return p_38328_.f_20378_;
   }

   protected Entity.MovementEmission m_142319_() {
      return MovementEmission.EVENTS;
   }

   protected void m_8097_() {
      this.f_19804_.m_135372_(DATA_ID_HURT, 0);
      this.f_19804_.m_135372_(DATA_ID_HURTDIR, 1);
      this.f_19804_.m_135372_(DATA_ID_DAMAGE, 0.0F);
      this.f_19804_.m_135372_(DATA_ID_TYPE, Type.OAK.ordinal());
      this.f_19804_.m_135372_(DATA_ID_PADDLE_LEFT, false);
      this.f_19804_.m_135372_(DATA_ID_PADDLE_RIGHT, false);
      this.f_19804_.m_135372_(DATA_ID_BUBBLE_TIME, 0);
   }

   public boolean m_7337_(Entity p_38376_) {
      return canVehicleCollide(this, p_38376_);
   }

   public static boolean canVehicleCollide(Entity p_38324_, Entity p_38325_) {
      return (p_38325_.m_5829_() || p_38325_.m_6094_()) && !p_38324_.m_20365_(p_38325_);
   }

   public boolean m_5829_() {
      return true;
   }

   public boolean m_6094_() {
      return true;
   }

   protected Vec3 m_7643_(Direction.Axis p_38335_, BlockUtil.FoundRectangle p_38336_) {
      return LivingEntity.m_21289_(super.m_7643_(p_38335_, p_38336_));
   }

   public double m_6048_() {
      return 0.4 + (double)this.boatInWaterOffset.valueO;
   }

   public boolean m_6469_(DamageSource p_38319_, float p_38320_) {
      if (this.m_6673_(p_38319_)) {
         return false;
      } else if (!this.f_19853_.f_46443_ && !this.m_213877_()) {
         this.setHurtDir(-this.getHurtDir());
         this.setHurtTime(10);
         this.setDamage(this.getDamage() + p_38320_ * 10.0F);
         this.m_5834_();
         this.m_146852_(GameEvent.f_223706_, p_38319_.m_7639_());
         boolean flag = p_38319_.m_7639_() instanceof Player && ((Player)p_38319_.m_7639_()).m_150110_().f_35937_;
         if (flag || this.getDamage() > 40.0F) {
            if (!flag && this.f_19853_.m_46469_().m_46207_(GameRules.f_46137_)) {
               this.destroy(p_38319_);
            }

            this.m_146870_();
         }

         return true;
      } else {
         return true;
      }
   }

   protected void destroy(DamageSource p_219862_) {
      this.m_19998_(Items.f_42415_);
   }

   public void m_6845_(boolean p_38381_) {
      if (!this.f_19853_.f_46443_) {
         this.isAboveBubbleColumn = true;
         this.bubbleColumnDirectionIsDown = p_38381_;
         if (this.getBubbleTime() == 0) {
            this.setBubbleTime(60);
         }
      }

      this.f_19853_.m_7106_(ParticleTypes.f_123769_, this.m_20185_() + (double)this.f_19796_.m_188501_(), this.m_20186_() + 0.7, this.m_20189_() + (double)this.f_19796_.m_188501_(), (double)0.0F, (double)0.0F, (double)0.0F);
      if (this.f_19796_.m_188503_(20) == 0) {
         this.f_19853_.m_7785_(this.m_20185_(), this.m_20186_(), this.m_20189_(), this.m_5509_(), this.m_5720_(), 1.0F, 0.8F + 0.4F * this.f_19796_.m_188501_(), false);
         this.m_146852_(GameEvent.f_157784_, this.m_6688_());
      }

   }

   public void m_7334_(Entity p_38373_) {
      if (p_38373_ instanceof Boat) {
         if (p_38373_.m_20191_().f_82289_ < this.m_20191_().f_82292_) {
            super.m_7334_(p_38373_);
         }
      } else if (p_38373_.m_20191_().f_82289_ <= this.m_20191_().f_82289_) {
         super.m_7334_(p_38373_);
      }

   }

   public void m_6053_() {
      this.setHurtDir(-this.getHurtDir());
      this.setHurtTime(10);
      this.setDamage(this.getDamage() * 11.0F);
   }

   public boolean m_6087_() {
      return !this.m_213877_();
   }

   public void m_6453_(double p_38299_, double p_38300_, double p_38301_, float p_38302_, float p_38303_, int p_38304_, boolean p_38305_) {
      this.lerpX = p_38299_;
      this.lerpY = p_38300_;
      this.lerpZ = p_38301_;
      this.lerpYRot = (double)p_38302_;
      this.lerpXRot = (double)p_38303_;
      this.lerpSteps = 10;
   }

   public Direction m_6374_() {
      return this.m_6350_().m_122427_();
   }

   public void m_8119_() {
      this.boatInWaterOffset.update(0.1F);
      if (this.getStatus() == Status.IN_WATER) {
         this.boatInWaterOffset.setTo(0.4F);
      } else {
         this.boatInWaterOffset.setTo(0.0F);
      }

      this.getAnimationFactory().updateAnimations();
      if (EntityUtils.isMovingByPlayer(this)) {
         this.animationFactory.play(SWIM);
         Vec3 viewPos = this.m_20182_().m_82549_(this.m_20252_(0.0F).m_82542_((double)-1.5F, (double)0.0F, (double)-1.5F));
         if (this.getStatus() == Status.IN_WATER) {
            for(int i = 0; i < 10; ++i) {
               this.f_19853_.m_7106_(ParticleTypes.f_123774_, viewPos.f_82479_ + (double)RandomUtils.randomFloat(-0.25F, 0.25F), this.m_20186_() + (double)0.75F, viewPos.f_82481_ + (double)RandomUtils.randomFloat(-0.25F, 0.25F), (double)0.25F, (double)0.25F, (double)0.25F);
            }

            for(int i = 0; i < 20; ++i) {
               this.f_19853_.m_7106_(ParticleTypes.f_123769_, this.m_20208_((double)1.0F), this.m_20186_() + (double)0.75F, this.m_20262_((double)1.0F), (double)0.25F, (double)0.25F, (double)0.25F);
            }

            if (this.f_19797_ % 5 == 0) {
               this.f_19853_.m_5594_((Player)null, this.m_20183_(), SoundEvents.f_11917_, SoundSource.AMBIENT, 0.1F, RandomUtils.randomFloat(0.5F, 0.6F));
               this.f_19853_.m_5594_((Player)null, this.m_20183_(), SoundEvents.f_11917_, SoundSource.AMBIENT, 0.2F, RandomUtils.randomFloat(1.5F, 1.6F));
            }
         }

         if (this.f_19797_ % 2 == 0) {
            this.f_19853_.m_5594_((Player)null, this.m_20183_(), SoundEvents.f_12442_, SoundSource.AMBIENT, 0.5F, RandomUtils.randomFloat(0.5F, 0.6F));
            this.f_19853_.m_5594_((Player)null, this.m_20183_(), SoundEvents.f_144068_, SoundSource.AMBIENT, 0.5F, RandomUtils.randomFloat(0.5F, 0.6F));
         }
      } else if (this.getStatus() == Status.IN_WATER) {
         this.animationFactory.play(IDLE);
      } else {
         this.animationFactory.stop(SWIM);
         this.animationFactory.stop(IDLE);
      }

      this.oldStatus = this.status;
      this.status = this.getStatus();
      if (this.status != Status.UNDER_WATER && this.status != Status.UNDER_FLOWING_WATER) {
         this.outOfControlTicks = 0.0F;
      } else {
         ++this.outOfControlTicks;
      }

      if (!this.f_19853_.f_46443_ && this.outOfControlTicks >= 60.0F) {
         this.m_20153_();
      }

      if (this.getHurtTime() > 0) {
         this.setHurtTime(this.getHurtTime() - 1);
      }

      if (this.getDamage() > 0.0F) {
         this.setDamage(this.getDamage() - 1.0F);
      }

      super.m_8119_();
      this.tickLerp();
      if (this.m_6109_()) {
         if (!(this.m_146895_() instanceof Player)) {
            this.setPaddleState(false, false);
         } else {
            this.setInput((Player)this.m_146895_());
         }

         this.floatBoat();
         if (this.f_19853_.f_46443_) {
            this.controlBoat();
            this.f_19853_.m_5503_(new ServerboundPaddleBoatPacket(this.getPaddleState(0), this.getPaddleState(1)));
         }

         this.m_6478_(MoverType.SELF, this.m_20184_());
      } else {
         this.m_20256_(Vec3.f_82478_);
      }

      this.tickBubbleColumn();

      for(int i = 0; i <= 1; ++i) {
         if (this.getPaddleState(i)) {
            if (!this.m_20067_() && (double)(this.paddlePositions[i] % ((float)Math.PI * 2F)) <= (double)((float)Math.PI / 4F) && (double)((this.paddlePositions[i] + ((float)Math.PI / 8F)) % ((float)Math.PI * 2F)) >= (double)((float)Math.PI / 4F)) {
               SoundEvent soundevent = this.getPaddleSound();
               if (soundevent != null) {
                  Vec3 vec3 = this.m_20252_(1.0F);
                  double d0 = i == 1 ? -vec3.f_82481_ : vec3.f_82481_;
                  double d1 = i == 1 ? vec3.f_82479_ : -vec3.f_82479_;
                  this.f_19853_.m_6263_((Player)null, this.m_20185_() + d0, this.m_20186_(), this.m_20189_() + d1, soundevent, this.m_5720_(), 1.0F, 0.8F + 0.4F * this.f_19796_.m_188501_());
               }
            }

            float[] var10000 = this.paddlePositions;
            var10000[i] += ((float)Math.PI / 8F);
         } else {
            this.paddlePositions[i] = 0.0F;
         }
      }

      this.m_20101_();
      List<Entity> list = this.f_19853_.m_6249_(this, this.m_20191_().m_82377_((double)0.2F, (double)-0.01F, (double)0.2F), EntitySelector.m_20421_(this));
      if (!list.isEmpty()) {
         boolean flag = !this.f_19853_.f_46443_ && !(this.m_6688_() instanceof Player);

         for(int j = 0; j < list.size(); ++j) {
            Entity entity = (Entity)list.get(j);
            if (!entity.m_20363_(this)) {
               if (flag && this.m_20197_().size() < this.getMaxPassengers() && !entity.m_20159_() && entity.m_20205_() < this.m_20205_() && entity instanceof LivingEntity && !(entity instanceof WaterAnimal) && !(entity instanceof Player)) {
                  entity.m_20329_(this);
               } else {
                  this.m_7334_(entity);
               }
            }
         }
      }

   }

   private void tickBubbleColumn() {
      if (this.f_19853_.f_46443_) {
         int i = this.getBubbleTime();
         if (i > 0) {
            this.bubbleMultiplier += 0.05F;
         } else {
            this.bubbleMultiplier -= 0.1F;
         }

         this.bubbleMultiplier = Mth.m_14036_(this.bubbleMultiplier, 0.0F, 1.0F);
         this.bubbleAngleO = this.bubbleAngle;
         this.bubbleAngle = 10.0F * (float)Math.sin((double)(0.5F * (float)this.f_19853_.m_46467_())) * this.bubbleMultiplier;
      } else {
         if (!this.isAboveBubbleColumn) {
            this.setBubbleTime(0);
         }

         int k = this.getBubbleTime();
         if (k > 0) {
            --k;
            this.setBubbleTime(k);
            int j = 60 - k - 1;
            if (j > 0 && k == 0) {
               this.setBubbleTime(0);
               Vec3 vec3 = this.m_20184_();
               if (this.bubbleColumnDirectionIsDown) {
                  this.m_20256_(vec3.m_82520_((double)0.0F, -0.7, (double)0.0F));
                  this.m_20153_();
               } else {
                  this.m_20334_(vec3.f_82479_, this.m_146862_((p_150274_) -> p_150274_ instanceof Player) ? 2.7 : 0.6, vec3.f_82481_);
               }
            }

            this.isAboveBubbleColumn = false;
         }
      }

   }

   @Nullable
   protected SoundEvent getPaddleSound() {
      switch (this.getStatus()) {
         case IN_WATER:
         case UNDER_WATER:
         case UNDER_FLOWING_WATER:
            return SoundEvents.f_11707_;
         case ON_LAND:
            return SoundEvents.f_11706_;
         case IN_AIR:
         default:
            return null;
      }
   }

   private void tickLerp() {
      if (this.m_6109_()) {
         this.lerpSteps = 0;
         this.m_217006_(this.m_20185_(), this.m_20186_(), this.m_20189_());
      }

      if (this.lerpSteps > 0) {
         double d0 = this.m_20185_() + (this.lerpX - this.m_20185_()) / (double)this.lerpSteps;
         double d1 = this.m_20186_() + (this.lerpY - this.m_20186_()) / (double)this.lerpSteps;
         double d2 = this.m_20189_() + (this.lerpZ - this.m_20189_()) / (double)this.lerpSteps;
         double d3 = Mth.m_14175_(this.lerpYRot - (double)this.m_146908_());
         this.m_146922_(this.m_146908_() + (float)d3 / (float)this.lerpSteps);
         this.m_146926_(this.m_146909_() + (float)(this.lerpXRot - (double)this.m_146909_()) / (float)this.lerpSteps);
         --this.lerpSteps;
         this.m_6034_(d0, d1, d2);
         this.m_19915_(this.m_146908_(), this.m_146909_());
      }

   }

   public void setPaddleState(boolean p_38340_, boolean p_38341_) {
      this.f_19804_.m_135381_(DATA_ID_PADDLE_LEFT, p_38340_);
      this.f_19804_.m_135381_(DATA_ID_PADDLE_RIGHT, p_38341_);
   }

   public float getRowingTime(int p_38316_, float p_38317_) {
      return this.getPaddleState(p_38316_) ? Mth.m_144920_(this.paddlePositions[p_38316_] - ((float)Math.PI / 8F), this.paddlePositions[p_38316_], p_38317_) : 0.0F;
   }

   private Boat.Status getStatus() {
      Boat.Status boat$status = this.isUnderwater();
      if (boat$status != null) {
         this.waterLevel = this.m_20191_().f_82292_;
         return boat$status;
      } else if (this.checkInWater()) {
         return Status.IN_WATER;
      } else {
         float f = this.getGroundFriction();
         if (f > 0.0F) {
            this.landFriction = f;
            return Status.ON_LAND;
         } else {
            return Status.IN_AIR;
         }
      }
   }

   public float getWaterLevelAbove() {
      AABB aabb = this.m_20191_();
      int i = Mth.m_14107_(aabb.f_82288_);
      int j = Mth.m_14165_(aabb.f_82291_);
      int k = Mth.m_14107_(aabb.f_82292_);
      int l = Mth.m_14165_(aabb.f_82292_ - this.lastYd);
      int i1 = Mth.m_14107_(aabb.f_82290_);
      int j1 = Mth.m_14165_(aabb.f_82293_);
      BlockPos.MutableBlockPos blockpos$mutableblockpos = new BlockPos.MutableBlockPos();

      label39:
      for(int k1 = k; k1 < l; ++k1) {
         float f = 0.0F;

         for(int l1 = i; l1 < j; ++l1) {
            for(int i2 = i1; i2 < j1; ++i2) {
               blockpos$mutableblockpos.m_122178_(l1, k1, i2);
               FluidState fluidstate = this.f_19853_.m_6425_(blockpos$mutableblockpos);
               if (this.canBoatInFluid(fluidstate)) {
                  f = Math.max(f, fluidstate.m_76155_(this.f_19853_, blockpos$mutableblockpos));
               }

               if (f >= 1.0F) {
                  continue label39;
               }
            }
         }

         if (f < 1.0F) {
            return (float)blockpos$mutableblockpos.m_123342_() + f;
         }
      }

      return (float)(l + 1);
   }

   public boolean canBoatInFluid(FluidState state) {
      return state.m_192917_(Fluids.f_76192_) || state.m_192917_(Fluids.f_76193_);
   }

   public boolean canBoatInFluid(FluidType type) {
      return type == Fluids.f_76193_.getFluidType();
   }

   public float getGroundFriction() {
      AABB aabb = this.m_20191_();
      AABB aabb1 = new AABB(aabb.f_82288_, aabb.f_82289_ - 0.001, aabb.f_82290_, aabb.f_82291_, aabb.f_82289_, aabb.f_82293_);
      int i = Mth.m_14107_(aabb1.f_82288_) - 1;
      int j = Mth.m_14165_(aabb1.f_82291_) + 1;
      int k = Mth.m_14107_(aabb1.f_82289_) - 1;
      int l = Mth.m_14165_(aabb1.f_82292_) + 1;
      int i1 = Mth.m_14107_(aabb1.f_82290_) - 1;
      int j1 = Mth.m_14165_(aabb1.f_82293_) + 1;
      VoxelShape voxelshape = Shapes.m_83064_(aabb1);
      float f = 0.0F;
      int k1 = 0;
      BlockPos.MutableBlockPos blockpos$mutableblockpos = new BlockPos.MutableBlockPos();

      for(int l1 = i; l1 < j; ++l1) {
         for(int i2 = i1; i2 < j1; ++i2) {
            int j2 = (l1 != i && l1 != j - 1 ? 0 : 1) + (i2 != i1 && i2 != j1 - 1 ? 0 : 1);
            if (j2 != 2) {
               for(int k2 = k; k2 < l; ++k2) {
                  if (j2 <= 0 || k2 != k && k2 != l - 1) {
                     blockpos$mutableblockpos.m_122178_(l1, k2, i2);
                     BlockState blockstate = this.f_19853_.m_8055_(blockpos$mutableblockpos);
                     if (!(blockstate.m_60734_() instanceof WaterlilyBlock) && Shapes.m_83157_(blockstate.m_60812_(this.f_19853_, blockpos$mutableblockpos).m_83216_((double)l1, (double)k2, (double)i2), voxelshape, BooleanOp.f_82689_)) {
                        f += blockstate.getFriction(this.f_19853_, blockpos$mutableblockpos, this);
                        ++k1;
                     }
                  }
               }
            }
         }
      }

      return f / (float)k1;
   }

   private boolean checkInWater() {
      AABB aabb = this.m_20191_();
      int i = Mth.m_14107_(aabb.f_82288_);
      int j = Mth.m_14165_(aabb.f_82291_);
      int k = Mth.m_14107_(aabb.f_82289_);
      int l = Mth.m_14165_(aabb.f_82289_ + 0.001);
      int i1 = Mth.m_14107_(aabb.f_82290_);
      int j1 = Mth.m_14165_(aabb.f_82293_);
      boolean flag = false;
      this.waterLevel = -Double.MAX_VALUE;
      BlockPos.MutableBlockPos blockpos$mutableblockpos = new BlockPos.MutableBlockPos();

      for(int k1 = i; k1 < j; ++k1) {
         for(int l1 = k; l1 < l; ++l1) {
            for(int i2 = i1; i2 < j1; ++i2) {
               blockpos$mutableblockpos.m_122178_(k1, l1, i2);
               FluidState fluidstate = this.f_19853_.m_6425_(blockpos$mutableblockpos);
               if (this.canBoatInFluid(fluidstate)) {
                  float f = (float)l1 + fluidstate.m_76155_(this.f_19853_, blockpos$mutableblockpos);
                  this.waterLevel = Math.max((double)f, this.waterLevel);
                  flag |= aabb.f_82289_ < (double)f;
               }
            }
         }
      }

      return flag;
   }

   @Nullable
   private Boat.Status isUnderwater() {
      AABB aabb = this.m_20191_();
      double d0 = aabb.f_82292_ + 0.001;
      int i = Mth.m_14107_(aabb.f_82288_);
      int j = Mth.m_14165_(aabb.f_82291_);
      int k = Mth.m_14107_(aabb.f_82292_);
      int l = Mth.m_14165_(d0);
      int i1 = Mth.m_14107_(aabb.f_82290_);
      int j1 = Mth.m_14165_(aabb.f_82293_);
      boolean flag = false;
      BlockPos.MutableBlockPos blockpos$mutableblockpos = new BlockPos.MutableBlockPos();

      for(int k1 = i; k1 < j; ++k1) {
         for(int l1 = k; l1 < l; ++l1) {
            for(int i2 = i1; i2 < j1; ++i2) {
               blockpos$mutableblockpos.m_122178_(k1, l1, i2);
               FluidState fluidstate = this.f_19853_.m_6425_(blockpos$mutableblockpos);
               if (this.canBoatInFluid(fluidstate) && d0 < (double)((float)blockpos$mutableblockpos.m_123342_() + fluidstate.m_76155_(this.f_19853_, blockpos$mutableblockpos))) {
                  if (!fluidstate.m_76170_()) {
                     return Status.UNDER_FLOWING_WATER;
                  }

                  flag = true;
               }
            }
         }
      }

      return flag ? Status.UNDER_WATER : null;
   }

   private void floatBoat() {
      double d0 = (double)-0.04F;
      double d1 = this.m_20068_() ? (double)0.0F : (double)-0.04F;
      double d2 = (double)0.0F;
      this.invFriction = 0.05F;
      if (this.oldStatus == Status.IN_AIR && this.status != Status.IN_AIR && this.status != Status.ON_LAND) {
         this.waterLevel = this.m_20227_((double)1.0F);
         this.m_6034_(this.m_20185_(), (double)(this.getWaterLevelAbove() - this.m_20206_()) + 0.101, this.m_20189_());
         this.m_20256_(this.m_20184_().m_82542_((double)1.0F, (double)0.0F, (double)1.0F));
         this.lastYd = (double)0.0F;
         this.status = Status.IN_WATER;
      } else {
         if (this.status == Status.IN_WATER) {
            d2 = (this.waterLevel - this.m_20186_()) / (double)this.m_20206_();
            this.invFriction = 0.95F;
         } else if (this.status == Status.UNDER_FLOWING_WATER) {
            d1 = -7.0E-4;
            this.invFriction = 0.9F;
         } else if (this.status == Status.UNDER_WATER) {
            d2 = (double)0.01F;
            this.invFriction = 0.45F;
         } else if (this.status == Status.IN_AIR) {
            this.invFriction = 0.9F;
         } else if (this.status == Status.ON_LAND) {
            this.invFriction = this.landFriction;
            if (this.m_6688_() instanceof Player) {
               this.landFriction /= 4.0F;
            }
         }

         Vec3 vec3 = this.m_20184_();
         this.m_20334_(vec3.f_82479_ * (double)this.invFriction, vec3.f_82480_ + d1, vec3.f_82481_ * (double)this.invFriction);
         this.deltaRotation *= this.invFriction;
         if (d2 > (double)0.0F) {
            Vec3 vec31 = this.m_20184_();
            this.m_20334_(vec31.f_82479_, (vec31.f_82480_ + d2 * 0.06153846016296973) * (double)0.75F, vec31.f_82481_);
         }
      }

   }

   private void controlBoat() {
      if (this.m_20160_()) {
         float f = 0.0F;
         if (this.inputLeft) {
            --this.deltaRotation;
         }

         if (this.inputRight) {
            ++this.deltaRotation;
         }

         if (this.inputRight != this.inputLeft && !this.inputUp && !this.inputDown) {
            f += 0.005F;
         }

         this.m_146922_(this.m_146908_() + this.deltaRotation);
         if (this.inputUp) {
            f += 0.04F;
         }

         if (this.inputDown) {
            f -= 0.005F;
         }

         this.m_20256_(this.m_20184_().m_82520_((double)(Mth.m_14031_(-this.m_146908_() * ((float)Math.PI / 180F)) * f), (double)0.0F, (double)(Mth.m_14089_(this.m_146908_() * ((float)Math.PI / 180F)) * f)));
         this.setPaddleState(this.inputRight && !this.inputLeft || this.inputUp, this.inputLeft && !this.inputRight || this.inputUp);
      }

   }

   protected float getSinglePassengerXOffset() {
      return 0.0F;
   }

   public void m_7332_(Entity p_38379_) {
      if (this.m_20363_(p_38379_)) {
         float f = this.getSinglePassengerXOffset() - 0.5F;
         float f1 = (float)((this.m_213877_() ? (double)0.01F : this.m_6048_()) + p_38379_.m_6049_());
         if (this.m_20197_().size() > 1) {
            int i = this.m_20197_().indexOf(p_38379_);
            if (i == 0) {
               f = 0.2F;
            } else {
               f = -0.6F;
            }

            if (p_38379_ instanceof Animal) {
               f += 0.2F;
            }
         }

         Vec3 vec3 = (new Vec3((double)f, (double)0.0F, (double)0.0F)).m_82524_(-this.m_146908_() * ((float)Math.PI / 180F) - ((float)Math.PI / 2F));
         p_38379_.m_6034_(this.m_20185_() + vec3.f_82479_, this.m_20186_() + (double)f1, this.m_20189_() + vec3.f_82481_);
         p_38379_.m_146922_(p_38379_.m_146908_() + this.deltaRotation);
         p_38379_.m_5616_(p_38379_.m_6080_() + this.deltaRotation);
         this.clampRotation(p_38379_);
         if (p_38379_ instanceof Animal && this.m_20197_().size() == this.getMaxPassengers()) {
            int j = p_38379_.m_19879_() % 2 == 0 ? 90 : 270;
            p_38379_.m_5618_(((Animal)p_38379_).f_20883_ + (float)j);
            p_38379_.m_5616_(p_38379_.m_6080_() + (float)j);
         }
      }

   }

   public Vec3 m_7688_(LivingEntity p_38357_) {
      Vec3 vec3 = m_19903_((double)(this.m_20205_() * Mth.f_13994_), (double)p_38357_.m_20205_(), p_38357_.m_146908_());
      double d0 = this.m_20185_() + vec3.f_82479_;
      double d1 = this.m_20189_() + vec3.f_82481_;
      BlockPos blockpos = new BlockPos(d0, this.m_20191_().f_82292_, d1);
      BlockPos blockpos1 = blockpos.m_7495_();
      if (!this.f_19853_.m_46801_(blockpos1)) {
         List<Vec3> list = Lists.newArrayList();
         double d2 = this.f_19853_.m_45573_(blockpos);
         if (DismountHelper.m_38439_(d2)) {
            list.add(new Vec3(d0, (double)blockpos.m_123342_() + d2, d1));
         }

         double d3 = this.f_19853_.m_45573_(blockpos1);
         if (DismountHelper.m_38439_(d3)) {
            list.add(new Vec3(d0, (double)blockpos1.m_123342_() + d3, d1));
         }

         UnmodifiableIterator var14 = p_38357_.m_7431_().iterator();

         while(var14.hasNext()) {
            Pose pose = (Pose)var14.next();

            for(Vec3 vec31 : list) {
               if (DismountHelper.m_150279_(this.f_19853_, vec31, p_38357_, pose)) {
                  p_38357_.m_20124_(pose);
                  return vec31;
               }
            }
         }
      }

      return super.m_7688_(p_38357_);
   }

   protected void clampRotation(Entity p_38322_) {
      p_38322_.m_5618_(this.m_146908_());
      float f = Mth.m_14177_(p_38322_.m_146908_() - this.m_146908_());
      float f1 = Mth.m_14036_(f, -105.0F, 105.0F);
      p_38322_.f_19859_ += f1 - f;
      p_38322_.m_146922_(p_38322_.m_146908_() + f1 - f);
      p_38322_.m_5616_(p_38322_.m_146908_());
   }

   public void m_7340_(Entity p_38383_) {
      this.clampRotation(p_38383_);
   }

   public InteractionResult m_6096_(Player p_38330_, InteractionHand p_38331_) {
      if (p_38330_.m_36341_()) {
         return InteractionResult.PASS;
      } else if (this.outOfControlTicks < 60.0F) {
         if (!this.f_19853_.f_46443_) {
            return p_38330_.m_20329_(this) ? InteractionResult.CONSUME : InteractionResult.PASS;
         } else {
            return InteractionResult.SUCCESS;
         }
      } else {
         return InteractionResult.PASS;
      }
   }

   protected void m_7840_(double p_38307_, boolean p_38308_, BlockState p_38309_, BlockPos p_38310_) {
      this.lastYd = this.m_20184_().f_82480_;
      if (!this.m_20159_()) {
         if (p_38308_) {
            if (this.f_19789_ > 3.0F) {
               if (this.status != Status.ON_LAND) {
                  this.m_183634_();
                  return;
               }

               this.m_142535_(this.f_19789_, 1.0F, DamageSource.f_19315_);
               if (!this.f_19853_.f_46443_ && !this.m_213877_()) {
                  this.m_6074_();
               }
            }

            this.m_183634_();
         } else if (!this.canBoatInFluid(this.f_19853_.m_6425_(this.m_20183_().m_7495_())) && p_38307_ < (double)0.0F) {
            this.f_19789_ -= (float)p_38307_;
         }
      }

   }

   public boolean getPaddleState(int p_38314_) {
      return (Boolean)this.f_19804_.m_135370_(p_38314_ == 0 ? DATA_ID_PADDLE_LEFT : DATA_ID_PADDLE_RIGHT) && this.m_6688_() != null;
   }

   public void setDamage(float p_38312_) {
      this.f_19804_.m_135381_(DATA_ID_DAMAGE, p_38312_);
   }

   public float getDamage() {
      return (Float)this.f_19804_.m_135370_(DATA_ID_DAMAGE);
   }

   public void setHurtTime(int p_38355_) {
      this.f_19804_.m_135381_(DATA_ID_HURT, p_38355_);
   }

   public int getHurtTime() {
      return (Integer)this.f_19804_.m_135370_(DATA_ID_HURT);
   }

   private void setBubbleTime(int p_38367_) {
      this.f_19804_.m_135381_(DATA_ID_BUBBLE_TIME, p_38367_);
   }

   private int getBubbleTime() {
      return (Integer)this.f_19804_.m_135370_(DATA_ID_BUBBLE_TIME);
   }

   public float getBubbleAngle(float p_38353_) {
      return Mth.m_14179_(p_38353_, this.bubbleAngleO, this.bubbleAngle);
   }

   public void setHurtDir(int p_38363_) {
      this.f_19804_.m_135381_(DATA_ID_HURTDIR, p_38363_);
   }

   public int getHurtDir() {
      return (Integer)this.f_19804_.m_135370_(DATA_ID_HURTDIR);
   }

   protected boolean m_7310_(Entity p_38390_) {
      return this.m_20197_().size() < this.getMaxPassengers() && !this.canBoatInFluid(this.getEyeInFluidType());
   }

   protected int getMaxPassengers() {
      return 1;
   }

   @Nullable
   public Entity m_6688_() {
      return this.m_146895_();
   }

   public void setInput(Player player) {
      this.inputLeft = player.f_20900_ > 0.0F;
      this.inputRight = player.f_20900_ < 0.0F;
      this.inputUp = player.f_20902_ > 0.0F;
      this.inputDown = player.f_20902_ < 0.0F;
   }

   public boolean m_5842_() {
      return this.status == Status.UNDER_WATER || this.status == Status.UNDER_FLOWING_WATER;
   }

   protected void m_20348_(Entity passenger) {
      super.m_20348_(passenger);
      if (this.m_6109_() && this.lerpSteps > 0) {
         this.lerpSteps = 0;
         this.m_19890_(this.lerpX, this.lerpY, this.lerpZ, (float)this.lerpYRot, (float)this.lerpXRot);
      }

   }

   public ItemStack m_142340_() {
      return new ItemStack(Items.f_42415_);
   }

   static {
      DATA_ID_HURT = SynchedEntityData.m_135353_(Boat.class, EntityDataSerializers.f_135028_);
      DATA_ID_HURTDIR = SynchedEntityData.m_135353_(Boat.class, EntityDataSerializers.f_135028_);
      DATA_ID_DAMAGE = SynchedEntityData.m_135353_(Boat.class, EntityDataSerializers.f_135029_);
      DATA_ID_TYPE = SynchedEntityData.m_135353_(Boat.class, EntityDataSerializers.f_135028_);
      DATA_ID_PADDLE_LEFT = SynchedEntityData.m_135353_(Boat.class, EntityDataSerializers.f_135035_);
      DATA_ID_PADDLE_RIGHT = SynchedEntityData.m_135353_(Boat.class, EntityDataSerializers.f_135035_);
      DATA_ID_BUBBLE_TIME = SynchedEntityData.m_135353_(Boat.class, EntityDataSerializers.f_135028_);
   }
}
