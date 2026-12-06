package org.astemir.pussinboots.mixin;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.animal.CatVariant;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import org.astemir.api.utils.EntityUtils;
import org.astemir.pussinboots.common.entity.EntityPussInBoots;
import org.astemir.pussinboots.common.entity.PIBEntities;
import org.astemir.pussinboots.common.item.PIBItems;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Cat.class})
public abstract class MixinEntityCat extends TamableAnimal {
   @Shadow
   public abstract CatVariant m_218139_();

   protected MixinEntityCat(EntityType<? extends TamableAnimal> pEntityType, Level pLevel) {
      super(pEntityType, pLevel);
   }

   @Inject(
      method = {"tick"},
      at = {@At("HEAD")}
   )
   public void tick(CallbackInfo ci) {
      if (this.m_218139_() == CatVariant.f_218142_) {
         for(ItemEntity entity : EntityUtils.getEntities(ItemEntity.class, this.f_19853_, this.m_20183_(), 0.4F)) {
            if (entity.m_32055_().m_150930_((Item)PIBItems.PUSS_HAT.get())) {
               EntityPussInBoots pussInBoots = (EntityPussInBoots)((EntityType)PIBEntities.PUSS_IN_BOOTS.get()).m_20615_(this.f_19853_);
               pussInBoots.m_6034_(this.m_20182_().f_82479_, this.m_20182_().f_82480_, this.m_20182_().f_82481_);
               this.f_19853_.m_7967_(pussInBoots);
               this.m_146870_();
               entity.m_146870_();
            }
         }
      }

   }
}
