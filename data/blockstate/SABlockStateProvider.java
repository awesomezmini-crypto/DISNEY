package org.astemir.api.data.blockstate;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.data.DataGenerator;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.PressurePlateBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraftforge.client.model.generators.BlockStateProvider;
import net.minecraftforge.client.model.generators.ConfiguredModel;
import net.minecraftforge.common.data.ExistingFileHelper;
import org.astemir.api.data.IProvider;
import org.astemir.api.data.model.BlockModelUtils;
import org.astemir.api.utils.ResourceUtils;

public class SABlockStateProvider extends BlockStateProvider implements IProvider {
   private List<BlockStateHolder> blockStates = new ArrayList();

   public SABlockStateProvider(DataGenerator gen, String modId, ExistingFileHelper exFileHelper) {
      super(gen, modId, exFileHelper);
   }

   protected void registerStatesAndModels() {
      for(BlockStateHolder blockStateHolder : this.blockStates) {
         Block block = blockStateHolder.getBlock();
         switch (blockStateHolder.getType()) {
            case EMPTY:
               this.createEmptyBlock(blockStateHolder);
               break;
            case CROSS:
               this.simpleBlock(block, BlockModelUtils.createCrossBlock(this, blockStateHolder));
               break;
            case LOG:
               this.logBlock((RotatedPillarBlock)block);
               break;
            case DOOR:
               this.createDoorBlock(blockStateHolder);
               break;
            case LEAVES:
               this.simpleBlock(block, BlockModelUtils.createLeavesBlock(this, blockStateHolder));
               break;
            case DEFAULT:
               this.simpleBlock(block);
               break;
            case TRAPDOOR:
               this.createTrapdoorBlock(blockStateHolder);
               break;
            case MIRRORED:
               this.createMirroredBlock(blockStateHolder);
               break;
            case HORIZONTAL:
               this.horizontalBlock(block, blockStateHolder.getMaterial("side"), blockStateHolder.getMaterial("front"), blockStateHolder.getMaterial("top"));
               break;
            case CHISELED:
               this.createChiseledBlock(blockStateHolder);
               break;
            case COLUMN:
               this.axisBlock((RotatedPillarBlock)block, blockStateHolder.getMaterial("side"), blockStateHolder.getMaterial("end"));
               break;
            case SLAB:
               this.slabBlock((SlabBlock)block, blockStateHolder.getMaterial("double"), blockStateHolder.getMaterial("texture"));
               break;
            case BUTTON:
               this.createButtonBlock(blockStateHolder);
               break;
            case FENCE:
               this.createFenceBlock(blockStateHolder);
               break;
            case FENCE_GATE:
               this.fenceGateBlock((FenceGateBlock)block, blockStateHolder.getMaterial("texture"));
               break;
            case WALL:
               this.createWallBlock(blockStateHolder);
               break;
            case TALL_GRASS:
               this.createDoublePlant(blockStateHolder);
               break;
            case GRASS:
               this.createGrass(blockStateHolder);
               break;
            case STAIRS:
               this.stairsBlock((StairBlock)blockStateHolder.getBlock(), blockStateHolder.getMaterial("texture"));
               break;
            case PRESSURE_PLATE:
               this.pressurePlateBlock((PressurePlateBlock)block, blockStateHolder.getMaterial("texture"));
               break;
            case CUSTOM:
               blockStateHolder.customBuild();
         }
      }

   }

   public void createMirroredBlock(BlockStateHolder stateHolder) {
      this.simpleBlock(stateHolder.getBlock(), new ConfiguredModel[]{new ConfiguredModel(this.cubeAll(stateHolder.getBlock())), new ConfiguredModel(BlockModelUtils.createCubeMirroredAll(this, stateHolder)), new ConfiguredModel(this.cubeAll(stateHolder.getBlock()), 0, 180, false), new ConfiguredModel(BlockModelUtils.createCubeMirroredAll(this, stateHolder), 0, 180, false)});
   }

   public void createDoorBlock(BlockStateHolder stateHolder) {
      this.doorBlockWithRenderType((DoorBlock)stateHolder.getBlock(), stateHolder.getMaterial("bottom"), stateHolder.getMaterial("top"), "cutout");
   }

   public void createButtonBlock(BlockStateHolder stateHolder) {
      this.buttonBlock((ButtonBlock)stateHolder.getBlock(), stateHolder.getMaterial("texture"));
      BlockModelUtils.createButtonInventory(this, stateHolder);
   }

   public void createFenceBlock(BlockStateHolder stateHolder) {
      this.fenceBlock((FenceBlock)stateHolder.getBlock(), stateHolder.getMaterial("texture"));
      BlockModelUtils.createFenceInventory(this, stateHolder);
   }

   public void createWallBlock(BlockStateHolder stateHolder) {
      this.wallBlock((WallBlock)stateHolder.getBlock(), stateHolder.getMaterial("texture"));
      BlockModelUtils.createWallInventory(this, stateHolder);
   }

   public void createTrapdoorBlock(BlockStateHolder stateHolder) {
      this.trapdoorBlockWithRenderType((TrapDoorBlock)stateHolder.getBlock(), stateHolder.getMaterial("texture"), true, "cutout");
   }

   public void createEmptyBlock(BlockStateHolder stateHolder) {
      this.simpleBlock(stateHolder.getBlock(), new ConfiguredModel[]{new ConfiguredModel(BlockModelUtils.createEmpty(this, stateHolder))});
   }

   public void createChiseledBlock(BlockStateHolder stateHolder) {
      this.simpleBlock(stateHolder.getBlock(), new ConfiguredModel[]{new ConfiguredModel(this.models().cubeColumn(ResourceUtils.getBlockId(stateHolder.getBlock()), stateHolder.getMaterial("side"), stateHolder.getMaterial("end")))});
   }

   public void createDoublePlant(BlockStateHolder stateHolder) {
      this.getVariantBuilder(stateHolder.getBlock()).partialState().with(DoublePlantBlock.f_52858_, DoubleBlockHalf.LOWER).addModels(new ConfiguredModel[]{new ConfiguredModel(BlockModelUtils.createTintedCross(this, stateHolder, "bottom"))}).partialState().with(DoublePlantBlock.f_52858_, DoubleBlockHalf.UPPER).addModels(new ConfiguredModel[]{new ConfiguredModel(BlockModelUtils.createTintedCross(this, stateHolder, "top"))});
   }

   public void createGrass(BlockStateHolder stateHolder) {
      this.simpleBlock(stateHolder.getBlock(), BlockModelUtils.createTintedCross(this, stateHolder));
   }

   public BlockStateHolder addState(BlockStateHolder customHolder) {
      this.blockStates.add(customHolder);
      return customHolder;
   }

   public BlockStateHolder addState(Block block, BlockStateType type) {
      BlockStateHolder holder = new BlockStateHolder(block, type);
      holder.loadDefaultTexturePaths();
      this.blockStates.add(holder);
      return holder;
   }

   public BlockStateHolder addState(Supplier<Block> block, BlockStateType type) {
      return this.addState((Block)block.get(), type);
   }

   public void register(DataGenerator gen) {
      gen.m_236039_(true, this);
   }

   public BlockStateHolder createHolder(Block block, BlockStateType type) {
      return new BlockStateHolder(block, type);
   }
}
