package org.astemir.api.data.blockstate;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import org.astemir.api.utils.ResourceUtils;

public class BlockStateHolder {
   private BlockStateType type;
   private Block block;
   private Map<String, ResourceLocation> materials = new HashMap();

   public BlockStateHolder(Block block, BlockStateType type) {
      this.block = block;
      this.type = type;
   }

   public BlockStateHolder(Supplier<Block> blockSupplier, BlockStateType type) {
      this.block = (Block)blockSupplier.get();
      this.type = type;
   }

   public void loadDefaultTexturePaths() {
      ResourceLocation texture = ResourceUtils.getBlockTexture(this.block);
      this.material("texture", texture);
      this.material("particle", texture);
      this.material("side", texture);
      this.material("front", texture);
      this.material("top", new ResourceLocation(texture.m_135827_(), texture.m_135815_() + "_top"));
      this.material("bottom", new ResourceLocation(texture.m_135827_(), texture.m_135815_() + "_bottom"));
      this.material("double", texture);
   }

   public void customBuild() {
   }

   public BlockStateType getType() {
      return this.type;
   }

   public BlockStateHolder material(String name, Block block) {
      this.materials.put(name, ResourceUtils.getBlockTexture(block));
      return this;
   }

   public BlockStateHolder material(String name, Supplier<Block> block) {
      this.materials.put(name, ResourceUtils.getBlockTexture((Block)block.get()));
      return this;
   }

   public BlockStateHolder material(String name, ResourceLocation texture) {
      this.materials.put(name, texture);
      return this;
   }

   public Block getBlock() {
      return this.block;
   }

   public ResourceLocation getMaterial(String name) {
      return (ResourceLocation)this.materials.get(name);
   }
}
