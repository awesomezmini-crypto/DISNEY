package org.astemir.pussinboots.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Vector3f;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.astemir.api.client.event.CameraPreSetupEvent;
import org.astemir.api.client.event.HumanoidAnimationEvent;
import org.astemir.api.client.event.LivingAdvancedRenderEvent;
import org.astemir.api.client.event.SkySetupEvent;
import org.astemir.api.math.Color;
import org.astemir.api.utils.MathUtils;
import org.astemir.pussinboots.common.effects.PIBMobEffects;

public class ClientEvents {
   private static Color color;
   private static float flashingTicks;

   @SubscribeEvent
   public static void onComputeDarkness(SkySetupEvent.ComputeDarkness e) {
      Minecraft minecraft = Minecraft.m_91087_();
      Player player = Minecraft.m_91087_().f_91074_;
      if (player != null) {
         if (minecraft.m_91104_()) {
            return;
         }

         if (player.m_21023_((MobEffect)PIBMobEffects.PANIC_ATTACK.get())) {
            float ticks = (float)player.f_19797_ + e.getPartialTick();
            float f1 = Math.abs(MathUtils.sin(ticks / 40.0F) / 4.0F);
            e.setDarkness(e.getDarkness() - f1);
         }
      }

   }

   @SubscribeEvent
   public static void onLivingRotate(LivingAdvancedRenderEvent.Rotation e) {
      Minecraft minecraft = Minecraft.m_91087_();
      LivingEntity entity = e.getEntityLiving();
      if (entity != null) {
         if (minecraft.m_91104_()) {
            return;
         }

         if (entity.m_21023_((MobEffect)PIBMobEffects.PANIC_ATTACK.get())) {
            float ticks = (float)entity.f_19797_ + e.getPartialTicks();
            e.getMatrixStack().m_85845_(Vector3f.f_122225_.m_122240_(MathUtils.sin(ticks * 2.0F) * 2.0F));
         }
      }

   }

   @SubscribeEvent
   public static void onHumanoidAnimate(HumanoidAnimationEvent e) {
      Minecraft minecraft = Minecraft.m_91087_();
      LivingEntity entity = e.getEntity();
      if (entity != null) {
         if (minecraft.m_91104_()) {
            return;
         }

         if (entity.m_21023_((MobEffect)PIBMobEffects.PANIC_ATTACK.get())) {
            float ticks = (float)entity.f_19797_ + minecraft.getPartialTick();
            e.getRightArm().f_104203_ = e.getHead().f_104203_ + MathUtils.rad(-170.0F);
            e.getLeftArm().f_104203_ = e.getHead().f_104203_ + MathUtils.rad(-170.0F);
            e.getLeftArm().f_104204_ = MathUtils.rad(20.0F + MathUtils.sin(ticks));
            e.getRightArm().f_104204_ = MathUtils.rad(-20.0F + MathUtils.sin(ticks));
         }
      }

   }

   @SubscribeEvent
   public static void onRenderGuiPost(RenderGuiEvent.Post e) {
      Minecraft minecraft = Minecraft.m_91087_();
      Player player = Minecraft.m_91087_().f_91074_;
      if (player != null) {
         if (minecraft.m_91104_()) {
            return;
         }

         if (player.m_21023_((MobEffect)PIBMobEffects.PANIC_ATTACK.get())) {
            float ticks = (float)player.f_19797_ + e.getPartialTick();
            PoseStack stack = e.getPoseStack();
            int x1 = 0;
            int y1 = 0;
            int x2 = minecraft.m_91268_().m_85445_();
            int y2 = minecraft.m_91268_().m_85446_();
            stack.m_85836_();
            RenderSystem.m_69478_();
            RenderSystem.m_69453_();
            RenderSystem.m_157429_(1.0F, 1.0F, 1.0F, 0.1F + MathUtils.sin(ticks / 2.0F) / 20.0F);
            GuiComponent.m_93172_(e.getPoseStack(), x1, y1, x2, y2, (new java.awt.Color(color.r, color.g, color.b, 1.0F)).getRGB());
            RenderSystem.m_69461_();
            stack.m_85849_();
         }
      }

   }

   @SubscribeEvent
   public static void onRenderScreen(CameraPreSetupEvent e) {
      Player player = Minecraft.m_91087_().f_91074_;
      RenderSystem.m_157429_(1.0F, 0.0F, 0.0F, 1.0F);
      if (player != null && player.m_21023_((MobEffect)PIBMobEffects.PANIC_ATTACK.get())) {
         float ticks = (float)player.f_19797_ + e.getPartialTicks();
         float f1 = MathUtils.cos(ticks * 0.15F) / 50.0F;
         float f2 = MathUtils.sin(ticks * 0.25F) / 70.0F;
         float f4 = 1.0F + MathUtils.sin(ticks * 0.225F) / 50.0F;
         e.getPoseStack().m_85837_((double)f1, (double)f2, (double)0.0F);
         e.getPoseStack().m_85841_(f4, f4, 1.0F);
      }

   }

   static {
      color = Color.BLACK;
      flashingTicks = 0.0F;
   }
}
