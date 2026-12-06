package org.astemir.example.client.render.mace;

import net.minecraft.resources.ResourceLocation;
import org.astemir.api.client.model.AdvancedModel;
import org.astemir.api.utils.ResourceUtils;
import org.astemir.example.common.item.ItemExampleMace;

public class ModelExampleMace extends AdvancedModel<ItemExampleMace> {
   public static ResourceLocation MODEL = ResourceUtils.loadModel("skillsapi", "item/mace.geo.json");
   public static ResourceLocation TEXTURE = ResourceUtils.loadTexture("skillsapi", "item/mace_in_hand.png");

   public ModelExampleMace() {
      super(MODEL);
   }

   public ResourceLocation getTexture(ItemExampleMace item) {
      return TEXTURE;
   }
}
