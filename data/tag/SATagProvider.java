package org.astemir.api.data.tag;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.Registry;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.tags.TagKey;
import net.minecraftforge.common.data.ExistingFileHelper;
import org.astemir.api.data.IProvider;
import org.astemir.api.math.Couple;
import org.jetbrains.annotations.Nullable;

public class SATagProvider<T> extends TagsProvider<T> implements IProvider {
   private List<Couple<T, TagKey<T>>> tags = new ArrayList();

   public SATagProvider(DataGenerator p_126546_, Registry p_126547_, String modId, @Nullable ExistingFileHelper existingFileHelper) {
      super(p_126546_, p_126547_, modId, existingFileHelper);
   }

   protected void m_6577_() {
      for(Couple<T, TagKey<T>> tagPair : this.tags) {
         this.m_206424_(tagPair.getValue()).m_126582_(tagPair.getKey());
      }

   }

   public void addTag(Supplier<T> object, TagKey<T>... tags) {
      this.addTag(object.get(), tags);
   }

   public void addTag(T object, TagKey<T>... tags) {
      for(TagKey<T> tag : tags) {
         this.tags.add(new Couple(object, tag));
      }

   }

   public void register(DataGenerator gen) {
      gen.m_236039_(true, this);
   }
}
