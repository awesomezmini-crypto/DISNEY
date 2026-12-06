package org.astemir.pussinboots.client.render.shrek;

import net.minecraft.resources.ResourceLocation;
import org.astemir.api.client.animation.InterpolationType;
import org.astemir.api.client.animation.SmoothnessType;
import org.astemir.api.client.model.AnimatedAdvancedModel;
import org.astemir.api.utils.ResourceUtils;
import org.astemir.pussinboots.common.entity.EntityShrek;

public class ModelShrekDeath extends AnimatedAdvancedModel<EntityShrek> {
   public static ResourceLocation TEXTURE = ResourceUtils.loadTexture("pussinboots", "entity/shrek_death.png");
   public static ResourceLocation MODEL = ResourceUtils.loadModel("pussinboots", "entity/shrek_death.geo.json");
   public static ResourceLocation ANIMATIONS = ResourceUtils.loadAnimation("pussinboots", "entity/shrek_death.animation.json");

   public ModelShrekDeath() {
      super(MODEL, ANIMATIONS);
      this.interpolation(InterpolationType.CATMULLROM);
      this.smoothnessType(SmoothnessType.EXPONENTIAL);
   }

   public boolean isEncrypted() {
      return true;
   }

   public ResourceLocation getTexture(EntityShrek death) {
      return TEXTURE;
   }
}
