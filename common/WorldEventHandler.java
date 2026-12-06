package org.astemir.api.common;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.astemir.api.network.PacketArgument;
import org.astemir.api.network.messages.ClientMessageWorldPosEvent;
import org.astemir.api.network.messages.ServerMessageWorldPosEvent;
import org.astemir.api.utils.NetworkUtils;

public class WorldEventHandler {
   public static WorldEventHandler INSTANCE = new WorldEventHandler();
   private List<IClientWorldEventListener> clientListeners = new ArrayList();
   private List<IServerWorldEventListener> serverListeners = new ArrayList();

   public void addClientListener(IClientWorldEventListener listener) {
      this.clientListeners.add(listener);
   }

   public void addServerListener(IServerWorldEventListener listener) {
      this.serverListeners.add(listener);
   }

   public void onClientHandleEvent(BlockPos pos, int event, PacketArgument[] arguments) {
      ClientLevel level = Minecraft.m_91087_().f_91073_;

      for(IClientWorldEventListener listener : this.clientListeners) {
         listener.onHandleEvent(level, pos, event, arguments);
      }

   }

   public void onServerHandleEvent(ServerLevel level, BlockPos pos, int event, PacketArgument[] arguments) {
      for(IServerWorldEventListener listener : this.serverListeners) {
         listener.onHandleEvent(level, pos, event, arguments);
      }

   }

   public static void playClientEvent(Level level, BlockPos pos, int event, PacketArgument... arguments) {
      if (!level.f_46443_) {
         NetworkUtils.sendToAllPlayers(new ClientMessageWorldPosEvent(pos, event, arguments));
      }
   }

   public static void playClientEvent(Player player, Level level, BlockPos pos, int event, PacketArgument... arguments) {
      if (!level.f_46443_) {
         NetworkUtils.sendToPlayer((ServerPlayer)player, new ClientMessageWorldPosEvent(pos, event, arguments));
      }
   }

   public static void playServerEvent(Level level, BlockPos pos, int event, PacketArgument... arguments) {
      if (level.f_46443_) {
         NetworkUtils.sendToServer(new ServerMessageWorldPosEvent(pos, event, arguments));
      }
   }

   public static WorldEventHandler getInstance() {
      return INSTANCE;
   }

   public interface IClientWorldEventListener {
      void onHandleEvent(ClientLevel var1, BlockPos var2, int var3, PacketArgument[] var4);
   }

   public interface IServerWorldEventListener {
      void onHandleEvent(ServerLevel var1, BlockPos var2, int var3, PacketArgument[] var4);
   }
}
