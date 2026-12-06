package org.astemir.pussinboots.client.render.pussinboots;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.astemir.api.client.SARenderTypes;
import org.astemir.api.client.model.ModelRenderLayer;
import org.astemir.api.client.render.RenderCall;
import org.astemir.api.utils.ResourceUtils;
import org.astemir.pussinboots.common.entity.EntityPussInBoots;

public class LayerPussEyes extends ModelRenderLayer<EntityPussInBoots, ModelPussInBoots> {
   public final ResourceLocation TEXTURE = ResourceUtils.loadTexture("pussinboots", "entity/pussinboots/puss_eyes.png");

   public LayerPussEyes(ModelPussInBoots model) {
      super(model);
   }

   public void render(PoseStack pPoseStack, MultiBufferSource pBuffer, EntityPussInBoots instance, int pPackedLight, float pPartialTick, float r, float g, float b, float a) {
      ((ModelPussInBoots)this.getModel()).renderModel(pPoseStack, pBuffer.m_6299_(this.getBuffer(instance)), this.getEyeLight(), OverlayTexture.f_118083_, r, g, b, 1.0F, RenderCall.LAYER, false);
   }

   public ResourceLocation getTexture(EntityPussInBoots instance) {
      return this.TEXTURE;
   }

   public RenderType getBuffer(EntityPussInBoots entity) {
      return SARenderTypes.eyesTransparent(this.getTexture(entity));
   }

   public int getEyeLight() {
      return 15728640;
   }
}
