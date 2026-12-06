package org.astemir.api.common.gfx;

import net.minecraft.network.FriendlyByteBuf;
import org.astemir.api.math.Color;
import org.astemir.api.math.InterpoleValue;
import org.astemir.api.utils.NetworkUtils;

public class GFXBlackInOut extends GFXEffect {
   private InterpoleValue firstValue = new InterpoleValue(0.0F, 1.0F);
   private InterpoleValue secondValue = new InterpoleValue(1.0F, 0.0F);
   private Color color;
   private double speed;
   private boolean out = false;

   public GFXBlackInOut(Color color, double speed) {
      this.color = color;
      this.speed = (double)((float)speed / 10.0F);
   }

   public GFXBlackInOut() {
   }

   public void update() {
      if (this.out) {
         this.secondValue.update((float)this.speed);
      } else {
         if (this.firstValue.valueO >= 0.99F) {
            this.out = true;
         }

         this.firstValue.update((float)this.speed);
      }

   }

   public void read(FriendlyByteBuf buf) {
      this.color = NetworkUtils.readColor(buf);
      this.speed = buf.readDouble();
   }

   public void write(FriendlyByteBuf buf) {
      NetworkUtils.writeColor(buf, this.color);
      buf.writeDouble(this.speed);
   }

   public boolean isRemoved() {
      if (this.out) {
         return Math.abs(this.secondValue.valueO) <= 0.001F;
      } else {
         return false;
      }
   }

   public InterpoleValue getValue() {
      return this.out ? this.secondValue : this.firstValue;
   }

   public Color getColor() {
      return this.color;
   }

   public GFXEffectType getEffectType() {
      return GFXEffectType.BLACK_IN_OUT;
   }
}
