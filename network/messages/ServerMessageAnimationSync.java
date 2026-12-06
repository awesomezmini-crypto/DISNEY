package org.astemir.api.network.messages;

import java.util.function.BiConsumer;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.network.NetworkEvent;
import org.astemir.api.common.animation.Animation;
import org.astemir.api.common.animation.AnimationFactory;
import org.astemir.api.common.animation.AnimationHandler;
import org.astemir.api.common.animation.HolderKey;
import org.astemir.api.common.animation.IAnimated;

public class ServerMessageAnimationSync {
   private HolderKey targetId;

   public ServerMessageAnimationSync(HolderKey id) {
      this.targetId = id;
   }

   public static void encode(ServerMessageAnimationSync message, FriendlyByteBuf buf) {
      message.targetId.write(buf);
   }

   public static ServerMessageAnimationSync decode(FriendlyByteBuf buf) {
      return new ServerMessageAnimationSync(HolderKey.read(buf));
   }

   public static class Handler implements BiConsumer<ServerMessageAnimationSync, Supplier<NetworkEvent.Context>> {
      public void accept(ServerMessageAnimationSync message, Supplier<NetworkEvent.Context> contextSupplier) {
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

      private static void processMessage(ServerMessageAnimationSync message, ServerPlayer playerEntity) {
         if (playerEntity != null) {
            AnimationFactory factory = null;
            switch (message.targetId.getTarget()) {
               case ENTITY:
                  Entity var4 = playerEntity.f_19853_.m_6815_(message.targetId.getId());
                  if (var4 instanceof IAnimated) {
                     IAnimated animatedEntity = (IAnimated)var4;
                     factory = animatedEntity.getAnimationFactory();
                  }
                  break;
               case BLOCK:
                  BlockEntity blockEntity = playerEntity.f_19853_.m_7702_(message.targetId.getPos());
                  if (blockEntity instanceof IAnimated) {
                     factory = ((IAnimated)blockEntity).getAnimationFactory();
                  }
            }

            if (factory != null) {
               for(Animation playingAnimation : factory.getPlayingAnimations()) {
                  AnimationHandler.INSTANCE.sendServerSyncMessage(playerEntity, factory, playingAnimation, message.targetId, ClientMessageAnimation.Action.START, factory.getAnimationTick(playingAnimation));
               }
            }
         }

      }
   }
}
