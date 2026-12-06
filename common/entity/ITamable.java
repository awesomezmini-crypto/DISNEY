package org.astemir.api.common.entity;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public interface ITamable {
   boolean canAttackTarget(LivingEntity var1, LivingEntity var2);

   boolean isOrderedToSit();

   boolean isTamed();

   Player getOwner();
}
