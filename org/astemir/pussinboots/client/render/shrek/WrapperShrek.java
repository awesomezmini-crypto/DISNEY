package org.astemir.pussinboots.client.render.shrek;

import org.astemir.api.client.model.AdvancedModel;
import org.astemir.api.client.wrapper.AbstractModelWrapperEntity;
import org.astemir.pussinboots.common.entity.EntityShrek;

public class WrapperShrek extends AbstractModelWrapperEntity<EntityShrek> {
   private final ModelShrek MODEL = new ModelShrek();
   private final ModelShrekDeath MODEL_DEATH = new ModelShrekDeath();

   public AdvancedModel<EntityShrek> getModel(EntityShrek death) {
      return (AdvancedModel<EntityShrek>)(death.animationFactory.isPlaying(EntityShrek.ANIMATION_CHOKE) ? this.MODEL_DEATH : this.MODEL);
   }
}
