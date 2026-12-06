package org.astemir.api.common.animation;

import net.minecraft.resources.ResourceLocation;
import org.astemir.api.utils.ResourceUtils;

public class AnimatedResourceLocation {
   private ResourceLocation[] frames;
   private double speed = (double)1.0F;

   public AnimatedResourceLocation(String modId, String path, int count, double speed) {
      this.speed = speed;
      this.frames = new ResourceLocation[count];

      for(int i = 0; i < count; ++i) {
         this.frames[i] = ResourceUtils.loadTexture(modId, String.format(path, i));
      }

   }

   public ResourceLocation getResourceLocation(int ticks) {
      double factor = (double)1.0F / this.speed;
      int index = (int)((double)ticks / factor % (double)this.frames.length * factor / factor);
      if (index == this.frames.length) {
         index = 0;
      }

      return this.frames[index];
   }
}
