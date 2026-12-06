package org.astemir.api.utils;

import java.util.List;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.ForgeEventFactory;
import org.astemir.api.common.entity.IEventEntity;
import org.astemir.api.math.Vector3;
import org.astemir.api.network.PacketArgument;
import org.astemir.api.network.messages.ClientMessageEntityEvent;
import org.astemir.api.network.messages.ServerMessageEntityEvent;

public class EntityUtils {
   public static void damageEntity(LivingEntity damager, Entity target) {
      damageEntity(damager, target, 1.0F, false);
   }

   public static void damageEntity(LivingEntity damager, Entity target, boolean breakShield) {
      damageEntity(damager, target, 1.0F, breakShield);
   }

   public static void damageEntity(LivingEntity damager, Entity target, float multiplier) {
      damageEntity(damager, target, multiplier, false);
   }

   public static void damageEntity(LivingEntity damager, Entity target, float multiplier, boolean breakShield) {
      float f = (float)damager.m_21133_(Attributes.f_22281_);
      float f1 = (float)damager.m_21133_(Attributes.f_22282_);
      if (target instanceof LivingEntity) {
         f += EnchantmentHelper.m_44833_(damager.m_21205_(), ((LivingEntity)target).m_6336_());
         f1 += (float)EnchantmentHelper.m_44894_(damager);
      }

      int i = EnchantmentHelper.m_44914_(damager);
      if (i > 0) {
         target.m_20254_(i * 4);
      }

      boolean flag = target.m_6469_(DamageSource.m_19370_(damager), f * multiplier);
      if (target instanceof Player player) {
         ItemStack mainHand = damager.m_21205_();
         ItemStack usingItem = player.m_6117_() ? player.m_21211_() : ItemStack.f_41583_;
         if ((!mainHand.m_41619_() && mainHand.m_41720_() instanceof AxeItem || breakShield) && usingItem.m_150930_(Items.f_42740_)) {
            player.m_36335_().m_41524_(Items.f_42740_, 100);
            player.m_5810_();
            damager.f_19853_.m_7605_(player, (byte)30);
         }
      }

      if (flag) {
         if (f1 > 0.0F && target instanceof LivingEntity) {
            ((LivingEntity)target).m_147240_((double)(f1 * 0.5F), (double)Mth.m_14031_(damager.m_146908_() * ((float)Math.PI / 180F)), (double)(-Mth.m_14089_(damager.m_146908_() * ((float)Math.PI / 180F))));
            damager.m_20256_(damager.m_20184_().m_82542_(0.6, (double)1.0F, 0.6));
         }

         damager.m_19970_(damager, target);
         damager.m_21335_(target);
      }

   }

   public static boolean canBeTargeted(Player player) {
      return !player.m_7500_() && !player.m_5833_();
   }

   public static boolean hasTarget(Mob mob) {
      return isEntityExist(mob.m_5448_());
   }

   public static boolean isEntityExist(Entity entity) {
      return entity != null ? entity.m_6084_() : false;
   }

   public static float getMotionPotential(Entity entity) {
      float f = Math.min((float)entity.m_20184_().m_82556_() * 100.0F, 1.0F);
      return f;
   }

   public static boolean isMoving(LivingEntity entity, float min, float max) {
      float limbSwingAmount = 0.0F;
      boolean shouldSit = entity.m_20159_() && entity.m_20202_() != null && entity.m_20202_().shouldRiderSit();
      if (!shouldSit && entity.m_6084_()) {
         limbSwingAmount = Mth.m_14179_(0.1F, entity.f_20923_, entity.f_20924_);
         if (limbSwingAmount > 1.0F) {
            limbSwingAmount = 1.0F;
         }
      }

      return !(limbSwingAmount > min) || !(limbSwingAmount < max) || isMovingByPlayer(entity);
   }

   public static boolean isMoving(Entity entity, float min, float max) {
      return !(entity.m_20184_().m_82553_() > (double)min) || !(entity.m_20184_().m_82553_() < (double)max) || isMovingByPlayer(entity);
   }

   public static boolean isMovingByPlayer(Entity entity) {
      boolean isMovingByPlayer = false;
      Entity entity1 = entity.m_6688_();
      if (entity1 instanceof Player player && entity1 != null) {
         isMovingByPlayer = player.f_20900_ > 0.0F || player.f_20902_ > 0.0F || player.f_20900_ < 0.0F || player.f_20902_ < 0.0F;
      }

      return isMovingByPlayer;
   }

   public static boolean isEntityLookingAtDegree(Entity entity, LivingEntity looker, double degree) {
      degree *= (double)1.0F + (double)looker.m_20270_(entity) * 0.1;
      return isEntityLookingAt(entity, looker, degree);
   }

   public static boolean isEntityLookingAt(Entity entity, LivingEntity looker) {
      return isEntityLookingAt(entity, looker, 0.025);
   }

   public static boolean isEntityLookingAt(Entity entity, LivingEntity looker, double d) {
      Vec3 vec3 = looker.m_20252_(1.0F).m_82541_();
      Vec3 vec31 = new Vec3(entity.m_20185_() - looker.m_20185_(), entity.m_20188_() - looker.m_20188_(), entity.m_20189_() - looker.m_20189_());
      double d0 = vec31.m_82553_();
      vec31 = vec31.m_82541_();
      double d1 = vec3.m_82526_(vec31);
      return d1 > (double)1.0F - d / d0 ? looker.m_142582_(entity) : false;
   }

   public static <T extends Entity> List<T> getEntities(Class<T> entityClass, Level level, BlockPos pos, float radius, Predicate<? super T> predicate) {
      return level.m_6443_(entityClass, (new AABB(pos)).m_82400_((double)radius), predicate);
   }

   public static <T extends Entity> List<T> getEntities(Class<T> entityClass, Level level, BlockPos pos, float radius) {
      return level.m_45976_(entityClass, (new AABB(pos)).m_82400_((double)radius));
   }

   public static <T extends Entity> T getEntity(Class<T> entityClass, Level level, BlockPos pos, float radius, Predicate<? super T> predicate) {
      List<T> list = getEntities(entityClass, level, pos, radius, predicate);
      return (T)(list.size() > 0 ? (Entity)list.get(0) : null);
   }

   public static <T extends Entity> T getEntity(Class<T> entityClass, Level level, BlockPos pos, float radius) {
      List<T> list = getEntities(entityClass, level, pos, radius);
      return (T)(list.size() > 0 ? (Entity)list.get(0) : null);
   }

   public static BlockHitResult getBlockHit(Entity entity, double distance) {
      return getBlockHit(entity, 0.0F, 0.0F, distance);
   }

   public static BlockHitResult getBlockHit(Entity entity, float xRot, float yRot, double distance) {
      float f = entity.m_146909_() + xRot;
      float f1 = entity.m_146908_() + yRot;
      Vec3 eyePos = entity.m_146892_();
      float f2 = Mth.m_14089_(-f1 * ((float)Math.PI / 180F) - (float)Math.PI);
      float f3 = Mth.m_14031_(-f1 * ((float)Math.PI / 180F) - (float)Math.PI);
      float f4 = -Mth.m_14089_(-f * ((float)Math.PI / 180F));
      float f5 = Mth.m_14031_(-f * ((float)Math.PI / 180F));
      float f6 = f3 * f4;
      float f7 = f2 * f4;
      Vec3 vec31 = eyePos.m_82520_((double)f6 * distance, (double)f5 * distance, (double)f7 * distance);
      return entity.f_19853_.m_45547_(new ClipContext(eyePos, vec31, Block.OUTLINE, Fluid.NONE, entity));
   }

   public static <T extends Entity & IEventEntity> void playClientEvent(T entity, int event, PacketArgument... arguments) {
      if (!entity.f_19853_.f_46443_) {
         NetworkUtils.sendToAllPlayers(new ClientMessageEntityEvent(entity.m_19879_(), event, arguments));
      }
   }

   public static <T extends Entity & IEventEntity> void playClientEvent(T entity, ServerPlayer serverPlayer, int event, PacketArgument... arguments) {
      if (!entity.f_19853_.f_46443_) {
         NetworkUtils.sendToPlayer(serverPlayer, new ClientMessageEntityEvent(entity.m_19879_(), event, arguments));
      }
   }

   public static <T extends Entity & IEventEntity> void playServerEvent(T entity, int event, PacketArgument... arguments) {
      if (entity.f_19853_.f_46443_) {
         NetworkUtils.sendToServer(new ServerMessageEntityEvent(entity.m_19879_(), event, arguments));
      }
   }

   public static void breakNearbyBlocks(LivingEntity entity, Vector3 size, int yOffset, int blockBreakChance) {
      if (ForgeEventFactory.getMobGriefingEvent(entity.f_19853_, entity) && !entity.f_19853_.f_46443_) {
         int j1 = Mth.m_14107_(entity.m_20186_());
         int i2 = Mth.m_14107_(entity.m_20185_());
         int j2 = Mth.m_14107_(entity.m_20189_());
         boolean flag = false;

         for(int j = (int)(-size.x); (float)j <= size.x; ++j) {
            for(int k2 = (int)(-size.z); (float)k2 <= size.z; ++k2) {
               for(int k = -yOffset; (float)k <= size.y; ++k) {
                  int l2 = i2 + j;
                  int l = j1 + k;
                  int i1 = j2 + k2;
                  BlockPos blockpos = new BlockPos(l2, l, i1);
                  BlockState blockstate = entity.f_19853_.m_8055_(blockpos);
                  if (!WorldUtils.isUnbreakableBlock(blockstate) && ForgeEventFactory.onEntityDestroyBlock(entity, blockpos, blockstate) && RandomUtils.doWithChance((float)blockBreakChance)) {
                     flag = entity.f_19853_.m_46953_(blockpos, true, entity) || flag;
                  }
               }
            }
         }

         if (flag) {
            entity.f_19853_.m_5898_((Player)null, 1022, entity.m_20183_(), 0);
         }
      }

   }
}
