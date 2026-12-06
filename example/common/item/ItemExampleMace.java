package org.astemir.example.common.item;

import java.util.function.Consumer;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.world.item.Item;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import org.astemir.api.client.render.AdvancedRendererItem;
import org.astemir.api.common.animation.ISARendered;

public class ItemExampleMace extends Item implements ISARendered {
   public ItemExampleMace() {
      super(new Item.Properties());
   }

   public void initializeClient(Consumer<IClientItemExtensions> consumer) {
      consumer.accept(new IClientItemExtensions() {
         public BlockEntityWithoutLevelRenderer getCustomRenderer() {
            return AdvancedRendererItem.INSTANCE;
         }
      });
   }
}
