package org.astemir.api.common.animation;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

public enum HolderTarget {
   ENTITY,
   BLOCK,
   ITEM;

   public Level getLevel(AnimationFactory factory) {
      if (this == ENTITY) {
         Entity entity = (Entity)factory.getAnimated();
         return entity.f_19853_;
      } else if (this == BLOCK) {
         BlockEntity entity = (BlockEntity)factory.getAnimated();
         return entity.m_58904_();
      } else {
         return null;
      }
   }

   // $FF: synthetic method
   private static HolderTarget[] $values() {
      return new HolderTarget[]{ENTITY, BLOCK, ITEM};
   }
}
