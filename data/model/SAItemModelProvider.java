package org.astemir.api.data.model;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.data.DataGenerator;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.client.model.generators.ItemModelBuilder;
import net.minecraftforge.client.model.generators.ItemModelProvider;
import net.minecraftforge.common.data.ExistingFileHelper;
import org.astemir.api.data.IProvider;
import org.astemir.api.math.Couple;
import org.astemir.api.utils.ResourceUtils;

public class SAItemModelProvider extends ItemModelProvider implements IProvider {
   private List<Couple<Item, ItemModel>> itemModels = new ArrayList();
   private String modId;

   public SAItemModelProvider(DataGenerator generator, String modId, ExistingFileHelper existingFileHelper) {
      super(generator, modId, existingFileHelper);
      this.modId = modId;
   }

   protected void registerModels() {
      for(Couple<Item, ItemModel> pair : this.itemModels) {
         switch ((ItemModel)pair.getValue()) {
            case GENERATED:
               this.generatedItem(pair.getKey());
               break;
            case HANDHELD:
               this.handheld(pair.getKey());
               break;
            case SPAWN_EGG:
               this.spawnEgg(pair.getKey());
               break;
            case BLOCK_ITEM:
            case FENCE_GATE_ITEM:
               this.block(pair.getKey());
               break;
            case TRAPDOOR_ITEM:
               this.trapdoor(pair.getKey());
               break;
            case TALL_GRASS:
               this.tallGrass(pair.getKey());
               break;
            case GRASS:
               this.grass(pair.getKey());
               break;
            case WALL_ITEM:
            case FENCE_ITEM:
            case BUTTON_ITEM:
               this.blockInventory(pair.getKey());
         }
      }

   }

   public void addModel(Item item, ItemModel type) {
      this.itemModels.add(new Couple(item, type));
   }

   public void addModel(Supplier<Item> itemSupplier, ItemModel type) {
      this.itemModels.add(new Couple((Item)itemSupplier.get(), type));
   }

   public ItemModelBuilder block(Item item) {
      ResourceLocation location = ResourceUtils.getItemLocation(item);
      return (ItemModelBuilder)((ItemModelBuilder)this.getBuilder(location.toString())).parent(ResourceUtils.createModelFile(this.modId, "block/" + location.m_135815_()));
   }

   public ItemModelBuilder blockInventory(Item item) {
      ResourceLocation location = ResourceUtils.getItemLocation(item);
      return (ItemModelBuilder)((ItemModelBuilder)this.getBuilder(location.toString())).parent(ResourceUtils.createModelFile(this.modId, "block/" + location.m_135815_() + "_inventory"));
   }

   public ItemModelBuilder trapdoor(Item item) {
      ResourceLocation location = ResourceUtils.getItemLocation(item);
      return (ItemModelBuilder)((ItemModelBuilder)this.getBuilder(location.toString())).parent(ResourceUtils.createModelFile(this.modId, "block/" + location.m_135815_() + "_bottom"));
   }

   public ItemModelBuilder tallGrass(Item item) {
      ResourceLocation location = ResourceUtils.getItemLocation(item);
      ResourceLocation blockTexture = ResourceUtils.getBlockTexture(((BlockItem)item).m_40614_());
      return (ItemModelBuilder)((ItemModelBuilder)((ItemModelBuilder)this.getBuilder(location.toString())).parent(ResourceUtils.createModelFile("item/generated"))).texture("layer0", blockTexture + "_top");
   }

   public ItemModelBuilder grass(Item item) {
      ResourceLocation location = ResourceUtils.getItemLocation(item);
      ResourceLocation blockTexture = ResourceUtils.getBlockTexture(((BlockItem)item).m_40614_());
      return (ItemModelBuilder)((ItemModelBuilder)((ItemModelBuilder)this.getBuilder(location.toString())).parent(ResourceUtils.createModelFile("item/generated"))).texture("layer0", blockTexture);
   }

   public ItemModelBuilder spawnEgg(Item item) {
      ResourceLocation location = ResourceUtils.getItemLocation(item);
      return (ItemModelBuilder)((ItemModelBuilder)this.getBuilder(location.toString())).parent(ResourceUtils.createModelFile("item/template_spawn_egg"));
   }

   public ItemModelBuilder generatedItem(Item item) {
      ResourceLocation location = ResourceUtils.getItemLocation(item);
      return (ItemModelBuilder)((ItemModelBuilder)((ItemModelBuilder)this.getBuilder(location.toString())).parent(ResourceUtils.createModelFile("item/generated"))).texture("layer0", ResourceUtils.getItemTexture(location));
   }

   public ItemModelBuilder handheld(Item item) {
      ResourceLocation location = ResourceUtils.getItemLocation(item);
      return (ItemModelBuilder)((ItemModelBuilder)((ItemModelBuilder)this.getBuilder(location.toString())).parent(ResourceUtils.createModelFile("item/handheld"))).texture("layer0", ResourceUtils.getItemTexture(location));
   }

   /** @deprecated */
   @Deprecated
   public ItemModelBuilder basicItem(Item item) {
      return super.basicItem(item);
   }

   /** @deprecated */
   @Deprecated
   public ItemModelBuilder basicItem(ResourceLocation item) {
      return super.basicItem(item);
   }

   public void register(DataGenerator gen) {
      gen.m_236039_(true, this);
   }
}
