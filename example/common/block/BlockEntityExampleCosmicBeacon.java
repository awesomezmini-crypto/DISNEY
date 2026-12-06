package org.astemir.example.common.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.astemir.api.common.animation.AnimatedBlockEntity;
import org.astemir.api.common.animation.Animation;
import org.astemir.api.common.animation.AnimationFactory;
import org.astemir.api.common.animation.AnimationList;

public class BlockEntityExampleCosmicBeacon extends AnimatedBlockEntity {
   public static Animation IDLE = (new Animation("animation.model.rotation", 2.08F)).loop().layer(0);
   public static Animation OPEN_IDLE = (new Animation("animation.model.loop", 0.52F)).loop().layer(0);
   public static Animation OPEN = (new Animation("animation.model.open", 2.6F)).layer(1);
   private boolean opened = false;
   private AnimationFactory animationFactory;

   public BlockEntityExampleCosmicBeacon(BlockPos pos, BlockState state) {
      super((BlockEntityType)ExampleModBlocks.COSMIC_BEACON_ENTITY.get(), pos, state);
      this.animationFactory = new AnimationFactory(this, new AnimationList(new Animation[]{IDLE, OPEN_IDLE, OPEN}));
   }

   public void tick(Level level, BlockPos pos, BlockState state, AnimatedBlockEntity entity) {
      super.tick(level, pos, state, entity);
      if (!this.opened) {
         this.animationFactory.play(IDLE);
      } else {
         this.animationFactory.play(OPEN_IDLE);
      }

   }

   public void onAnimationTick(Animation animation, int tick) {
   }

   public void onAnimationEnd(Animation animation) {
      if (animation == OPEN) {
         this.opened = true;
      }

   }

   public void onAnimationStart(Animation animation) {
   }

   public AnimationFactory getAnimationFactory() {
      return this.animationFactory;
   }
}
