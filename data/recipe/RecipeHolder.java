package org.astemir.api.data.recipe;

import net.minecraft.world.level.ItemLike;

public class RecipeHolder {
   private ItemLike result;
   private String customName;
   private String group;
   private int count;
   private RecipeType recipeType;

   public RecipeHolder(RecipeType recipeType, ItemLike result, int count) {
      this.customName = "";
      this.group = "";
      this.count = 1;
      this.recipeType = recipeType;
      this.result = result;
      this.count = count;
   }

   public RecipeHolder(RecipeType recipeType, ItemLike result) {
      this(recipeType, result, 1);
   }

   public RecipeHolder name(String name) {
      this.customName = name;
      return this;
   }

   public RecipeHolder group(String group) {
      this.group = group;
      return this;
   }

   public RecipeType getRecipeType() {
      return this.recipeType;
   }

   public ItemLike getResult() {
      return this.result;
   }

   public String getCustomName() {
      return this.customName;
   }

   public int getCount() {
      return this.count;
   }

   public String getGroup() {
      return this.group;
   }
}
