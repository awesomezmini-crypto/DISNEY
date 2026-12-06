package org.astemir.api.common.gfx;

import net.minecraft.network.FriendlyByteBuf;
import org.astemir.api.math.Color;
import org.astemir.api.math.InterpoleValue;
import org.astemir.api.utils.NetworkUtils;

public class GFXBlackOut extends GFXEffect {
   private InterpoleValue value = new InterpoleValue(1.0F, 0.0F);
   private Color color;
   private double speed;

   public GFXBlackOut(Color color, double speed) {
      this.color = color;
      this.speed = (double)((float)speed / 10.0F);
   }

   public GFXBlackOut() {
   }

   public void update() {
      this.value.update((float)this.speed);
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
      return Math.abs(this.value.valueO) <= 0.001F;
   }

   public InterpoleValue getValue() {
      return this.value;
   }

   public Color getColor() {
      return this.color;
   }

   public GFXEffectType getEffectType() {
      return GFXEffectType.BLACK_OUT;
   }
}
