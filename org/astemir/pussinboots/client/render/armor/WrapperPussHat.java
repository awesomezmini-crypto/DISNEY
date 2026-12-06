package org.astemir.pussinboots.client.render.armor;

import org.astemir.api.client.model.AdvancedModel;
import org.astemir.api.client.wrapper.AbstractModelWrapperArmor;
import org.astemir.pussinboots.common.item.ItemPussHat;

public class WrapperPussHat extends AbstractModelWrapperArmor<ItemPussHat> {
   public static ModelPussHat MODEL = new ModelPussHat();

   public AdvancedModel<ItemPussHat> getModel(ItemPussHat target) {
      return MODEL;
   }
}
