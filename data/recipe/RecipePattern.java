package org.astemir.api.data.recipe;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.world.level.ItemLike;

public class RecipePattern {
   private List<String> rows = new ArrayList();
   private Map<ItemLike, Character> charMap = new HashMap();

   public RecipePattern(String... lines) {
      this.rows = Arrays.asList(lines);
   }

   public RecipePattern put(String key, ItemLike item) {
      this.charMap.put(item, key.charAt(0));
      return this;
   }

   public void build(ShapedRecipeBuilder builder) {
      for(Map.Entry<ItemLike, Character> entry : this.charMap.entrySet()) {
         builder = builder.m_126127_((Character)entry.getValue(), (ItemLike)entry.getKey()).m_126132_(RecipeType.getHasName((ItemLike)entry.getKey()), RecipeType.has((ItemLike)entry.getKey()));
      }

      for(String row : this.rows) {
         builder = builder.m_126130_(row);
      }

   }
}
