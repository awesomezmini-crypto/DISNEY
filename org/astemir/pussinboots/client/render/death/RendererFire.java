package org.astemir.pussinboots.client.render.death;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Matrix3f;
import com.mojang.math.Matrix4f;
import com.mojang.math.Vector3f;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import org.astemir.api.math.Color;
import org.astemir.api.math.Vector3;
import org.astemir.api.utils.MathUtils;
import org.astemir.pussinboots.common.entity.EntityDeathFire;

public class RendererFire extends EntityRenderer<EntityDeathFire> {
   private static final ResourceLocation TEXTURE = new ResourceLocation("textures/block/fire_0.png");

   public RendererFire(EntityRendererProvider.Context pContext) {
      super(pContext);
      this.f_114477_ = 0.0F;
      this.f_114478_ = 0.0F;
   }

   protected int getBlockLightLevel(EntityDeathFire pEntity, BlockPos pPos) {
      return 15;
   }

   public void render(EntityDeathFire pEntity, float pEntityYaw, float pPartialTicks, PoseStack pMatrixStack, MultiBufferSource pBuffer, int pPackedLight) {
      float ticks = (float)pEntity.f_19797_ + pPartialTicks;
      float defaultScaleValue = 1.0F;
      if (ticks < 10.0F) {
         defaultScaleValue = MathUtils.abs(MathUtils.sin(ticks / 10.0F));
      }

      for(int i = 0; i < 8; ++i) {
         Color color = Color.WHITE;
         switch (i) {
            case 1 -> color = new Color(1.0F, 0.654902F, 0.972549F, 1.0F);
            case 2 -> color = new Color(1.0F, 0.5058824F, 0.92156863F, 1.0F);
            case 3 -> color = new Color(1.0F, 0.39607844F, 0.95686275F, 1.0F);
            case 4 -> color = new Color(1.0F, 0.30588236F, 0.67058825F, 1.0F);
            case 5 -> color = new Color(0.9411765F, 0.12941177F, 0.7882353F, 1.0F);
            case 6 -> color = new Color(0.9411765F, 0.07450981F, 0.16862746F, 1.0F);
            case 7 -> color = new Color(0.9411765F, 0.08235294F, 0.23137255F, 1.0F);
         }

         color.a = 0.25F + (float)i / 12.0F;
         float f1 = MathUtils.sin((ticks + (float)(i * 20)) / 5.0F) / 2.0F;
         float f2 = MathUtils.sin((ticks + (float)(i * 20)) / 10.0F) / 4.0F;
         float scaleX = 1.0F + (float)i * 0.75F;
         float scaleY = 2.0F + (float)i * 0.95F;

         for(int j = 0; j < 4; ++j) {
            pMatrixStack.m_85836_();
            pMatrixStack.m_85845_(this.f_114476_.m_114470_());
            this.renderFire(pMatrixStack, pEntity, pBuffer, pPackedLight, color, new Vector3(MathUtils.cos(ticks / 2.0F + (float)i + (float)j * 20.0F) / 4.0F, MathUtils.sin(ticks / 3.0F + (float)i + (float)j * 20.0F) / 2.0F, (float)i / 20.0F), new Vector3((scaleX * 0.75F + f1) * defaultScaleValue, (scaleY * 0.75F + f2) * defaultScaleValue, defaultScaleValue));
            pMatrixStack.m_85849_();
         }
      }

      super.m_7392_(pEntity, pEntityYaw, pPartialTicks, pMatrixStack, pBuffer, pPackedLight);
   }

   public void renderFire(PoseStack pMatrixStack, EntityDeathFire pEntity, MultiBufferSource pBuffer, int pPackedLight, Color color, Vector3 offset, Vector3 scale) {
      pMatrixStack.m_85836_();
      int i = pEntity.f_19797_ * 40;
      float f = (float)(i % 1 * 16 + 0) / 16.0F;
      float f1 = (float)(i % 1 * 16 + 16) / 16.0F;
      float f2 = (float)(i / 32 * 16 + 0) / 512.0F;
      float f3 = (float)(i / 32 * 16 + 16) / 512.0F;
      pMatrixStack.m_85837_((double)offset.x, (double)offset.y, (double)offset.z);
      pMatrixStack.m_85845_(Vector3f.f_122225_.m_122240_(180.0F));
      pMatrixStack.m_85841_(scale.x, scale.y, scale.z);
      VertexConsumer vertexconsumer = pBuffer.m_6299_(RenderType.m_234338_(this.getTextureLocation(pEntity)));
      PoseStack.Pose posestack$pose = pMatrixStack.m_85850_();
      Matrix4f matrix4f = posestack$pose.m_85861_();
      Matrix3f matrix3f = posestack$pose.m_85864_();
      vertex(vertexconsumer, matrix4f, matrix3f, -0.5F, -0.25F, (int)(color.r * 255.0F), (int)(color.g * 255.0F), (int)(color.b * 255.0F), (int)(color.a * 255.0F), f, f3, pPackedLight);
      vertex(vertexconsumer, matrix4f, matrix3f, 0.5F, -0.25F, (int)(color.r * 255.0F), (int)(color.g * 255.0F), (int)(color.b * 255.0F), (int)(color.a * 255.0F), f1, f3, pPackedLight);
      vertex(vertexconsumer, matrix4f, matrix3f, 0.5F, 0.75F, (int)(color.r * 255.0F), (int)(color.g * 255.0F), (int)(color.b * 255.0F), (int)(color.a * 255.0F), f1, f2, pPackedLight);
      vertex(vertexconsumer, matrix4f, matrix3f, -0.5F, 0.75F, (int)(color.r * 255.0F), (int)(color.g * 255.0F), (int)(color.b * 255.0F), (int)(color.a * 255.0F), f, f2, pPackedLight);
      pMatrixStack.m_85849_();
   }

   private static void vertex(VertexConsumer pBuffer, Matrix4f pMatrix, Matrix3f pMatrixNormal, float pX, float pY, int pRed, int pGreen, int pBlue, int pAlpha, float pTexU, float pTexV, int pPackedLight) {
      pBuffer.m_85982_(pMatrix, pX, pY, 0.0F).m_6122_(pRed, pGreen, pBlue, pAlpha).m_7421_(pTexU, pTexV).m_86008_(OverlayTexture.f_118083_).m_85969_(pPackedLight).m_85977_(pMatrixNormal, 0.0F, 1.0F, 0.0F).m_5752_();
   }

   public ResourceLocation getTextureLocation(EntityDeathFire pEntity) {
      return new ResourceLocation("pussinboots", "textures/entity/death/death_fire.png");
   }
}
