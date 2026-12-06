package org.astemir.api.network.messages;

import java.util.function.BiConsumer;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;
import org.astemir.api.common.gfx.GFXEffect;
import org.astemir.api.common.gfx.GFXEffectType;
import org.astemir.api.common.gfx.PlayerGFXEffectManager;

public class ClientMessagePlayerEffect {
   private GFXEffect gfxEffect;
   private boolean replace;

   public ClientMessagePlayerEffect(GFXEffect effect, boolean replace) {
      this.gfxEffect = effect;
      this.replace = replace;
   }

   public static void encode(ClientMessagePlayerEffect message, FriendlyByteBuf buf) {
      buf.m_130068_(message.gfxEffect.getEffectType());
      message.gfxEffect.write(buf);
      buf.writeBoolean(message.replace);
   }

   public static ClientMessagePlayerEffect decode(FriendlyByteBuf buf) {
      GFXEffectType effectType = (GFXEffectType)buf.m_130066_(GFXEffectType.class);
      GFXEffect effectInstance = GFXEffectType.getEffectInstance(effectType);
      effectInstance.read(buf);
      ClientMessagePlayerEffect message = new ClientMessagePlayerEffect(effectInstance, buf.readBoolean());
      return message;
   }

   public static class Handler implements BiConsumer<ClientMessagePlayerEffect, Supplier<NetworkEvent.Context>> {
      public void accept(ClientMessagePlayerEffect message, Supplier<NetworkEvent.Context> contextSupplier) {
         NetworkEvent.Context context = (NetworkEvent.Context)contextSupplier.get();
         context.enqueueWork(() -> PlayerGFXEffectManager.getInstance().addGFXEffect(message.gfxEffect, message.replace));
         context.setPacketHandled(true);
      }
   }
}
