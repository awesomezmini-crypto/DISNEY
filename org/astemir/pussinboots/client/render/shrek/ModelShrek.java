package org.astemir.pussinboots.client.render.shrek;

import net.minecraft.resources.ResourceLocation;
import org.astemir.api.client.animation.InterpolationType;
import org.astemir.api.client.animation.SmoothnessType;
import org.astemir.api.client.model.AnimatedAdvancedModel;
import org.astemir.api.client.render.cube.ModelElement;
import org.astemir.api.utils.ResourceUtils;
import org.astemir.pussinboots.common.entity.EntityShrek;

public class ModelShrek extends AnimatedAdvancedModel<EntityShrek> {
   public static ResourceLocation TEXTURE = ResourceUtils.loadTexture("pussinboots", "entity/shrek.png");
   public static ResourceLocation MODEL = ResourceUtils.loadModel("pussinboots", "entity/shrek.geo.json");
   public static ResourceLocation ANIMATIONS = ResourceUtils.loadAnimation("pussinboots", "entity/shrek.animation.json");

   public ModelShrek() {
      super(MODEL, ANIMATIONS);
      this.interpolation(InterpolationType.CATMULLROM);
      this.smoothnessType(SmoothnessType.EXPONENTIAL);
   }

   public void animate(EntityShrek animated, float limbSwing, float limbSwingAmount, float ticks, float delta, float headYaw, float headPitch) {
      ModelElement head = this.getModelElement("head");
      if (head != null) {
         this.lookAt(head, headPitch, headYaw);
      }

   }

   public boolean isEncrypted() {
      return true;
   }

   public ResourceLocation getTexture(EntityShrek death) {
      return TEXTURE;
   }
}
