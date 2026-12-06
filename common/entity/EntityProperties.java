package org.astemir.api.common.entity;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.EntityType.Builder;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.Heightmap;

public class EntityProperties<T extends Entity> {
   private static Map<EntityType, EntityProperties> entitySettings = new HashMap();
   private EntityType.EntityFactory<T> factory;
   private Block[] immuneTo = new Block[0];
   private MobCategory category;
   private Supplier<AttributeSupplier> attributes;
   private SpawnPlacement placement;
   private boolean serialize = true;
   private boolean summon = true;
   private boolean fireImmune = false;
   private boolean canSpawnFarFromPlayer = false;
   private int clientTrackingRange = 5;
   private int updateInterval = 3;
   private float width = 1.0F;
   private float height = 1.0F;

   public EntityProperties(EntityType.EntityFactory<T> factory, MobCategory category, float width, float height, Supplier<AttributeSupplier> attributes) {
      this.factory = factory;
      this.attributes = attributes;
      this.width = width;
      this.height = height;
      this.category = category;
   }

   public EntityProperties(EntityType.EntityFactory<T> factory, MobCategory category, float width, float height) {
      this.factory = factory;
      this.width = width;
      this.height = height;
      this.category = category;
   }

   public EntityProperties placement(SpawnPlacement placement) {
      this.placement = placement;
      return this;
   }

   public EntityProperties<T> noSummon() {
      this.summon = false;
      return this;
   }

   public EntityProperties<T> noSave() {
      this.serialize = false;
      return this;
   }

   public EntityProperties<T> fireImmune() {
      this.fireImmune = true;
      return this;
   }

   public EntityProperties<T> immuneTo(Block... blocks) {
      this.immuneTo = blocks;
      return this;
   }

   public EntityProperties<T> canSpawnFarFromPlayer() {
      this.canSpawnFarFromPlayer = true;
      return this;
   }

   public EntityProperties<T> clientTrackingRange(int range) {
      this.clientTrackingRange = range;
      return this;
   }

   public EntityProperties<T> updateInterval(int interval) {
      this.updateInterval = interval;
      return this;
   }

   public EntityType<T> build(String modId, String id) {
      EntityType.Builder builder = Builder.m_20704_(this.factory, this.category).m_20699_(this.width, this.height).m_20717_(this.updateInterval).m_20714_(this.immuneTo).m_20702_(this.clientTrackingRange);
      if (this.canSpawnFarFromPlayer) {
         builder = builder.m_20720_();
      }

      if (this.fireImmune) {
         builder = builder.m_20719_();
      }

      if (!this.summon) {
         builder = builder.m_20698_();
      }

      if (!this.serialize) {
         builder = builder.m_20716_();
      }

      EntityType type = builder.m_20712_((new ResourceLocation(modId, id)).toString());
      entitySettings.put(type, this);
      return type;
   }

   public SpawnPlacement getPlacement() {
      return this.placement;
   }

   public Supplier<AttributeSupplier> getAttributes() {
      return this.attributes;
   }

   public static Map<EntityType, EntityProperties> getEntitySettings() {
      return entitySettings;
   }

   public static EntityProperties getProperties(EntityType type) {
      return (EntityProperties)entitySettings.get(type);
   }

   public static class SpawnPlacement {
      private SpawnPlacements.Type placementType;
      private Heightmap.Types heightmapType;
      private SpawnPlacements.SpawnPredicate predicate;

      public SpawnPlacement(SpawnPlacements.Type placementType, Heightmap.Types heightmapType, SpawnPlacements.SpawnPredicate predicate) {
         this.placementType = placementType;
         this.heightmapType = heightmapType;
         this.predicate = predicate;
      }

      public SpawnPlacements.Type getPlacementType() {
         return this.placementType;
      }

      public Heightmap.Types getHeightmapType() {
         return this.heightmapType;
      }

      public SpawnPlacements.SpawnPredicate getPredicate() {
         return this.predicate;
      }
   }
}
