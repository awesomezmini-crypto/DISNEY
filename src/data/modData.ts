export type Locale = 'en_us' | 'ru_ru';

export const TRANSLATIONS: Record<Locale, Record<string, string>> = {
  en_us: {
    'effect.pussinboots.panic_attack': 'Panic Attack',
    'entity.pussinboots.death': 'Death',
    'entity.pussinboots.puss_in_boots': 'Puss In Boots',
    'entity.pussinboots.shrek': 'Shrek',
    'entity.pussinboots.donkey': 'Donkey',
    'entity.pussinboots.death_fire': 'Death Fire',
    'item.pussinboots.death_spawn_egg': 'Death Spawn Egg',
    'item.pussinboots.donkey_spawn_egg': 'Donkey Spawn Egg',
    'item.pussinboots.guitar': 'Guitar',
    'item.pussinboots.puss_hat': "Puss's Hat",
    'item.pussinboots.puss_in_boots_spawn_egg': 'Puss In Boots Spawn Egg',
    'item.pussinboots.rapier': "Puss's Rapier",
    'item.pussinboots.scythe': "Death's Scythe",
    'item.pussinboots.shrek_spawn_egg': 'Shrek Spawn Egg',
  },
  ru_ru: {
    'effect.pussinboots.panic_attack': 'Паническая атака',
    'entity.pussinboots.death': 'Смерть',
    'entity.pussinboots.puss_in_boots': 'Кот в сапогах',
    'entity.pussinboots.shrek': 'Шрек',
    'entity.pussinboots.donkey': 'Осёл',
    'entity.pussinboots.death_fire': 'Огонь Смерти',
    'item.pussinboots.death_spawn_egg': 'Яйцо призыва Смерти',
    'item.pussinboots.donkey_spawn_egg': 'Яйцо призыва осла',
    'item.pussinboots.guitar': 'Гитара',
    'item.pussinboots.puss_hat': 'Шляпа Кота',
    'item.pussinboots.puss_in_boots_spawn_egg': 'Яйцо призыва Кота в сапогах',
    'item.pussinboots.rapier': 'Шпага',
    'item.pussinboots.scythe': 'Серп Смерти',
    'item.pussinboots.shrek_spawn_egg': 'Яйцо призыва шрека',
  },
};

export interface AnimationDef {
  id: string;
  duration: number;
  loop: 'loop' | 'once' | 'hold';
  layer: number;
}

export interface TextureVariant {
  label: string;
  path: string;
  size: string;
}

export interface EntitySpec {
  id: 'death' | 'puss_in_boots' | 'shrek' | 'donkey' | 'death_fire';
  langKey: string;
  registryId: string;
  role: string;
  accent: string;
  hitbox: { width: number; height: number };
  stats: {
    maxHealth: number;
    attackDamage: number;
    movementSpeed: number;
    armor: number;
    followRange: number;
    knockbackResistance: number;
  };
  spawnEgg?: {
    primary: string;
    secondary: string;
    langKey: string;
  };
  drops: string[];
  summary: string;
  mechanics: string[];
  textures: TextureVariant[];
  animations: AnimationDef[];
}

export const ENTITIES: EntitySpec[] = [
  {
    id: 'death',
    langKey: 'entity.pussinboots.death',
    registryId: 'pussinboots:death',
    role: 'Boss / Hostile Stalker',
    accent: '#dc2626',
    hitbox: { width: 1.0, height: 2.5 },
    stats: {
      maxHealth: 1024,
      attackDamage: 40,
      movementSpeed: 0.2,
      armor: 30,
      followRange: 1000,
      knockbackResistance: 1.0,
    },
    spawnEgg: {
      primary: 'rgb(43, 40, 38)',
      secondary: 'rgb(23, 13, 13)',
      langKey: 'item.pussinboots.death_spawn_egg',
    },
    drops: ["2x Death's Scythe (on vanish at 600 damage taken)"],
    summary:
      'Relentless wolf bounty hunter. Tracks cumulative damage taken instead of dying normally, escalating through three boss phases before vanishing into smoke.',
    mechanics: [
      '10% chance to ignore incoming hits; immediately heals back damage while incrementing DamageTaken.',
      '150+ DamageTaken: triggers ACTION_SCYTHE and combines twin sickles into Double Scythe mode.',
      '300+ DamageTaken: plays ANIMATION_FIRE and spawns a 20-block radius ring of ~80 Death Fire entities.',
      '600+ DamageTaken: triggers ACTION_VANISH (20 ticks), extinguishes Death Fire in 60 blocks, drops 2x Scythe, and despawns.',
      'Teleports away randomly when struck by indirect/projectile damage (arrows).',
      '20% chance to spawn 10–20 blocks above a player whenever a Totem of Undying is consumed.',
    ],
    textures: [
      { label: 'Hooded (Default)', path: '/mod-assets/textures/entity/death/death_hood.png', size: '128×128' },
      { label: 'Unhooded', path: '/mod-assets/textures/entity/death/death.png', size: '128×128' },
      { label: 'Glowing Eyes Layer', path: '/mod-assets/textures/entity/death/death_eyes.png', size: '128×128' },
      { label: 'Eyes Blur Layer', path: '/mod-assets/textures/entity/death/death_eyes_blur.png', size: '128×128' },
    ],
    animations: [
      { id: 'animation.model.idle1', duration: 3.12, loop: 'loop', layer: 0 },
      { id: 'animation.model.idle2', duration: 3.12, loop: 'loop', layer: 0 },
      { id: 'animation.model.walk1', duration: 2.08, loop: 'loop', layer: 0 },
      { id: 'animation.model.walk2', duration: 2.08, loop: 'loop', layer: 0 },
      { id: 'animation.model.run1', duration: 0.64, loop: 'loop', layer: 0 },
      { id: 'animation.model.run2', duration: 0.64, loop: 'loop', layer: 0 },
      { id: 'animation.model.scythe', duration: 1.68, loop: 'once', layer: 0 },
      { id: 'animation.model.twist', duration: 3.12, loop: 'loop', layer: 0 },
      { id: 'animation.model.whistle', duration: 4.16, loop: 'loop', layer: 0 },
      { id: 'animation.model.plate', duration: 0.28, loop: 'hold', layer: 0 },
      { id: 'animation.model.attack1', duration: 0.84, loop: 'once', layer: 1 },
      { id: 'animation.model.attack2', duration: 0.76, loop: 'once', layer: 1 },
      { id: 'animation.model.attack3', duration: 0.84, loop: 'once', layer: 1 },
      { id: 'animation.model.attack4', duration: 1.2, loop: 'once', layer: 1 },
      { id: 'animation.model.fire', duration: 1.4, loop: 'once', layer: 2 },
    ],
  },
  {
    id: 'puss_in_boots',
    langKey: 'entity.pussinboots.puss_in_boots',
    registryId: 'pussinboots:puss_in_boots',
    role: 'Agile Duelist / Ally',
    accent: '#ea580c',
    hitbox: { width: 0.65, height: 1.0 },
    stats: {
      maxHealth: 1024,
      attackDamage: 4,
      movementSpeed: 0.5,
      armor: 2,
      followRange: 400,
      knockbackResistance: 0.0,
    },
    spawnEgg: {
      primary: 'rgb(255, 90, 30)',
      secondary: 'rgb(104, 38, 19)',
      langKey: 'item.pussinboots.puss_in_boots_spawn_egg',
    },
    drops: ["1x Puss's Rapier"],
    summary:
      'Fearless swashbuckling tabby who hunts Monsters and Death. Can be summoned in survival by dropping Puss’s Hat near a Red Tabby Cat.',
    mechanics: [
      '75% dodge rate — only takes damage on a 25% roll (EntityPussInBoots.hurt).',
      'Strikes fast with a 5-tick melee attack interval (4 attacks/sec).',
      'Performs a dramatic POSE animation to draw his rapier (HAS_WEAPON = true) on first engagement.',
      'Below 50% HP and within 6 blocks, circles/strafes targets using sin/cos velocity.',
      'MixinEntityCat: any Red Cat within 0.4 blocks of a dropped Puss’s Hat transforms into Puss In Boots.',
    ],
    textures: [
      { label: 'Default', path: '/mod-assets/textures/entity/pussinboots/puss_in_boots.png', size: '64×64' },
      { label: 'Alternate Coat', path: '/mod-assets/textures/entity/pussinboots/puss_in_boots_2.png', size: '64×64' },
      { label: 'Cute Eyes Layer', path: '/mod-assets/textures/entity/pussinboots/puss_eyes.png', size: '64×64' },
    ],
    animations: [
      { id: 'animation.model.idle1', duration: 2.08, loop: 'loop', layer: 0 },
      { id: 'animation.model.idle2', duration: 2.08, loop: 'loop', layer: 0 },
      { id: 'animation.model.walk', duration: 1.12, loop: 'loop', layer: 0 },
      { id: 'animation.model.walk2', duration: 1.12, loop: 'loop', layer: 0 },
      { id: 'animation.model.run', duration: 0.52, loop: 'loop', layer: 0 },
      { id: 'animation.model.lie', duration: 0.76, loop: 'hold', layer: 0 },
      { id: 'animation.model.cat_idle', duration: 2.08, loop: 'loop', layer: 0 },
      { id: 'animation.model.cat_walk', duration: 1.24, loop: 'loop', layer: 0 },
      { id: 'animation.model.cat_licked', duration: 1.88, loop: 'loop', layer: 0 },
      { id: 'animation.model.dance', duration: 0.52, loop: 'loop', layer: 0 },
      { id: 'animation.model.pose_idle', duration: 2.08, loop: 'loop', layer: 0 },
      { id: 'animation.model.eyes', duration: 2.6, loop: 'loop', layer: 0 },
      { id: 'animation.model.pose', duration: 1.0, loop: 'once', layer: 1 },
      { id: 'animation.model.attack1', duration: 0.6, loop: 'once', layer: 1 },
      { id: 'animation.model.attack2', duration: 0.6, loop: 'once', layer: 1 },
      { id: 'animation.model.attack_guitar', duration: 1.08, loop: 'once', layer: 1 },
      { id: 'animation.model.attack_claws', duration: 0.44, loop: 'once', layer: 1 },
    ],
  },
  {
    id: 'shrek',
    langKey: 'entity.pussinboots.shrek',
    registryId: 'pussinboots:shrek',
    role: 'Invincible Ogre / Secret Counter',
    accent: '#4d7c0f',
    hitbox: { width: 1.0, height: 2.5 },
    stats: {
      maxHealth: 1024,
      attackDamage: 100,
      movementSpeed: 0.2,
      armor: 30,
      followRange: 1000,
      knockbackResistance: 1.0,
    },
    spawnEgg: {
      primary: 'rgb(52, 88, 33)',
      secondary: 'rgb(105, 156, 80)',
      langKey: 'item.pussinboots.shrek_spawn_egg',
    },
    drops: ['None'],
    summary:
      'Unstoppable ogre who casually strolls around immune to all entity damage — and instantly chokes out Death if the wolf gets too close.',
    mechanics: [
      'Completely immune to any DamageSource caused by another entity.',
      'If EntityDeath comes within 1 block, Shrek stops moving, plays ANIMATION_CHOKE (5.2s), and removes Death immediately.',
      'Uses alternate shrek_death.png texture model during the choke finisher.',
    ],
    textures: [
      { label: 'Default', path: '/mod-assets/textures/entity/shrek.png', size: '128×128' },
      { label: 'Choke vs Death Model', path: '/mod-assets/textures/entity/shrek_death.png', size: '128×128' },
    ],
    animations: [
      { id: 'animation.model.idle', duration: 2.08, loop: 'loop', layer: 0 },
      { id: 'animation.model.walk', duration: 1.56, loop: 'loop', layer: 0 },
      { id: 'animation.model.choke', duration: 5.2, loop: 'once', layer: 0 },
      { id: 'animation.model.posing', duration: 3.0, loop: 'once', layer: 0 },
      { id: 'animation.model.m3', duration: 1.44, loop: 'loop', layer: 0 },
      { id: 'animation.model.m4', duration: 2.08, loop: 'loop', layer: 0 },
      { id: 'animation.model.m5', duration: 1.28, loop: 'loop', layer: 0 },
      { id: 'animation.model.m6', duration: 1.44, loop: 'loop', layer: 0 },
      { id: 'animation.model.ass', duration: 2.0, loop: 'once', layer: 0 },
    ],
  },
  {
    id: 'donkey',
    langKey: 'entity.pussinboots.donkey',
    registryId: 'pussinboots:donkey',
    role: 'Passive Companion',
    accent: '#78716c',
    hitbox: { width: 1.0, height: 1.25 },
    stats: {
      maxHealth: 200,
      attackDamage: 1,
      movementSpeed: 0.5,
      armor: 0,
      followRange: 20,
      knockbackResistance: 0.0,
    },
    spawnEgg: {
      primary: 'rgb(101, 91, 89)',
      secondary: 'rgb(85, 82, 82)',
      langKey: 'item.pussinboots.donkey_spawn_egg',
    },
    drops: ['None'],
    summary:
      'Friendly wandering companion who cycles between standing idle and sitting down every 50 ticks when stationary.',
    mechanics: [
      'Avoids water while strolling and looks at nearby players within 6 blocks.',
      'Cycles between IDLE and SIT animations every 50 ticks (2.5 seconds) while standing still.',
    ],
    textures: [
      { label: 'Default', path: '/mod-assets/textures/entity/donkey.png', size: '128×128' },
    ],
    animations: [
      { id: 'animation.model.idle', duration: 2.08, loop: 'loop', layer: 0 },
      { id: 'animation.model.walk', duration: 1.52, loop: 'loop', layer: 0 },
      { id: 'animation.model.run', duration: 0.52, loop: 'loop', layer: 0 },
      { id: 'animation.model.run_ball', duration: 0.52, loop: 'loop', layer: 0 },
      { id: 'animation.model.sit', duration: 1.04, loop: 'hold', layer: 0 },
      { id: 'animation.model.sit_idle', duration: 2.08, loop: 'loop', layer: 0 },
      { id: 'animation.model.sit_play', duration: 2.08, loop: 'loop', layer: 0 },
      { id: 'animation.model.jump', duration: 0.64, loop: 'loop', layer: 0 },
      { id: 'animation.model.smile', duration: 5.2, loop: 'hold', layer: 0 },
      { id: 'animation.model.speak', duration: 2.36, loop: 'loop', layer: 0 },
    ],
  },
  {
    id: 'death_fire',
    langKey: 'entity.pussinboots.death_fire',
    registryId: 'pussinboots:death_fire',
    role: 'Hazard Entity',
    accent: '#ef4444',
    hitbox: { width: 1.0, height: 2.0 },
    stats: {
      maxHealth: 1,
      attackDamage: 5,
      movementSpeed: 0,
      armor: 0,
      followRange: 1.5,
      knockbackResistance: 1.0,
    },
    drops: ['None'],
    summary:
      'Summoned by Death at 300+ DamageTaken in a 20-block arena perimeter ring (~80 flames spaced by π/40 radians).',
    mechanics: [
      'Every tick, checks all LivingEntities within 1.5 blocks (excluding Death).',
      'Deals 5.0 lava/fire damage and ignites targets for 10 seconds.',
      'All flames within 60 blocks are automatically removed when Death finishes vanishing.',
    ],
    textures: [
      { label: 'Flame Sheet', path: '/mod-assets/textures/entity/death/death_fire.png', size: '64×64' },
    ],
    animations: [],
  },
];

export interface WeaponItemSpec {
  id: 'rapier' | 'guitar' | 'scythe' | 'puss_hat';
  langKey: string;
  registryId: string;
  category: 'Sword' | 'Armor (Head)';
  tier: string;
  rarity: 'COMMON' | 'RARE' | 'EPIC';
  attackDamage: number;
  attackBonus: number;
  attackSpeed: number;
  cooldownMs: number;
  special?: string;
  obtain: string;
}

export const ITEMS: WeaponItemSpec[] = [
  {
    id: 'rapier',
    langKey: 'item.pussinboots.rapier',
    registryId: 'pussinboots:rapier',
    category: 'Sword',
    tier: 'IRON',
    rarity: 'RARE',
    attackDamage: 5,
    attackBonus: 2,
    attackSpeed: 3.0,
    cooldownMs: 330,
    special: 'Fast fencing speed (-1.0F modifier).',
    obtain: 'Dropped by Puss In Boots on death.',
  },
  {
    id: 'guitar',
    langKey: 'item.pussinboots.guitar',
    registryId: 'pussinboots:guitar',
    category: 'Sword',
    tier: 'WOOD',
    rarity: 'RARE',
    attackDamage: 5,
    attackBonus: 4,
    attackSpeed: 1.0,
    cooldownMs: 900,
    special: 'Plays pussinboots:item.guitar sound (pitch 0.9–1.2×) on every hit.',
    obtain: 'Creative Combat Tab.',
  },
  {
    id: 'scythe',
    langKey: 'item.pussinboots.scythe',
    registryId: 'pussinboots:scythe',
    category: 'Sword',
    tier: 'IRON',
    rarity: 'EPIC',
    attackDamage: 18,
    attackBonus: 15,
    attackSpeed: 1.5,
    cooldownMs: 650,
    special: 'Highest melee damage weapon in the mod (+15 bonus over Iron tier).',
    obtain: '2× dropped when Death vanishes at 600 DamageTaken.',
  },
  {
    id: 'puss_hat',
    langKey: 'item.pussinboots.puss_hat',
    registryId: 'pussinboots:puss_hat',
    category: 'Armor (Head)',
    tier: 'LEATHER',
    rarity: 'COMMON',
    attackDamage: 0,
    attackBonus: 0,
    attackSpeed: 0,
    cooldownMs: 0,
    special: 'Drop near a Red Tabby Cat (≤ 0.4 blocks) to transform it into Puss In Boots.',
    obtain: 'Shapeless recipe: 1× Feather + 4× Leather + 1× Black Dye.',
  },
];

export type IngredientId = 'feather' | 'leather' | 'black_dye';

export interface IngredientDef {
  id: IngredientId;
  name: string;
  mcId: string;
  requiredCount: number;
  color: string;
  accent: string;
}

export const HAT_INGREDIENTS: IngredientDef[] = [
  {
    id: 'feather',
    name: 'Feather',
    mcId: 'minecraft:feather',
    requiredCount: 1,
    color: '#f5f0e6',
    accent: '#d4c8b4',
  },
  {
    id: 'leather',
    name: 'Leather',
    mcId: 'minecraft:leather',
    requiredCount: 4,
    color: '#a35d36',
    accent: '#6b381d',
  },
  {
    id: 'black_dye',
    name: 'Black Dye',
    mcId: 'minecraft:black_dye',
    requiredCount: 1,
    color: '#262323',
    accent: '#524b4b',
  },
];
