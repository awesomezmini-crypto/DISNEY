package org.astemir.pussinboots.common.sounds;

import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.astemir.api.utils.RegisterUtils;

public class PIBSounds {
   public static DeferredRegister<SoundEvent> SOUNDS;
   public static RegistryObject<SoundEvent> HEARTBEAT;
   public static RegistryObject<SoundEvent> GUITAR;

   public static RegistryObject<SoundEvent> registerSound(String name) {
      return RegisterUtils.register(SOUNDS, "pussinboots", name);
   }

   static {
      SOUNDS = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, "pussinboots");
      HEARTBEAT = registerSound("misc.heartbeat");
      GUITAR = registerSound("item.guitar");
   }
}
