package org.astemir.pussinboots.client.render.death;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import org.astemir.api.client.render.AdvancedRendererLivingEntity;
import org.astemir.pussinboots.common.entity.EntityDeath;

public class RendererDeath extends AdvancedRendererLivingEntity<EntityDeath, WrapperDeath> {
   public RendererDeath(EntityRendererProvider.Context context) {
      super(context, new WrapperDeath());
   }
}
