package org.astemir.pussinboots.client.render.death;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.astemir.api.client.SARenderTypes;
import org.astemir.api.client.model.ModelRenderLayer;
import org.astemir.api.client.render.RenderCall;
import org.astemir.api.utils.MathUtils;
import org.astemir.api.utils.ResourceUtils;
import org.astemir.pussinboots.common.entity.EntityDeath;

public class LayerDeathEyes extends ModelRenderLayer<EntityDeath, ModelDeath> {
   public final ResourceLocation TEXTURE = ResourceUtils.loadTexture("pussinboots", "entity/death/death_eyes.png");

   public LayerDeathEyes(ModelDeath model) {
      super(model);
   }

   public void render(PoseStack pPoseStack, MultiBufferSource pBuffer, EntityDeath instance, int pPackedLight, float pPartialTick, float r, float g, float b, float a) {
      for(double i = (double)0.0F; i < (double)10.0F; ++i) {
         float ticks = (float)instance.f_19797_ + pPartialTick;
         pPoseStack.m_85836_();
         float f1 = (float)(i / (double)10.0F);
         float f2 = (float)(i / (double)15.0F);
         float f3 = (float)(i / (double)60.0F);
         float light = 1.0F;
         if (i != (double)0.0F) {
            pPoseStack.m_85841_(0.6F + f1, 0.6F + f1, 1.0F);
            pPoseStack.m_85837_((double)(MathUtils.cos((float)((double)ticks + i) / 4.0F) / 40.0F), (double)(f2 + MathUtils.sin((float)((double)ticks + i) / 4.0F) / 40.0F), (double)(-f3));
            pPoseStack.m_85837_((double)0.0F, (double)-0.3F, (double)0.025F);
         }

         VertexConsumer consumer = pBuffer.m_6299_(this.getBuffer(instance));
         if (i > (double)0.0F) {
            light -= f1 * 1.35F;
            if (light < 0.0F) {
               light = 0.001F;
            }

            ResourceLocation blur = ResourceUtils.loadTexture("pussinboots", "entity/death/death_eyes_blur.png");
            consumer = pBuffer.m_6299_(SARenderTypes.eyesTransparent(blur));
         }

         ((ModelDeath)this.getModel()).renderModel(pPoseStack, consumer, this.getEyeLight(), OverlayTexture.f_118083_, r, g, b, light, RenderCall.LAYER, false);
         pPoseStack.m_85849_();
      }

   }

   public ResourceLocation getTexture(EntityDeath instance) {
      return this.TEXTURE;
   }

   public RenderType getBuffer(EntityDeath entity) {
      return SARenderTypes.eyesTransparent(this.getTexture(entity));
   }

   public int getEyeLight() {
      return 15728640;
   }
}
