package org.astemir.pussinboots.data;

import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.data.event.GatherDataEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import org.astemir.api.data.lang.DataLangDictionary;
import org.astemir.api.data.lang.SALangProvider;
import org.astemir.api.data.model.ItemModel;
import org.astemir.api.data.model.SAItemModelProvider;
import org.astemir.api.data.recipe.SARecipeProvider;
import org.astemir.api.data.sound.SASoundProvider;
import org.astemir.pussinboots.common.effects.PIBMobEffects;
import org.astemir.pussinboots.common.entity.PIBEntities;
import org.astemir.pussinboots.common.item.PIBItems;
import org.astemir.pussinboots.common.sounds.PIBSounds;

@EventBusSubscriber(
   bus = Bus.MOD
)
public class DataEvents {
   @SubscribeEvent
   public static void onDataGather(GatherDataEvent e) {
      registerSounds(e);
      registerItems(e);
      registerLang(e);
      registerRecipes(e);
   }

   public static void registerRecipes(GatherDataEvent e) {
      SARecipeProvider provider = new SARecipeProvider(e.getGenerator());
      provider.addRecipe(provider.shapeless((ItemLike)PIBItems.PUSS_HAT.get(), 1, new ItemLike[]{Items.f_42402_, Items.f_42454_, Items.f_42454_, Items.f_42454_, Items.f_42454_, Items.f_42498_}));
      provider.register(e.getGenerator());
   }

   public static void registerItems(GatherDataEvent e) {
      SAItemModelProvider provider = new SAItemModelProvider(e.getGenerator(), "pussinboots", e.getExistingFileHelper());
      provider.addModel(PIBItems.SPAWN_EGG_PUSS_IN_BOOTS, ItemModel.SPAWN_EGG);
      provider.addModel(PIBItems.SPAWN_EGG_DEATH, ItemModel.SPAWN_EGG);
      provider.addModel(PIBItems.SPAWN_EGG_SHREK, ItemModel.SPAWN_EGG);
      provider.addModel(PIBItems.SPAWN_EGG_DONKEY, ItemModel.SPAWN_EGG);
      provider.register(e.getGenerator());
   }

   public static void registerLang(GatherDataEvent e) {
      SALangProvider provider = new SALangProvider("pussinboots");
      DataLangDictionary ruRu = provider.addLang("ru_ru");
      ruRu.addEntityType(PIBEntities.DEATH, "Смерть");
      ruRu.addEntityType(PIBEntities.PUSS_IN_BOOTS, "Кот в сапогах");
      ruRu.addEffect(PIBMobEffects.PANIC_ATTACK, "Паническая атака");
      ruRu.addItem(PIBItems.SPAWN_EGG_PUSS_IN_BOOTS, "Яйцо призыва Кота в сапогах");
      ruRu.addItem(PIBItems.SPAWN_EGG_DEATH, "Яйцо призыва Смерти");
      ruRu.addItem(PIBItems.SPAWN_EGG_SHREK, "Яйцо призыва шрека");
      ruRu.addItem(PIBItems.SPAWN_EGG_DONKEY, "Яйцо призыва осла");
      ruRu.addItem(PIBItems.RAPIER, "Шпага");
      ruRu.addItem(PIBItems.SCYTHE, "Серп Смерти");
      ruRu.addItem(PIBItems.GUITAR, "Гитара");
      ruRu.addItem(PIBItems.PUSS_HAT, "Шляпа Кота");
      DataLangDictionary enUs = provider.addLang("en_us");
      enUs.addEntityType(PIBEntities.DEATH, "Death");
      enUs.addEntityType(PIBEntities.PUSS_IN_BOOTS, "Puss In Boots");
      enUs.addEffect(PIBMobEffects.PANIC_ATTACK, "Panic Attack");
      enUs.addItem(PIBItems.RAPIER, "Puss's Rapier");
      enUs.addItem(PIBItems.SCYTHE, "Death's Scythe");
      enUs.addItem(PIBItems.GUITAR, "Guitar");
      enUs.addItem(PIBItems.PUSS_HAT, "Puss's Hat");
      enUs.addItem(PIBItems.SPAWN_EGG_DEATH, "Death Spawn Egg");
      enUs.addItem(PIBItems.SPAWN_EGG_PUSS_IN_BOOTS, "Puss In Boots Spawn Egg");
      enUs.addItem(PIBItems.SPAWN_EGG_SHREK, "Shrek Spawn Egg");
      enUs.addItem(PIBItems.SPAWN_EGG_DONKEY, "Donkey Spawn Egg");
      provider.register(e.getGenerator());
   }

   public static void registerSounds(GatherDataEvent e) {
      SASoundProvider provider = new SASoundProvider(e.getGenerator(), "pussinboots", e.getExistingFileHelper());
      provider.addSound(PIBSounds.HEARTBEAT, provider.createDefinition(provider.sounds(new String[]{"misc/heartbeat_0", "misc/heartbeat_1"})));
      provider.addSound(PIBSounds.GUITAR, provider.createDefinition(provider.sounds(new String[]{"item/guitar"})));
      provider.register(e.getGenerator());
   }
}
