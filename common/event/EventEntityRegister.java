package org.astemir.api.common.event;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.DefaultAttributes;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.astemir.api.common.entity.EntityProperties;

public class EventEntityRegister {
   @SubscribeEvent
   public static void onAttributesLoad(EntityAttributeCreationEvent e) {
      for(EntityType type : EntityProperties.getEntitySettings().keySet()) {
         if (!DefaultAttributes.m_22301_(type)) {
            EntityProperties properties = EntityProperties.getProperties(type);
            if (properties.getAttributes() != null) {
               e.put(type, (AttributeSupplier)properties.getAttributes().get());
            }

            if (properties.getPlacement() != null) {
               EntityProperties.SpawnPlacement placement = properties.getPlacement();
               SpawnPlacements.m_21754_(type, placement.getPlacementType(), placement.getHeightmapType(), placement.getPredicate());
            }
         }
      }

   }
}
