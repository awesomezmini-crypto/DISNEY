package org.astemir.pussinboots.common.item;

import java.util.function.Consumer;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import org.astemir.api.client.render.AdvancedRendererItem;
import org.astemir.api.common.animation.ISARendered;

public class ItemScythe extends SwordItem implements ISARendered {
   public ItemScythe() {
      super(Tiers.IRON, 15, -2.5F, (new Item.Properties()).m_41497_(Rarity.EPIC).m_41491_(CreativeModeTab.f_40757_));
   }

   public void initializeClient(Consumer<IClientItemExtensions> consumer) {
      consumer.accept(new IClientItemExtensions() {
         public BlockEntityWithoutLevelRenderer getCustomRenderer() {
            return AdvancedRendererItem.INSTANCE;
         }
      });
   }
}
