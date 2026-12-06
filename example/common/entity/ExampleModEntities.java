package org.astemir.example.common.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.EntityType.Builder;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.astemir.api.common.entity.EntityProperties;
import org.astemir.api.utils.RegisterUtils;

public class ExampleModEntities extends RegisterUtils {
   public static final DeferredRegister<EntityType<?>> ENTITIES;
   public static final RegistryObject<EntityType<EntityExampleMinotaur>> MINOTAUR;
   public static final RegistryObject<EntityType<EntityExampleSharkBoat>> SHARK_BOAT;

   static {
      ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, "skillsapi");
      MINOTAUR = register(ENTITIES, "skillsapi", "minotaur", new EntityProperties(EntityExampleMinotaur::new, MobCategory.AMBIENT, 1.0F, 2.0F, () -> Zombie.m_34328_().m_22265_()));
      SHARK_BOAT = ENTITIES.register("shark_boat", () -> Builder.m_20704_(EntityExampleSharkBoat::new, MobCategory.MISC).m_20699_(1.0F, 1.0F).m_20712_("shark_boat"));
   }
}
