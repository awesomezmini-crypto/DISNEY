package org.astemir.api.mixin.client;

import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraftforge.common.MinecraftForge;
import org.astemir.api.client.event.SkySetupEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

@Mixin(
   value = {DimensionSpecialEffects.class},
   priority = 500
)
public class MixinDimensionSpecialEffects {
   @Overwrite(
      remap = true
   )
   @Nullable
   public float[] m_7518_(float pTimeOfDay, float pPartialTicks) {
      ClientLevel level = Minecraft.m_91087_().f_91073_;
      SkySetupEvent.ComputeSunriseColor event = new SkySetupEvent.ComputeSunriseColor(pTimeOfDay, level.m_46722_(pPartialTicks), level.m_46661_(pPartialTicks), pPartialTicks);
      MinecraftForge.EVENT_BUS.post(event);
      return event.getSunriseColor();
   }
}
