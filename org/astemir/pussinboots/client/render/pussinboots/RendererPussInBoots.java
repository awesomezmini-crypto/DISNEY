package org.astemir.pussinboots.client.render.pussinboots;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import org.astemir.api.client.render.AdvancedRendererLivingEntity;
import org.astemir.pussinboots.common.entity.EntityPussInBoots;

public class RendererPussInBoots extends AdvancedRendererLivingEntity<EntityPussInBoots, WrapperPussInBoots> {
   public RendererPussInBoots(EntityRendererProvider.Context context) {
      super(context, new WrapperPussInBoots());
   }
}
