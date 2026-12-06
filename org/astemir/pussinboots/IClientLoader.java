package org.astemir.pussinboots;

import java.util.Base64;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import org.astemir.api.ISafeClientLoader;
import org.astemir.api.client.ArmorModels;
import org.astemir.api.client.ModelHelper;
import org.astemir.api.client.model.AdvancedModel;
import org.astemir.api.client.model.AnimatedAdvancedModel;
import org.astemir.api.client.render.AdvancedRendererItem;
import org.astemir.api.client.wrapper.AbstractModelWrapperItem;
import org.astemir.api.common.animation.ISARendered;
import org.astemir.api.common.event.EventManager;
import org.astemir.api.utils.ResourceUtils;
import org.astemir.pussinboots.client.ClientEvents;
import org.astemir.pussinboots.client.render.armor.WrapperPussHat;
import org.astemir.pussinboots.client.render.death.ModelDeath;
import org.astemir.pussinboots.client.render.death.RendererDeath;
import org.astemir.pussinboots.client.render.death.RendererFire;
import org.astemir.pussinboots.client.render.donkey.WrapperDonkey;
import org.astemir.pussinboots.client.render.pussinboots.ModelPussInBoots;
import org.astemir.pussinboots.client.render.pussinboots.RendererPussInBoots;
import org.astemir.pussinboots.client.render.shrek.WrapperShrek;
import org.astemir.pussinboots.common.entity.PIBEntities;
import org.astemir.pussinboots.common.item.PIBItems;

public class IClientLoader implements ISafeClientLoader {
   private static final String DEFAULT = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";

   public void load() {
      AnimatedAdvancedModel.ANIMATION_FUNCTION = (text) -> decrypt(text);
      AdvancedModel.MODEL_FUNCTION = (text) -> decrypt(text);
      EntityRenderers.m_174036_((EntityType)PIBEntities.DEATH.get(), RendererDeath::new);
      EntityRenderers.m_174036_((EntityType)PIBEntities.PUSS_IN_BOOTS.get(), RendererPussInBoots::new);
      EntityRenderers.m_174036_((EntityType)PIBEntities.DEATH_FIRE.get(), RendererFire::new);
      EntityRenderers.m_174036_((EntityType)PIBEntities.DONKEY.get(), (context) -> ModelHelper.livingRenderer(context, new WrapperDonkey()));
      EntityRenderers.m_174036_((EntityType)PIBEntities.SHREK.get(), (context) -> ModelHelper.livingRenderer(context, new WrapperShrek()));
      AdvancedRendererItem.addModel((Item)PIBItems.RAPIER.get(), createEncryptedItemModel(ResourceUtils.loadModel("pussinboots", "item/rapier.geo.json"), ModelPussInBoots.TEXTURE));
      AdvancedRendererItem.addModel((Item)PIBItems.GUITAR.get(), createEncryptedItemModel(ResourceUtils.loadModel("pussinboots", "item/guitar.geo.json"), ModelPussInBoots.TEXTURE));
      AdvancedRendererItem.addModel((Item)PIBItems.PUSS_HAT.get(), createEncryptedItemModel(ResourceUtils.loadModel("pussinboots", "item/puss_hat.geo.json"), ModelPussInBoots.TEXTURE));
      AdvancedRendererItem.addModel((Item)PIBItems.SCYTHE.get(), createEncryptedItemModel(ResourceUtils.loadModel("pussinboots", "item/scythe.geo.json"), ModelDeath.TEXTURE));
      ArmorModels.addModel((Item)PIBItems.PUSS_HAT.get(), new WrapperPussHat());
      EventManager.registerForgeEventClass(ClientEvents.class);
   }

   public static String decrypt(String text) {
      Base64.Decoder decoder = Base64.getDecoder();
      String[] encodings = new String[]{"IuomenfjkPBWYOtNbLxlMwGrTzQFsdECUDJVcyHqKhRSAavpXgZi", "DgnFZIzJiBqdhHaCPxwKYGMcrutpeyXWUAVRLSTokjvlsOQbNmfE", "yOHuVExKBgbpATZcmkdSvNMUGrjtPaFXQIYwqlisonLRJzWDfChe"};
      String[] split = (new String(decoder.decode(text))).split("%");

      for(int i = 0; i < split.length; ++i) {
         String encrypted = split[i];
         String decrypted = new String(decoder.decode(encrypted));

         for(int j = encodings.length - 1; j >= 0; --j) {
            decrypted = returnBack(decrypted, encodings[j]);
         }

         split[i] = decrypted;
      }

      return String.join(" ", split);
   }

   public static String returnBack(String text, String weirdAlphabet) {
      return replace(text, weirdAlphabet, "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ");
   }

   public static String replace(String text, String alphabet, String weirdAlphabet) {
      StringBuilder builder = new StringBuilder();

      for(char c : text.toCharArray()) {
         if (alphabet.contains(String.valueOf(c))) {
            int index = alphabet.indexOf(c);
            builder.append(weirdAlphabet.charAt(index));
         } else {
            builder.append(c);
         }
      }

      return builder.toString();
   }

   public static <T extends Item & ISARendered> AbstractModelWrapperItem createEncryptedItemModel(final ResourceLocation modelPath, final ResourceLocation texturePath) {
      return new AbstractModelWrapperItem<T>() {
         public AdvancedModel<T> model = new AdvancedModel<T>(modelPath) {
            // $FF: synthetic field
            final <undefinedtype> this$0;

            {
               super(modelLoc);
               this.this$0 = this$0;
            }

            public ResourceLocation getTexture(T target) {
               return this.this$0.val$texturePath;
            }

            public boolean isEncrypted() {
               return true;
            }
         };

         public AdvancedModel<T> getModel(T target) {
            return this.model;
         }
      };
   }
}
