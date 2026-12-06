package org.astemir.api.data.samples.block;

import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;

public enum BlockType {
   SLAB(new TagKey[]{BlockTags.f_13031_}),
   BUTTON(new TagKey[]{BlockTags.f_13093_}),
   STAIRS(new TagKey[]{BlockTags.f_13030_}),
   DOOR(new TagKey[]{BlockTags.f_13103_}),
   TRAPDOOR(new TagKey[]{BlockTags.f_13036_}),
   FENCE(new TagKey[]{BlockTags.f_13039_}),
   FENCE_GATE(new TagKey[]{BlockTags.f_13055_}),
   PRESSURE_PLATE(new TagKey[]{BlockTags.f_13099_}),
   WALL(new TagKey[]{BlockTags.f_13032_}),
   DIRT(new TagKey[]{BlockTags.f_144274_}),
   SAND(new TagKey[]{BlockTags.f_13029_}),
   ICE(new TagKey[]{BlockTags.f_13047_}),
   CROPS(new TagKey[]{BlockTags.f_13073_}),
   FLOWER_POT(new TagKey[]{BlockTags.f_13045_}),
   SMALL_FLOWER(new TagKey[]{BlockTags.f_13041_, BlockTags.f_13037_}),
   TALL_FLOWER(new TagKey[]{BlockTags.f_13041_, BlockTags.f_13040_}),
   PORTAL(new TagKey[]{BlockTags.f_13075_}),
   SIGN(new TagKey[]{BlockTags.f_13068_, BlockTags.f_13066_}),
   WALL_SIGN(new TagKey[]{BlockTags.f_13067_}),
   ORE(new TagKey[]{BlockTags.f_144266_}),
   DEEPSLATE_ORE(new TagKey[]{BlockTags.f_144267_}),
   LOGS(new TagKey[]{BlockTags.f_13106_, BlockTags.f_13105_, BlockTags.f_215839_}),
   FIREPROOF_LOGS(new TagKey[]{BlockTags.f_13106_, BlockTags.f_215839_}),
   WOODEN_BUTTONS(new TagKey[]{BlockTags.f_13093_, BlockTags.f_13092_}),
   WOODEN_SLAB(new TagKey[]{BlockTags.f_13031_, BlockTags.f_13097_}),
   WOODEN_DOOR(new TagKey[]{BlockTags.f_13103_, BlockTags.f_13095_}),
   WOODEN_TRAPDOOR(new TagKey[]{BlockTags.f_13036_, BlockTags.f_13102_}),
   WOODEN_PRESSURE_PLATES(new TagKey[]{BlockTags.f_13099_, BlockTags.f_13100_}),
   WOODEN_FENCE(new TagKey[]{BlockTags.f_13039_, BlockTags.f_13098_});

   private TagKey[] tags;

   private BlockType(TagKey... tags) {
      this.tags = tags;
   }

   public TagKey[] getTags() {
      return this.tags;
   }

   // $FF: synthetic method
   private static BlockType[] $values() {
      return new BlockType[]{SLAB, BUTTON, STAIRS, DOOR, TRAPDOOR, FENCE, FENCE_GATE, PRESSURE_PLATE, WALL, DIRT, SAND, ICE, CROPS, FLOWER_POT, SMALL_FLOWER, TALL_FLOWER, PORTAL, SIGN, WALL_SIGN, ORE, DEEPSLATE_ORE, LOGS, FIREPROOF_LOGS, WOODEN_BUTTONS, WOODEN_SLAB, WOODEN_DOOR, WOODEN_TRAPDOOR, WOODEN_PRESSURE_PLATES, WOODEN_FENCE};
   }
}
