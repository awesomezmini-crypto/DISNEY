package org.astemir.pussinboots.client.render.armor;

import net.minecraft.resources.ResourceLocation;
import org.astemir.api.client.model.AdvancedModel;
import org.astemir.api.utils.ResourceUtils;
import org.astemir.pussinboots.client.render.pussinboots.ModelPussInBoots;
import org.astemir.pussinboots.common.item.ItemPussHat;

public class ModelPussHat extends AdvancedModel<ItemPussHat> {
   public static ResourceLocation MODEL = ResourceUtils.loadModel("pussinboots", "armor/puss_hat.geo.json");

   public ModelPussHat() {
      super(MODEL);
   }

   public boolean isEncrypted() {
      return true;
   }

   public ResourceLocation getTexture(ItemPussHat target) {
      return ModelPussInBoots.TEXTURE;
   }
}
