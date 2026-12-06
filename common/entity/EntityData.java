package org.astemir.api.common.entity;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;

public class EntityData<V> {
   public static Map<EntityDataSerializer, SerializationFunc> serializationMap = new HashMap();
   private EntityDataAccessor dataAccessor;
   private V defaultValue;
   private String name;

   public EntityData(Class<? extends Entity> entityClass, String name, EntityDataSerializer<V> dataSerializer, V defaultValue) {
      this.name = name;
      this.dataAccessor = SynchedEntityData.m_135353_(entityClass, dataSerializer);
      this.defaultValue = defaultValue;
   }

   public void register(Entity entity) {
      entity.m_20088_().m_135372_(this.dataAccessor, this.defaultValue());
   }

   public void set(Entity entity, Object value) {
      entity.m_20088_().m_135381_(this.dataAccessor, value);
   }

   public V get(Entity entity) {
      return (V)(entity.m_20088_().m_135370_(this.dataAccessor) == null ? this.defaultValue() : entity.m_20088_().m_135370_(this.dataAccessor));
   }

   public V defaultValue() {
      return this.defaultValue;
   }

   public EntityDataAccessor getDataAccessor() {
      return this.dataAccessor;
   }

   public String getName() {
      return this.name;
   }

   public void load(Entity entity, CompoundTag tag) {
      if (tag != null && tag.m_128441_(this.getName())) {
         ((SerializationFunc)serializationMap.get(this.dataAccessor.m_135016_())).deserialize(entity, this, tag);
      }

   }

   public void save(Entity entity, CompoundTag tag) {
      if (tag != null) {
         ((SerializationFunc)serializationMap.get(this.dataAccessor.m_135016_())).serialize(entity, this, tag);
      }

   }

   static {
      serializationMap.put(EntityDataSerializers.f_135028_, new SerializationFunc() {
         public void serialize(Entity entity, EntityData data, CompoundTag tag) {
            tag.m_128405_(data.getName(), (Integer)data.get(entity));
         }

         public void deserialize(Entity entity, EntityData data, CompoundTag tag) {
            data.set(entity, tag.m_128451_(data.getName()));
         }
      });
      serializationMap.put(EntityDataSerializers.f_135035_, new SerializationFunc() {
         public void serialize(Entity entity, EntityData data, CompoundTag tag) {
            tag.m_128379_(data.getName(), (Boolean)data.get(entity));
         }

         public void deserialize(Entity entity, EntityData data, CompoundTag tag) {
            data.set(entity, tag.m_128471_(data.getName()));
         }
      });
      serializationMap.put(EntityDataSerializers.f_135029_, new SerializationFunc() {
         public void serialize(Entity entity, EntityData data, CompoundTag tag) {
            tag.m_128350_(data.getName(), (Float)data.get(entity));
         }

         public void deserialize(Entity entity, EntityData data, CompoundTag tag) {
            data.set(entity, tag.m_128457_(data.getName()));
         }
      });
      serializationMap.put(EntityDataSerializers.f_135038_, new SerializationFunc() {
         public void serialize(Entity entity, EntityData data, CompoundTag tag) {
            BlockPos pos = (BlockPos)data.get(entity);
            if (pos != null) {
               tag.m_128365_(data.getName(), NbtUtils.m_129224_(pos));
            }

         }

         public void deserialize(Entity entity, EntityData data, CompoundTag tag) {
            BlockPos pos = NbtUtils.m_129239_(tag.m_128469_(data.getName()));
            data.set(entity, pos);
         }
      });
      serializationMap.put(EntityDataSerializers.f_135041_, new SerializationFunc() {
         public void serialize(Entity entity, EntityData data, CompoundTag tag) {
            Optional<UUID> optional = (Optional)data.get(entity);
            if (optional.isPresent()) {
               tag.m_128362_(data.getName(), (UUID)optional.get());
            }

         }

         public void deserialize(Entity entity, EntityData data, CompoundTag tag) {
            UUID uuid = tag.m_128342_(data.getName());
            data.set(entity, Optional.of(uuid));
         }
      });
      serializationMap.put(EntityDataSerializers.f_135030_, new SerializationFunc() {
         public void serialize(Entity entity, EntityData data, CompoundTag tag) {
            tag.m_128359_(data.getName(), (String)data.get(entity));
         }

         public void deserialize(Entity entity, EntityData data, CompoundTag tag) {
            data.set(entity, tag.m_128461_(data.getName()));
         }
      });
      serializationMap.put(EntityDataSerializers.f_135042_, new SerializationFunc() {
         public void serialize(Entity entity, EntityData data, CompoundTag tag) {
            tag.m_128365_(data.getName(), (CompoundTag)data.get(entity));
         }

         public void deserialize(Entity entity, EntityData data, CompoundTag tag) {
            data.set(entity, tag.m_128423_(data.getName()));
         }
      });
      serializationMap.put(EntityDataSerializers.f_135033_, new SerializationFunc() {
         public void serialize(Entity entity, EntityData data, CompoundTag tag) {
            CompoundTag itemTag = new CompoundTag();
            ((ItemStack)data.get(entity)).m_41739_(itemTag);
            tag.m_128365_(data.getName(), itemTag);
         }

         public void deserialize(Entity entity, EntityData data, CompoundTag tag) {
            data.set(entity, ItemStack.m_41712_(tag.m_128469_(data.getName())));
         }
      });
   }

   public interface SerializationFunc {
      void serialize(Entity var1, EntityData var2, CompoundTag var3);

      void deserialize(Entity var1, EntityData var2, CompoundTag var3);
   }
}
