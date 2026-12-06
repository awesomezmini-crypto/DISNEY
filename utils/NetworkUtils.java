package org.astemir.api.utils;

import java.util.Objects;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.NetworkRegistry.ChannelBuilder;
import net.minecraftforge.network.simple.SimpleChannel;
import net.minecraftforge.server.ServerLifecycleHooks;
import org.astemir.api.SkillsAPI;
import org.astemir.api.math.Color;

public class NetworkUtils {
   public static SimpleChannel createNetworkChannel(String modId, String name, String protocolVersion) {
      NetworkRegistry.ChannelBuilder var10000 = ChannelBuilder.named(new ResourceLocation(modId, name));
      Objects.requireNonNull(protocolVersion);
      var10000 = var10000.clientAcceptedVersions(protocolVersion::equals);
      Objects.requireNonNull(protocolVersion);
      return var10000.serverAcceptedVersions(protocolVersion::equals).networkProtocolVersion(() -> protocolVersion).simpleChannel();
   }

   public static <MSG> void sendToServer(MSG message) {
      SkillsAPI.API_NETWORK.sendToServer(message);
   }

   public static <MSG> void sendToPlayer(ServerPlayer player, MSG message) {
      SkillsAPI.API_NETWORK.sendTo(message, player.f_8906_.f_9742_, NetworkDirection.PLAY_TO_CLIENT);
   }

   public static <MSG> void sendToAllPlayers(MSG message) {
      for(ServerPlayer player : ServerLifecycleHooks.getCurrentServer().m_6846_().m_11314_()) {
         sendToPlayer(player, message);
      }

   }

   public static Vec3 readVec3(FriendlyByteBuf buffer) {
      double x = buffer.readDouble();
      double y = buffer.readDouble();
      double z = buffer.readDouble();
      return new Vec3(x, y, z);
   }

   public static void writeVec3(FriendlyByteBuf buffer, Vec3 vec3) {
      buffer.writeDouble(vec3.f_82479_);
      buffer.writeDouble(vec3.f_82480_);
      buffer.writeDouble(vec3.f_82481_);
   }

   public static Color readColor(FriendlyByteBuf buffer) {
      float r = buffer.readFloat();
      float g = buffer.readFloat();
      float b = buffer.readFloat();
      float a = buffer.readFloat();
      return new Color(r, g, b, a);
   }

   public static void writeColor(FriendlyByteBuf buffer, Color color) {
      buffer.writeFloat(color.r);
      buffer.writeFloat(color.g);
      buffer.writeFloat(color.b);
      buffer.writeFloat(color.a);
   }
}
