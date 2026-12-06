package org.astemir.example.client.render.minotaur;

import net.minecraft.resources.ResourceLocation;
import org.astemir.api.client.animation.InterpolationType;
import org.astemir.api.client.animation.SmoothnessType;
import org.astemir.api.client.model.AnimatedAdvancedModel;
import org.astemir.api.client.render.cube.ModelElement;
import org.astemir.api.utils.ResourceUtils;
import org.astemir.example.common.entity.EntityExampleMinotaur;

public class ModelExampleMinotaur extends AnimatedAdvancedModel<EntityExampleMinotaur> {
   public static ResourceLocation TEXTURE = ResourceUtils.loadTexture("skillsapi", "entity/minotaur.png");
   public static ResourceLocation MODEL = ResourceUtils.loadModel("skillsapi", "entity/minotaur.geo.json");
   public static ResourceLocation ANIMATIONS = ResourceUtils.loadAnimation("skillsapi", "entity/minotaur.animation.json");

   public ModelExampleMinotaur() {
      super(MODEL, ANIMATIONS);
      this.interpolation(InterpolationType.CATMULLROM);
      this.smoothnessType(SmoothnessType.EXPONENTIAL);
      this.addLayer(new ModelLayerExampleMinotaur(this));
   }

   public void animate(EntityExampleMinotaur animated, float limbSwing, float limbSwingAmount, float ticks, float delta, float headYaw, float headPitch) {
      ModelElement head = this.getModelElement("head");
      if (head != null) {
         this.lookAt(head, headPitch, headYaw);
      }

   }

   public ResourceLocation getTexture(EntityExampleMinotaur minotaur) {
      return TEXTURE;
   }
}
