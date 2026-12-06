package org.astemir.api.network.messages;

import java.util.function.BiConsumer;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.network.NetworkEvent;
import org.astemir.api.common.animation.HolderKey;
import org.astemir.api.common.state.ActionController;
import org.astemir.api.common.state.ActionStateMachine;
import org.astemir.api.common.state.IActionListener;

public class ServerMessageActionSync {
   private HolderKey holderKey;

   public ServerMessageActionSync(HolderKey key) {
      this.holderKey = key;
   }

   public static void encode(ServerMessageActionSync message, FriendlyByteBuf buf) {
      message.holderKey.write(buf);
   }

   public static ServerMessageActionSync decode(FriendlyByteBuf buf) {
      return new ServerMessageActionSync(HolderKey.read(buf));
   }

   public static class Handler implements BiConsumer<ServerMessageActionSync, Supplier<NetworkEvent.Context>> {
      public void accept(ServerMessageActionSync message, Supplier<NetworkEvent.Context> contextSupplier) {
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

      private static void processMessage(ServerMessageActionSync message, ServerPlayer playerEntity) {
         if (playerEntity != null) {
            ActionStateMachine machine = null;
            switch (message.holderKey.getTarget()) {
               case ENTITY:
                  for(Entity entity : playerEntity.f_19853_.m_45933_(playerEntity, playerEntity.m_20191_().m_82377_((double)100.0F, (double)100.0F, (double)100.0F))) {
                     if (entity instanceof IActionListener) {
                        IActionListener actionListener = (IActionListener)entity;
                        if (((Entity)actionListener).m_20148_().equals(message.holderKey.getId())) {
                           machine = actionListener.getActionStateMachine();
                        }
                     }
                  }
                  break;
               case BLOCK:
                  BlockEntity blockEntity = playerEntity.f_19853_.m_7702_(message.holderKey.getPos());
                  if (blockEntity instanceof IActionListener) {
                     machine = ((IActionListener)blockEntity).getActionStateMachine();
                  }
            }

            if (machine != null) {
               for(ActionController controller : machine.getControllers()) {
                  controller.sendUpdatePacket(playerEntity);
               }
            }
         }

      }
   }
}
