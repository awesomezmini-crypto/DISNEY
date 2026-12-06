package org.astemir.api.utils;

import java.awt.Color;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FlowerBlock;
import net.minecraft.world.level.block.GlazedTerracottaBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.PressurePlateBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SandBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.StoneButtonBlock;
import net.minecraft.world.level.block.TallGrassBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.WoodButtonBlock;
import net.minecraft.world.level.block.PressurePlateBlock.Sensitivity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.OffsetType;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.material.Material;
import net.minecraft.world.level.material.MaterialColor;

public class BlocksUtils {
   public static final float STRENGTH_LEAVES = 0.2F;
   public static final float STRENGTH_SAND = 0.5F;
   public static final float STRENGTH_DIRT = 0.6F;
   public static final float STRENGTH_SANDSTONE = 0.8F;
   public static final float STRENGTH_STONE = 1.5F;
   public static final float STRENGTH_COBBLESTONE = 2.0F;
   public static final float STRENGTH_LOG = 2.0F;
   public static final float STRENGTH_DEEPSLATE = 4.5F;
   public static final float STRENGTH_OBSIDIAN = 50.0F;

   public static Block block(Material material, MaterialColor color, SoundType soundType, float strength) {
      return new Block(Properties.m_60944_(material, color).m_60918_(soundType).m_60978_(strength));
   }

   public static Block block(Material material, MaterialColor color, SoundType soundType, float strength, float explosionResistance) {
      return new Block(Properties.m_60944_(material, color).m_60918_(soundType).m_60913_(strength, explosionResistance));
   }

   public static Block block(Material material, MaterialColor color, SoundType soundType, float strength, boolean requiresCorrectTool) {
      BlockBehaviour.Properties properties = Properties.m_60944_(material, color).m_60918_(soundType).m_60978_(strength);
      if (requiresCorrectTool) {
         properties = properties.m_60999_();
      }

      return new Block(properties);
   }

   public static Block block(Material material, MaterialColor color, SoundType soundType, float strength, float explosionResistance, boolean requiresCorrectTool) {
      BlockBehaviour.Properties properties = Properties.m_60944_(material, color).m_60918_(soundType).m_60913_(strength, explosionResistance);
      if (requiresCorrectTool) {
         properties = properties.m_60999_();
      }

      return new Block(properties);
   }

   public static Block sand(MaterialColor color, Color dustColor) {
      return sand(color, dustColor, SoundType.f_56746_);
   }

   public static Block sand(MaterialColor color, Color dustColor, SoundType soundType) {
      return new SandBlock(dustColor.hashCode(), Properties.m_60944_(Material.f_76317_, color).m_60978_(0.5F).m_60918_(soundType));
   }

   public static Block planks(MaterialColor color) {
      return planks(color, SoundType.f_56736_);
   }

   public static Block planks(MaterialColor color, SoundType soundType) {
      return new Block(Properties.m_60944_(Material.f_76320_, color).m_60913_(2.0F, 3.0F).m_60918_(soundType));
   }

   public static Block stone(MaterialColor color) {
      return stone(color, SoundType.f_56742_);
   }

   public static Block stone(MaterialColor color, SoundType soundType) {
      return new Block(Properties.m_60944_(Material.f_76278_, color).m_60918_(soundType).m_60999_().m_60913_(1.5F, 6.0F));
   }

   public static Block horizontal(MaterialColor color) {
      return horizontal(color, SoundType.f_56742_);
   }

   public static GlazedTerracottaBlock horizontal(MaterialColor color, SoundType soundType) {
      return new GlazedTerracottaBlock(Properties.m_60944_(Material.f_76278_, color).m_60918_(soundType).m_60999_().m_60913_(1.5F, 6.0F));
   }

   public static RotatedPillarBlock log(MaterialColor sideColor, MaterialColor topColor, SoundType soundType) {
      return new RotatedPillarBlock(Properties.m_60947_(Material.f_76320_, (state) -> state.m_61143_(RotatedPillarBlock.f_55923_) == Axis.Y ? sideColor : topColor).m_60978_(2.0F).m_60918_(soundType));
   }

   public static StairBlock stairs(Block block) {
      return new StairBlock(() -> block.m_49966_(), Properties.m_60926_(block));
   }

   public static SlabBlock slab(Block block) {
      return new SlabBlock(Properties.m_60926_(block));
   }

   public static WallBlock wall(Block block) {
      return new WallBlock(Properties.m_60926_(block));
   }

   public static PressurePlateBlock pressurePlate(Material material, MaterialColor color, SoundType type) {
      return new PressurePlateBlock(Sensitivity.EVERYTHING, Properties.m_60944_(material, color).m_60955_().m_60978_(0.5F).m_60918_(type));
   }

   public static StoneButtonBlock stoneButton(Material material, MaterialColor color, SoundType type) {
      return new StoneButtonBlock(Properties.m_60944_(material, color).m_60955_().m_60978_(0.5F).m_60918_(type));
   }

   public static WoodButtonBlock woodButton(Material material, MaterialColor color, SoundType type) {
      return new WoodButtonBlock(Properties.m_60944_(material, color).m_60955_().m_60978_(0.5F).m_60918_(type));
   }

   public static RotatedPillarBlock log(MaterialColor sideColor, MaterialColor topColor) {
      return log(sideColor, topColor, SoundType.f_56736_);
   }

   public static TallGrassBlock tallGrass() {
      return new TallGrassBlock(Properties.m_60939_(Material.f_76302_).m_60910_().m_60966_().m_60918_(SoundType.f_56740_).m_222979_(OffsetType.XYZ));
   }

   public static FlowerBlock flower(MobEffect effect, int effectDuration) {
      return new FlowerBlock(effect, effectDuration, Properties.m_60939_(Material.f_76300_).m_60910_().m_60966_().m_60918_(SoundType.f_56740_).m_222979_(OffsetType.XZ));
   }

   public static LeavesBlock leaves(SoundType soundType) {
      return new LeavesBlock(Properties.m_60939_(Material.f_76274_).m_60978_(0.2F).m_60977_().m_60918_(soundType).m_60955_().m_60922_(BlocksUtils::ocelotOrParrot).m_60960_((a, b, c) -> false).m_60971_((a, b, c) -> false));
   }

   public static Boolean ocelotOrParrot(BlockState state, BlockGetter blockGetter, BlockPos pos, EntityType<?> type) {
      return type == EntityType.f_20505_ || type == EntityType.f_20508_;
   }
}
