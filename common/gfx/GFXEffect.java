package org.astemir.api.common.gfx;

import net.minecraft.network.FriendlyByteBuf;

public abstract class GFXEffect {
   public abstract void update();

   public abstract void read(FriendlyByteBuf var1);

   public abstract void write(FriendlyByteBuf var1);

   public abstract boolean isRemoved();

   public abstract GFXEffectType getEffectType();
}
