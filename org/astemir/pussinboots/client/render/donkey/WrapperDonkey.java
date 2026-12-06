package org.astemir.pussinboots.client.render.donkey;

import org.astemir.api.client.model.AdvancedModel;
import org.astemir.api.client.wrapper.AbstractModelWrapperEntity;
import org.astemir.pussinboots.common.entity.EntityDonkey;

public class WrapperDonkey extends AbstractModelWrapperEntity<EntityDonkey> {
   private final ModelDonkey MODEL = new ModelDonkey();

   public AdvancedModel<EntityDonkey> getModel(EntityDonkey death) {
      return this.MODEL;
   }
}
