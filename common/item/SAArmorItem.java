package org.astemir.api.common.item;

import java.util.function.Consumer;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.Model;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import org.astemir.api.client.ArmorModels;
import org.astemir.api.client.wrapper.AbstractModelWrapperArmor;
import org.astemir.api.common.animation.ISARendered;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class SAArmorItem extends ArmorItem implements ISARendered {
   public SAArmorItem(ArmorMaterial p_40386_, EquipmentSlot p_40387_, Item.Properties p_40388_) {
      super(p_40386_, p_40387_, p_40388_);
   }

   public @Nullable String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, String type) {
      return "textures/models/armor/leather_layer_1.png";
   }

   public void initializeClient(Consumer<IClientItemExtensions> consumer) {
      consumer.accept(new IClientItemExtensions() {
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
