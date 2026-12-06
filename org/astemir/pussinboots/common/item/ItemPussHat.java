package org.astemir.pussinboots.common.item;

import java.util.function.Consumer;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import org.astemir.api.client.ArmorModels;
import org.astemir.api.client.render.AdvancedRendererItem;
import org.astemir.api.client.wrapper.AbstractModelWrapperArmor;
import org.astemir.api.common.item.SAArmorItem;
import org.jetbrains.annotations.NotNull;

public class ItemPussHat extends SAArmorItem {
   public ItemPussHat() {
      super(ArmorMaterials.LEATHER, EquipmentSlot.HEAD, (new Item.Properties()).m_41497_(Rarity.COMMON).m_41491_(CreativeModeTab.f_40757_));
   }

   public void initializeClient(Consumer<IClientItemExtensions> consumer) {
      consumer.accept(new IClientItemExtensions() {
         public BlockEntityWithoutLevelRenderer getCustomRenderer() {
            return AdvancedRendererItem.INSTANCE;
         }

         public @NotNull HumanoidModel<?> getHumanoidArmorModel(LivingEntity livingEntity, ItemStack itemStack, EquipmentSlot equipmentSlot, HumanoidModel<?> original) {
            AbstractModelWrapperArmor wrapper = ArmorModels.getModel(itemStack.m_41720_());
            wrapper.setupAngles(livingEntity, itemStack.m_41720_(), itemStack, equipmentSlot, original);
            return wrapper;
         }

         public @NotNull Model getGenericArmorModel(LivingEntity livingEntity, ItemStack itemStack, EquipmentSlot equipmentSlot, HumanoidModel<?> original) {
            AbstractModelWrapperArmor wrapper = ArmorModels.getModel(itemStack.m_41720_());
            wrapper.setupAngles(livingEntity, itemStack.m_41720_(), itemStack, equipmentSlot, original);
            return wrapper;
         }
      });
   }
}
