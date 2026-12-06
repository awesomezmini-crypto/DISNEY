package org.astemir.api;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.event.lifecycle.InterModEnqueueEvent;
import net.minecraftforge.fml.event.lifecycle.InterModProcessEvent;
import org.astemir.api.common.event.EventManager;

public class SAForgeMod {
   public SAForgeMod() {
      EventManager.registerForgeEventInstance(this);
      EventManager.registerFMLEvent(this::clientSetup);
      EventManager.registerFMLEvent(this::commonSetup);
      EventManager.registerFMLEvent(this::enqueueIMC);
      EventManager.registerFMLEvent(this::processIMC);
      DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> this.onUnsafeClientSetup());
   }

   private void commonSetup(FMLCommonSetupEvent event) {
      this.onCommonSetup(event);
   }

   private void clientSetup(FMLClientSetupEvent event) {
      if (this.getClientLoader() != null) {
         this.getClientLoader().load();
      }

      this.onClientSetup(event);
   }

   private void enqueueIMC(InterModEnqueueEvent event) {
      this.onEnqueueIMC(event);
   }

   private void processIMC(InterModProcessEvent event) {
      this.onProcessIMC(event);
   }

   private void serverStart(ServerStartingEvent event) {
      this.onServerStarting(event);
   }

   protected void onClientSetup(FMLClientSetupEvent event) {
   }

   protected void onCommonSetup(FMLCommonSetupEvent event) {
   }

   protected void onServerStarting(ServerStartingEvent event) {
   }

   protected void onEnqueueIMC(InterModEnqueueEvent event) {
   }

   protected void onProcessIMC(InterModProcessEvent event) {
   }

   protected void onUnsafeClientSetup() {
   }

   public ISafeClientLoader getClientLoader() {
      return null;
   }
}
