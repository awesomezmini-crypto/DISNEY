package org.astemir.pussinboots.common.item;

import java.util.function.Consumer;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import org.astemir.api.client.render.AdvancedRendererItem;
import org.astemir.api.common.animation.ISARendered;
import org.astemir.api.utils.RandomUtils;
import org.astemir.pussinboots.common.sounds.PIBSounds;

public class ItemGuitar extends SwordItem implements ISARendered {
   public ItemGuitar() {
      super(Tiers.WOOD, 4, -3.0F, (new Item.Properties()).m_41497_(Rarity.RARE).m_41491_(CreativeModeTab.f_40757_));
   }

   public void initializeClient(Consumer<IClientItemExtensions> consumer) {
      consumer.accept(new IClientItemExtensions() {
         public BlockEntityWithoutLevelRenderer getCustomRenderer() {
            return AdvancedRendererItem.INSTANCE;
         }
      });
   }

   public boolean m_7579_(ItemStack pStack, LivingEntity pTarget, LivingEntity pAttacker) {
      pAttacker.f_19853_.m_5594_((Player)null, pTarget.m_20183_(), (SoundEvent)PIBSounds.GUITAR.get(), SoundSource.PLAYERS, 1.0F, RandomUtils.randomFloat(0.9F, 1.2F));
      return super.m_7579_(pStack, pTarget, pAttacker);
   }
}
