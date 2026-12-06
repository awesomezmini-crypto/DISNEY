package org.astemir.pussinboots;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import org.astemir.api.ISafeClientLoader;
import org.astemir.api.SAForgeMod;
import org.astemir.api.common.event.EventManager;
import org.astemir.api.common.register.IRegistry;
import org.astemir.pussinboots.common.effects.PIBMobEffects;
import org.astemir.pussinboots.common.entity.PIBEntities;
import org.astemir.pussinboots.common.events.TickEvents;
import org.astemir.pussinboots.common.item.PIBItems;
import org.astemir.pussinboots.common.sounds.PIBSounds;

@Mod("pussinboots")
public class PussInBootsMod extends SAForgeMod {
   public static final String MOD_ID = "pussinboots";
   public static PussInBootsMod INSTANCE;

   public PussInBootsMod() {
      INSTANCE = this;
      IRegistry.register(PIBSounds.SOUNDS);
      IRegistry.register(PIBEntities.ENTITIES);
      IRegistry.register(PIBMobEffects.EFFECTS);
      IRegistry.register(PIBItems.ITEMS);
   }

   protected void onCommonSetup(FMLCommonSetupEvent event) {
      super.onCommonSetup(event);
      EventManager.registerForgeEventClass(TickEvents.class);
   }

   public ISafeClientLoader getClientLoader() {
      return new IClientLoader();
   }
}
