package org.astemir.api.common.state;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.astemir.api.common.animation.HolderKey;
import org.astemir.api.network.messages.ServerMessageActionSync;
import org.astemir.api.utils.NetworkUtils;

public interface IActionListener {
   ActionStateMachine getActionStateMachine();

   void onActionBegin(ActionController var1, Action var2);

   void onActionEnd(ActionController var1, Action var2);

   void onActionTick(ActionController var1, Action var2, int var3);

   default void syncClient() {
      if (this instanceof Entity entity) {
         NetworkUtils.sendToServer(new ServerMessageActionSync(new HolderKey(entity.m_19879_())));
      } else if (this instanceof BlockEntity blockEntity) {
         NetworkUtils.sendToServer(new ServerMessageActionSync(new HolderKey(blockEntity.m_58899_())));
      }

   }
}
