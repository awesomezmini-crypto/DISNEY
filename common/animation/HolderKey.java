package org.astemir.api.common.animation;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.BlockEntity;

public class HolderKey {
   private int id = -1;
   private BlockPos pos;
   private HolderTarget target;

   public HolderKey(IAnimated animated) {
      if (animated instanceof Entity) {
         this.id = ((Entity)animated).m_19879_();
         this.target = HolderTarget.ENTITY;
      }

      if (animated instanceof BlockEntity) {
         this.pos = ((BlockEntity)animated).m_58899_();
         this.target = HolderTarget.BLOCK;
      }

   }

   public HolderKey(int key) {
      this.id = key;
      this.target = HolderTarget.ENTITY;
   }

   public HolderKey(BlockPos key) {
      this.pos = key;
      this.target = HolderTarget.BLOCK;
   }

   public boolean equalsKey(Object object) {
      if (object == null) {
         return false;
      } else {
         if (this.id != -1) {
            if (object instanceof HolderKey) {
               return this.id == ((HolderKey)object).getId();
            }

            if (object instanceof Integer) {
               return this.id == (Integer)object;
            }
         }

         if (this.pos != null) {
            if (object instanceof HolderKey) {
               BlockPos otherPos = ((HolderKey)object).getPos();
               if (otherPos != null) {
                  return otherPos.m_123341_() == this.pos.m_123341_() && otherPos.m_123342_() == this.pos.m_123342_() && otherPos.m_123343_() == this.pos.m_123343_();
               }
            }

            if (object instanceof BlockPos) {
               BlockPos blockPos = (BlockPos)object;
               return blockPos.m_123341_() == this.pos.m_123341_() && blockPos.m_123342_() == this.pos.m_123342_() && blockPos.m_123343_() == this.pos.m_123343_();
            }
         }

         return false;
      }
   }

   public void write(FriendlyByteBuf buf) {
      buf.m_130068_(this.target);
      switch (this.target) {
         case ENTITY -> buf.writeInt(this.id);
         case BLOCK -> buf.m_130064_(this.pos);
      }

   }

   public static HolderKey read(FriendlyByteBuf buf) {
      HolderTarget target = (HolderTarget)buf.m_130066_(HolderTarget.class);
      switch (target) {
         case ENTITY -> {
            return new HolderKey(buf.readInt());
         }
         case BLOCK -> {
            return new HolderKey(buf.m_130135_());
         }
         default -> {
            return null;
         }
      }
   }

   public boolean isEntity() {
      return this.target == HolderTarget.ENTITY;
   }

   public boolean isBlock() {
      return this.target == HolderTarget.BLOCK;
   }

   public HolderTarget getTarget() {
      return this.target;
   }

   public int getId() {
      return this.id;
   }

   public BlockPos getPos() {
      return this.pos;
   }
}
