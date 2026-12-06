package org.astemir.api.common.gfx;

import net.minecraft.network.FriendlyByteBuf;

public class GFXScreenShake extends GFXEffect {
   private double shakePower = (double)0.25F;
   private int ticks = 0;

   public GFXScreenShake(double shakePower, int ticks) {
      this.shakePower = shakePower;
      this.ticks = ticks;
   }

   public GFXScreenShake() {
   }

   public void update() {
      if (this.ticks > 0) {
         --this.ticks;
      }

   }

   public void read(FriendlyByteBuf buf) {
      this.shakePower = buf.readDouble();
      this.ticks = buf.readInt();
   }

   public void write(FriendlyByteBuf buf) {
      buf.writeDouble(this.shakePower);
      buf.writeInt(this.ticks);
   }

   public double getShakePower() {
      return this.shakePower;
   }

   public int getTicks() {
      return this.ticks;
   }

   public boolean isRemoved() {
      return this.ticks <= 0;
   }

   public GFXEffectType getEffectType() {
      return GFXEffectType.SCREEN_SHAKE;
   }
}
