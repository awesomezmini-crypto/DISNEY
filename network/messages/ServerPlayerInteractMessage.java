package org.astemir.api.network.messages;

import java.util.function.BiConsumer;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.network.NetworkEvent;

public class ServerPlayerInteractMessage {
   private InteractionHand hand;
   private BlockPos pos;

   public ServerPlayerInteractMessage(InteractionHand hand, BlockPos pos) {
      this.hand = hand;
      this.pos = pos;
   }

   public static void encode(ServerPlayerInteractMessage message, FriendlyByteBuf buf) {
      buf.m_130068_(message.hand);
      buf.m_130064_(message.pos);
   }

   public static ServerPlayerInteractMessage decode(FriendlyByteBuf buf) {
      ServerPlayerInteractMessage message = new ServerPlayerInteractMessage((InteractionHand)buf.m_130066_(InteractionHand.class), buf.m_130135_());
      return message;
   }

   public static class Handler implements BiConsumer<ServerPlayerInteractMessage, Supplier<NetworkEvent.Context>> {
      public void accept(ServerPlayerInteractMessage message, Supplier<NetworkEvent.Context> contextSupplier) {
         NetworkEvent.Context context = (NetworkEvent.Context)contextSupplier.get();
         LogicalSide side = context.getDirection().getReceptionSide();
         context.setPacketHandled(true);
         if (side.isServer()) {
            ServerPlayer playerEntity = context.getSender();
            if (playerEntity != null) {
               context.enqueueWork(() -> processMessage(message, playerEntity));
            }
         }
      }

      private static void processMessage(ServerPlayerInteractMessage message, ServerPlayer playerEntity) {
         if (playerEntity != null) {
            playerEntity.m_21120_(message.hand);
         }

      }
   }
}
