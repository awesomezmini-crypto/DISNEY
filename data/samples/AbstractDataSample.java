package org.astemir.api.data.samples;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.tags.TagKey;

public class AbstractDataSample<T> {
   private Map<String, String> translations = new HashMap();
   private List<TagKey> tags = new ArrayList();
   private T instance;

   public AbstractDataSample(T instance) {
      this.instance = instance;
   }

   public T getInstance() {
      return this.instance;
   }

   public List<TagKey> getTags() {
      return this.tags;
   }

   public void addName(String lang, String name) {
      this.translations.put(lang, name);
   }

   public void addTag(TagKey tag) {
      if (!this.tags.contains(tag)) {
         this.tags.add(tag);
      }

   }

   public Map<String, String> getTranslations() {
      return this.translations;
   }
}
