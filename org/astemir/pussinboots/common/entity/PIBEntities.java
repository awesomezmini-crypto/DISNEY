package org.astemir.pussinboots.common.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.EntityType.Builder;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.astemir.api.common.entity.EntityProperties;
import org.astemir.api.utils.RegisterUtils;

public class PIBEntities extends RegisterUtils {
   public static final DeferredRegister<EntityType<?>> ENTITIES;
   public static final RegistryObject<EntityType<EntityDeath>> DEATH;
   public static final RegistryObject<EntityType<EntityShrek>> SHREK;
   public static final RegistryObject<EntityType<EntityPussInBoots>> PUSS_IN_BOOTS;
   public static final RegistryObject<EntityType<EntityDonkey>> DONKEY;
   public static final RegistryObject<EntityType<EntityDeathFire>> DEATH_FIRE;

   static {
      ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, "pussinboots");
      DEATH = register(ENTITIES, "pussinboots", "death", new EntityProperties(EntityDeath::new, MobCategory.AMBIENT, 1.0F, 2.5F, () -> Monster.m_33035_().m_22268_(Attributes.f_22277_, (double)1000.0F).m_22268_(Attributes.f_22279_, (double)0.2F).m_22268_(Attributes.f_22281_, (double)40.0F).m_22268_(Attributes.f_22276_, (double)1024.0F).m_22268_(Attributes.f_22284_, (double)30.0F).m_22268_(Attributes.f_22278_, (double)1.0F).m_22265_()));
      SHREK = register(ENTITIES, "pussinboots", "shrek", new EntityProperties(EntityShrek::new, MobCategory.AMBIENT, 1.0F, 2.5F, () -> Monster.m_33035_().m_22268_(Attributes.f_22277_, (double)1000.0F).m_22268_(Attributes.f_22279_, (double)0.2F).m_22268_(Attributes.f_22281_, (double)100.0F).m_22268_(Attributes.f_22276_, (double)1024.0F).m_22268_(Attributes.f_22284_, (double)30.0F).m_22268_(Attributes.f_22278_, (double)1.0F).m_22265_()));
      PUSS_IN_BOOTS = register(ENTITIES, "pussinboots", "puss_in_boots", new EntityProperties(EntityPussInBoots::new, MobCategory.AMBIENT, 0.65F, 1.0F, () -> Monster.m_33035_().m_22268_(Attributes.f_22277_, (double)400.0F).m_22268_(Attributes.f_22279_, (double)0.5F).m_22268_(Attributes.f_22281_, (double)4.0F).m_22268_(Attributes.f_22276_, (double)1024.0F).m_22268_(Attributes.f_22284_, (double)2.0F).m_22265_()));
      DONKEY = register(ENTITIES, "pussinboots", "donkey", new EntityProperties(EntityDonkey::new, MobCategory.AMBIENT, 1.0F, 1.25F, () -> Monster.m_33035_().m_22268_(Attributes.f_22277_, (double)20.0F).m_22268_(Attributes.f_22279_, (double)0.5F).m_22268_(Attributes.f_22281_, (double)1.0F).m_22268_(Attributes.f_22276_, (double)200.0F).m_22265_()));
      DEATH_FIRE = ENTITIES.register("death_fire", () -> Builder.m_20704_(EntityDeathFire::new, MobCategory.MISC).m_20699_(1.0F, 2.0F).m_20712_("pussinboots:death_fire"));
   }
}
