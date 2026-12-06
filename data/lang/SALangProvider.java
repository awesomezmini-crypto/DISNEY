package org.astemir.api.data.lang;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.data.DataGenerator;
import net.minecraftforge.common.data.LanguageProvider;
import org.astemir.api.data.IProvider;

public class SALangProvider implements IProvider {
   private Map<String, DataLangDictionary> langs = new HashMap();
   private String modId;

   public SALangProvider(String modId) {
      this.modId = modId;
   }

   public DataLangDictionary addLang(String lang) {
      DataLangDictionary res = new DataLangDictionary();
      this.langs.put(lang, res);
      return res;
   }

   public DataLangDictionary getOrAddLang(String lang) {
      return this.langs.containsKey(lang) ? (DataLangDictionary)this.langs.get(lang) : this.addLang(lang);
   }

   public void register(DataGenerator gen) {
      this.langs.forEach((lang, data) -> {
         LanguageProvider provider = new LanguageProvider(gen, this.modId, lang) {
            protected void addTranslations() {
               data.getTranslations().forEach((key, translation) -> this.add(key, translation));
            }
         };
         gen.m_236039_(true, provider);
      });
   }
}
