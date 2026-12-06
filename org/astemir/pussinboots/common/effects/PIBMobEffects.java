package org.astemir.pussinboots.common.effects;

import net.minecraft.world.effect.MobEffect;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class PIBMobEffects {
   public static DeferredRegister<MobEffect> EFFECTS;
   public static RegistryObject<MobEffect> PANIC_ATTACK;

   static {
      EFFECTS = DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, "pussinboots");
      PANIC_ATTACK = EFFECTS.register("panic_attack", MobEffectPanickAttack::new);
   }
}
