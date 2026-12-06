package org.astemir.api.data.samples.block;

import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;

public enum BlockTool {
   AXE(new TagKey[]{BlockTags.f_144280_}),
   PICKAXE(new TagKey[]{BlockTags.f_144282_}),
   SHOVEL(new TagKey[]{BlockTags.f_144283_}),
   HOE(new TagKey[]{BlockTags.f_144281_});

   private TagKey[] tags;

   private BlockTool(TagKey... tags) {
      this.tags = tags;
   }

   public TagKey[] getTags() {
      return this.tags;
   }

   // $FF: synthetic method
   private static BlockTool[] $values() {
      return new BlockTool[]{AXE, PICKAXE, SHOVEL, HOE};
   }
}
