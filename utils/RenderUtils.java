package org.astemir.api.utils;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Quaternion;
import com.mojang.math.Vector3f;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.Material;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;

public class RenderUtils {
   public static void renderEntityInInventory(int p_98851_, int p_98852_, int p_98853_, float p_98854_, float p_98855_, LivingEntity p_98856_) {
      float f = (float)Math.atan((double)(p_98854_ / 40.0F));
      float f1 = (float)Math.atan((double)(p_98855_ / 40.0F));
      renderEntityInInventoryRaw(p_98851_, p_98852_, p_98853_, f, f1, p_98856_);
   }

   public static void renderEntityInInventoryRaw(int p_98851_, int p_98852_, int p_98853_, float angleXComponent, float angleYComponent, LivingEntity p_98856_) {
      PoseStack posestack = RenderSystem.m_157191_();
      posestack.m_85836_();
      posestack.m_85837_((double)p_98851_, (double)p_98852_, (double)1050.0F);
      posestack.m_85841_(1.0F, 1.0F, -1.0F);
      RenderSystem.m_157182_();
      PoseStack posestack1 = new PoseStack();
      posestack1.m_85837_((double)0.0F, (double)0.0F, (double)1000.0F);
      posestack1.m_85841_((float)p_98853_, (float)p_98853_, (float)p_98853_);
      Quaternion quaternion = Vector3f.f_122227_.m_122240_(180.0F);
      Quaternion quaternion1 = Vector3f.f_122223_.m_122240_(angleYComponent * 20.0F);
      quaternion.m_80148_(quaternion1);
      posestack1.m_85845_(quaternion);
      float f2 = p_98856_.f_20883_;
      float f3 = p_98856_.m_146908_();
      float f4 = p_98856_.m_146909_();
      float f5 = p_98856_.f_20886_;
      float f6 = p_98856_.f_20885_;
      p_98856_.f_20883_ = 180.0F + angleXComponent * 20.0F;
      p_98856_.m_146922_(180.0F + angleXComponent * 40.0F);
      p_98856_.m_146926_(-angleYComponent * 20.0F);
      p_98856_.f_20885_ = p_98856_.m_146908_();
      p_98856_.f_20886_ = p_98856_.m_146908_();
      Lighting.m_166384_();
      EntityRenderDispatcher entityrenderdispatcher = Minecraft.m_91087_().m_91290_();
      quaternion1.m_80157_();
      entityrenderdispatcher.m_114412_(quaternion1);
      entityrenderdispatcher.m_114468_(false);
      MultiBufferSource.BufferSource multibuffersource$buffersource = Minecraft.m_91087_().m_91269_().m_110104_();
      RenderSystem.m_69890_(() -> entityrenderdispatcher.m_114384_(p_98856_, (double)0.0F, (double)0.0F, (double)0.0F, 0.0F, 1.0F, posestack1, multibuffersource$buffersource, 15728880));
      multibuffersource$buffersource.m_109911_();
      entityrenderdispatcher.m_114468_(true);
      p_98856_.f_20883_ = f2;
      p_98856_.m_146922_(f3);
      p_98856_.m_146926_(f4);
      p_98856_.f_20886_ = f5;
      p_98856_.f_20885_ = f6;
      posestack.m_85849_();
      RenderSystem.m_157182_();
      Lighting.m_84931_();
   }

   public static void fillScreenWithTexture(PoseStack stack, ResourceLocation texture, float r, float g, float b, float a) {
      Minecraft minecraft = Minecraft.m_91087_();
      int x1 = 0;
      int y1 = 0;
      int x2 = minecraft.m_91268_().m_85445_();
      int y2 = minecraft.m_91268_().m_85446_();
      stack.m_85836_();
      RenderSystem.m_69478_();
      RenderSystem.m_69453_();
      RenderSystem.m_157429_(r, g, b, a);
      RenderSystem.m_157456_(0, texture);
      Gui.m_93133_(stack, x1, y1, (float)x1, (float)y1, x2, y2, x2, y2);
      RenderSystem.m_69461_();
      RenderSystem.m_69472_();
      stack.m_85849_();
   }

   public static Material material(String modId, String path) {
      return new Material(TextureAtlas.f_118259_, ResourceUtils.loadResource(modId, path));
   }
}
