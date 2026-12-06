package org.astemir.api.common.entity;

import net.minecraft.world.entity.Entity;
import org.astemir.api.network.PacketArgument;
import org.astemir.api.utils.EntityUtils;

public interface IEventEntity {
   void onHandleServerEvent(int var1, PacketArgument[] var2);

   void onHandleClientEvent(int var1, PacketArgument[] var2);

   default <T extends Entity & IEventEntity> void playClientEvent(int event, PacketArgument... arguments) {
      EntityUtils.playClientEvent((Entity)this, event, arguments);
   }

   default <T extends Entity & IEventEntity> void playServerEvent(int event, PacketArgument... arguments) {
      EntityUtils.playServerEvent((Entity)this, event, arguments);
   }
}
