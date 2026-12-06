package org.astemir.api.network.messages;

import java.util.function.BiConsumer;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.network.NetworkEvent;
import org.astemir.api.common.entity.IEventEntity;
import org.astemir.api.network.PacketArgument;

public class ClientMessageEntityEvent {
   private int entityId;
   private int eventId;
   private PacketArgument[] arguments;

   public ClientMessageEntityEvent(int entityId, int eventId, PacketArgument... arguments) {
      this.entityId = entityId;
      this.eventId = eventId;
      this.arguments = arguments;
   }

   public static void encode(ClientMessageEntityEvent message, FriendlyByteBuf buf) {
      buf.writeInt(message.entityId);
      buf.writeInt(message.eventId);
      buf.writeInt(message.arguments.length);

      for(PacketArgument argument : message.arguments) {
         argument.write(buf);
      }

   }

   public static ClientMessageEntityEvent decode(FriendlyByteBuf buf) {
      int entityId = buf.readInt();
      int eventId = buf.readInt();
      int length = buf.readInt();
      PacketArgument[] arguments = new PacketArgument[length];

      for(int i = 0; i < arguments.length; ++i) {
         arguments[i] = PacketArgument.read(buf);
      }

      ClientMessageEntityEvent message = new ClientMessageEntityEvent(entityId, eventId, arguments);
      return message;
   }

   public static class Handler implements BiConsumer<ClientMessageEntityEvent, Supplier<NetworkEvent.Context>> {
      public void accept(ClientMessageEntityEvent message, Supplier<NetworkEvent.Context> contextSupplier) {
         NetworkEvent.Context context = (NetworkEvent.Context)contextSupplier.get();
         context.enqueueWork(() -> {
            Entity entity = Minecraft.m_91087_().f_91073_.m_6815_(message.entityId);
            if (entity != null && entity instanceof IEventEntity) {
               ((IEventEntity)entity).onHandleClientEvent(message.eventId, message.arguments);
            }

         });
         context.setPacketHandled(true);
      }
   }
}
