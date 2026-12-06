package org.astemir.pussinboots.common.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.NetworkHooks;
import org.astemir.api.utils.EntityUtils;

public class EntityDeathFire extends Entity {
   public EntityDeathFire(EntityType<EntityDeathFire> pEntityType, Level pLevel) {
      super(pEntityType, pLevel);
   }

   protected void m_8097_() {
   }

   protected void m_7378_(CompoundTag pCompound) {
   }

   protected void m_7380_(CompoundTag pCompound) {
   }

   public void m_8119_() {
      super.m_8119_();

      for(LivingEntity entity : EntityUtils.getEntities(LivingEntity.class, this.f_19853_, this.m_20183_(), 1.5F, (e) -> !(e instanceof EntityDeath))) {
         entity.m_6469_(DamageSource.f_19308_, 5.0F);
         entity.m_20254_(10);
      }

   }

   public Packet<?> m_5654_() {
      return NetworkHooks.getEntitySpawningPacket(this);
   }
}
