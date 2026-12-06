import JSZip from 'jszip';

export interface ExportFileEntry {
  path: string;
  category: 'build' | 'github' | 'java' | 'resources';
  summary: string;
  content: string;
}

export interface MigrationNote {
  from: string;
  to: string;
  file: string;
  reason: string;
}

export const MIGRATION_NOTES: MigrationNote[] = [
  {
    from: 'Forge 43 / MC 1.19.2',
    to: 'Forge 47.2.0 / MC 1.20.1 (Java 17)',
    file: 'build.gradle, mods.toml',
    reason: 'Updated ForgeGradle 6, loaderVersion [47,), and pack_format 15.',
  },
  {
    from: 'Item.Properties().tab(CreativeModeTab)',
    to: 'BuildCreativeModeTabContentsEvent',
    file: 'PIBItems.java, PussInBootsMod.java',
    reason: 'Item.Properties#tab was removed in Minecraft 1.19.3+.',
  },
  {
    from: 'EquipmentSlot.HEAD',
    to: 'ArmorItem.Type.HELMET',
    file: 'ItemPussHat.java',
    reason: 'ArmorItem constructor changed to ArmorItem.Type in 1.19.4+.',
  },
  {
    from: 'DamageSource.LAVA & IndirectEntityDamageSource',
    to: 'level().damageSources().lava() & source.isIndirect()',
    file: 'EntityDeathFire.java, EntityDeath.java',
    reason: 'Static DamageSource constants were replaced by data-driven DamageSources in 1.19.4+.',
  },
  {
    from: 'entity.level & new BlockPos(Vec3)',
    to: 'entity.level() & BlockPos.containing(Vec3)',
    file: 'EntityDeath.java, EntityPussInBoots.java, TickEvents.java',
    reason: 'Entity#level became private and BlockPos(Vec3) was replaced in 1.20.',
  },
  {
    from: 'blockstate.getMaterial().blocksMotion()',
    to: 'blockstate.blocksMotion()',
    file: 'EntityDeath.java',
    reason: 'Material class was removed in Minecraft 1.20.',
  },
  {
    from: 'Vector3f.YP & GuiComponent.fill(PoseStack, ...)',
    to: 'Axis.YP (JOML) & GuiGraphics#fill(...)',
    file: 'ClientEvents.java',
    reason: 'Minecraft 1.20 migrated math to JOML and HUD rendering to GuiGraphics.',
  },
  {
    from: 'CatVariant.RED direct equality',
    to: 'BuiltInRegistries.CAT_VARIANT.get(CatVariant.RED)',
    file: 'MixinEntityCat.java',
    reason: 'CatVariant constants became ResourceKey<CatVariant> in 1.19.3+.',
  },
];

export const BINARY_ASSET_PATHS: Array<{ src: string; dest: string }> = [
  { src: '/mod-assets/sounds/item/guitar.ogg', dest: 'src/main/resources/assets/pussinboots/sounds/item/guitar.ogg' },
  { src: '/mod-assets/sounds/misc/heartbeat_0.ogg', dest: 'src/main/resources/assets/pussinboots/sounds/misc/heartbeat_0.ogg' },
  { src: '/mod-assets/sounds/misc/heartbeat_1.ogg', dest: 'src/main/resources/assets/pussinboots/sounds/misc/heartbeat_1.ogg' },
  { src: '/mod-assets/textures/entity/death/death.png', dest: 'src/main/resources/assets/pussinboots/textures/entity/death/death.png' },
  { src: '/mod-assets/textures/entity/death/death_hood.png', dest: 'src/main/resources/assets/pussinboots/textures/entity/death/death_hood.png' },
  { src: '/mod-assets/textures/entity/death/death_eyes.png', dest: 'src/main/resources/assets/pussinboots/textures/entity/death/death_eyes.png' },
  { src: '/mod-assets/textures/entity/death/death_eyes_blur.png', dest: 'src/main/resources/assets/pussinboots/textures/entity/death/death_eyes_blur.png' },
  { src: '/mod-assets/textures/entity/death/death_fire.png', dest: 'src/main/resources/assets/pussinboots/textures/entity/death/death_fire.png' },
  { src: '/mod-assets/textures/entity/donkey.png', dest: 'src/main/resources/assets/pussinboots/textures/entity/donkey.png' },
  { src: '/mod-assets/textures/entity/pussinboots/puss_in_boots.png', dest: 'src/main/resources/assets/pussinboots/textures/entity/pussinboots/puss_in_boots.png' },
  { src: '/mod-assets/textures/entity/pussinboots/puss_in_boots_2.png', dest: 'src/main/resources/assets/pussinboots/textures/entity/pussinboots/puss_in_boots_2.png' },
  { src: '/mod-assets/textures/entity/pussinboots/puss_eyes.png', dest: 'src/main/resources/assets/pussinboots/textures/entity/pussinboots/puss_eyes.png' },
  { src: '/mod-assets/textures/entity/shrek.png', dest: 'src/main/resources/assets/pussinboots/textures/entity/shrek.png' },
  { src: '/mod-assets/textures/entity/shrek_death.png', dest: 'src/main/resources/assets/pussinboots/textures/entity/shrek_death.png' },
  { src: '/mod-assets/textures/mob_effect/panic_attack.png', dest: 'src/main/resources/assets/pussinboots/textures/mob_effect/panic_attack.png' },
];

export function getForge1201Files(modVersion = '1.0.0', forgeVersion = '47.2.0'): ExportFileEntry[] {
  return [
    {
      path: '.github/workflows/build-jar.yml',
      category: 'github',
      summary: 'GitHub Actions workflow that compiles and uploads the playable 1.20.1 .jar automatically.',
      content: `name: Build Forge 1.20.1 Mod JAR

on:
  push:
    branches: [ main, master ]
    tags: [ 'v*' ]
  workflow_dispatch:

permissions:
  contents: write

jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - name: Checkout repository
        uses: actions/checkout@v4

      - name: Check SkillsAPI dependency JAR in libs/
        run: |
          if ! ls libs/*.jar 1> /dev/null 2>&1; then
            echo "::error::No SkillsAPI JAR found in libs/. Add your skillsapi 1.20.1 .jar file to the libs/ folder and re-run."
            exit 1
          fi
          ls -lh libs/*.jar

      - name: Set up Java 17 (Temurin)
        uses: actions/setup-java@v4
        with:
          java-version: '17'
          distribution: 'temurin'

      - name: Set up Gradle
        uses: gradle/actions/setup-gradle@v3
        with:
          gradle-version: '8.5'

      - name: Build and reobfuscate mod JAR
        run: gradle build --no-daemon

      - name: Upload compiled Mod JAR artifact
        uses: actions/upload-artifact@v4
        with:
          name: pussinboots-forge-1.20.1-jar
          path: |
            build/libs/*.jar
            !build/libs/*-sources.jar
            !build/libs/*-slim.jar

      - name: Attach JAR to GitHub Release (on tag push)
        if: startsWith(github.ref, 'refs/tags/v')
        uses: softprops/action-gh-release@v2
        with:
          files: build/libs/pussinboots-1.20.1-*.jar
`,
    },
    {
      path: 'README.md',
      category: 'build',
      summary: 'Setup guide for building the compiled .jar locally or via GitHub Actions.',
      content: `# Puss In Boots — Minecraft 1.20.1 Forge Port

Ported from Astemir's original **1.19.2 Forge** mod to **Minecraft 1.20.1 (Forge ${forgeVersion}, Java 17)**.

## How to Get the Playable \`.jar\` Directly on GitHub

1. Push the contents of this archive to your GitHub repository.
2. Put your **SkillsAPI 1.20.1 \`.jar\`** inside the \`libs/\` folder.
3. Copy your original encrypted model & animation files (\`*.geo.json\` and \`*.animation.json\`) from your original 1.19.2 repo into:
   - \`src/main/resources/assets/pussinboots/models/\`
   - \`src/main/resources/assets/pussinboots/animations/\`
4. Open the **Actions** tab on GitHub → click **Build Forge 1.20.1 Mod JAR** → download the **\`pussinboots-forge-1.20.1-jar\`** artifact (or push a tag like \`v1.0.0\` to publish a GitHub Release with the \`.jar\` attached).

## Building Locally (Java 17)

\`\`\`bash
# Requires JDK 17 and Gradle 8.5+
gradle build
\`\`\`

The finished reobfuscated mod file will be generated at:
\`build/libs/pussinboots-1.20.1-${modVersion}.jar\`
`,
    },
    {
      path: 'libs/PUT_SKILLSAPI_JAR_HERE.txt',
      category: 'build',
      summary: 'Drop your SkillsAPI 1.20.1 .jar file here before running Gradle or GitHub Actions.',
      content: `Place your skillsapi 1.20.1 Forge .jar file in this directory (e.g. skillsapi-1.20.1-1.3.jar).\nbuild.gradle automatically loads all *.jar files inside libs/ via fg.deobf(...).\n`,
    },
    {
      path: 'settings.gradle',
      category: 'build',
      summary: 'Gradle plugin management for MinecraftForge and SpongePowered Mixin repositories.',
      content: `pluginManagement {
    repositories {
        gradlePluginPortal()
        maven {
            name = 'MinecraftForge'
            url = 'https://maven.minecraftforge.net/'
        }
        maven {
            name = 'SpongePowered'
            url = 'https://repo.spongepowered.org/repository/maven-public/'
        }
    }
}

plugins {
    id 'org.gradle.toolchains.foojay-resolver-convention' version '0.7.0'
}

rootProject.name = 'pussinboots'
`,
    },
    {
      path: 'gradle.properties',
      category: 'build',
      summary: 'Minecraft 1.20.1, Forge, and mod metadata properties.',
      content: `org.gradle.jvmargs=-Xmx3G
org.gradle.daemon=false

minecraft_version=1.20.1
minecraft_version_range=[1.20.1,1.21)
forge_version=${forgeVersion}
forge_version_range=[47,)
loader_version_range=[47,)
mapping_channel=official
mapping_version=1.20.1

mod_id=pussinboots
mod_name=Puss In Boots
mod_license=All Rights Reserved
mod_version=${modVersion}
mod_group_id=org.astemir.pussinboots
mod_authors=Astemir
mod_description=Puss in Boots mod ported to Minecraft 1.20.1 Forge.
`,
    },
    {
      path: 'build.gradle',
      category: 'build',
      summary: 'ForgeGradle 6 + MixinGradle build script with automatic local libs/ SkillsAPI loading.',
      content: `plugins {
    id 'eclipse'
    id 'idea'
    id 'maven-publish'
    id 'net.minecraftforge.gradle' version '[6.0,6.2)'
    id 'org.spongepowered.mixin' version '0.7.+'
}

version = "\${minecraft_version}-\${mod_version}"
group = mod_group_id

base {
    archivesName = mod_id
}

java.toolchain.languageVersion = JavaLanguageVersion.of(17)

minecraft {
    mappings channel: mapping_channel, version: mapping_version
    copyIdeResources = true

    runs {
        configureEach {
            workingDirectory project.file('run')
            property 'forge.logging.markers', 'REGISTRIES'
            property 'forge.logging.console.level', 'debug'
            mods {
                "\${mod_id}" {
                    source sourceSets.main
                }
            }
        }

        client {
            property 'forge.enabledGameTestNamespaces', mod_id
        }

        server {
            property 'forge.enabledGameTestNamespaces', mod_id
            args '--nogui'
        }
    }
}

mixin {
    add sourceSets.main, "pussinboots.refmap.json"
    config "pussinboots.mixins.json"
}

repositories {
    flatDir {
        dirs 'libs'
    }
    maven { url = 'https://repo.spongepowered.org/repository/maven-public/' }
}

dependencies {
    minecraft "net.minecraftforge:forge:\${minecraft_version}-\${forge_version}"

    // Automatically loads your SkillsAPI 1.20.1 JAR placed inside libs/
    fileTree(dir: 'libs', include: '*.jar').each { File jar ->
        implementation fg.deobf(files(jar))
    }

    annotationProcessor 'org.spongepowered:mixin:0.8.5:processor'
}

tasks.named('processResources', ProcessResources).configure {
    var replaceProperties = [
            minecraft_version      : minecraft_version,
            minecraft_version_range: minecraft_version_range,
            forge_version          : forge_version,
            forge_version_range    : forge_version_range,
            loader_version_range   : loader_version_range,
            mod_id                 : mod_id,
            mod_name               : mod_name,
            mod_license            : mod_license,
            mod_version            : mod_version,
            mod_authors            : mod_authors,
            mod_description        : mod_description,
    ]
    inputs.properties replaceProperties

    filesMatching(['META-INF/mods.toml', 'pack.mcmeta']) {
        expand replaceProperties + [project: project]
    }
}

tasks.named('jar', Jar).configure {
    manifest {
        attributes([
                'Specification-Title'     : mod_id,
                'Specification-Vendor'    : mod_authors,
                'Specification-Version'   : '1',
                'Implementation-Title'    : project.name,
                'Implementation-Version'  : project.jar.archiveVersion,
                'Implementation-Vendor'   : mod_authors,
                'MixinConfigs'            : 'pussinboots.mixins.json'
        ])
    }
    finalizedBy 'reobfJar'
}

tasks.withType(JavaCompile).configureEach {
    options.encoding = 'UTF-8'
}
`,
    },
    {
      path: 'src/main/resources/META-INF/mods.toml',
      category: 'resources',
      summary: 'Forge 47+ / Minecraft 1.20.1 mod metadata manifest.',
      content: `modLoader="javafml"
loaderVersion="\${loader_version_range}"
license="\${mod_license}"

[[mods]]
modId="\${mod_id}"
version="\${mod_version}"
displayName="\${mod_name}"
authors="\${mod_authors}"
description='''\${mod_description}'''

[[dependencies.\${mod_id}]]
modId="forge"
mandatory=true
versionRange="\${forge_version_range}"
ordering="NONE"
side="BOTH"

[[dependencies.\${mod_id}]]
modId="minecraft"
mandatory=true
versionRange="\${minecraft_version_range}"
ordering="NONE"
side="BOTH"

[[dependencies.\${mod_id}]]
modId="skillsapi"
mandatory=true
versionRange="[1.3,)"
ordering="AFTER"
side="BOTH"
`,
    },
    {
      path: 'src/main/resources/pack.mcmeta',
      category: 'resources',
      summary: 'Updated pack_format 15 for Minecraft 1.20.1.',
      content: JSON.stringify(
        {
          pack: {
            description: 'pussinboots resources',
            pack_format: 15,
          },
        },
        null,
        2
      ),
    },
    {
      path: 'src/main/resources/pussinboots.mixins.json',
      category: 'resources',
      summary: 'Java 17 Mixin manifest registering MixinEntityCat.',
      content: JSON.stringify(
        {
          required: true,
          minVersion: '0.8',
          package: 'org.astemir.pussinboots.mixin',
          compatibilityLevel: 'JAVA_17',
          refmap: 'pussinboots.refmap.json',
          mixins: ['MixinEntityCat'],
          client: [],
          injectors: {
            defaultRequire: 1,
          },
        },
        null,
        2
      ),
    },
    {
      path: 'src/main/resources/assets/pussinboots/lang/en_us.json',
      category: 'resources',
      summary: 'English localization copied from original mod.',
      content: JSON.stringify(
        {
          'effect.pussinboots.panic_attack': 'Panic Attack',
          'entity.pussinboots.death': 'Death',
          'entity.pussinboots.puss_in_boots': 'Puss In Boots',
          'entity.pussinboots.shrek': 'Shrek',
          'entity.pussinboots.donkey': 'Donkey',
          'item.pussinboots.death_spawn_egg': 'Death Spawn Egg',
          'item.pussinboots.donkey_spawn_egg': 'Donkey Spawn Egg',
          'item.pussinboots.guitar': 'Guitar',
          'item.pussinboots.puss_hat': "Puss's Hat",
          'item.pussinboots.puss_in_boots_spawn_egg': 'Puss In Boots Spawn Egg',
          'item.pussinboots.rapier': "Puss's Rapier",
          'item.pussinboots.scythe': "Death's Scythe",
          'item.pussinboots.shrek_spawn_egg': 'Shrek Spawn Egg',
        },
        null,
        2
      ),
    },
    {
      path: 'src/main/resources/assets/pussinboots/lang/ru_ru.json',
      category: 'resources',
      summary: 'Russian localization copied from original mod.',
      content: JSON.stringify(
        {
          'effect.pussinboots.panic_attack': 'Паническая атака',
          'entity.pussinboots.death': 'Смерть',
          'entity.pussinboots.puss_in_boots': 'Кот в сапогах',
          'entity.pussinboots.shrek': 'Шрек',
          'entity.pussinboots.donkey': 'Осёл',
          'item.pussinboots.death_spawn_egg': 'Яйцо призыва Смерти',
          'item.pussinboots.donkey_spawn_egg': 'Яйцо призыва осла',
          'item.pussinboots.guitar': 'Гитара',
          'item.pussinboots.puss_hat': 'Шляпа Кота',
          'item.pussinboots.puss_in_boots_spawn_egg': 'Яйцо призыва Кота в сапогах',
          'item.pussinboots.rapier': 'Шпага',
          'item.pussinboots.scythe': 'Серп Смерти',
          'item.pussinboots.shrek_spawn_egg': 'Яйцо призыва шрека',
        },
        null,
        2
      ),
    },
    {
      path: 'src/main/resources/assets/pussinboots/sounds.json',
      category: 'resources',
      summary: 'Sound event definitions for guitar and heartbeat audio.',
      content: JSON.stringify(
        {
          'item.guitar': {
            sounds: ['pussinboots:item/guitar'],
          },
          'misc.heartbeat': {
            sounds: ['pussinboots:misc/heartbeat_0', 'pussinboots:misc/heartbeat_1'],
          },
        },
        null,
        2
      ),
    },
    {
      path: 'src/main/resources/data/pussinboots/recipes/puss_hat.json',
      category: 'resources',
      summary: 'Shapeless crafting recipe for Puss’s Hat (1.20.1 format with category).',
      content: JSON.stringify(
        {
          type: 'minecraft:crafting_shapeless',
          category: 'equipment',
          ingredients: [
            { item: 'minecraft:feather' },
            { item: 'minecraft:leather' },
            { item: 'minecraft:leather' },
            { item: 'minecraft:leather' },
            { item: 'minecraft:leather' },
            { item: 'minecraft:black_dye' },
          ],
          result: {
            item: 'pussinboots:puss_hat',
          },
        },
        null,
        2
      ),
    },
    {
      path: 'src/main/resources/assets/pussinboots/models/item/puss_in_boots_spawn_egg.json',
      category: 'resources',
      summary: 'Spawn egg item model.',
      content: JSON.stringify({ parent: 'minecraft:item/template_spawn_egg' }, null, 2),
    },
    {
      path: 'src/main/resources/assets/pussinboots/models/item/death_spawn_egg.json',
      category: 'resources',
      summary: 'Spawn egg item model.',
      content: JSON.stringify({ parent: 'minecraft:item/template_spawn_egg' }, null, 2),
    },
    {
      path: 'src/main/resources/assets/pussinboots/models/item/donkey_spawn_egg.json',
      category: 'resources',
      summary: 'Spawn egg item model.',
      content: JSON.stringify({ parent: 'minecraft:item/template_spawn_egg' }, null, 2),
    },
    {
      path: 'src/main/resources/assets/pussinboots/models/item/shrek_spawn_egg.json',
      category: 'resources',
      summary: 'Spawn egg item model.',
      content: JSON.stringify({ parent: 'minecraft:item/template_spawn_egg' }, null, 2),
    },
    {
      path: 'src/main/resources/assets/pussinboots/models/PUT_ORIGINAL_GEO_FILES_HERE.txt',
      category: 'resources',
      summary: 'Reminder to copy original encrypted .geo.json models from your repo.',
      content: `Copy your original .geo.json files from assets/pussinboots/models/ here:\n- armor/puss_hat.geo.json\n- entity/death.geo.json\n- entity/donkey.geo.json\n- entity/puss_in_boots.geo.json\n- entity/shrek.geo.json\n- entity/shrek_death.geo.json\n- item/guitar.geo.json, guitar.json\n- item/puss_hat.geo.json, puss_hat.json\n- item/rapier.geo.json, rapier.json\n- item/scythe.geo.json, scythe.json\n`,
    },
    {
      path: 'src/main/resources/assets/pussinboots/animations/entity/PUT_ORIGINAL_ANIMATIONS_HERE.txt',
      category: 'resources',
      summary: 'Reminder to copy original encrypted .animation.json files from your repo.',
      content: `Copy your original .animation.json files from assets/pussinboots/animations/entity/ here:\n- death.animation.json\n- donkey.animation.json\n- puss_in_boots.animation.json\n- shrek.animation.json\n- shrek_death.animation.json\n`,
    },
    {
      path: 'src/main/java/org/astemir/pussinboots/PussInBootsMod.java',
      category: 'java',
      summary: 'Main 1.20.1 @Mod entrypoint with BuildCreativeModeTabContentsEvent registration.',
      content: `package org.astemir.pussinboots;

import net.minecraft.world.item.CreativeModeTabs;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.astemir.pussinboots.common.effects.PIBMobEffects;
import org.astemir.pussinboots.common.entity.PIBEntities;
import org.astemir.pussinboots.common.events.TickEvents;
import org.astemir.pussinboots.common.item.PIBItems;
import org.astemir.pussinboots.common.sounds.PIBSounds;

@Mod(PussInBootsMod.MOD_ID)
public class PussInBootsMod {
    public static final String MOD_ID = "pussinboots";

    public PussInBootsMod() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();

        PIBSounds.SOUNDS.register(modBus);
        PIBMobEffects.MOB_EFFECTS.register(modBus);
        PIBEntities.ENTITIES.register(modBus);
        PIBItems.ITEMS.register(modBus);

        modBus.addListener(this::addCreative);
        MinecraftForge.EVENT_BUS.register(TickEvents.class);
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.COMBAT) {
            event.accept(PIBItems.RAPIER);
            event.accept(PIBItems.GUITAR);
            event.accept(PIBItems.SCYTHE);
            event.accept(PIBItems.PUSS_HAT);
        } else if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
            event.accept(PIBItems.SPAWN_EGG_PUSS_IN_BOOTS);
            event.accept(PIBItems.SPAWN_EGG_DEATH);
            event.accept(PIBItems.SPAWN_EGG_DONKEY);
            event.accept(PIBItems.SPAWN_EGG_SHREK);
        }
    }
}
`,
    },
    {
      path: 'src/main/java/org/astemir/pussinboots/common/sounds/PIBSounds.java',
      category: 'java',
      summary: 'SoundEvent DeferredRegister updated to SoundEvent.createVariableRangeEvent for 1.20.1.',
      content: `package org.astemir.pussinboots.common.sounds;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.astemir.pussinboots.PussInBootsMod;

public class PIBSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, PussInBootsMod.MOD_ID);

    public static final RegistryObject<SoundEvent> GUITAR = SOUNDS.register(
            "item.guitar",
            () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(PussInBootsMod.MOD_ID, "item.guitar"))
    );

    public static final RegistryObject<SoundEvent> HEARTBEAT = SOUNDS.register(
            "misc.heartbeat",
            () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(PussInBootsMod.MOD_ID, "misc.heartbeat"))
    );
}
`,
    },
    {
      path: 'src/main/java/org/astemir/pussinboots/common/effects/PIBMobEffects.java',
      category: 'java',
      summary: 'MobEffect DeferredRegister for panic_attack.',
      content: `package org.astemir.pussinboots.common.effects;

import net.minecraft.world.effect.MobEffect;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.astemir.pussinboots.PussInBootsMod;

public class PIBMobEffects {
    public static final DeferredRegister<MobEffect> MOB_EFFECTS =
            DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, PussInBootsMod.MOD_ID);

    public static final RegistryObject<MobEffect> PANIC_ATTACK =
            MOB_EFFECTS.register("panic_attack", MobEffectPanickAttack::new);
}
`,
    },
    {
      path: 'src/main/java/org/astemir/pussinboots/common/effects/MobEffectPanickAttack.java',
      category: 'java',
      summary: 'Panic Attack harmful mob effect (-10% total movement speed).',
      content: `package org.astemir.pussinboots.common.effects;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

public class MobEffectPanickAttack extends MobEffect {
    public MobEffectPanickAttack() {
        super(MobEffectCategory.HARMFUL, 0xDC2626);
        this.addAttributeModifier(
                Attributes.MOVEMENT_SPEED,
                "1107D55E-7CE8-4130-240E-414C1F160890",
                -0.1D,
                AttributeModifier.Operation.MULTIPLY_TOTAL
        );
    }
}
`,
    },
    {
      path: 'src/main/java/org/astemir/pussinboots/common/item/PIBItems.java',
      category: 'java',
      summary: '1.20.1 item registry using ForgeSpawnEggItem and without removed .tab() calls.',
      content: `package org.astemir.pussinboots.common.item;

import net.minecraft.world.item.Item;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.astemir.pussinboots.PussInBootsMod;
import org.astemir.pussinboots.common.entity.PIBEntities;

public class PIBItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, PussInBootsMod.MOD_ID);

    public static final RegistryObject<Item> SPAWN_EGG_PUSS_IN_BOOTS = ITEMS.register(
            "puss_in_boots_spawn_egg",
            () -> new ForgeSpawnEggItem(PIBEntities.PUSS_IN_BOOTS, 0xFF5A1E, 0x682613, new Item.Properties())
    );
    public static final RegistryObject<Item> SPAWN_EGG_DEATH = ITEMS.register(
            "death_spawn_egg",
            () -> new ForgeSpawnEggItem(PIBEntities.DEATH, 0x2B2826, 0x170D0D, new Item.Properties())
    );
    public static final RegistryObject<Item> SPAWN_EGG_DONKEY = ITEMS.register(
            "donkey_spawn_egg",
            () -> new ForgeSpawnEggItem(PIBEntities.DONKEY, 0x655B59, 0x555252, new Item.Properties())
    );
    public static final RegistryObject<Item> SPAWN_EGG_SHREK = ITEMS.register(
            "shrek_spawn_egg",
            () -> new ForgeSpawnEggItem(PIBEntities.SHREK, 0x345821, 0x699C50, new Item.Properties())
    );

    public static final RegistryObject<Item> RAPIER = ITEMS.register("rapier", ItemRapier::new);
    public static final RegistryObject<Item> GUITAR = ITEMS.register("guitar", ItemGuitar::new);
    public static final RegistryObject<Item> SCYTHE = ITEMS.register("scythe", ItemScythe::new);
    public static final RegistryObject<Item> PUSS_HAT = ITEMS.register("puss_hat", ItemPussHat::new);
}
`,
    },
    {
      path: 'src/main/java/org/astemir/pussinboots/common/item/ItemRapier.java',
      category: 'java',
      summary: 'Puss’s Rapier (Iron tier, +2 dmg, -1.0F speed, RARE).',
      content: `package org.astemir.pussinboots.common.item;

import java.util.function.Consumer;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import org.astemir.api.client.render.AdvancedRendererItem;
import org.astemir.api.common.animation.ISARendered;

public class ItemRapier extends SwordItem implements ISARendered {
    public ItemRapier() {
        super(Tiers.IRON, 2, -1.0F, new Item.Properties().rarity(Rarity.RARE));
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                return AdvancedRendererItem.INSTANCE;
            }
        });
    }
}
`,
    },
    {
      path: 'src/main/java/org/astemir/pussinboots/common/item/ItemGuitar.java',
      category: 'java',
      summary: 'Guitar weapon updated to use attacker.level() for sound playback.',
      content: `package org.astemir.pussinboots.common.item;

import java.util.function.Consumer;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import org.astemir.api.client.render.AdvancedRendererItem;
import org.astemir.api.common.animation.ISARendered;
import org.astemir.api.utils.RandomUtils;
import org.astemir.pussinboots.common.sounds.PIBSounds;

public class ItemGuitar extends SwordItem implements ISARendered {
    public ItemGuitar() {
        super(Tiers.WOOD, 4, -3.0F, new Item.Properties().rarity(Rarity.RARE));
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                return AdvancedRendererItem.INSTANCE;
            }
        });
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        attacker.level().playSound(
                null,
                target.blockPosition(),
                PIBSounds.GUITAR.get(),
                SoundSource.PLAYERS,
                1.0F,
                RandomUtils.randomFloat(0.9F, 1.2F)
        );
        return super.hurtEnemy(stack, target, attacker);
    }
}
`,
    },
    {
      path: 'src/main/java/org/astemir/pussinboots/common/item/ItemScythe.java',
      category: 'java',
      summary: 'Death’s Scythe (Iron tier, +15 dmg, -2.5F speed, EPIC).',
      content: `package org.astemir.pussinboots.common.item;

import java.util.function.Consumer;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import org.astemir.api.client.render.AdvancedRendererItem;
import org.astemir.api.common.animation.ISARendered;

public class ItemScythe extends SwordItem implements ISARendered {
    public ItemScythe() {
        super(Tiers.IRON, 15, -2.5F, new Item.Properties().rarity(Rarity.EPIC));
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                return AdvancedRendererItem.INSTANCE;
            }
        });
    }
}
`,
    },
    {
      path: 'src/main/java/org/astemir/pussinboots/common/item/ItemPussHat.java',
      category: 'java',
      summary: 'Puss’s Hat updated to ArmorItem.Type.HELMET for 1.20.1.',
      content: `package org.astemir.pussinboots.common.item;

import java.util.function.Consumer;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import org.astemir.api.client.ArmorModels;
import org.astemir.api.client.render.AdvancedRendererItem;
import org.astemir.api.client.wrapper.AbstractModelWrapperArmor;
import org.astemir.api.common.item.SAArmorItem;
import org.jetbrains.annotations.NotNull;

public class ItemPussHat extends SAArmorItem {
    public ItemPussHat() {
        super(ArmorMaterials.LEATHER, ArmorItem.Type.HELMET, new Item.Properties().rarity(Rarity.COMMON));
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                return AdvancedRendererItem.INSTANCE;
            }

            @Override
            public @NotNull HumanoidModel<?> getHumanoidArmorModel(LivingEntity livingEntity, ItemStack itemStack, EquipmentSlot equipmentSlot, HumanoidModel<?> original) {
                AbstractModelWrapperArmor wrapper = ArmorModels.getModel(itemStack.getItem());
                wrapper.setupAngles(livingEntity, itemStack.getItem(), itemStack, equipmentSlot, original);
                return wrapper;
            }

            @Override
            public @NotNull Model getGenericArmorModel(LivingEntity livingEntity, ItemStack itemStack, EquipmentSlot equipmentSlot, HumanoidModel<?> original) {
                AbstractModelWrapperArmor wrapper = ArmorModels.getModel(itemStack.getItem());
                wrapper.setupAngles(livingEntity, itemStack.getItem(), itemStack, equipmentSlot, original);
                return wrapper;
            }
        });
    }
}
`,
    },
    {
      path: 'src/main/java/org/astemir/pussinboots/common/entity/PIBEntities.java',
      category: 'java',
      summary: '1.20.1 entity type registry with original attributes.',
      content: `package org.astemir.pussinboots.common.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.astemir.api.common.entity.EntityProperties;
import org.astemir.api.utils.RegisterUtils;
import org.astemir.pussinboots.PussInBootsMod;

public class PIBEntities extends RegisterUtils {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, PussInBootsMod.MOD_ID);

    public static final RegistryObject<EntityType<EntityDeath>> DEATH = register(
            ENTITIES, PussInBootsMod.MOD_ID, "death",
            new EntityProperties<>(EntityDeath::new, MobCategory.AMBIENT, 1.0F, 2.5F, () ->
                    Monster.createMonsterAttributes()
                            .add(Attributes.FOLLOW_RANGE, 1000.0D)
                            .add(Attributes.MOVEMENT_SPEED, 0.2D)
                            .add(Attributes.ATTACK_DAMAGE, 40.0D)
                            .add(Attributes.MAX_HEALTH, 1024.0D)
                            .add(Attributes.ARMOR, 30.0D)
                            .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                            .build())
    );

    public static final RegistryObject<EntityType<EntityShrek>> SHREK = register(
            ENTITIES, PussInBootsMod.MOD_ID, "shrek",
            new EntityProperties<>(EntityShrek::new, MobCategory.AMBIENT, 1.0F, 2.5F, () ->
                    Monster.createMonsterAttributes()
                            .add(Attributes.FOLLOW_RANGE, 1000.0D)
                            .add(Attributes.MOVEMENT_SPEED, 0.2D)
                            .add(Attributes.ATTACK_DAMAGE, 100.0D)
                            .add(Attributes.MAX_HEALTH, 1024.0D)
                            .add(Attributes.ARMOR, 30.0D)
                            .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                            .build())
    );

    public static final RegistryObject<EntityType<EntityPussInBoots>> PUSS_IN_BOOTS = register(
            ENTITIES, PussInBootsMod.MOD_ID, "puss_in_boots",
            new EntityProperties<>(EntityPussInBoots::new, MobCategory.AMBIENT, 0.65F, 1.0F, () ->
                    Monster.createMonsterAttributes()
                            .add(Attributes.FOLLOW_RANGE, 400.0D)
                            .add(Attributes.MOVEMENT_SPEED, 0.5D)
                            .add(Attributes.ATTACK_DAMAGE, 4.0D)
                            .add(Attributes.MAX_HEALTH, 1024.0D)
                            .add(Attributes.ARMOR, 2.0D)
                            .build())
    );

    public static final RegistryObject<EntityType<EntityDonkey>> DONKEY = register(
            ENTITIES, PussInBootsMod.MOD_ID, "donkey",
            new EntityProperties<>(EntityDonkey::new, MobCategory.AMBIENT, 1.0F, 1.25F, () ->
                    Monster.createMonsterAttributes()
                            .add(Attributes.FOLLOW_RANGE, 20.0D)
                            .add(Attributes.MOVEMENT_SPEED, 0.5D)
                            .add(Attributes.ATTACK_DAMAGE, 1.0D)
                            .add(Attributes.MAX_HEALTH, 200.0D)
                            .build())
    );

    public static final RegistryObject<EntityType<EntityDeathFire>> DEATH_FIRE = ENTITIES.register(
            "death_fire",
            () -> EntityType.Builder.of(EntityDeathFire::new, MobCategory.MISC)
                    .sized(1.0F, 2.0F)
                    .build("pussinboots:death_fire")
    );
}
`,
    },
    {
      path: 'src/main/java/org/astemir/pussinboots/common/entity/EntityDeathFire.java',
      category: 'java',
      summary: 'Updated to level().damageSources().lava() and Packet<ClientGamePacketListener>.',
      content: `package org.astemir.pussinboots.common.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.NetworkHooks;
import org.astemir.api.utils.EntityUtils;

public class EntityDeathFire extends Entity {
    public EntityDeathFire(EntityType<EntityDeathFire> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    protected void defineSynchedData() {}

    @Override
    protected void readAdditionalSaveData(CompoundTag compound) {}

    @Override
    protected void addAdditionalSaveData(CompoundTag compound) {}

    @Override
    public void tick() {
        super.tick();
        for (LivingEntity entity : EntityUtils.getEntities(
                LivingEntity.class, this.level(), this.blockPosition(), 1.5F, e -> !(e instanceof EntityDeath))) {
            entity.hurt(this.level().damageSources().lava(), 5.0F);
            entity.setSecondsOnFire(10);
        }
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
`,
    },
    {
      path: 'src/main/java/org/astemir/pussinboots/common/entity/EntityDeath.java',
      category: 'java',
      summary: 'Ported Death boss (DamageTaken phases, Fire Ring, blocksMotion(), source.isIndirect()).',
      content: `package org.astemir.pussinboots.common.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.event.entity.EntityTeleportEvent;
import org.astemir.api.common.animation.Animation;
import org.astemir.api.common.animation.AnimationFactory;
import org.astemir.api.common.animation.AnimationList;
import org.astemir.api.common.entity.EntityData;
import org.astemir.api.common.entity.SAEntityCreature;
import org.astemir.api.common.state.Action;
import org.astemir.api.common.state.ActionController;
import org.astemir.api.network.PacketArgument;
import org.astemir.api.utils.EntityUtils;
import org.astemir.api.utils.RandomUtils;
import org.astemir.pussinboots.common.item.PIBItems;

public class EntityDeath extends SAEntityCreature {
    public static final Animation ANIMATION_IDLE1 = new Animation("animation.model.idle1", 3.12F).loop().layer(0).smoothness(4.0F);
    public static final Animation ANIMATION_IDLE2 = new Animation("animation.model.idle2", 3.12F).loop().layer(0).smoothness(4.0F);
    public static final Animation ANIMATION_WALK1 = new Animation("animation.model.walk1", 2.08F).loop().layer(0).smoothness(4.0F);
    public static final Animation ANIMATION_WALK2 = new Animation("animation.model.walk2", 2.08F).loop().layer(0).smoothness(4.0F);
    public static final Animation ANIMATION_RUN1 = new Animation("animation.model.run1", 0.64F).loop().layer(0).smoothness(2.0F);
    public static final Animation ANIMATION_RUN2 = new Animation("animation.model.run2", 0.64F).loop().layer(0).smoothness(2.0F);
    public static final Animation ANIMATION_SCYTHE = new Animation("animation.model.scythe", 1.68F).layer(0).smoothness(1.0F);
    public static final Animation ANIMATION_TWIST_WALK = new Animation("animation.model.twist", 3.12F).loop().layer(0).smoothness(4.0F);
    public static final Animation ANIMATION_WHISTLE = new Animation("animation.model.whistle", 4.16F).loop().layer(0).smoothness(2.0F);
    public static final Animation ANIMATION_ATTACK1 = new Animation("animation.model.attack1", 0.84F).layer(1).priority(1).smoothness(1.0F);
    public static final Animation ANIMATION_ATTACK2 = new Animation("animation.model.attack2", 0.76F).layer(1).priority(1).smoothness(1.0F);
    public static final Animation ANIMATION_ATTACK3 = new Animation("animation.model.attack3", 0.84F).layer(1).priority(1).smoothness(1.0F);
    public static final Animation ANIMATION_ATTACK4 = new Animation("animation.model.attack4", 1.2F).layer(1).priority(1).smoothness(1.0F);
    public static final Animation ANIMATION_FIRE = new Animation("animation.model.fire", 1.4F).layer(2).priority(2).smoothness(1.0F);
    public static final Animation ANIMATION_PLATE = new Animation("animation.model.plate", 0.28F).layer(0).loop(Animation.Loop.HOLD_ON_LAST_FRAME).smoothness(1.0F);

    public static final EntityData<Boolean> DOUBLE_SCYTHE = new EntityData<>(EntityDeath.class, "IsDoubleScythe", EntityDataSerializers.BOOLEAN, false);
    public static final EntityData<Boolean> SUMMONED_FIRE = new EntityData<>(EntityDeath.class, "IsSummonedFire", EntityDataSerializers.BOOLEAN, false);
    public static final EntityData<Boolean> HOODED = new EntityData<>(EntityDeath.class, "IsHooded", EntityDataSerializers.BOOLEAN, true);
    public static final EntityData<Float> DAMAGE_TAKEN = new EntityData<>(EntityDeath.class, "DamageTaken", EntityDataSerializers.FLOAT, 0.0F);

    public static final Action ACTION_SCYTHE = new Action(0, "scythe", ANIMATION_SCYTHE);
    public static final Action ACTION_VANISH = new Action(1, "vanish", 20);
    public static final Action ACTION_WHISTLE = new Action(0, "whistle", -1);
    public static final Action ACTION_TWIST = new Action(1, "twist", -1);
    public static final Action ACTION_RUN = new Action(2, "run", -1);

    public final AnimationFactory animationFactory;
    public final ActionController actionController;
    public final ActionController moveController;

    public EntityDeath(EntityType<? extends SAEntityCreature> type, Level level) {
        super(PIBEntities.DEATH.get(), level);
        this.animationFactory = new AnimationFactory(this, new AnimationList(
                ANIMATION_IDLE1, ANIMATION_PLATE, ANIMATION_IDLE2, ANIMATION_WALK1, ANIMATION_WALK2,
                ANIMATION_RUN1, ANIMATION_RUN2, ANIMATION_SCYTHE, ANIMATION_TWIST_WALK, ANIMATION_WHISTLE,
                ANIMATION_ATTACK1, ANIMATION_ATTACK2, ANIMATION_ATTACK3, ANIMATION_ATTACK4, ANIMATION_FIRE
        ));
        this.actionController = new ActionController(this, "actionController", ACTION_SCYTHE, ACTION_VANISH);
        this.moveController = new ActionController(this, "moveController", ACTION_WHISTLE, ACTION_TWIST, ACTION_RUN);
        this.moveControl = new MoveControl(this) {
            @Override
            public void setWantedPosition(double x, double y, double z, double speed) {
                if (!EntityDeath.this.animationFactory.isPlaying(ANIMATION_FIRE)
                        && !EntityDeath.this.actionController.is(ACTION_SCYTHE, ACTION_VANISH)
                        && !EntityDeath.this.moveController.is(ACTION_WHISTLE)) {
                    super.setWantedPosition(x, y, z, speed);
                }
            }
        };
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.0D, true) {
            @Override
            public void tick() {
                LivingEntity target = EntityDeath.this.getTarget();
                if (target != null && EntityDeath.this.distanceTo(target) > 10.0F) {
                    EntityDeath.this.moveController.playAction(ACTION_RUN);
                    this.mob.getNavigation().setSpeedModifier(2.0D);
                } else if (EntityDeath.this.moveController.is(ACTION_RUN)) {
                    EntityDeath.this.moveController.setNoState();
                    this.mob.getNavigation().setSpeedModifier(0.8D);
                }
                super.tick();
            }
        });
        this.goalSelector.addGoal(3, new WaterAvoidingRandomStrollGoal(this, 0.6D));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 6.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, LivingEntity.class, false));
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        DOUBLE_SCYTHE.register(this);
        HOODED.register(this);
        DAMAGE_TAKEN.register(this);
        SUMMONED_FIRE.register(this);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        DOUBLE_SCYTHE.load(this, tag);
        HOODED.load(this, tag);
        DAMAGE_TAKEN.load(this, tag);
        SUMMONED_FIRE.load(this, tag);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        DOUBLE_SCYTHE.save(this, tag);
        HOODED.save(this, tag);
        DAMAGE_TAKEN.save(this, tag);
        SUMMONED_FIRE.save(this, tag);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        boolean doubleScythe = Boolean.TRUE.equals(DOUBLE_SCYTHE.get(this));
        if (this.moveController.is(ACTION_WHISTLE)) {
            this.animationFactory.play(ANIMATION_WHISTLE);
        } else if (!this.actionController.is(ACTION_SCYTHE) && !this.animationFactory.isPlaying(ANIMATION_FIRE)) {
            if (EntityUtils.isMoving(this, -0.1F, 0.1F)) {
                if (doubleScythe) {
                    this.animationFactory.play(this.moveController.is(ACTION_RUN) ? ANIMATION_RUN2 : ANIMATION_WALK2);
                } else {
                    this.animationFactory.play(this.moveController.is(ACTION_RUN) ? ANIMATION_RUN1 : ANIMATION_WALK1);
                }
            } else {
                this.animationFactory.play(doubleScythe ? ANIMATION_IDLE2 : ANIMATION_IDLE1);
            }
        }
    }

    @Override
    public boolean doHurtTarget(Entity entity) {
        if (!this.animationFactory.isPlaying(ANIMATION_ATTACK1, ANIMATION_ATTACK2, ANIMATION_ATTACK3)) {
            if (Boolean.TRUE.equals(DOUBLE_SCYTHE.get(this))) {
                this.animationFactory.play(ANIMATION_ATTACK3);
            } else {
                this.animationFactory.play(RandomUtils.doWithChance(50.0F) ? ANIMATION_ATTACK1 : ANIMATION_ATTACK2);
            }
        }
        return false;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (RandomUtils.doWithChance(10.0F) || source.getEntity() == null) {
            return false;
        }
        float damage = DAMAGE_TAKEN.get(this) + amount;
        DAMAGE_TAKEN.set(this, damage);

        if (damage >= 150.0F && !Boolean.TRUE.equals(DOUBLE_SCYTHE.get(this))) {
            this.actionController.playAction(ACTION_SCYTHE);
            DOUBLE_SCYTHE.set(this, true);
        } else if (damage >= 300.0F && !Boolean.TRUE.equals(SUMMONED_FIRE.get(this))) {
            this.animationFactory.play(ANIMATION_FIRE);
            SUMMONED_FIRE.set(this, true);
        }
        if (damage >= 600.0F) {
            this.actionController.playAction(ACTION_VANISH);
        }

        this.heal(amount);
        if (this.isInvulnerableTo(source)) {
            return false;
        }
        if (source.isIndirect()) {
            for (int i = 0; i < 128; i++) {
                if (this.teleportRandomly()) return true;
            }
            return false;
        }
        return super.hurt(source, amount);
    }

    protected boolean teleportRandomly() {
        this.playClientEvent(0);
        if (!this.level().isClientSide() && this.isAlive()) {
            double x = this.getX() + (this.random.nextDouble() - 0.5D) * 32.0D;
            double y = this.getY() + (this.random.nextInt(32) - 16);
            double z = this.getZ() + (this.random.nextDouble() - 0.5D) * 32.0D;
            BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(x, y, z);
            while (pos.getY() > this.level().getMinBuildHeight() && !this.level().getBlockState(pos).blocksMotion()) {
                pos.move(Direction.DOWN);
            }
            BlockState state = this.level().getBlockState(pos);
            if (state.blocksMotion() && !state.getFluidState().is(FluidTags.WATER)) {
                EntityTeleportEvent.EnderEntity event = ForgeEventFactory.onEnderTeleport(this, x, y, z);
                if (event.isCanceled()) return false;
                Vec3 prev = this.position();
                if (this.randomTeleport(event.getTargetX(), event.getTargetY(), event.getTargetZ(), false)) {
                    this.level().gameEvent(GameEvent.TELEPORT, prev, GameEvent.Context.of(this));
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public void onActionEnd(ActionController controller, Action state) {
        if (state == ACTION_VANISH) {
            this.spawnAtLocation(PIBItems.SCYTHE.get());
            this.spawnAtLocation(PIBItems.SCYTHE.get());
            for (EntityDeathFire fire : EntityUtils.getEntities(EntityDeathFire.class, this.level(), this.blockPosition(), 60.0F)) {
                fire.discard();
            }
            this.discard();
        }
    }

    @Override
    public void onActionTick(ActionController controller, Action state, int ticks) {
        if (state == ACTION_VANISH) {
            this.playClientEvent(0);
        }
    }

    @Override
    public void onAnimationTick(Animation animation, int tick) {
        if (animation == ANIMATION_ATTACK1 && (tick == 3 || tick == 10)) {
            if (this.getTarget() != null) EntityUtils.damageEntity(this, this.getTarget(), 1.0F, true);
            this.level().playSound(null, BlockPos.containing(this.position()), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 0.5F, RandomUtils.randomFloat(1.9F, 2.0F));
        }
        if ((animation == ANIMATION_ATTACK2 || animation == ANIMATION_ATTACK3) && tick == 8) {
            if (this.getTarget() != null) EntityUtils.damageEntity(this, this.getTarget(), 1.0F, true);
            this.level().playSound(null, BlockPos.containing(this.position()), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 0.5F, RandomUtils.randomFloat(1.9F, 2.0F));
        }
        if (animation == ANIMATION_FIRE && tick == 18) {
            float radius = 20.0F;
            this.level().playSound(null, BlockPos.containing(this.position()), SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 0.5F, 0.5F);
            for (double a = 0.0D; a < Math.PI * 2.0D; a += Math.PI / 40.0D) {
                EntityDeathFire fire = PIBEntities.DEATH_FIRE.get().create(this.level());
                if (fire != null) {
                    fire.setPos(
                            this.getX() + Math.cos(a) * radius + RandomUtils.randomFloat(-1.0F, 2.0F),
                            this.getY() + RandomUtils.randomFloat(0.0F, 2.0F),
                            this.getZ() + Math.sin(a) * radius + RandomUtils.randomFloat(-1.0F, 2.0F)
                    );
                    this.level().addFreshEntity(fire);
                }
            }
        }
    }

    @Override
    public void onHandleClientEvent(int event, PacketArgument[] arguments) {
        if (event == 0) {
            for (int i = 0; i < 100; i++) {
                this.level().addParticle(ParticleTypes.SMOKE,
                        this.getX() + RandomUtils.randomFloat(-0.5F, 0.5F),
                        this.getY() + RandomUtils.randomFloat(0.0F, 2.5F),
                        this.getZ() + RandomUtils.randomFloat(-0.5F, 0.5F),
                        0.0D, 0.0D, 0.0D);
            }
        }
    }

    @Override public void onActionBegin(ActionController controller, Action state) {}
    @Override public void onAnimationStart(Animation animation) {}
    @Override public void onAnimationEnd(Animation animation) {}
    @Override public void onHandleServerEvent(int event, PacketArgument[] arguments) {}
    @Override public AnimationFactory getAnimationFactory() { return this.animationFactory; }
}
`,
    },
    {
      path: 'src/main/java/org/astemir/pussinboots/common/entity/EntityPussInBoots.java',
      category: 'java',
      summary: 'Ported Puss In Boots entity (75% dodge, rapier draw pose, strafing, fixed EntityData owner).',
      content: `package org.astemir.pussinboots.common.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.astemir.api.common.animation.Animation;
import org.astemir.api.common.animation.AnimationFactory;
import org.astemir.api.common.animation.AnimationList;
import org.astemir.api.common.entity.EntityData;
import org.astemir.api.common.entity.SAEntityCreature;
import org.astemir.api.common.state.Action;
import org.astemir.api.common.state.ActionController;
import org.astemir.api.network.PacketArgument;
import org.astemir.api.utils.EntityUtils;
import org.astemir.api.utils.MathUtils;
import org.astemir.api.utils.RandomUtils;
import org.astemir.pussinboots.common.item.PIBItems;
import org.jetbrains.annotations.Nullable;

public class EntityPussInBoots extends SAEntityCreature {
    public static final EntityData<Boolean> HAS_WEAPON =
            new EntityData<>(EntityPussInBoots.class, "HasWeapon", EntityDataSerializers.BOOLEAN, false);

    public static final Animation ANIMATION_IDLE1 = new Animation("animation.model.idle1", 2.08F).layer(0).loop().smoothness(2.0F);
    public static final Animation ANIMATION_IDLE2 = new Animation("animation.model.idle2", 2.08F).layer(0).loop().smoothness(2.0F);
    public static final Animation ANIMATION_WALK1 = new Animation("animation.model.walk", 1.12F).layer(0).loop().smoothness(2.0F);
    public static final Animation ANIMATION_WALK2 = new Animation("animation.model.walk2", 1.12F).layer(0).loop().smoothness(2.0F);
    public static final Animation ANIMATION_RUN = new Animation("animation.model.run", 0.52F).layer(0).loop().smoothness(2.0F);
    public static final Animation ANIMATION_ATTACK1 = new Animation("animation.model.attack1", 0.6F).layer(1).priority(1).smoothness(1.0F);
    public static final Animation ANIMATION_ATTACK2 = new Animation("animation.model.attack2", 0.6F).layer(1).priority(1).smoothness(1.0F);
    public static final Animation ANIMATION_POSE = new Animation("animation.model.pose", 1.0F).layer(1).priority(1).loop(Animation.Loop.FALSE).smoothness(1.0F);
    public static final Animation ANIMATION_DANCE = new Animation("animation.model.dance", 0.52F).layer(0).loop().smoothness(1.0F);
    public static final Animation ANIMATION_EYES = new Animation("animation.model.eyes", 2.6F).layer(0).loop().smoothness(1.0F);

    public static final Action ACTION_RUN = new Action(0, "run", -1);
    public final AnimationFactory animationFactory;
    public final ActionController moveController;

    public EntityPussInBoots(EntityType<? extends SAEntityCreature> type, Level level) {
        super(PIBEntities.PUSS_IN_BOOTS.get(), level);
        this.animationFactory = new AnimationFactory(this, new AnimationList(
                ANIMATION_IDLE1, ANIMATION_IDLE2, ANIMATION_WALK1, ANIMATION_WALK2,
                ANIMATION_RUN, ANIMATION_ATTACK1, ANIMATION_ATTACK2, ANIMATION_POSE,
                ANIMATION_DANCE, ANIMATION_EYES
        ));
        this.moveController = new ActionController(this, "moveController", ACTION_RUN);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return RandomUtils.doWithChance(25.0F) && super.hurt(source, amount);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 0.6D, true) {
            @Override
            public void start() {
                if (!Boolean.TRUE.equals(HAS_WEAPON.get(EntityPussInBoots.this))) {
                    EntityPussInBoots.this.animationFactory.play(ANIMATION_POSE);
                }
                EntityPussInBoots.this.moveController.playAction(ACTION_RUN);
                super.start();
            }

            @Override
            public void stop() {
                EntityPussInBoots.this.moveController.setNoState();
                super.stop();
            }

            @Override
            public void tick() {
                LivingEntity target = EntityPussInBoots.this.getTarget();
                if (target != null && EntityPussInBoots.this.distanceToSqr(target) < 6.0D
                        && EntityPussInBoots.this.getHealth() / EntityPussInBoots.this.getMaxHealth() < 0.5F) {
                    EntityPussInBoots.this.move(MoverType.SELF, new Vec3(
                            MathUtils.cos(EntityPussInBoots.this.tickCount / 4.0F) / 4.0F,
                            0.0D,
                            MathUtils.sin(EntityPussInBoots.this.tickCount / 4.0F) / 4.0F
                    ));
                }
                super.tick();
            }

            @Override
            protected int getAttackInterval() {
                return 5;
            }
        });
        this.goalSelector.addGoal(3, new WaterAvoidingRandomStrollGoal(this, 0.6D));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 6.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Monster.class, false));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, EntityDeath.class, false));
        this.targetSelector.addGoal(3, new HurtByTargetGoal(this));
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        HAS_WEAPON.register(this);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        HAS_WEAPON.save(this, tag);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        HAS_WEAPON.load(this, tag);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        boolean armed = Boolean.TRUE.equals(HAS_WEAPON.get(this));
        if (EntityUtils.isMoving(this, -0.1F, 0.1F)) {
            this.animationFactory.play(this.moveController.is(ACTION_RUN) ? ANIMATION_RUN : (armed ? ANIMATION_WALK2 : ANIMATION_WALK1));
        } else {
            this.animationFactory.play(armed ? ANIMATION_IDLE2 : ANIMATION_IDLE1);
        }
    }

    @Override
    public boolean doHurtTarget(Entity entity) {
        if (!this.animationFactory.isPlaying(ANIMATION_ATTACK1, ANIMATION_ATTACK2)) {
            this.animationFactory.play(RandomUtils.doWithChance(50.0F) ? ANIMATION_ATTACK1 : ANIMATION_ATTACK2);
        }
        return false;
    }

    @Override
    public void onAnimationTick(Animation animation, int tick) {
        if ((animation == ANIMATION_ATTACK1 || animation == ANIMATION_ATTACK2) && tick == 6) {
            if (this.getTarget() != null) EntityUtils.damageEntity(this, this.getTarget(), 1.0F, true);
            this.level().playSound(null, BlockPos.containing(this.position()), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 0.5F, RandomUtils.randomFloat(1.9F, 2.0F));
        }
    }

    @Override
    public void onAnimationEnd(Animation animation) {
        if (animation == ANIMATION_POSE) {
            HAS_WEAPON.set(this, true);
        }
    }

    @Override
    protected void dropCustomDeathLoot(DamageSource source, int looting, boolean recentlyHit) {
        super.dropCustomDeathLoot(source, looting, recentlyHit);
        this.spawnAtLocation(PIBItems.RAPIER.get());
    }

    @Override protected @Nullable SoundEvent getAmbientSound() { return SoundEvents.CAT_AMBIENT; }
    @Override protected @Nullable SoundEvent getHurtSound(DamageSource source) { return SoundEvents.CAT_HURT; }
    @Override protected @Nullable SoundEvent getDeathSound() { return SoundEvents.CAT_DEATH; }
    @Override public void onActionBegin(ActionController controller, Action state) {}
    @Override public void onActionEnd(ActionController controller, Action state) {}
    @Override public void onActionTick(ActionController controller, Action state, int ticks) {}
    @Override public void onAnimationStart(Animation animation) {}
    @Override public void onHandleClientEvent(int event, PacketArgument[] arguments) {}
    @Override public void onHandleServerEvent(int event, PacketArgument[] arguments) {}
    @Override public AnimationFactory getAnimationFactory() { return this.animationFactory; }
}
`,
    },
    {
      path: 'src/main/java/org/astemir/pussinboots/common/entity/EntityShrek.java',
      category: 'java',
      summary: 'Ported Shrek entity (entity damage immunity & instant Death choke counter).',
      content: `package org.astemir.pussinboots.common.entity;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.astemir.api.common.animation.Animation;
import org.astemir.api.common.animation.AnimationFactory;
import org.astemir.api.common.animation.AnimationList;
import org.astemir.api.common.entity.SAEntityCreature;
import org.astemir.api.common.state.Action;
import org.astemir.api.common.state.ActionController;
import org.astemir.api.network.PacketArgument;
import org.astemir.api.utils.EntityUtils;

public class EntityShrek extends SAEntityCreature {
    public static final Animation ANIMATION_IDLE = new Animation("animation.model.idle", 2.08F).layer(0).loop().smoothness(1.0F);
    public static final Animation ANIMATION_WALK = new Animation("animation.model.walk", 1.56F).layer(0).loop().smoothness(1.0F);
    public static final Animation ANIMATION_CHOKE = new Animation("animation.model.choke", 5.2F).layer(0).smoothness(1.0F);
    public final AnimationFactory animationFactory;

    public EntityShrek(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.animationFactory = new AnimationFactory(this, new AnimationList(ANIMATION_IDLE, ANIMATION_WALK, ANIMATION_CHOKE));
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(3, new WaterAvoidingRandomStrollGoal(this, 0.6D));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 6.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!this.animationFactory.isPlaying(ANIMATION_CHOKE)) {
            EntityDeath death = EntityUtils.getEntity(EntityDeath.class, this.level(), this.blockPosition(), 1.0F);
            if (death != null) {
                this.animationFactory.play(ANIMATION_CHOKE);
                death.discard();
            } else {
                this.animationFactory.play(EntityUtils.isMoving(this, -0.1F, 0.1F) ? ANIMATION_WALK : ANIMATION_IDLE);
            }
        } else {
            this.getNavigation().stop();
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return source.getEntity() == null && super.hurt(source, amount);
    }

    @Override public void onAnimationTick(Animation animation, int tick) {}
    @Override public void onAnimationEnd(Animation animation) {}
    @Override public void onAnimationStart(Animation animation) {}
    @Override public void onHandleServerEvent(int event, PacketArgument[] arguments) {}
    @Override public void onHandleClientEvent(int event, PacketArgument[] arguments) {}
    @Override public void onActionBegin(ActionController controller, Action state) {}
    @Override public void onActionEnd(ActionController controller, Action state) {}
    @Override public void onActionTick(ActionController controller, Action state, int ticks) {}
    @Override public AnimationFactory getAnimationFactory() { return this.animationFactory; }
}
`,
    },
    {
      path: 'src/main/java/org/astemir/pussinboots/common/entity/EntityDonkey.java',
      category: 'java',
      summary: 'Ported Donkey entity (idle/sit 50-tick cycle).',
      content: `package org.astemir.pussinboots.common.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.astemir.api.common.animation.Animation;
import org.astemir.api.common.animation.AnimationFactory;
import org.astemir.api.common.animation.AnimationList;
import org.astemir.api.common.entity.SAEntityCreature;
import org.astemir.api.common.state.Action;
import org.astemir.api.common.state.ActionController;
import org.astemir.api.network.PacketArgument;
import org.astemir.api.utils.EntityUtils;

public class EntityDonkey extends SAEntityCreature {
    public static final Animation ANIMATION_IDLE = new Animation("animation.model.idle", 2.08F).loop().layer(0).smoothness(2.0F);
    public static final Animation ANIMATION_WALK = new Animation("animation.model.walk", 1.52F).loop().layer(0).smoothness(2.0F);
    public static final Animation ANIMATION_SIT = new Animation("animation.model.sit", 1.04F).loop(Animation.Loop.HOLD_ON_LAST_FRAME).smoothness(1.0F);
    public final AnimationFactory animationFactory;

    public EntityDonkey(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.animationFactory = new AnimationFactory(this, new AnimationList(ANIMATION_IDLE, ANIMATION_WALK, ANIMATION_SIT));
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(3, new WaterAvoidingRandomStrollGoal(this, 0.6D));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 6.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (EntityUtils.isMoving(this, -0.1F, 0.1F)) {
            this.animationFactory.play(ANIMATION_WALK);
        } else if (this.tickCount % 100 > 50) {
            this.animationFactory.stop(ANIMATION_SIT);
            this.animationFactory.play(ANIMATION_IDLE);
        } else {
            this.animationFactory.play(ANIMATION_SIT);
        }
    }

    @Override public void onAnimationTick(Animation animation, int tick) {}
    @Override public void onAnimationEnd(Animation animation) {}
    @Override public void onAnimationStart(Animation animation) {}
    @Override public void onHandleServerEvent(int event, PacketArgument[] arguments) {}
    @Override public void onHandleClientEvent(int event, PacketArgument[] arguments) {}
    @Override public void onActionBegin(ActionController controller, Action state) {}
    @Override public void onActionEnd(ActionController controller, Action state) {}
    @Override public void onActionTick(ActionController controller, Action state, int ticks) {}
    @Override public AnimationFactory getAnimationFactory() { return this.animationFactory; }
}
`,
    },
    {
      path: 'src/main/java/org/astemir/pussinboots/common/events/TickEvents.java',
      category: 'java',
      summary: 'Ported heal block, Totem of Undying 20% Death ambush, and heartbeat tick events.',
      content: `package org.astemir.pussinboots.common.events;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingHealEvent;
import net.minecraftforge.event.entity.living.LivingUseTotemEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.astemir.api.common.gfx.GFXBlackInOut;
import org.astemir.api.common.gfx.PlayerGFXEffectManager;
import org.astemir.api.math.Color;
import org.astemir.api.utils.RandomUtils;
import org.astemir.pussinboots.common.effects.PIBMobEffects;
import org.astemir.pussinboots.common.entity.EntityDeath;
import org.astemir.pussinboots.common.entity.PIBEntities;
import org.astemir.pussinboots.common.sounds.PIBSounds;

public class TickEvents {
    @SubscribeEvent
    public static void onHeal(LivingHealEvent event) {
        if (event.getEntity() instanceof Player player && player.hasEffect(PIBMobEffects.PANIC_ATTACK.get())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onUseTotem(LivingUseTotemEvent event) {
        if (event.getEntity() instanceof Player player && RandomUtils.doWithChance(20.0F)) {
            if (player instanceof ServerPlayer serverPlayer) {
                PlayerGFXEffectManager.addGFXEffect(serverPlayer, new GFXBlackInOut(Color.BLACK, 0.1D), false);
                player.addEffect(new MobEffectInstance(PIBMobEffects.PANIC_ATTACK.get(), 1000, 0, false, false));
            }
            EntityDeath death = PIBEntities.DEATH.get().create(player.level());
            if (death != null) {
                death.setPos(
                        player.getX() + RandomUtils.randomInt(-10, 10),
                        player.getY() + RandomUtils.randomInt(10, 20),
                        player.getZ() + RandomUtils.randomInt(-10, 10)
                );
                player.level().addFreshEntity(death);
            }
        }
    }

    @SubscribeEvent
    public static void onTick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.END && event.side.isClient()) {
            Player player = event.player;
            if (player.hasEffect(PIBMobEffects.PANIC_ATTACK.get()) && player.tickCount % 20 == 0) {
                player.playSound(PIBSounds.HEARTBEAT.get(), 1.0F, RandomUtils.randomFloat(0.75F, 1.0F));
            }
        }
    }
}
`,
    },
    {
      path: 'src/main/java/org/astemir/pussinboots/client/ClientEvents.java',
      category: 'java',
      summary: 'Ported to JOML Axis.YP and 1.20.1 GuiGraphics for Panic Attack overlay.',
      content: `package org.astemir.pussinboots.client;

import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.astemir.api.client.event.CameraPreSetupEvent;
import org.astemir.api.client.event.HumanoidAnimationEvent;
import org.astemir.api.client.event.LivingAdvancedRenderEvent;
import org.astemir.api.client.event.SkySetupEvent;
import org.astemir.api.utils.MathUtils;
import org.astemir.pussinboots.PussInBootsMod;
import org.astemir.pussinboots.common.effects.PIBMobEffects;

@Mod.EventBusSubscriber(modid = PussInBootsMod.MOD_ID, value = Dist.CLIENT)
public class ClientEvents {
    @SubscribeEvent
    public static void onComputeDarkness(SkySetupEvent.ComputeDarkness event) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player != null && !mc.isPaused() && player.hasEffect(PIBMobEffects.PANIC_ATTACK.get())) {
            float ticks = player.tickCount + event.getPartialTick();
            float f1 = Math.abs(MathUtils.sin(ticks / 40.0F) / 4.0F);
            event.setDarkness(event.getDarkness() - f1);
        }
    }

    @SubscribeEvent
    public static void onLivingRotate(LivingAdvancedRenderEvent.Rotation event) {
        Minecraft mc = Minecraft.getInstance();
        LivingEntity entity = event.getEntityLiving();
        if (entity != null && !mc.isPaused() && entity.hasEffect(PIBMobEffects.PANIC_ATTACK.get())) {
            float ticks = entity.tickCount + event.getPartialTicks();
            event.getMatrixStack().mulPose(Axis.YP.rotationDegrees(MathUtils.sin(ticks * 2.0F) * 2.0F));
        }
    }

    @SubscribeEvent
    public static void onHumanoidAnimate(HumanoidAnimationEvent event) {
        Minecraft mc = Minecraft.getInstance();
        LivingEntity entity = event.getEntity();
        if (entity != null && !mc.isPaused() && entity.hasEffect(PIBMobEffects.PANIC_ATTACK.get())) {
            float ticks = entity.tickCount + mc.getFrameTime();
            event.getRightArm().xRot = event.getHead().xRot + MathUtils.rad(-170.0F);
            event.getLeftArm().xRot = event.getHead().xRot + MathUtils.rad(-170.0F);
            event.getLeftArm().yRot = MathUtils.rad(20.0F + MathUtils.sin(ticks));
            event.getRightArm().yRot = MathUtils.rad(-20.0F + MathUtils.sin(ticks));
        }
    }

    @SubscribeEvent
    public static void onRenderGuiPost(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player != null && !mc.isPaused() && player.hasEffect(PIBMobEffects.PANIC_ATTACK.get())) {
            float ticks = player.tickCount + event.getPartialTick();
            int alpha = Math.max(0, Math.min(255, (int) ((0.1F + MathUtils.sin(ticks / 2.0F) / 20.0F) * 255.0F)));
            int argb = (alpha << 24);
            event.getGuiGraphics().fill(0, 0, mc.getWindow().getGuiScaledWidth(), mc.getWindow().getGuiScaledHeight(), argb);
        }
    }

    @SubscribeEvent
    public static void onRenderScreen(CameraPreSetupEvent event) {
        Player player = Minecraft.getInstance().player;
        if (player != null && player.hasEffect(PIBMobEffects.PANIC_ATTACK.get())) {
            float ticks = player.tickCount + event.getPartialTicks();
            float f1 = MathUtils.cos(ticks * 0.15F) / 50.0F;
            float f2 = MathUtils.sin(ticks * 0.25F) / 70.0F;
            float f4 = 1.0F + MathUtils.sin(ticks * 0.225F) / 50.0F;
            event.getPoseStack().translate(f1, f2, 0.0D);
            event.getPoseStack().scale(f4, f4, 1.0F);
        }
    }
}
`,
    },
    {
      path: 'src/main/java/org/astemir/pussinboots/mixin/MixinEntityCat.java',
      category: 'java',
      summary: 'Ported CatVariant.RED lookup to BuiltInRegistries.CAT_VARIANT for 1.20.1.',
      content: `package org.astemir.pussinboots.mixin;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.animal.CatVariant;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;
import org.astemir.api.utils.EntityUtils;
import org.astemir.pussinboots.common.entity.EntityPussInBoots;
import org.astemir.pussinboots.common.entity.PIBEntities;
import org.astemir.pussinboots.common.item.PIBItems;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Cat.class)
public abstract class MixinEntityCat extends TamableAnimal {
    @Shadow
    public abstract CatVariant getVariant();

    protected MixinEntityCat(EntityType<? extends TamableAnimal> type, Level level) {
        super(type, level);
    }

    @Inject(method = "tick", at = @At("HEAD"))
    public void tick(CallbackInfo ci) {
        CatVariant red = BuiltInRegistries.CAT_VARIANT.get(CatVariant.RED);
        if (red != null && this.getVariant() == red) {
            for (ItemEntity itemEntity : EntityUtils.getEntities(ItemEntity.class, this.level(), this.blockPosition(), 0.4F)) {
                if (itemEntity.getItem().is(PIBItems.PUSS_HAT.get())) {
                    EntityPussInBoots puss = PIBEntities.PUSS_IN_BOOTS.get().create(this.level());
                    if (puss != null) {
                        puss.setPos(this.getX(), this.getY(), this.getZ());
                        this.level().addFreshEntity(puss);
                        this.discard();
                        itemEntity.discard();
                    }
                    break;
                }
            }
        }
    }
}
`,
    },
  ];
}

export async function buildForge1201Zip(options: {
  modVersion: string;
  forgeVersion: string;
  includeAssets: boolean;
  skillsApiFile?: File | null;
}): Promise<{ blob: Blob; filename: string; fileCount: number }> {
  const zip = new JSZip();
  const entries = getForge1201Files(options.modVersion, options.forgeVersion);
  let count = 0;

  for (const entry of entries) {
    zip.file(entry.path, entry.content);
    count++;
  }

  if (options.skillsApiFile) {
    const arr = await options.skillsApiFile.arrayBuffer();
    zip.file(`libs/${options.skillsApiFile.name}`, arr);
    count++;
  }

  if (options.includeAssets) {
    await Promise.all(
      BINARY_ASSET_PATHS.map(async (asset) => {
        try {
          const res = await fetch(asset.src);
          if (res.ok) {
            const buf = await res.arrayBuffer();
            zip.file(asset.dest, buf);
            count++;
          }
        } catch {
          // Ignore individual fetch errors
        }
      })
    );
  }

  const blob = await zip.generateAsync({ type: 'blob' });
  return {
    blob,
    filename: `pussinboots-forge-1.20.1-${options.modVersion}-github-project.zip`,
    fileCount: count,
  };
}
