package org.astemir.pussinboots.client.render.death;

import net.minecraft.resources.ResourceLocation;
import org.astemir.api.client.animation.InterpolationType;
import org.astemir.api.client.animation.SmoothnessType;
import org.astemir.api.client.model.AnimatedAdvancedModel;
import org.astemir.api.client.render.cube.ModelElement;
import org.astemir.api.utils.ResourceUtils;
import org.astemir.pussinboots.common.entity.EntityDeath;

public class ModelDeath extends AnimatedAdvancedModel<EntityDeath> {
   public static ResourceLocation TEXTURE = ResourceUtils.loadTexture("pussinboots", "entity/death/death.png");
   public static ResourceLocation TEXTURE_HOOD = ResourceUtils.loadTexture("pussinboots", "entity/death/death_hood.png");
   public static ResourceLocation MODEL = ResourceUtils.loadModel("pussinboots", "entity/death.geo.json");
   public static ResourceLocation ANIMATIONS = ResourceUtils.loadAnimation("pussinboots", "entity/death.animation.json");

   public ModelDeath() {
      super(MODEL, ANIMATIONS);
      this.interpolation(InterpolationType.CATMULLROM);
      this.smoothnessType(SmoothnessType.EXPONENTIAL);
      this.addLayer(new LayerDeathEyes(this));
   }

   public void animate(EntityDeath animated, float limbSwing, float limbSwingAmount, float ticks, float delta, float headYaw, float headPitch) {
      ModelElement head = this.getModelElement("head");
      if (head != null) {
         this.lookAt(head, headPitch, headYaw);
      }

   }

   public ResourceLocation getTexture(EntityDeath death) {
      return (Boolean)EntityDeath.HOODED.get(death) ? TEXTURE_HOOD : TEXTURE;
   }

   public boolean isEncrypted() {
      return true;
   }
}
