package org.astemir.pussinboots.client.render.pussinboots;

import net.minecraft.resources.ResourceLocation;
import org.astemir.api.client.animation.InterpolationType;
import org.astemir.api.client.animation.SmoothnessType;
import org.astemir.api.client.model.AnimatedAdvancedModel;
import org.astemir.api.client.render.cube.ModelElement;
import org.astemir.api.utils.ResourceUtils;
import org.astemir.pussinboots.common.entity.EntityPussInBoots;

public class ModelPussInBoots extends AnimatedAdvancedModel<EntityPussInBoots> {
   public static ResourceLocation TEXTURE = ResourceUtils.loadTexture("pussinboots", "entity/pussinboots/puss_in_boots.png");
   public static ResourceLocation MODEL = ResourceUtils.loadModel("pussinboots", "entity/puss_in_boots.geo.json");
   public static ResourceLocation ANIMATIONS = ResourceUtils.loadAnimation("pussinboots", "entity/puss_in_boots.animation.json");

   public ModelPussInBoots() {
      super(MODEL, ANIMATIONS);
      this.interpolation(InterpolationType.CATMULLROM);
      this.smoothnessType(SmoothnessType.EXPONENTIAL);
      this.addLayer(new LayerPussEyes(this));
   }

   public void animate(EntityPussInBoots animated, float limbSwing, float limbSwingAmount, float ticks, float delta, float headYaw, float headPitch) {
      ModelElement head = this.getModelElement("head");
      if (head != null) {
         this.lookAt(head, headPitch, headYaw);
      }

   }

   public boolean isEncrypted() {
      return true;
   }

   public ResourceLocation getTexture(EntityPussInBoots death) {
      return TEXTURE;
   }
}
