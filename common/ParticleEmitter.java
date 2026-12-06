package org.astemir.api.common;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.astemir.api.math.Vector3;
import org.astemir.api.utils.RandomUtils;

public class ParticleEmitter {
   private ParticleOptions particle;
   private int count = 1;
   private int ticks = 0;
   private Vector3 size = new Vector3(0.0F, 0.0F, 0.0F);

   public ParticleEmitter(ParticleOptions particle) {
      this.particle = particle;
   }

   public void update() {
      ++this.ticks;
   }

   public void emit(Level level, Vector3 position, Vector3 speed) {
      for(int i = 0; i < this.count; ++i) {
         Vector3 pos = new Vector3(position.getX() + this.getXOffset(), position.getY() + this.getYOffset(), position.getZ() + this.getZOffset());
         this.renderParticle(level, pos, speed);
      }

   }

   public void renderParticle(Level level, Vector3 point, Vector3 speed) {
      level.m_7106_(this.particle, (double)point.getX(), (double)point.getY(), (double)point.getZ(), (double)speed.getX(), (double)speed.getY(), (double)speed.getZ());
   }

   public ParticleEmitter size(Vector3 size) {
      this.size = size;
      return this;
   }

   public ParticleEmitter count(int count) {
      this.count = count;
      return this;
   }

   private float getXOffset() {
      return this.size.x > 0.0F ? RandomUtils.randomFloat(-this.size.x, this.size.x) : 0.0F;
   }

   private float getYOffset() {
      return this.size.y > 0.0F ? RandomUtils.randomFloat(-this.size.y, this.size.y) : 0.0F;
   }

   private float getZOffset() {
      return this.size.z > 0.0F ? RandomUtils.randomFloat(-this.size.z, this.size.z) : 0.0F;
   }

   public int getTicks() {
      return this.ticks;
   }

   public static ParticleOptions item(ItemStack item) {
      return new ItemParticleOption(ParticleTypes.f_123752_, item);
   }

   public static ParticleOptions block(BlockState state) {
      return new BlockParticleOption(ParticleTypes.f_123794_, state);
   }

   public static ParticleOptions blockMarker(BlockState state) {
      return new BlockParticleOption(ParticleTypes.f_194652_, state);
   }

   public static ParticleOptions blockDust(BlockState state) {
      return new BlockParticleOption(ParticleTypes.f_123814_, state);
   }
}
