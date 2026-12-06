package org.astemir.pussinboots.common.item;

import java.awt.Color;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.astemir.api.utils.ItemUtils;
import org.astemir.pussinboots.common.entity.PIBEntities;

public class PIBItems {
   public static DeferredRegister<Item> ITEMS;
   public static RegistryObject<Item> SPAWN_EGG_PUSS_IN_BOOTS;
   public static RegistryObject<Item> SPAWN_EGG_DEATH;
   public static RegistryObject<Item> SPAWN_EGG_DONKEY;
   public static RegistryObject<Item> SPAWN_EGG_SHREK;
   public static RegistryObject<Item> RAPIER;
   public static RegistryObject<Item> GUITAR;
   public static RegistryObject<Item> SCYTHE;
   public static RegistryObject<Item> PUSS_HAT;

   static {
      ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, "pussinboots");
      SPAWN_EGG_PUSS_IN_BOOTS = ITEMS.register("puss_in_boots_spawn_egg", () -> ItemUtils.spawnEgg(PIBEntities.PUSS_IN_BOOTS, new Color(255, 90, 30, 255), new Color(104, 38, 19, 255), (new Item.Properties()).m_41491_(CreativeModeTab.f_40753_)));
      SPAWN_EGG_DEATH = ITEMS.register("death_spawn_egg", () -> ItemUtils.spawnEgg(PIBEntities.DEATH, new Color(43, 40, 38, 255), new Color(23, 13, 13, 255), (new Item.Properties()).m_41491_(CreativeModeTab.f_40753_)));
      SPAWN_EGG_DONKEY = ITEMS.register("donkey_spawn_egg", () -> ItemUtils.spawnEgg(PIBEntities.DONKEY, new Color(101, 91, 89, 255), new Color(85, 82, 82, 255), (new Item.Properties()).m_41491_(CreativeModeTab.f_40753_)));
      SPAWN_EGG_SHREK = ITEMS.register("shrek_spawn_egg", () -> ItemUtils.spawnEgg(PIBEntities.SHREK, new Color(52, 88, 33, 255), new Color(105, 156, 80, 255), (new Item.Properties()).m_41491_(CreativeModeTab.f_40753_)));
      RAPIER = ITEMS.register("rapier", ItemRapier::new);
      GUITAR = ITEMS.register("guitar", ItemGuitar::new);
      SCYTHE = ITEMS.register("scythe", ItemScythe::new);
      PUSS_HAT = ITEMS.register("puss_hat", ItemPussHat::new);
   }
}
