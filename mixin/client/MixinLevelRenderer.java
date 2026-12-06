package org.astemir.api.mixin.client;

import com.mojang.blaze3d.platform.GlStateManager.DestFactor;
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import com.mojang.math.Matrix4f;
import com.mojang.math.Vector3f;
import javax.annotation.Nullable;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.DimensionSpecialEffects.SkyType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import org.astemir.api.client.event.RenderSunEvent;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(
   value = {LevelRenderer.class},
   priority = 500
)
public abstract class MixinLevelRenderer {
   @Shadow
   @Nullable
   private ClientLevel f_109465_;
   @Shadow
   private int f_109477_;
   @Shadow
   @Final
   private Minecraft f_109461_;
   @Shadow
   @Nullable
   private VertexBuffer f_109472_;
   @Shadow
   @Final
   private static ResourceLocation f_109455_;
   @Shadow
   @Final
   private static ResourceLocation f_109454_;
   @Shadow
   @Nullable
   private VertexBuffer f_109471_;
   @Shadow
   @Nullable
   private VertexBuffer f_109473_;

   @Shadow
   protected abstract boolean m_234310_(Camera var1);

   @Shadow
   protected abstract void m_109780_(PoseStack var1);

   @Overwrite(
      remap = true
   )
   public void m_202423_(PoseStack pPoseStack, Matrix4f pProjectionMatrix, float pPartialTick, Camera pCamera, boolean p_202428_, Runnable pSkyFogSetup) {
      if (!this.f_109465_.m_104583_().renderSky(this.f_109465_, this.f_109477_, pPartialTick, pPoseStack, pCamera, pProjectionMatrix, p_202428_, pSkyFogSetup)) {
         pSkyFogSetup.run();
         if (!p_202428_) {
            FogType fogtype = pCamera.m_167685_();
            if (fogtype != FogType.POWDER_SNOW && fogtype != FogType.LAVA && !this.m_234310_(pCamera)) {
               if (this.f_109461_.f_91073_.m_104583_().m_108883_() == SkyType.END) {
                  this.m_109780_(pPoseStack);
               } else if (this.f_109461_.f_91073_.m_104583_().m_108883_() == SkyType.NORMAL) {
                  RenderSystem.m_69472_();
                  Vec3 vec3 = this.f_109465_.m_171660_(this.f_109461_.f_91063_.m_109153_().m_90583_(), pPartialTick);
                  float f = (float)vec3.f_82479_;
                  float f1 = (float)vec3.f_82480_;
                  float f2 = (float)vec3.f_82481_;
                  FogRenderer.m_109036_();
                  BufferBuilder bufferbuilder = Tesselator.m_85913_().m_85915_();
                  RenderSystem.m_69458_(false);
                  RenderSystem.m_157429_(f, f1, f2, 1.0F);
                  ShaderInstance shaderinstance = RenderSystem.m_157196_();
                  this.f_109472_.m_85921_();
                  this.f_109472_.m_166867_(pPoseStack.m_85850_().m_85861_(), pProjectionMatrix, shaderinstance);
                  VertexBuffer.m_85931_();
                  RenderSystem.m_69478_();
                  RenderSystem.m_69453_();
                  float[] afloat = this.f_109465_.m_104583_().m_7518_(this.f_109465_.m_46942_(pPartialTick), pPartialTick);
                  if (afloat != null) {
                     RenderSystem.m_157427_(GameRenderer::m_172811_);
                     RenderSystem.m_69472_();
                     RenderSystem.m_157429_(1.0F, 1.0F, 1.0F, 1.0F);
                     pPoseStack.m_85836_();
                     pPoseStack.m_85845_(Vector3f.f_122223_.m_122240_(90.0F));
                     float f3 = Mth.m_14031_(this.f_109465_.m_46490_(pPartialTick)) < 0.0F ? 180.0F : 0.0F;
                     pPoseStack.m_85845_(Vector3f.f_122227_.m_122240_(f3));
                     pPoseStack.m_85845_(Vector3f.f_122227_.m_122240_(90.0F));
                     float f4 = afloat[0];
                     float f5 = afloat[1];
                     float f6 = afloat[2];
                     Matrix4f matrix4f = pPoseStack.m_85850_().m_85861_();
                     bufferbuilder.m_166779_(Mode.TRIANGLE_FAN, DefaultVertexFormat.f_85815_);
                     bufferbuilder.m_85982_(matrix4f, 0.0F, 100.0F, 0.0F).m_85950_(f4, f5, f6, afloat[3]).m_5752_();
                     int i = 16;

                     for(int j = 0; j <= 16; ++j) {
                        float f7 = (float)j * ((float)Math.PI * 2F) / 16.0F;
                        float f8 = Mth.m_14031_(f7);
                        float f9 = Mth.m_14089_(f7);
                        bufferbuilder.m_85982_(matrix4f, f8 * 120.0F, f9 * 120.0F, -f9 * 40.0F * afloat[3]).m_85950_(afloat[0], afloat[1], afloat[2], 0.0F).m_5752_();
                     }

                     BufferUploader.m_231202_(bufferbuilder.m_231175_());
                     pPoseStack.m_85849_();
                  }

                  RenderSystem.m_69493_();
                  RenderSystem.m_69416_(SourceFactor.SRC_ALPHA, DestFactor.ONE, SourceFactor.ONE, DestFactor.ZERO);
                  pPoseStack.m_85836_();
                  RenderSunEvent event = new RenderSunEvent(pPoseStack, this.f_109465_.m_46942_(pPartialTick), this.f_109465_.m_46722_(pPartialTick), pPartialTick);
                  MinecraftForge.EVENT_BUS.post(event);
                  RenderSystem.m_157429_(event.getColor().r, event.getColor().g, event.getColor().b, event.getColor().a);
                  pPoseStack.m_85845_(Vector3f.f_122225_.m_122240_(event.getYRot()));
                  pPoseStack.m_85845_(Vector3f.f_122223_.m_122240_(event.getXRot()));
                  Matrix4f matrix4f1 = pPoseStack.m_85850_().m_85861_();
                  float f12 = event.getSize();
                  float verticalOffset = event.getVerticalOffset();
                  RenderSystem.m_157427_(GameRenderer::m_172817_);
                  RenderSystem.m_157456_(0, f_109455_);
                  bufferbuilder.m_166779_(Mode.QUADS, DefaultVertexFormat.f_85817_);
                  bufferbuilder.m_85982_(matrix4f1, -f12, verticalOffset, -f12).m_7421_(0.0F, 0.0F).m_5752_();
                  bufferbuilder.m_85982_(matrix4f1, f12, verticalOffset, -f12).m_7421_(1.0F, 0.0F).m_5752_();
                  bufferbuilder.m_85982_(matrix4f1, f12, verticalOffset, f12).m_7421_(1.0F, 1.0F).m_5752_();
                  bufferbuilder.m_85982_(matrix4f1, -f12, verticalOffset, f12).m_7421_(0.0F, 1.0F).m_5752_();
                  BufferUploader.m_231202_(bufferbuilder.m_231175_());
                  f12 = 20.0F;
                  RenderSystem.m_157456_(0, f_109454_);
                  int k = this.f_109465_.m_46941_();
                  int l = k % 4;
                  int i1 = k / 4 % 2;
                  float f13 = (float)(l + 0) / 4.0F;
                  float f14 = (float)(i1 + 0) / 2.0F;
                  float f15 = (float)(l + 1) / 4.0F;
                  float f16 = (float)(i1 + 1) / 2.0F;
                  bufferbuilder.m_166779_(Mode.QUADS, DefaultVertexFormat.f_85817_);
                  bufferbuilder.m_85982_(matrix4f1, -f12, -100.0F, f12).m_7421_(f15, f16).m_5752_();
                  bufferbuilder.m_85982_(matrix4f1, f12, -100.0F, f12).m_7421_(f13, f16).m_5752_();
                  bufferbuilder.m_85982_(matrix4f1, f12, -100.0F, -f12).m_7421_(f13, f14).m_5752_();
                  bufferbuilder.m_85982_(matrix4f1, -f12, -100.0F, -f12).m_7421_(f15, f14).m_5752_();
                  BufferUploader.m_231202_(bufferbuilder.m_231175_());
                  RenderSystem.m_69472_();
                  float f10 = this.f_109465_.m_104811_(pPartialTick) * event.getColor().a;
                  if (f10 > 0.0F) {
                     RenderSystem.m_157429_(f10, f10, f10, f10);
                     FogRenderer.m_109017_();
                     this.f_109471_.m_85921_();
                     this.f_109471_.m_166867_(pPoseStack.m_85850_().m_85861_(), pProjectionMatrix, GameRenderer.m_172808_());
                     VertexBuffer.m_85931_();
                     pSkyFogSetup.run();
                  }

                  RenderSystem.m_157429_(1.0F, 1.0F, 1.0F, 1.0F);
                  RenderSystem.m_69461_();
                  pPoseStack.m_85849_();
                  RenderSystem.m_69472_();
                  RenderSystem.m_157429_(0.0F, 0.0F, 0.0F, 1.0F);
                  double d0 = this.f_109461_.f_91074_.m_20299_(pPartialTick).f_82480_ - this.f_109465_.m_6106_().m_171687_(this.f_109465_);
                  if (d0 < (double)0.0F) {
                     pPoseStack.m_85836_();
                     pPoseStack.m_85837_((double)0.0F, (double)12.0F, (double)0.0F);
                     this.f_109473_.m_85921_();
                     this.f_109473_.m_166867_(pPoseStack.m_85850_().m_85861_(), pProjectionMatrix, shaderinstance);
                     VertexBuffer.m_85931_();
                     pPoseStack.m_85849_();
                  }

                  if (this.f_109465_.m_104583_().m_108882_()) {
                     RenderSystem.m_157429_(f * 0.2F + 0.04F, f1 * 0.2F + 0.04F, f2 * 0.6F + 0.1F, 1.0F);
                  } else {
                     RenderSystem.m_157429_(f, f1, f2, 1.0F);
                  }

                  RenderSystem.m_69493_();
                  RenderSystem.m_69458_(true);
               }
            }
         }

      }
   }
}
