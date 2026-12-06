package org.astemir.api.network.messages;

import java.util.function.BiConsumer;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.network.NetworkEvent;
import org.astemir.api.common.animation.HolderKey;
import org.astemir.api.common.animation.HolderTarget;
import org.astemir.api.common.state.ActionController;
import org.astemir.api.common.state.IActionListener;

public class ClientMessageActionController {
   private HolderKey holderKey;
   private int controllerId;
   private int stateId;
   private int ticks;

   public ClientMessageActionController(HolderKey holderKey, int controllerId, int stateId, int ticks) {
      this.holderKey = holderKey;
      this.controllerId = controllerId;
      this.stateId = stateId;
      this.ticks = ticks;
   }

   public static void encode(ClientMessageActionController message, FriendlyByteBuf buf) {
      message.holderKey.write(buf);
      buf.writeInt(message.controllerId);
      buf.writeInt(message.stateId);
      buf.writeInt(message.ticks);
   }

   public static ClientMessageActionController decode(FriendlyByteBuf buf) {
      return new ClientMessageActionController(HolderKey.read(buf), buf.readInt(), buf.readInt(), buf.readInt());
   }

   public static class Handler implements BiConsumer<ClientMessageActionController, Supplier<NetworkEvent.Context>> {
      public void accept(ClientMessageActionController message, Supplier<NetworkEvent.Context> contextSupplier) {
         NetworkEvent.Context context = (NetworkEvent.Context)contextSupplier.get();
         context.enqueueWork(() -> {
            Minecraft minecraft = Minecraft.m_91087_();
            if (message.holderKey.getTarget() == HolderTarget.ENTITY) {
               Entity entity = minecraft.f_91073_.m_6815_(message.holderKey.getId());
               if (entity != null && entity instanceof IActionListener) {
                  ActionController controller = (ActionController)((IActionListener)entity).getActionStateMachine().getControllers().get(message.controllerId);
                  controller.setActionWithoutSync(controller.getActionById(message.stateId), message.ticks);
               }
            } else if (message.holderKey.getTarget() == HolderTarget.BLOCK) {
               BlockEntity block = minecraft.f_91073_.m_7702_(message.holderKey.getPos());
               if (block != null && block instanceof IActionListener) {
                  ActionController controller = (ActionController)((IActionListener)block).getActionStateMachine().getControllers().get(message.controllerId);
                  controller.setActionWithoutSync(controller.getActionById(message.stateId), message.ticks);
               }
            }

         });
         context.setPacketHandled(true);
      }
   }
}
