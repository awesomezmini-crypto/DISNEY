package org.astemir.api.data.recipe;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.advancements.critereon.InventoryChangeTrigger;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.advancements.critereon.EntityPredicate.Composite;
import net.minecraft.advancements.critereon.ItemPredicate.Builder;
import net.minecraft.advancements.critereon.MinMaxBounds.Ints;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.data.recipes.SimpleCookingRecipeBuilder;
import net.minecraft.data.recipes.SingleItemRecipeBuilder;
import net.minecraft.data.recipes.UpgradeRecipeBuilder;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import org.astemir.api.utils.ResourceUtils;

public abstract class RecipeType {
   public abstract void build(RecipeHolder var1, Consumer<FinishedRecipe> var2);

   protected static String getConversionRecipeName(ItemLike p_176518_, ItemLike p_176519_) {
      String var10000 = ResourceUtils.getItemId(p_176518_.m_5456_());
      return var10000 + "_from_" + ResourceUtils.getItemId(p_176519_.m_5456_());
   }

   protected static String getSmeltingRecipeName(ItemLike p_176657_) {
      return ResourceUtils.getItemId(p_176657_.m_5456_()) + "_from_smelting";
   }

   protected static String getBlastingRecipeName(ItemLike p_176669_) {
      return ResourceUtils.getItemId(p_176669_.m_5456_()) + "_from_blasting";
   }

   public static String getHasName(ItemLike itemLike) {
      return "has_" + ResourceUtils.getItemId(itemLike.m_5456_());
   }

   public static InventoryChangeTrigger.TriggerInstance has(ItemLike item) {
      ItemPredicate predicate = Builder.m_45068_().m_151445_(new ItemLike[]{item}).m_151443_(Ints.m_55371_(1)).m_45077_();
      return new InventoryChangeTrigger.TriggerInstance(Composite.f_36667_, Ints.f_55364_, Ints.f_55364_, Ints.f_55364_, new ItemPredicate[]{predicate});
   }

   public static class StoneCutter extends RecipeType {
      private ItemLike material;

      public StoneCutter(ItemLike material) {
         this.material = material;
      }

      public void build(RecipeHolder holder, Consumer<FinishedRecipe> consumer) {
         SingleItemRecipeBuilder newBuilder = SingleItemRecipeBuilder.m_126316_(Ingredient.m_43929_(new ItemLike[]{this.material}), holder.getResult(), holder.getCount());
         if (!holder.getGroup().isEmpty()) {
            newBuilder = newBuilder.m_126145_(holder.getGroup());
         }

         newBuilder = newBuilder.m_126132_(getHasName(this.material), has(this.material));
         if (holder.getCustomName().isEmpty()) {
            newBuilder.m_176500_(consumer, getConversionRecipeName(holder.getResult(), this.material) + "_stonecutting");
         } else {
            newBuilder.m_176500_(consumer, holder.getCustomName());
         }

      }
   }

   public static class SmithTable extends RecipeType {
      private ItemLike upgradable;
      private ItemLike material;

      public SmithTable(ItemLike upgradable, ItemLike material) {
         this.upgradable = upgradable;
         this.material = material;
      }

      public void build(RecipeHolder holder, Consumer<FinishedRecipe> consumer) {
         UpgradeRecipeBuilder newBuilder = UpgradeRecipeBuilder.m_126385_(Ingredient.m_43929_(new ItemLike[]{this.upgradable}), Ingredient.m_43929_(new ItemLike[]{this.material}), holder.getResult().m_5456_()).m_126389_(getHasName(this.material), has(this.material));
         if (holder.getCustomName().isEmpty()) {
            newBuilder.m_126392_(consumer, ResourceUtils.getItemId(holder.getResult().m_5456_()) + "_smithing");
         } else {
            newBuilder.m_126392_(consumer, holder.getCustomName());
         }

      }
   }

   public static class Campfire extends AbstractFurnaceRecipe {
      public Campfire(ItemLike material, int cookingTime, float experience) {
         super(material, cookingTime, experience);
      }

      public Campfire(ItemLike material) {
         super(material);
      }

      public void build(RecipeHolder holder, Consumer<FinishedRecipe> consumer) {
         SimpleCookingRecipeBuilder newBuilder = SimpleCookingRecipeBuilder.m_176784_(Ingredient.m_43929_(new ItemLike[]{this.getMaterial()}), holder.getResult(), this.getExperience(), this.getCookingTime()).m_126132_(getHasName(this.getMaterial()), has(this.getMaterial()));
         if (!holder.getGroup().isEmpty()) {
            newBuilder = newBuilder.m_126145_(holder.getGroup());
         }

         if (holder.getCustomName().isEmpty()) {
            newBuilder.m_176498_(consumer);
         } else {
            newBuilder.m_176500_(consumer, holder.getCustomName());
         }

      }
   }

   public static class SmokerFurnace extends AbstractFurnaceRecipe {
      public SmokerFurnace(ItemLike material, int cookingTime, float experience) {
         super(material, cookingTime, experience);
      }

      public SmokerFurnace(ItemLike material) {
         super(material);
      }

      public void build(RecipeHolder holder, Consumer<FinishedRecipe> consumer) {
         SimpleCookingRecipeBuilder newBuilder = SimpleCookingRecipeBuilder.m_176796_(Ingredient.m_43929_(new ItemLike[]{this.getMaterial()}), holder.getResult(), this.getExperience(), this.getCookingTime()).m_126132_(getHasName(this.getMaterial()), has(this.getMaterial()));
         if (!holder.getGroup().isEmpty()) {
            newBuilder = newBuilder.m_126145_(holder.getGroup());
         }

         if (holder.getCustomName().isEmpty()) {
            newBuilder.m_176498_(consumer);
         } else {
            newBuilder.m_176500_(consumer, holder.getCustomName());
         }

      }
   }

   public static class MetalFurnace extends AbstractFurnaceRecipe {
      public MetalFurnace(ItemLike material, int cookingTime, float experience) {
         super(material, cookingTime, experience);
      }

      public MetalFurnace(ItemLike material) {
         super(material);
      }

      public void build(RecipeHolder holder, Consumer<FinishedRecipe> consumer) {
         SimpleCookingRecipeBuilder newBuilder = SimpleCookingRecipeBuilder.m_126267_(Ingredient.m_43929_(new ItemLike[]{this.getMaterial()}), holder.getResult(), this.getExperience(), this.getCookingTime()).m_126132_(getHasName(this.getMaterial()), has(this.getMaterial()));
         if (!holder.getGroup().isEmpty()) {
            newBuilder = newBuilder.m_126145_(holder.getGroup());
         }

         if (holder.getCustomName().isEmpty()) {
            newBuilder.m_176498_(consumer);
         } else {
            newBuilder.m_176500_(consumer, holder.getCustomName());
         }

      }
   }

   public static class Furnace extends AbstractFurnaceRecipe {
      public Furnace(ItemLike material, int cookingTime, float experience) {
         super(material, cookingTime, experience);
      }

      public Furnace(ItemLike material) {
         super(material);
      }

      public void build(RecipeHolder holder, Consumer<FinishedRecipe> consumer) {
         SimpleCookingRecipeBuilder newBuilder = SimpleCookingRecipeBuilder.m_126272_(Ingredient.m_43929_(new ItemLike[]{this.getMaterial()}), holder.getResult(), this.getExperience(), this.getCookingTime()).m_126132_(getHasName(this.getMaterial()), has(this.getMaterial()));
         if (!holder.getGroup().isEmpty()) {
            newBuilder = newBuilder.m_126145_(holder.getGroup());
         }

         if (holder.getCustomName().isEmpty()) {
            newBuilder.m_176498_(consumer);
         } else {
            newBuilder.m_176500_(consumer, holder.getCustomName());
         }

      }
   }

   public static class Shaped extends RecipeType {
      private RecipePattern pattern;

      public Shaped(RecipePattern pattern) {
         this.pattern = pattern;
      }

      public void build(RecipeHolder holder, Consumer<FinishedRecipe> consumer) {
         ShapedRecipeBuilder newBuilder = new ShapedRecipeBuilder(holder.getResult(), holder.getCount());
         this.pattern.build(newBuilder);
         if (!holder.getGroup().isEmpty()) {
            newBuilder = newBuilder.m_126145_(holder.getGroup());
         }

         if (holder.getCustomName().isEmpty()) {
            newBuilder.m_176498_(consumer);
         } else {
            newBuilder.m_176500_(consumer, holder.getCustomName());
         }

      }
   }

   public static class Shapeless extends RecipeType {
      private ItemLike[] materials;

      public Shapeless(ItemLike... materials) {
         this.materials = materials;
      }

      public void build(RecipeHolder holder, Consumer<FinishedRecipe> consumer) {
         ShapelessRecipeBuilder newBuilder = new ShapelessRecipeBuilder(holder.getResult(), holder.getCount());
         List<String> criterionTags = new ArrayList();

         for(ItemLike material : this.materials) {
            String criterionName = getHasName(material);
            newBuilder = newBuilder.m_126209_(material);
            if (!criterionTags.contains(criterionName)) {
               newBuilder = newBuilder.m_126132_(criterionName, has(material));
               criterionTags.add(criterionName);
            }
         }

         if (!holder.getGroup().isEmpty()) {
            newBuilder = newBuilder.m_126145_(holder.getGroup());
         }

         if (holder.getCustomName().isEmpty()) {
            newBuilder.m_176498_(consumer);
         } else {
            newBuilder.m_176500_(consumer, holder.getCustomName());
         }

      }
   }

   public abstract static class AbstractFurnaceRecipe extends RecipeType {
      private ItemLike material;
      private int cookingTime = 200;
      private float experience = 0.1F;

      public AbstractFurnaceRecipe(ItemLike material, int cookingTime, float experience) {
         this.material = material;
         this.cookingTime = cookingTime;
         this.experience = experience;
      }

      public AbstractFurnaceRecipe(ItemLike material) {
         this.material = material;
      }

      public ItemLike getMaterial() {
         return this.material;
      }

      public int getCookingTime() {
         return this.cookingTime;
      }

      public float getExperience() {
         return this.experience;
      }
   }
}
