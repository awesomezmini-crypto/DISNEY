package org.astemir.api;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.network.simple.SimpleChannel;
import org.astemir.api.client.ClientStateHandler;
import org.astemir.api.client.TESRModels;
import org.astemir.api.client.render.AdvancedRendererItem;
import org.astemir.api.common.event.EventCommandRegister;
import org.astemir.api.common.event.EventEntityRegister;
import org.astemir.api.common.event.EventManager;
import org.astemir.api.common.event.EventMisc;
import org.astemir.api.network.messages.ClientMessageActionController;
import org.astemir.api.network.messages.ClientMessageAnimation;
import org.astemir.api.network.messages.ClientMessageEntityEvent;
import org.astemir.api.network.messages.ClientMessagePlayerEffect;
import org.astemir.api.network.messages.ClientMessageWorldPosEvent;
import org.astemir.api.network.messages.ServerMessageActionSync;
import org.astemir.api.network.messages.ServerMessageAnimationSync;
import org.astemir.api.network.messages.ServerMessageEntityEvent;
import org.astemir.api.network.messages.ServerMessageWorldPosEvent;
import org.astemir.api.network.messages.ServerPlayerInteractMessage;
import org.astemir.api.utils.NetworkUtils;
import org.astemir.example.IClientLoaderExample;
import org.astemir.example.common.block.ExampleModBlocks;
import org.astemir.example.common.entity.ExampleModEntities;
import org.astemir.example.common.item.ExampleModItems;

@Mod("skillsapi")
public class SkillsAPI extends SAForgeMod {
   public static final String MOD_ID = "skillsapi";
   public static final String PROTOCOL_VERSION = Integer.toString(1);
   public static final SimpleChannel API_NETWORK;
   public static volatile boolean INITIALIZED;
   public static boolean INITIALIZE_EXAMPLE_FEATURES;
   public static final boolean REMAP = true;
   public static SkillsAPI INSTANCE;

   public SkillsAPI() {
      INSTANCE = this;
      if (isInitializeExampleFeatures()) {
         ExampleModBlocks.BLOCKS.register(FMLJavaModLoadingContext.get().getModEventBus());
         ExampleModBlocks.TILE_ENTITIES.register(FMLJavaModLoadingContext.get().getModEventBus());
         ExampleModEntities.ENTITIES.register(FMLJavaModLoadingContext.get().getModEventBus());
         ExampleModItems.ITEMS.register(FMLJavaModLoadingContext.get().getModEventBus());
      }

      EventManager.registerForgeEventClass(EventMisc.class);
      EventManager.registerForgeEventClass(EventCommandRegister.class);
      EventManager.registerFMLEvent(EventEntityRegister::onAttributesLoad);
   }

   public static synchronized void initialize() {
      if (!INITIALIZED) {
         int id = 0;
         API_NETWORK.registerMessage(id++, ClientMessageEntityEvent.class, ClientMessageEntityEvent::encode, ClientMessageEntityEvent::decode, new ClientMessageEntityEvent.Handler());
         API_NETWORK.registerMessage(id++, ClientMessageActionController.class, ClientMessageActionController::encode, ClientMessageActionController::decode, new ClientMessageActionController.Handler());
         API_NETWORK.registerMessage(id++, ClientMessageWorldPosEvent.class, ClientMessageWorldPosEvent::encode, ClientMessageWorldPosEvent::decode, new ClientMessageWorldPosEvent.Handler());
         API_NETWORK.registerMessage(id++, ServerPlayerInteractMessage.class, ServerPlayerInteractMessage::encode, ServerPlayerInteractMessage::decode, new ServerPlayerInteractMessage.Handler());
         API_NETWORK.registerMessage(id++, ClientMessagePlayerEffect.class, ClientMessagePlayerEffect::encode, ClientMessagePlayerEffect::decode, new ClientMessagePlayerEffect.Handler());
         API_NETWORK.registerMessage(id++, ClientMessageAnimation.class, ClientMessageAnimation::encode, ClientMessageAnimation::decode, new ClientMessageAnimation.Handler());
         API_NETWORK.registerMessage(id++, ServerMessageAnimationSync.class, ServerMessageAnimationSync::encode, ServerMessageAnimationSync::decode, new ServerMessageAnimationSync.Handler());
         API_NETWORK.registerMessage(id++, ServerMessageActionSync.class, ServerMessageActionSync::encode, ServerMessageActionSync::decode, new ServerMessageActionSync.Handler());
         API_NETWORK.registerMessage(id++, ServerMessageWorldPosEvent.class, ServerMessageWorldPosEvent::encode, ServerMessageWorldPosEvent::decode, new ServerMessageWorldPosEvent.Handler());
         API_NETWORK.registerMessage(id++, ServerMessageEntityEvent.class, ServerMessageEntityEvent::encode, ServerMessageEntityEvent::decode, new ServerMessageEntityEvent.Handler());
      }

      INITIALIZED = true;
   }

   protected void onCommonSetup(FMLCommonSetupEvent event) {
      initialize();
   }

   protected void onClientSetup(FMLClientSetupEvent event) {
      EventManager.registerForgeEventClass(ClientStateHandler.class);
   }

   protected void onUnsafeClientSetup() {
      EventManager.registerFMLEvent(TESRModels::onModelRegistryInit);
      EventManager.registerFMLEvent(TESRModels::onModelBakeEvent);
      EventManager.registerFMLEvent(AdvancedRendererItem::onRegisterReloadListener);
      if (isInitializeExampleFeatures()) {
         TESRModels.addModelReplacement("skillsapi:mace", "skillsapi:mace_in_hand");
      }

   }

   public ISafeClientLoader getClientLoader() {
      return new IClientLoaderExample();
   }

   public static boolean isInitializeExampleFeatures() {
      return INITIALIZE_EXAMPLE_FEATURES;
   }

   static {
      API_NETWORK = NetworkUtils.createNetworkChannel("skillsapi", "main_channel", PROTOCOL_VERSION);
      INITIALIZED = false;
      INITIALIZE_EXAMPLE_FEATURES = true;
   }
}
