package org.astemir.api.mixin.client;

import net.minecraft.client.Camera;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraftforge.common.MinecraftForge;
import org.astemir.api.client.event.GlobalCameraSetupEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(
   value = {Camera.class},
   priority = 500
)
public abstract class MixinCamera {
   @Shadow
   private boolean f_90549_;
   @Shadow
   private BlockGetter f_90550_;
   @Shadow
   private Entity f_90551_;
   @Shadow
   private boolean f_90560_;
   @Shadow
   private float f_90563_;
   @Shadow
   private float f_90562_;
   @Shadow
   private float f_90558_;
   @Shadow
   private float f_90557_;

   @Shadow
   protected abstract void m_90572_(float var1, float var2);

   @Shadow
   protected abstract void m_90584_(double var1, double var3, double var5);

   @Shadow
   protected abstract void m_90568_(double var1, double var3, double var5);

   @Shadow
   protected abstract double m_90566_(double var1);

   @Overwrite(
      remap = true
   )
   public void m_90575_(BlockGetter pLevel, Entity pEntity, boolean pDetached, boolean pThirdPersonReverse, float pPartialTick) {
      this.f_90549_ = true;
      this.f_90550_ = pLevel;
      this.f_90551_ = pEntity;
      this.f_90560_ = pDetached;
      GlobalCameraSetupEvent event = new GlobalCameraSetupEvent(pEntity, pPartialTick, this.f_90560_, pThirdPersonReverse);
      event.setRotation(pEntity.m_5675_(pPartialTick), pEntity.m_5686_(pPartialTick));
      event.setPosition(Mth.m_14139_((double)pPartialTick, pEntity.f_19854_, pEntity.m_20185_()), Mth.m_14139_((double)pPartialTick, pEntity.f_19855_, pEntity.m_20186_()) + (double)Mth.m_14179_(pPartialTick, this.f_90563_, this.f_90562_), Mth.m_14139_((double)pPartialTick, pEntity.f_19856_, pEntity.m_20189_()));
      MinecraftForge.EVENT_BUS.post(event);
      this.m_90572_(event.getRotation().x, event.getRotation().y);
      this.m_90584_((double)event.getPosition().x, (double)event.getPosition().y, (double)event.getPosition().z);
      this.m_90568_((double)event.getOffset().x, (double)event.getOffset().y, (double)event.getOffset().z);
      if (event.isVanillaBehavior()) {
         if (pDetached) {
            if (pThirdPersonReverse) {
               this.m_90572_(this.f_90558_ + 180.0F, -this.f_90557_);
            }

            this.m_90568_(-this.m_90566_((double)4.0F), (double)0.0F, (double)0.0F);
         } else if (pEntity instanceof LivingEntity && ((LivingEntity)pEntity).m_5803_()) {
            Direction direction = ((LivingEntity)pEntity).m_21259_();
            this.m_90572_(direction != null ? direction.m_122435_() - 180.0F : 0.0F, 0.0F);
            this.m_90568_((double)0.0F, 0.3, (double)0.0F);
         }
      }

   }
}
