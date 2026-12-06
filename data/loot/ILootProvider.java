package org.astemir.api.data.loot;

import java.util.HashSet;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public interface ILootProvider<T> {
   void addLoot();

   default Iterable<T> getKnown() {
      Iterable<T> types = new HashSet();

      for(RegistryObject<T> entry : this.getRegistry().getEntries()) {
         ((HashSet)types).add(entry.get());
      }

      return types;
   }

   DeferredRegister<T> getRegistry();
}
