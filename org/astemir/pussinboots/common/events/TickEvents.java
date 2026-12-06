package org.astemir.pussinboots.common.events;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.entity.living.LivingHealEvent;
import net.minecraftforge.event.entity.living.LivingUseTotemEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.astemir.api.common.gfx.GFXBlackInOut;
import org.astemir.api.common.gfx.PlayerGFXEffectManager;
import org.astemir.api.math.Color;
import org.astemir.api.utils.RandomUtils;
import org.astemir.pussinboots.common.effects.PIBMobEffects;
import org.astemir.pussinboots.common.entity.EntityDeath;
import org.astemir.pussinboots.common.entity.PIBEntities;
import org.astemir.pussinboots.common.sounds.PIBSounds;

public class TickEvents {
   @SubscribeEvent
   public static void onHeal(LivingHealEvent e) {
      LivingEntity var2 = e.getEntity();
      if (var2 instanceof Player player) {
         if (player.m_21023_((MobEffect)PIBMobEffects.PANIC_ATTACK.get())) {
            e.setCanceled(true);
         }
      }

   }

   @SubscribeEvent
   public static void onUseTotem(LivingUseTotemEvent e) {
      LivingEntity var2 = e.getEntity();
      if (var2 instanceof Player player) {
         if (RandomUtils.doWithChance(20.0F)) {
            if (player instanceof ServerPlayer) {
               ServerPlayer serverPlayer = (ServerPlayer)player;
               PlayerGFXEffectManager.addGFXEffect(serverPlayer, new GFXBlackInOut(Color.BLACK, (double)0.1F), false);
               player.m_7292_(new MobEffectInstance((MobEffect)PIBMobEffects.PANIC_ATTACK.get(), 1000, 0, false, false));
            }

            EntityDeath death = (EntityDeath)((EntityType)PIBEntities.DEATH.get()).m_20615_(player.f_19853_);
            death.m_6034_(player.m_20185_() + (double)RandomUtils.randomInt(-10, 10), player.m_20186_() + (double)RandomUtils.randomInt(10, 20), player.m_20189_() + (double)RandomUtils.randomInt(-10, 10));
            player.f_19853_.m_7967_(death);
         }
      }

   }

   @SubscribeEvent
   public static void onTick(TickEvent.PlayerTickEvent e) {
      if (e.phase == Phase.END) {
         if (!e.side.isClient()) {
            return;
         }

         Player player = e.player;
         if (player.m_21023_((MobEffect)PIBMobEffects.PANIC_ATTACK.get()) && player.f_19797_ % 20 == 0) {
            player.m_5496_((SoundEvent)PIBSounds.HEARTBEAT.get(), 1.0F, RandomUtils.randomFloat(0.75F, 1.0F));
         }
      }

   }
}
