package org.astemir.example.common.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.material.Material;
import net.minecraft.world.phys.BlockHitResult;
import org.astemir.api.common.animation.AnimatedBlockEntity;
import org.astemir.api.common.animation.AnimationFactory;
import org.astemir.api.common.animation.IAnimated;
import org.jetbrains.annotations.Nullable;

public class BlockExampleCosmicBeacon extends BaseEntityBlock {
   protected BlockExampleCosmicBeacon() {
      super(Properties.m_60939_(Material.f_76282_));
   }

   public @Nullable BlockEntity m_142194_(BlockPos pos, BlockState state) {
      return new BlockEntityExampleCosmicBeacon(pos, state);
   }

   public InteractionResult m_6227_(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
      if (level.f_46443_) {
         return InteractionResult.SUCCESS;
      } else {
         AnimationFactory factory = ((IAnimated)level.m_7702_(pos)).getAnimationFactory();
         if (!factory.isPlayingLayer(BlockEntityExampleCosmicBeacon.OPEN) && !factory.isPlaying(BlockEntityExampleCosmicBeacon.OPEN_IDLE)) {
            factory.play(BlockEntityExampleCosmicBeacon.OPEN);
            return InteractionResult.CONSUME;
         } else {
            return InteractionResult.FAIL;
         }
      }
   }

   public RenderShape m_7514_(BlockState p_49232_) {
      return RenderShape.INVISIBLE;
   }

   public <T extends BlockEntity> BlockEntityTicker<T> m_142354_(Level level, BlockState state, BlockEntityType<T> type) {
      return m_152132_(type, type, AnimatedBlockEntity::tick);
   }
}
