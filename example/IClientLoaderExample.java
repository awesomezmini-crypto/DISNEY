package org.astemir.example;

import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.entity.BlockEntityType;
import org.astemir.api.ISafeClientLoader;
import org.astemir.api.SkillsAPI;
import org.astemir.api.client.ArmorModels;
import org.astemir.api.client.ModelHelper;
import org.astemir.api.client.render.AdvancedRendererItem;
import org.astemir.example.client.render.armor.ModelWrapperTestArmor;
import org.astemir.example.client.render.beacon.RendererExampleCosmicBeacon;
import org.astemir.example.client.render.mace.WrapperExampleMace;
import org.astemir.example.client.render.minotaur.RendererExampleMinotaur;
import org.astemir.example.client.render.sharkboat.WrapperExampleSharkBoat;
import org.astemir.example.common.block.ExampleModBlocks;
import org.astemir.example.common.entity.ExampleModEntities;
import org.astemir.example.common.item.ExampleModItems;

public class IClientLoaderExample implements ISafeClientLoader {
   public void load() {
      if (SkillsAPI.isInitializeExampleFeatures()) {
         ModelWrapperTestArmor testArmor = new ModelWrapperTestArmor();
         ArmorModels.addModel((Item)ExampleModItems.TEST_HELMET.get(), testArmor);
         ArmorModels.addModel((Item)ExampleModItems.TEST_CHESTPLATE.get(), testArmor);
         ArmorModels.addModel((Item)ExampleModItems.TEST_LEGGINGS.get(), testArmor);
         ArmorModels.addModel((Item)ExampleModItems.TEST_BOOTS.get(), testArmor);
         AdvancedRendererItem.addModel((Item)ExampleModItems.MACE.get(), new WrapperExampleMace());
         BlockEntityRenderers.m_173590_((BlockEntityType)ExampleModBlocks.COSMIC_BEACON_ENTITY.get(), RendererExampleCosmicBeacon::new);
         EntityRenderers.m_174036_((EntityType)ExampleModEntities.MINOTAUR.get(), RendererExampleMinotaur::new);
         EntityRenderers.m_174036_((EntityType)ExampleModEntities.SHARK_BOAT.get(), (context) -> ModelHelper.entityRenderer(context, new WrapperExampleSharkBoat()));
      }

   }
}
