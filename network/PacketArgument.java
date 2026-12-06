package org.astemir.api.network;

import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.phys.Vec3;
import org.astemir.api.math.Color;
import org.astemir.api.utils.NetworkUtils;

public class PacketArgument {
   private Object value;
   private ArgumentType type;

   public PacketArgument(ArgumentType type, Object value) {
      this.value = value;
      this.type = type;
   }

   public void write(FriendlyByteBuf buf) {
      buf.m_130068_(this.type);
      switch (this.type) {
         case VEC3 -> NetworkUtils.writeVec3(buf, this.asVec3());
         case DOUBLE -> buf.writeDouble(this.asDouble());
         case FLOAT -> buf.writeFloat(this.asFloat());
         case INT -> buf.writeInt(this.asInt());
         case STRING -> buf.m_130070_(this.asString());
         case UUID -> buf.m_130077_(this.asUUID());
         case COLOR -> NetworkUtils.writeColor(buf, this.asColor());
         case NBT -> buf.m_130079_(this.asNBT());
         case BOOL -> buf.writeBoolean(this.asBoolean());
      }

   }

   public static PacketArgument read(FriendlyByteBuf buf) {
      ArgumentType type = (ArgumentType)buf.m_130066_(ArgumentType.class);
      switch (type) {
         case VEC3 -> {
            return new PacketArgument(type, NetworkUtils.readVec3(buf));
         }
         case DOUBLE -> {
            return new PacketArgument(type, buf.readDouble());
         }
         case FLOAT -> {
            return new PacketArgument(type, buf.readFloat());
         }
         case INT -> {
            return new PacketArgument(type, buf.readInt());
         }
         case STRING -> {
            return new PacketArgument(type, buf.m_130277_());
         }
         case UUID -> {
            return new PacketArgument(type, buf.m_130259_());
         }
         case COLOR -> {
            return new PacketArgument(type, NetworkUtils.readColor(buf));
         }
         case NBT -> {
            return new PacketArgument(type, buf.m_130261_());
         }
         case BOOL -> {
            return new PacketArgument(type, buf.readBoolean());
         }
         default -> {
            return null;
         }
      }
   }

   public float asFloat() {
      return (Float)this.value;
   }

   public Vec3 asVec3() {
      return (Vec3)this.value;
   }

   public int asInt() {
      return (Integer)this.value;
   }

   public boolean asBoolean() {
      return (Boolean)this.value;
   }

   public String asString() {
      return (String)this.value;
   }

   public double asDouble() {
      return (Double)this.value;
   }

   public Color asColor() {
      return (Color)this.value;
   }

   public UUID asUUID() {
      return (UUID)this.value;
   }

   public CompoundTag asNBT() {
      return (CompoundTag)this.value;
   }

   public Object getValue() {
      return this.value;
   }

   public ArgumentType getType() {
      return this.type;
   }

   public static PacketArgument create(ArgumentType type, Object value) {
      return new PacketArgument(type, value);
   }

   public static PacketArgument vec3(Vec3 vec3) {
      return create(PacketArgument.ArgumentType.VEC3, vec3);
   }

   public static PacketArgument nbt(CompoundTag tag) {
      return create(PacketArgument.ArgumentType.NBT, tag);
   }

   public static PacketArgument integer(int value) {
      return create(PacketArgument.ArgumentType.INT, value);
   }

   public static PacketArgument bool(boolean value) {
      return create(PacketArgument.ArgumentType.BOOL, value);
   }

   public static PacketArgument str(String value) {
      return create(PacketArgument.ArgumentType.STRING, value);
   }

   public static enum ArgumentType {
      VEC3,
      FLOAT,
      DOUBLE,
      INT,
      STRING,
      UUID,
      COLOR,
      NBT,
      BOOL;

      // $FF: synthetic method
      private static ArgumentType[] $values() {
         return new ArgumentType[]{VEC3, FLOAT, DOUBLE, INT, STRING, UUID, COLOR, NBT, BOOL};
      }
   }
}
