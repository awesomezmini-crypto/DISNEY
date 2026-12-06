package org.astemir.example.common.block;

import com.mojang.datafixers.types.Type;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BlockEntityType.Builder;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ExampleModBlocks {
   public static final DeferredRegister<Block> BLOCKS;
   public static final DeferredRegister<BlockEntityType<?>> TILE_ENTITIES;
   public static RegistryObject<Block> COSMIC_BEACON;
   public static RegistryObject<BlockEntityType<? extends BlockEntityExampleCosmicBeacon>> COSMIC_BEACON_ENTITY;

   static {
      BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, "skillsapi");
      TILE_ENTITIES = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, "skillsapi");
      COSMIC_BEACON = BLOCKS.register("cosmic_beacon", BlockExampleCosmicBeacon::new);
      COSMIC_BEACON_ENTITY = TILE_ENTITIES.register("cosmic_beacon", () -> Builder.m_155273_(BlockEntityExampleCosmicBeacon::new, new Block[]{(Block)COSMIC_BEACON.get()}).m_58966_((Type)null));
   }
}
