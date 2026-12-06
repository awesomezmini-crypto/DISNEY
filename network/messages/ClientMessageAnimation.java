package org.astemir.api.network.messages;

import java.util.function.BiConsumer;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.network.NetworkEvent;
import org.astemir.api.common.animation.Animation;
import org.astemir.api.common.animation.AnimationFactory;
import org.astemir.api.common.animation.HolderKey;
import org.astemir.api.common.animation.IAnimated;

public class ClientMessageAnimation {
   private Action action;
   private HolderKey holderKey;
   private int animationId;
   private int tick = 0;

   public ClientMessageAnimation(HolderKey targetId, Action action, int animationId, int tick) {
      this.holderKey = targetId;
      this.action = action;
      this.animationId = animationId;
      this.tick = tick;
   }

   public static void encode(ClientMessageAnimation message, FriendlyByteBuf buf) {
      message.holderKey.write(buf);
      buf.m_130068_(message.action);
      buf.writeInt(message.animationId);
      buf.writeInt(message.tick);
   }

   public static ClientMessageAnimation decode(FriendlyByteBuf buf) {
      HolderKey key = HolderKey.read(buf);
      return new ClientMessageAnimation(key, (Action)buf.m_130066_(Action.class), buf.readInt(), buf.readInt());
   }

   public static class Handler implements BiConsumer<ClientMessageAnimation, Supplier<NetworkEvent.Context>> {
      public void accept(ClientMessageAnimation message, Supplier<NetworkEvent.Context> contextSupplier) {
         NetworkEvent.Context context = (NetworkEvent.Context)contextSupplier.get();
         context.enqueueWork(() -> {
            AnimationFactory factory = null;
            switch (message.holderKey.getTarget()) {
               case ENTITY:
                  Entity patt1810$temp = Minecraft.m_91087_().f_91073_.m_6815_(message.holderKey.getId());
                  if (patt1810$temp instanceof IAnimated animatedEntity) {
                     factory = animatedEntity.getAnimationFactory();
                  }
                  break;
               case BLOCK:
                  BlockEntity blockEntity = Minecraft.m_91087_().f_91073_.m_7702_(message.holderKey.getPos());
                  if (blockEntity instanceof IAnimated) {
                     factory = ((IAnimated)blockEntity).getAnimationFactory();
                  }
            }

            if (factory != null) {
               switch (message.action) {
                  case START:
                     Animation animation = factory.getAnimationList().getAnimation(message.animationId);
                     factory.setAnimation(animation, message.tick);
                     break;
                  case STOP:
                     Animation animation = factory.getAnimationList().getAnimation(message.animationId);
                     factory.removeAnimation(animation);
               }
            }

         });
         context.setPacketHandled(true);
      }
   }

   public static enum Action {
      STOP,
      START;

      // $FF: synthetic method
      private static Action[] $values() {
         return new Action[]{STOP, START};
      }
   }
}
