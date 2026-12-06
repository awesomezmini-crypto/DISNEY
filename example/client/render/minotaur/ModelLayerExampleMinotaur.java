package org.astemir.example.client.render.minotaur;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import org.astemir.api.client.SARenderTypes;
import org.astemir.api.client.model.ModelRenderLayer;
import org.astemir.api.utils.ResourceUtils;
import org.astemir.example.common.entity.EntityExampleMinotaur;

public class ModelLayerExampleMinotaur extends ModelRenderLayer<EntityExampleMinotaur, ModelExampleMinotaur> {
   public final ResourceLocation TEXTURE = ResourceUtils.loadTexture("skillsapi", "entity/minotaur_eyes.png");

   public ModelLayerExampleMinotaur(ModelExampleMinotaur model) {
      super(model);
   }

   public void render(PoseStack pPoseStack, MultiBufferSource pBuffer, EntityExampleMinotaur instance, int pPackedLight, float pPartialTick, float r, float g, float b, float a) {
   }

   public ResourceLocation getTexture(EntityExampleMinotaur instance) {
      return this.TEXTURE;
   }

   public RenderType getBuffer(EntityExampleMinotaur entity) {
      return SARenderTypes.eyesTransparent(this.getTexture(entity));
   }

   public int getEyeLight() {
      return 15728640;
   }
}
