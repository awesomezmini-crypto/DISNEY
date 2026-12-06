package org.astemir.api.common.entity;

import java.util.function.Predicate;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;

public class EntityPredicates {
   public static Predicate<Animal> animals() {
      return (entity) -> entity instanceof Animal;
   }

   public static <T extends LivingEntity> Predicate<T> entitiesOfClass(Class<T> entityClass) {
      return (entity) -> entityClass.isInstance(entity);
   }

   public static Predicate<LivingEntity> livingEntities() {
      return (entity) -> entity.m_6095_() != EntityType.f_20529_;
   }

   public static Predicate<Entity> exclude(Entity otherEntity) {
      return (entity) -> otherEntity != null && !entity.m_20148_().equals(otherEntity.m_20148_());
   }

   public static Predicate<Entity> excludeAll(Entity... entities) {
      return (entity) -> {
         for(Entity otherEntity : entities) {
            if (entity != null && otherEntity != null && otherEntity.m_20148_().equals(entity.m_20148_())) {
               return false;
            }
         }

         return true;
      };
   }
}
