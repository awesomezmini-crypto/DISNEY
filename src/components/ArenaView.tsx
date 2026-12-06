import { useEffect, useRef, useState } from 'react';
import {
  Flame,
  Heart,
  RotateCcw,
  Shield,
  Skull,
  Sparkles,
  Sword,
  Target,
  Volume2,
  VolumeX,
} from 'lucide-react';
import { ENTITIES, ITEMS, Locale, TRANSLATIONS } from '../data/modData';
import {
  playFireWhooshSynth,
  playGuitarSound,
  playSlashSynth,
} from '../utils/audio';
import { SpawnEggIcon } from './SpawnEggIcon';

type EntityKind = 'death' | 'puss_in_boots' | 'shrek' | 'donkey' | 'red_cat';
type WeaponId = 'rapier' | 'guitar' | 'scythe' | 'bow';

interface SimEntity {
  uid: number;
  kind: EntityKind;
  x: number;
  y: number;
  vx: number;
  vy: number;
  hp: number;
  maxHp: number;
  damageTaken: number;
  doubleScythe: boolean;
  summonedFire: boolean;
  hooded: boolean;
  vanishTicks: number;
  hasWeapon: boolean;
  poseTicks: number;
  chokeTicks: number;
  attackCooldown: number;
  burnTicks: number;
  flashTicks: number;
  animState: string;
  ageTicks: number;
  facing: number;
  wanderAngle: number;
}

interface FireEntity {
  uid: number;
  x: number;
  y: number;
  phase: number;
}

interface DroppedItem {
  uid: number;
  kind: 'puss_hat' | 'scythe' | 'rapier';
  x: number;
  y: number;
  bob: number;
}

interface Particle {
  x: number;
  y: number;
  vx: number;
  vy: number;
  life: number;
  maxLife: number;
  color: string;
  size: number;
}

interface FloatingText {
  x: number;
  y: number;
  text: string;
  color: string;
  life: number;
}

interface Projectile {
  x: number;
  y: number;
  vx: number;
  vy: number;
  damage: number;
  life: number;
}

interface ArenaViewProps {
  locale: Locale;
  panicTicks: number;
  onTriggerPanic: (ticks: number) => void;
  craftedHats: number;
  onConsumeHat: () => void;
  onCollectDrop: (item: 'scythe' | 'rapier') => void;
  muted: boolean;
  onToggleMute: () => void;
}

const ARENA_W = 860;
const ARENA_H = 500;
const BLOCK_PX = 14; // 1 Minecraft block ≈ 14px

export function ArenaView({
  locale,
  panicTicks,
  onTriggerPanic,
  craftedHats,
  onConsumeHat,
  onCollectDrop,
  muted,
  onToggleMute,
}: ArenaViewProps) {
  const t = (key: string) => TRANSLATIONS[locale][key] ?? key;

  const canvasRef = useRef<HTMLCanvasElement | null>(null);
  const nextUidRef = useRef(1);
  const keysRef = useRef<Set<string>>(new Set());
  const mouseRef = useRef({ x: ARENA_W / 2, y: ARENA_H / 2 });

  const playerRef = useRef({
    x: ARENA_W * 0.25,
    y: ARENA_H * 0.5,
    hp: 100,
    maxHp: 100,
    cooldown: 0,
    slashAnim: 0,
    slashAngle: 0,
    invuln: 0,
    burnTicks: 0,
    totemFlash: 0,
  });

  const entitiesRef = useRef<SimEntity[]>([]);
  const firesRef = useRef<FireEntity[]>([]);
  const dropsRef = useRef<DroppedItem[]>([]);
  const particlesRef = useRef<Particle[]>([]);
  const textsRef = useRef<FloatingText[]>([]);
  const projectilesRef = useRef<Projectile[]>([]);

  const [weapon, setWeapon] = useState<WeaponId>('rapier');
  const weaponRef = useRef<WeaponId>('rapier');
  weaponRef.current = weapon;

  const mutedRef = useRef(muted);
  mutedRef.current = muted;

  const panicRef = useRef(panicTicks);
  panicRef.current = panicTicks;

  const [hudState, setHudState] = useState({
    playerHp: 100,
    deathDamageTaken: 0,
    deathActive: false,
    deathPhase: 1,
    deathDoubleScythe: false,
    deathFireActive: false,
    deathHooded: true,
    entityCount: 0,
    fireCount: 0,
    dropsCount: 0,
  });

  const [eventFeed, setEventFeed] = useState<string[]>([
    'Arena ready. Click to strike, WASD to move, or spawn entities below.',
  ]);

  const pushEvent = (msg: string) => {
    setEventFeed((prev) => [msg, ...prev].slice(0, 6));
  };

  const pushText = (x: number, y: number, text: string, color: string) => {
    textsRef.current.push({ x, y, text, color, life: 42 });
  };

  const spawnSmokeBurst = (x: number, y: number, count: number, color = '#292524') => {
    for (let i = 0; i < count; i++) {
      const a = Math.random() * Math.PI * 2;
      const sp = 0.6 + Math.random() * 2.6;
      particlesRef.current.push({
        x: x + (Math.random() - 0.5) * 18,
        y: y + (Math.random() - 0.5) * 26,
        vx: Math.cos(a) * sp,
        vy: Math.sin(a) * sp - 0.4,
        life: 24 + Math.random() * 22,
        maxLife: 46,
        color,
        size: 3 + Math.random() * 4,
      });
    }
  };

  const spawnEntity = (kind: EntityKind, x?: number, y?: number) => {
    const px = x ?? 160 + Math.random() * (ARENA_W - 320);
    const py = y ?? 90 + Math.random() * (ARENA_H - 180);
    const maxHpMap: Record<EntityKind, number> = {
      death: 1024,
      puss_in_boots: 1024,
      shrek: 1024,
      donkey: 200,
      red_cat: 40,
    };
    const ent: SimEntity = {
      uid: nextUidRef.current++,
      kind,
      x: Math.max(40, Math.min(ARENA_W - 40, px)),
      y: Math.max(40, Math.min(ARENA_H - 40, py)),
      vx: 0,
      vy: 0,
      hp: maxHpMap[kind],
      maxHp: maxHpMap[kind],
      damageTaken: 0,
      doubleScythe: false,
      summonedFire: false,
      hooded: true,
      vanishTicks: 0,
      hasWeapon: false,
      poseTicks: 0,
      chokeTicks: 0,
      attackCooldown: 0,
      burnTicks: 0,
      flashTicks: 0,
      animState: 'idle1',
      ageTicks: 0,
      facing: 0,
      wanderAngle: Math.random() * Math.PI * 2,
    };
    entitiesRef.current.push(ent);
    spawnSmokeBurst(ent.x, ent.y, 12, kind === 'death' ? '#991b1b' : '#a8a29e');
    const label =
      kind === 'red_cat'
        ? 'Red Tabby Cat'
        : t(`entity.pussinboots.${kind}`);
    pushEvent(`Spawned ${label}.`);
  };

  const resetArena = () => {
    entitiesRef.current = [];
    firesRef.current = [];
    dropsRef.current = [];
    particlesRef.current = [];
    textsRef.current = [];
    projectilesRef.current = [];
    playerRef.current = {
      x: ARENA_W * 0.22,
      y: ARENA_H * 0.5,
      hp: 100,
      maxHp: 100,
      cooldown: 0,
      slashAnim: 0,
      slashAngle: 0,
      invuln: 0,
      burnTicks: 0,
      totemFlash: 0,
    };
    onTriggerPanic(0);
    // Seed initial iconic duel: Puss vs Death
    spawnEntity('puss_in_boots', ARENA_W * 0.42, ARENA_H * 0.52);
    spawnEntity('death', ARENA_W * 0.72, ARENA_H * 0.48);
    setEventFeed(['Arena reset — Puss In Boots faces Death.']);
  };

  useEffect(() => {
    if (entitiesRef.current.length === 0) {
      spawnEntity('puss_in_boots', ARENA_W * 0.42, ARENA_H * 0.52);
      spawnEntity('death', ARENA_W * 0.72, ARENA_H * 0.48);
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  const damageEntity = (
    target: SimEntity,
    amount: number,
    source: 'player' | 'entity' | 'fire' | 'indirect'
  ) => {
    if (target.vanishTicks > 0) return;

    // EntityShrek.java:67 — immune to entity-sourced damage
    if (target.kind === 'shrek' && source !== 'fire') {
      pushText(target.x, target.y - 26, 'IMMUNE', '#84cc16');
      return;
    }

    // EntityPussInBoots.java:94 — only takes damage 25% of the time (75% dodge)
    if (target.kind === 'puss_in_boots' && source !== 'fire') {
      if (Math.random() >= 0.25) {
        pushText(target.x, target.y - 18, 'DODGE!', '#fb923c');
        target.x += (Math.random() - 0.5) * 14;
        target.y += (Math.random() - 0.5) * 14;
        return;
      }
    }

    // EntityDeath.java:190-222
    if (target.kind === 'death') {
      if (source === 'fire') return;
      if (Math.random() < 0.1) {
        pushText(target.x, target.y - 28, 'DEFLECT', '#e5e5e5');
        return;
      }
      target.damageTaken += amount;
      target.flashTicks = 6;
      pushText(target.x, target.y - 28, `-${amount} (${Math.round(target.damageTaken)}/600)`, '#f87171');

      if (target.damageTaken >= 150 && !target.doubleScythe) {
        target.doubleScythe = true;
        target.animState = 'scythe';
        pushEvent('Death reached 150 DamageTaken → DOUBLE SCYTHE phase!');
        pushText(target.x, target.y - 46, 'DOUBLE SCYTHE!', '#ef4444');
        spawnSmokeBurst(target.x, target.y, 26, '#dc2626');
      } else if (target.damageTaken >= 300 && !target.summonedFire) {
        target.summonedFire = true;
        target.animState = 'fire';
        if (!mutedRef.current) playFireWhooshSynth();
        // Spawn ring of Death Fire (EntityDeath.java:302-312)
        const radius = Math.min(20 * BLOCK_PX * 0.72, 195);
        for (let a = 0; a < Math.PI * 2; a += (Math.PI * 2) / 48) {
          const fx = Math.max(20, Math.min(ARENA_W - 20, target.x + Math.cos(a) * radius + (Math.random() - 0.5) * 10));
          const fy = Math.max(20, Math.min(ARENA_H - 20, target.y + Math.sin(a) * radius + (Math.random() - 0.5) * 10));
          firesRef.current.push({ uid: nextUidRef.current++, x: fx, y: fy, phase: Math.random() * 6.28 });
        }
        pushEvent('Death reached 300 DamageTaken → Ring of Death Fire summoned!');
        pushText(target.x, target.y - 46, 'RING OF FIRE!', '#f97316');
      }

      if (target.damageTaken >= 600 && target.vanishTicks === 0) {
        target.vanishTicks = 28;
        target.animState = 'vanish';
        pushEvent('Death reached 600 DamageTaken → Vanishing & dropping 2× Scythe!');
      }

      // Indirect projectile damage causes Ender-style teleport (EntityDeath.java:209)
      if (source === 'indirect' && target.vanishTicks === 0) {
        spawnSmokeBurst(target.x, target.y, 24, '#1c1917');
        target.x = 80 + Math.random() * (ARENA_W - 160);
        target.y = 70 + Math.random() * (ARENA_H - 140);
        spawnSmokeBurst(target.x, target.y, 24, '#dc2626');
        pushText(target.x, target.y - 34, 'TELEPORT', '#fca5a5');
      }
      return;
    }

    target.hp = Math.max(0, target.hp - amount);
    target.flashTicks = 6;
    pushText(target.x, target.y - 20, `-${amount}`, source === 'fire' ? '#fb923c' : '#fef08a');

    if (target.hp <= 0) {
      spawnSmokeBurst(target.x, target.y, 18, '#57534e');
      if (target.kind === 'puss_in_boots') {
        dropsRef.current.push({ uid: nextUidRef.current++, kind: 'rapier', x: target.x, y: target.y, bob: 0 });
        pushEvent("Puss In Boots defeated — dropped Puss's Rapier.");
      } else {
        const label = target.kind === 'red_cat' ? 'Red Tabby Cat' : t(`entity.pussinboots.${target.kind}`);
        pushEvent(`${label} defeated.`);
      }
    }
  };

  const triggerTotem = (forceAmbush = false) => {
    const p = playerRef.current;
    p.hp = p.maxHp;
    p.totemFlash = 24;
    // TickEvents.java:40 — 20% chance on Totem use
    const ambush = forceAmbush || Math.random() < 0.2;
    if (ambush) {
      onTriggerPanic(1000); // 1000 ticks = 50 seconds
      spawnEntity(
        'death',
        p.x + (Math.random() - 0.5) * 200,
        p.y + (Math.random() - 0.5) * 140
      );
      pushEvent('Totem popped! Death heard you cheat fate (Panic Attack 50s).');
    } else {
      pushEvent('Totem of Undying saved you (80% safe roll — Death did not spawn).');
    }
  };

  const healPlayer = () => {
    if (panicRef.current > 0) {
      pushText(playerRef.current.x, playerRef.current.y - 26, 'HEAL BLOCKED (PANIC)', '#ef4444');
      pushEvent('TickEvents.onHeal canceled healing while Panic Attack is active!');
      return;
    }
    playerRef.current.hp = Math.min(playerRef.current.maxHp, playerRef.current.hp + 25);
    pushText(playerRef.current.x, playerRef.current.y - 24, '+25 HP', '#4ade80');
  };

  const toggleDeathHood = () => {
    let toggled = false;
    for (const e of entitiesRef.current) {
      if (e.kind === 'death') {
        e.hooded = !e.hooded;
        toggled = true;
      }
    }
    if (toggled) {
      pushEvent('Toggled Death HOODED model state (death_hood.png ↔ death.png).');
    }
  };

  const dropHatNearPlayer = () => {
    if (craftedHats <= 0) {
      pushEvent("No Puss's Hat in inventory — craft one in the Items & Crafting tab!");
      return;
    }
    onConsumeHat();
    const p = playerRef.current;
    dropsRef.current.push({
      uid: nextUidRef.current++,
      kind: 'puss_hat',
      x: p.x + 28,
      y: p.y,
      bob: 0,
    });
    pushEvent("Dropped Puss's Hat! Bring a Red Tabby Cat close to transform it.");
  };

  const handleCanvasClick = (e: React.MouseEvent<HTMLCanvasElement>) => {
    const rect = e.currentTarget.getBoundingClientRect();
    const mx = ((e.clientX - rect.left) / rect.width) * ARENA_W;
    const my = ((e.clientY - rect.top) / rect.height) * ARENA_H;
    mouseRef.current = { x: mx, y: my };

    const p = playerRef.current;
    if (p.cooldown > 0) return;

    const angle = Math.atan2(my - p.y, mx - p.x);
    p.slashAngle = angle;

    if (weaponRef.current === 'bow') {
      p.cooldown = 14;
      projectilesRef.current.push({
        x: p.x + Math.cos(angle) * 16,
        y: p.y + Math.sin(angle) * 16,
        vx: Math.cos(angle) * 11,
        vy: Math.sin(angle) * 11,
        damage: 18,
        life: 85,
      });
      if (!mutedRef.current) playSlashSynth(2.4);
      return;
    }

    const spec = ITEMS.find((i) => i.id === weaponRef.current)!;
    // Scale cooldown for snappy 60fps loop
    p.cooldown = Math.max(8, Math.round(spec.cooldownMs / 25));
    p.slashAnim = 10;

    let hitAny = false;
    const reach = weaponRef.current === 'scythe' ? 115 : weaponRef.current === 'guitar' ? 98 : 92;
    // Boost player strike value slightly so boss phases are fun to trigger in browser
    const hitDamage = weaponRef.current === 'scythe' ? 45 : weaponRef.current === 'guitar' ? 24 : 20;

    for (const ent of entitiesRef.current) {
      const dist = Math.hypot(ent.x - p.x, ent.y - p.y);
      if (dist <= reach) {
        const angToEnt = Math.atan2(ent.y - p.y, ent.x - p.x);
        let diff = Math.abs(angToEnt - angle);
        if (diff > Math.PI) diff = Math.PI * 2 - diff;
        if (diff < 1.15 || dist < 42) {
          damageEntity(ent, hitDamage, 'player');
          hitAny = true;
        }
      }
    }

    if (hitAny && weaponRef.current === 'guitar') {
      if (!mutedRef.current) {
        const pitch = playGuitarSound();
        pushText(p.x, p.y - 30, `♪ ${pitch.toFixed(2)}×`, '#f59e0b');
      }
    } else if (!mutedRef.current) {
      playSlashSynth(weaponRef.current === 'scythe' ? 1.4 : 2.0);
    }
  };

  useEffect(() => {
    const onKeyDown = (ev: KeyboardEvent) => {
      const k = ev.key.toLowerCase();
      if (['w', 'a', 's', 'd', 'arrowup', 'arrowdown', 'arrowleft', 'arrowright'].includes(k)) {
        keysRef.current.add(k);
      }
    };
    const onKeyUp = (ev: KeyboardEvent) => {
      keysRef.current.delete(ev.key.toLowerCase());
    };
    window.addEventListener('keydown', onKeyDown);
    window.addEventListener('keyup', onKeyUp);
    return () => {
      window.removeEventListener('keydown', onKeyDown);
      window.removeEventListener('keyup', onKeyUp);
    };
  }, []);

  useEffect(() => {
    let rafId = 0;
    let frame = 0;

    const loop = () => {
      frame++;
      const p = playerRef.current;

      // Player movement (-10% speed during Panic Attack per MobEffectPanickAttack.java)
      const speed = panicRef.current > 0 ? 3.2 * 0.9 : 3.2;
      let dx = 0;
      let dy = 0;
      if (keysRef.current.has('w') || keysRef.current.has('arrowup')) dy -= 1;
      if (keysRef.current.has('s') || keysRef.current.has('arrowdown')) dy += 1;
      if (keysRef.current.has('a') || keysRef.current.has('arrowleft')) dx -= 1;
      if (keysRef.current.has('d') || keysRef.current.has('arrowright')) dx += 1;
      if (dx !== 0 || dy !== 0) {
        const len = Math.hypot(dx, dy);
        p.x = Math.max(24, Math.min(ARENA_W - 24, p.x + (dx / len) * speed));
        p.y = Math.max(24, Math.min(ARENA_H - 24, p.y + (dy / len) * speed));
      }
      if (p.cooldown > 0) p.cooldown--;
      if (p.slashAnim > 0) p.slashAnim--;
      if (p.invuln > 0) p.invuln--;
      if (p.totemFlash > 0) p.totemFlash--;
      if (p.burnTicks > 0) {
        p.burnTicks--;
        if (p.burnTicks % 35 === 0 && p.invuln <= 0) {
          p.hp = Math.max(0, p.hp - 3);
          pushText(p.x, p.y - 20, '-3 🔥', '#f97316');
        }
      }

      // Auto-trigger Totem if player hits 0 HP
      if (p.hp <= 0) {
        triggerTotem(false);
      }

      // Collect dropped weapons
      dropsRef.current = dropsRef.current.filter((d) => {
        d.bob += 0.08;
        if (d.kind !== 'puss_hat' && Math.hypot(d.x - p.x, d.y - p.y) < 28) {
          onCollectDrop(d.kind);
          pushEvent(`Picked up ${d.kind === 'scythe' ? "Death's Scythe" : "Puss's Rapier"}!`);
          pushText(p.x, p.y - 30, `+1 ${d.kind.toUpperCase()}`, '#fbbf24');
          return false;
        }
        return true;
      });

      // Projectiles
      projectilesRef.current = projectilesRef.current.filter((pr) => {
        pr.x += pr.vx;
        pr.y += pr.vy;
        pr.life--;
        if (pr.x < 0 || pr.x > ARENA_W || pr.y < 0 || pr.y > ARENA_H || pr.life <= 0) return false;
        for (const ent of entitiesRef.current) {
          if (Math.hypot(ent.x - pr.x, ent.y - pr.y) < 22) {
            damageEntity(ent, pr.damage, 'indirect');
            return false;
          }
        }
        return true;
      });

      // Update entities
      const toRemove = new Set<number>();
      for (const ent of entitiesRef.current) {
        if (ent.hp <= 0) {
          toRemove.add(ent.uid);
          continue;
        }
        ent.ageTicks++;
        if (ent.flashTicks > 0) ent.flashTicks--;
        if (ent.attackCooldown > 0) ent.attackCooldown--;
        if (ent.poseTicks > 0) ent.poseTicks--;

        // Death Vanish sequence (EntityDeath.java:176-188)
        if (ent.kind === 'death' && ent.vanishTicks > 0) {
          ent.vanishTicks--;
          spawnSmokeBurst(ent.x, ent.y, 4, '#292524');
          if (ent.vanishTicks === 0) {
            dropsRef.current.push(
              { uid: nextUidRef.current++, kind: 'scythe', x: ent.x - 14, y: ent.y, bob: 0 },
              { uid: nextUidRef.current++, kind: 'scythe', x: ent.x + 14, y: ent.y, bob: 1.5 }
            );
            firesRef.current = [];
            toRemove.add(ent.uid);
            pushEvent('Death vanished into smoke and extinguished the Death Fire.');
          }
          continue;
        }

        // Shrek choke sequence (EntityShrek.java:46-62)
        if (ent.kind === 'shrek') {
          if (ent.chokeTicks > 0) {
            ent.chokeTicks--;
            ent.animState = 'choke';
            continue;
          }
          const nearDeath = entitiesRef.current.find(
            (o) => o.kind === 'death' && !toRemove.has(o.uid) && Math.hypot(o.x - ent.x, o.y - ent.y) < 38
          );
          if (nearDeath) {
            ent.chokeTicks = 150;
            ent.animState = 'choke';
            toRemove.add(nearDeath.uid);
            spawnSmokeBurst(nearDeath.x, nearDeath.y, 28, '#65a30d');
            pushText(ent.x, ent.y - 38, 'ANIMATION_CHOKE!', '#a3e635');
            pushEvent('Shrek choked out Death and instantly removed him (EntityShrek.java)!');
            continue;
          }
        }

        // Red Cat + Puss's Hat transformation (MixinEntityCat.java:33-44)
        if (ent.kind === 'red_cat') {
          const hatIdx = dropsRef.current.findIndex(
            (d) => d.kind === 'puss_hat' && Math.hypot(d.x - ent.x, d.y - ent.y) < 28
          );
          if (hatIdx !== -1) {
            dropsRef.current.splice(hatIdx, 1);
            toRemove.add(ent.uid);
            spawnEntity('puss_in_boots', ent.x, ent.y);
            pushText(ent.x, ent.y - 26, 'TRANSFORMED!', '#fb923c');
            pushEvent("MixinEntityCat: Red Tabby Cat picked up Puss's Hat → Puss In Boots!");
            continue;
          }
          // Move slowly toward nearby dropped hat
          const nearestHat = dropsRef.current.find((d) => d.kind === 'puss_hat');
          if (nearestHat) {
            const ang = Math.atan2(nearestHat.y - ent.y, nearestHat.x - ent.x);
            ent.x += Math.cos(ang) * 1.4;
            ent.y += Math.sin(ang) * 1.4;
            ent.facing = ang;
            ent.animState = 'walk';
            continue;
          }
        }

        // AI targeting
        if (ent.kind === 'death') {
          // Targets nearest living entity (EntityDeath.java:101)
          let targetX = p.x;
          let targetY = p.y;
          let targetEnt: SimEntity | null = null;
          let bestDist = Math.hypot(p.x - ent.x, p.y - ent.y);

          for (const other of entitiesRef.current) {
            if (other.uid === ent.uid || other.kind === 'death' || toRemove.has(other.uid)) continue;
            const d = Math.hypot(other.x - ent.x, other.y - ent.y);
            if (d < bestDist) {
              bestDist = d;
              targetEnt = other;
              targetX = other.x;
              targetY = other.y;
            }
          }

          const ang = Math.atan2(targetY - ent.y, targetX - ent.x);
          ent.facing = ang;
          // Runs fast when > 10 blocks (140px) away
          const isRunning = bestDist > 140;
          const mv = isRunning ? 2.15 : 1.05;
          if (bestDist > 30) {
            ent.x += Math.cos(ang) * mv;
            ent.y += Math.sin(ang) * mv;
            ent.animState = isRunning
              ? ent.doubleScythe ? 'run2' : 'run1'
              : ent.doubleScythe ? 'walk2' : 'walk1';
          } else {
            ent.animState = ent.doubleScythe ? 'idle2' : 'idle1';
          }

          if (bestDist <= 38 && ent.attackCooldown <= 0) {
            ent.attackCooldown = 48; // ~20 ticks scaled
            ent.animState = ent.doubleScythe ? 'attack3' : Math.random() < 0.5 ? 'attack1' : 'attack2';
            if (targetEnt) {
              damageEntity(targetEnt, 40, 'entity');
            } else if (p.invuln <= 0) {
              p.hp = Math.max(0, p.hp - 12);
              p.invuln = 24;
              pushText(p.x, p.y - 22, '-12', '#ef4444');
            }
          }
        } else if (ent.kind === 'puss_in_boots') {
          // Hunts Death (EntityPussInBoots.java:118)
          const deathTarget = entitiesRef.current.find(
            (o) => o.kind === 'death' && !toRemove.has(o.uid) && o.vanishTicks === 0
          );
          if (deathTarget) {
            if (!ent.hasWeapon) {
              ent.hasWeapon = true;
              ent.poseTicks = 28;
              ent.animState = 'pose';
              pushText(ent.x, ent.y - 26, 'EN GARDE!', '#fdba74');
            }
            if (ent.poseTicks === 0) {
              const dist = Math.hypot(deathTarget.x - ent.x, deathTarget.y - ent.y);
              const ang = Math.atan2(deathTarget.y - ent.y, deathTarget.x - ent.x);
              ent.facing = ang;

              // Below 50% HP and within 6 blocks: circle strafe (EntityPussInBoots.java:387-389)
              if (dist < 6 * BLOCK_PX && ent.hp / ent.maxHp < 0.5) {
                ent.x += Math.cos(ent.ageTicks / 6) * 2.2;
                ent.y += Math.sin(ent.ageTicks / 6) * 2.2;
              } else if (dist > 28) {
                ent.x += Math.cos(ang) * 2.35;
                ent.y += Math.sin(ang) * 2.35;
              }
              ent.animState = 'run';

              if (dist <= 36 && ent.attackCooldown <= 0) {
                ent.attackCooldown = 16; // fast 5-tick interval scaled
                ent.animState = Math.random() < 0.5 ? 'attack1' : 'attack2';
                damageEntity(deathTarget, 4, 'entity');
              }
            }
          } else {
            // Peaceful stroll
            if (ent.ageTicks % 110 === 0) ent.wanderAngle = Math.random() * Math.PI * 2;
            if (ent.ageTicks % 140 < 70) {
              ent.x += Math.cos(ent.wanderAngle) * 0.9;
              ent.y += Math.sin(ent.wanderAngle) * 0.9;
              ent.facing = ent.wanderAngle;
              ent.animState = ent.hasWeapon ? 'walk2' : 'walk';
            } else {
              ent.animState = ent.hasWeapon ? 'idle2' : 'idle1';
            }
          }
        } else if (ent.kind === 'donkey') {
          // Donkey alternates idle and sit every 50 ticks when still (EntityDonkey.java:49-54)
          if (ent.ageTicks % 160 < 55) {
            if (ent.ageTicks % 160 === 0) ent.wanderAngle = Math.random() * Math.PI * 2;
            ent.x += Math.cos(ent.wanderAngle) * 0.85;
            ent.y += Math.sin(ent.wanderAngle) * 0.85;
            ent.facing = ent.wanderAngle;
            ent.animState = 'walk';
          } else {
            ent.animState = (ent.ageTicks % 100) > 50 ? 'idle' : 'sit';
          }
        } else {
          // Shrek & Red Cat strolling
          if (ent.ageTicks % 130 === 0) ent.wanderAngle = Math.random() * Math.PI * 2;
          if (ent.ageTicks % 160 < 95) {
            const sp = ent.kind === 'shrek' ? 0.85 : 1.0;
            ent.x += Math.cos(ent.wanderAngle) * sp;
            ent.y += Math.sin(ent.wanderAngle) * sp;
            ent.facing = ent.wanderAngle;
            ent.animState = 'walk';
          } else {
            ent.animState = 'idle';
          }
        }

        // Keep inside arena bounds
        ent.x = Math.max(28, Math.min(ARENA_W - 28, ent.x));
        ent.y = Math.max(28, Math.min(ARENA_H - 28, ent.y));

        // Death Fire hazard check (EntityDeathFire.java:30-33)
        if (ent.kind !== 'death' && frame % 24 === 0) {
          for (const f of firesRef.current) {
            if (Math.hypot(f.x - ent.x, f.y - ent.y) < 1.5 * BLOCK_PX) {
              damageEntity(ent, 5, 'fire');
              ent.burnTicks = 120;
              break;
            }
          }
        }
        if (ent.burnTicks > 0) ent.burnTicks--;
      }

      // Check player against Death Fire
      if (frame % 24 === 0 && p.invuln <= 0) {
        for (const f of firesRef.current) {
          if (Math.hypot(f.x - p.x, f.y - p.y) < 1.5 * BLOCK_PX) {
            p.hp = Math.max(0, p.hp - 5);
            p.burnTicks = 120;
            p.invuln = 14;
            pushText(p.x, p.y - 22, '-5 🔥', '#fb923c');
            break;
          }
        }
      }

      if (toRemove.size > 0) {
        entitiesRef.current = entitiesRef.current.filter((e) => !toRemove.has(e.uid));
      }

      // Particles & Floating text
      particlesRef.current = particlesRef.current.filter((pt) => {
        pt.x += pt.vx;
        pt.y += pt.vy;
        pt.life--;
        return pt.life > 0;
      });
      textsRef.current = textsRef.current.filter((ft) => {
        ft.y -= 0.65;
        ft.life--;
        return ft.life > 0;
      });

      // Render Canvas
      const canvas = canvasRef.current;
      if (canvas) {
        const ctx = canvas.getContext('2d');
        if (ctx) {
          // Cobblestone / Dark Wishing Star arena floor
          ctx.fillStyle = '#14100f';
          ctx.fillRect(0, 0, ARENA_W, ARENA_H);

          // Subtle grid tiles
          ctx.strokeStyle = 'rgba(255, 240, 220, 0.04)';
          ctx.lineWidth = 1;
          const step = 32;
          for (let gx = 0; gx <= ARENA_W; gx += step) {
            ctx.beginPath();
            ctx.moveTo(gx, 0);
            ctx.lineTo(gx, ARENA_H);
            ctx.stroke();
          }
          for (let gy = 0; gy <= ARENA_H; gy += step) {
            ctx.beginPath();
            ctx.moveTo(0, gy);
            ctx.lineTo(ARENA_W, gy);
            ctx.stroke();
          }

          // Wishing Star center emblem
          ctx.save();
          ctx.translate(ARENA_W / 2, ARENA_H / 2);
          ctx.strokeStyle = 'rgba(217, 119, 6, 0.14)';
          ctx.lineWidth = 2;
          ctx.beginPath();
          ctx.arc(0, 0, 140, 0, Math.PI * 2);
          ctx.stroke();
          ctx.beginPath();
          ctx.arc(0, 0, 72, 0, Math.PI * 2);
          ctx.stroke();
          ctx.restore();

          // Death Fire ring
          for (const f of firesRef.current) {
            const flicker = Math.sin(frame * 0.22 + f.phase) * 3;
            const grd = ctx.createRadialGradient(f.x, f.y, 2, f.x, f.y, 18 + flicker);
            grd.addColorStop(0, 'rgba(254, 240, 138, 0.95)');
            grd.addColorStop(0.45, 'rgba(239, 68, 68, 0.8)');
            grd.addColorStop(1, 'rgba(127, 29, 29, 0)');
            ctx.fillStyle = grd;
            ctx.beginPath();
            ctx.arc(f.x, f.y, 18 + flicker, 0, Math.PI * 2);
            ctx.fill();
          }

          // Dropped items
          for (const d of dropsRef.current) {
            const by = Math.sin(d.bob) * 3;
            ctx.save();
            ctx.translate(d.x, d.y + by);
            if (d.kind === 'puss_hat') {
              ctx.fillStyle = '#1f1b1a';
              ctx.beginPath();
              ctx.ellipse(0, 2, 12, 5, 0, 0, Math.PI * 2);
              ctx.fill();
              ctx.fillRect(-6, -6, 12, 8);
              ctx.fillStyle = '#f59e0b';
              ctx.fillRect(3, -10, 7, 4);
            } else if (d.kind === 'scythe') {
              ctx.strokeStyle = '#e5e7eb';
              ctx.lineWidth = 3;
              ctx.beginPath();
              ctx.arc(0, -2, 8, Math.PI * 0.2, Math.PI * 1.4);
              ctx.stroke();
              ctx.strokeStyle = '#78350f';
              ctx.beginPath();
              ctx.moveTo(0, 0);
              ctx.lineTo(0, 10);
              ctx.stroke();
            } else {
              ctx.strokeStyle = '#f3f4f6';
              ctx.lineWidth = 2.5;
              ctx.beginPath();
              ctx.moveTo(-8, 8);
              ctx.lineTo(8, -8);
              ctx.stroke();
              ctx.fillStyle = '#f59e0b';
              ctx.beginPath();
              ctx.arc(-4, 4, 3, 0, Math.PI * 2);
              ctx.fill();
            }
            ctx.fillStyle = 'rgba(255,255,255,0.75)';
            ctx.font = '10px "JetBrains Mono", monospace';
            ctx.textAlign = 'center';
            ctx.fillText(d.kind === 'puss_hat' ? 'Hat' : d.kind === 'scythe' ? 'Scythe' : 'Rapier', 0, 19);
            ctx.restore();
          }

          // Projectiles
          ctx.strokeStyle = '#fde68a';
          ctx.lineWidth = 2;
          for (const pr of projectilesRef.current) {
            ctx.beginPath();
            ctx.moveTo(pr.x, pr.y);
            ctx.lineTo(pr.x - pr.vx * 1.5, pr.y - pr.vy * 1.5);
            ctx.stroke();
          }

          // Entities
          for (const ent of entitiesRef.current) {
            ctx.save();
            ctx.translate(ent.x, ent.y);

            // Shadow
            ctx.fillStyle = 'rgba(0,0,0,0.45)';
            ctx.beginPath();
            ctx.ellipse(0, 16, ent.kind === 'red_cat' ? 10 : 16, 6, 0, 0, Math.PI * 2);
            ctx.fill();

            if (ent.kind === 'death') {
              const r = 20;
              // Cloak aura
              if (ent.doubleScythe) {
                ctx.strokeStyle = 'rgba(220, 38, 38, 0.55)';
                ctx.lineWidth = 2.5;
                ctx.beginPath();
                ctx.arc(0, 0, r + 6 + Math.sin(frame * 0.2) * 2, 0, Math.PI * 2);
                ctx.stroke();
              }
              ctx.fillStyle = ent.flashTicks > 0 ? '#ffffff' : ent.hooded ? '#1f1c1b' : '#d6d3d1';
              ctx.beginPath();
              ctx.arc(0, 0, r, 0, Math.PI * 2);
              ctx.fill();
              ctx.strokeStyle = '#dc2626';
              ctx.lineWidth = 2;
              ctx.stroke();

              // Glowing crimson eyes (LayerDeathEyes)
              ctx.fillStyle = '#ef4444';
              ctx.shadowColor = '#ef4444';
              ctx.shadowBlur = 10;
              const ex = Math.cos(ent.facing) * 6;
              const ey = Math.sin(ent.facing) * 4;
              ctx.fillRect(ex - 6, ey - 4, 4, 3);
              ctx.fillRect(ex + 2, ey - 4, 4, 3);
              ctx.shadowBlur = 0;

              // Sickle blades
              ctx.strokeStyle = '#e5e7eb';
              ctx.lineWidth = 2.5;
              ctx.beginPath();
              ctx.arc(16, -2, 8, -1.2, 1.4);
              ctx.stroke();
              if (ent.doubleScythe) {
                ctx.beginPath();
                ctx.arc(-16, -2, 8, Math.PI - 1.4, Math.PI + 1.2);
                ctx.stroke();
              }
            } else if (ent.kind === 'puss_in_boots') {
              ctx.fillStyle = ent.flashTicks > 0 ? '#ffffff' : '#ea580c';
              ctx.beginPath();
              ctx.arc(0, 0, 14, 0, Math.PI * 2);
              ctx.fill();
              // Wide-brimmed hat
              ctx.fillStyle = '#1c1917';
              ctx.beginPath();
              ctx.ellipse(0, -10, 14, 4.5, 0, 0, Math.PI * 2);
              ctx.fill();
              ctx.fillStyle = '#facc15';
              ctx.fillRect(5, -16, 7, 3);
              // Green eyes
              ctx.fillStyle = '#4ade80';
              ctx.fillRect(-5, -2, 3, 3);
              ctx.fillRect(2, -2, 3, 3);
              // Rapier when armed
              if (ent.hasWeapon) {
                ctx.strokeStyle = '#f8fafc';
                ctx.lineWidth = 2;
                ctx.beginPath();
                ctx.moveTo(10, 2);
                ctx.lineTo(10 + Math.cos(ent.facing) * 18, 2 + Math.sin(ent.facing) * 18);
                ctx.stroke();
              }
            } else if (ent.kind === 'shrek') {
              ctx.fillStyle = ent.chokeTicks > 0 ? '#84cc16' : '#4d7c0f';
              ctx.beginPath();
              ctx.arc(0, 0, 21, 0, Math.PI * 2);
              ctx.fill();
              // Ogre ears
              ctx.fillRect(-25, -9, 6, 4);
              ctx.fillRect(19, -9, 6, 4);
              // Vest band
              ctx.fillStyle = '#451a03';
              ctx.fillRect(-14, 6, 28, 7);
              // Eyes
              ctx.fillStyle = '#fefce8';
              ctx.fillRect(-7, -5, 4, 4);
              ctx.fillRect(3, -5, 4, 4);
            } else if (ent.kind === 'donkey') {
              const sitOffset = ent.animState === 'sit' ? 4 : 0;
              ctx.fillStyle = ent.flashTicks > 0 ? '#ffffff' : '#78716c';
              ctx.beginPath();
              ctx.arc(0, sitOffset, 15, 0, Math.PI * 2);
              ctx.fill();
              // Tall ears
              ctx.fillRect(-9, -22 + sitOffset, 4, 11);
              ctx.fillRect(5, -22 + sitOffset, 4, 11);
              // Smile
              ctx.fillStyle = '#f5f5f4';
              ctx.fillRect(-5, 4 + sitOffset, 10, 3);
            } else {
              // Red Tabby Cat
              ctx.fillStyle = ent.flashTicks > 0 ? '#ffffff' : '#f97316';
              ctx.beginPath();
              ctx.arc(0, 2, 10, 0, Math.PI * 2);
              ctx.fill();
              ctx.fillRect(-8, -10, 4, 5);
              ctx.fillRect(4, -10, 4, 5);
              ctx.fillStyle = '#22c55e';
              ctx.fillRect(-4, 0, 2, 2);
              ctx.fillRect(2, 0, 2, 2);
            }

            // Label & Health bar
            ctx.font = '10px "JetBrains Mono", monospace';
            ctx.textAlign = 'center';
            ctx.fillStyle = 'rgba(243, 236, 228, 0.9)';
            const label =
              ent.kind === 'red_cat'
                ? 'Red Cat'
                : t(`entity.pussinboots.${ent.kind}`);
            ctx.fillText(`${label} [${ent.animState}]`, 0, -26);

            const bw = 42;
            const bh = 4;
            ctx.fillStyle = 'rgba(0,0,0,0.7)';
            ctx.fillRect(-bw / 2, -22, bw, bh);
            if (ent.kind === 'death') {
              const frac = Math.max(0, 1 - ent.damageTaken / 600);
              ctx.fillStyle = '#dc2626';
              ctx.fillRect(-bw / 2, -22, bw * frac, bh);
            } else {
              const frac = Math.max(0, ent.hp / ent.maxHp);
              ctx.fillStyle = ent.kind === 'shrek' ? '#84cc16' : ent.kind === 'puss_in_boots' ? '#fb923c' : '#22c55e';
              ctx.fillRect(-bw / 2, -22, bw * frac, bh);
            }

            ctx.restore();
          }

          // Player
          ctx.save();
          ctx.translate(p.x, p.y);
          ctx.fillStyle = 'rgba(0,0,0,0.45)';
          ctx.beginPath();
          ctx.ellipse(0, 15, 13, 5, 0, 0, Math.PI * 2);
          ctx.fill();

          ctx.fillStyle = p.invuln > 0 && frame % 4 < 2 ? '#fca5a5' : '#38bdf8';
          ctx.beginPath();
          ctx.arc(0, 0, 13, 0, Math.PI * 2);
          ctx.fill();
          ctx.strokeStyle = '#e0f2fe';
          ctx.lineWidth = 2;
          ctx.stroke();

          ctx.fillStyle = '#e0f2fe';
          ctx.font = '10px "JetBrains Mono", monospace';
          ctx.textAlign = 'center';
          ctx.fillText('YOU', 0, -19);

          // Slash arc
          if (p.slashAnim > 0) {
            const reach = weaponRef.current === 'scythe' ? 80 : weaponRef.current === 'guitar' ? 68 : 64;
            ctx.strokeStyle =
              weaponRef.current === 'scythe'
                ? 'rgba(239, 68, 68, 0.85)'
                : weaponRef.current === 'guitar'
                ? 'rgba(245, 158, 11, 0.85)'
                : 'rgba(248, 250, 252, 0.85)';
            ctx.lineWidth = 5;
            ctx.beginPath();
            ctx.arc(0, 0, reach * 0.72, p.slashAngle - 0.9, p.slashAngle + 0.9);
            ctx.stroke();
          }
          ctx.restore();

          // Particles
          for (const pt of particlesRef.current) {
            ctx.globalAlpha = Math.max(0, pt.life / pt.maxLife);
            ctx.fillStyle = pt.color;
            ctx.fillRect(pt.x - pt.size / 2, pt.y - pt.size / 2, pt.size, pt.size);
          }
          ctx.globalAlpha = 1;

          // Floating texts
          ctx.font = 'bold 11px "JetBrains Mono", monospace';
          ctx.textAlign = 'center';
          for (const ft of textsRef.current) {
            ctx.globalAlpha = Math.min(1, ft.life / 16);
            ctx.fillStyle = ft.color;
            ctx.fillText(ft.text, ft.x, ft.y);
          }
          ctx.globalAlpha = 1;

          // Totem flash overlay
          if (p.totemFlash > 0) {
            ctx.fillStyle = `rgba(250, 204, 21, ${(p.totemFlash / 24) * 0.35})`;
            ctx.fillRect(0, 0, ARENA_W, ARENA_H);
          }
        }
      }

      // Sync React HUD at ~10Hz
      if (frame % 6 === 0) {
        const death = entitiesRef.current.find((e) => e.kind === 'death');
        setHudState({
          playerHp: Math.round(p.hp),
          deathDamageTaken: death ? Math.round(death.damageTaken) : 0,
          deathActive: Boolean(death),
          deathPhase: !death ? 0 : death.damageTaken >= 300 ? 3 : death.damageTaken >= 150 ? 2 : 1,
          deathDoubleScythe: Boolean(death?.doubleScythe),
          deathFireActive: firesRef.current.length > 0,
          deathHooded: death ? death.hooded : true,
          entityCount: entitiesRef.current.length,
          fireCount: firesRef.current.length,
          dropsCount: dropsRef.current.length,
        });
      }

      rafId = requestAnimationFrame(loop);
    };

    rafId = requestAnimationFrame(loop);
    return () => cancelAnimationFrame(rafId);
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [locale]);

  const spawnableEggs = ENTITIES.filter((e) => e.spawnEgg);

  return (
    <div className="space-y-4">
      {/* Boss Progress Bar when Death is active */}
      {hudState.deathActive && (
        <div className="rounded-lg border border-red-900/60 bg-[#1a0d0d] px-4 py-3">
          <div className="mb-1.5 flex flex-wrap items-center justify-between gap-2 text-xs">
            <div className="flex items-center gap-2 font-display text-sm font-bold tracking-wider text-red-400">
              <Skull className="h-4 w-4" />
              <span>{t('entity.pussinboots.death').toUpperCase()}</span>
              <span className="font-mono text-[11px] font-normal text-red-300/80">
                Phase {hudState.deathPhase}/3
                {hudState.deathDoubleScythe ? ' · Double Scythe' : ''}
                {hudState.deathFireActive ? ' · Fire Ring' : ''}
              </span>
            </div>
            <span className="font-mono text-red-200">
              DamageTaken: {hudState.deathDamageTaken} / 600
            </span>
          </div>
          <div className="relative h-2.5 w-full overflow-hidden rounded bg-black/70">
            <div
              className="h-full bg-gradient-to-r from-red-700 via-red-500 to-amber-500 transition-all duration-150"
              style={{ width: `${Math.min(100, (hudState.deathDamageTaken / 600) * 100)}%` }}
            />
            {/* Phase markers at 150 (25%) and 300 (50%) */}
            <div className="absolute top-0 bottom-0 left-1/4 w-0.5 bg-white/60" title="150: Double Scythe" />
            <div className="absolute top-0 bottom-0 left-1/2 w-0.5 bg-amber-300/80" title="300: Ring of Fire" />
          </div>
          <div className="mt-1 flex justify-between font-mono text-[10px] text-stone-400">
            <span>0</span>
            <span>150: Double Scythe</span>
            <span>300: Death Fire Ring</span>
            <span>600: Vanish + 2× Scythe</span>
          </div>
        </div>
      )}

      {/* Main Arena + Controls Grid */}
      <div className="grid grid-cols-1 gap-4 lg:grid-cols-[1fr_280px]">
        <div className="overflow-hidden rounded-lg border border-stone-800 bg-[#14100f]">
          {/* Top toolbar */}
          <div className="flex flex-wrap items-center justify-between gap-2 border-b border-stone-800 bg-[#1a1412] px-3 py-2 text-xs">
            <div className="flex items-center gap-3">
              <div className="flex items-center gap-1.5 font-mono text-emerald-400">
                <Heart className="h-3.5 w-3.5 fill-current" />
                <span>{hudState.playerHp}/100</span>
              </div>
              <button
                onClick={healPlayer}
                className="rounded border border-stone-700 bg-stone-900 px-2 py-1 text-[11px] font-medium text-stone-200 transition hover:border-emerald-600 hover:text-emerald-300"
              >
                + Heal (25)
              </button>
              <button
                onClick={() => triggerTotem(false)}
                className="rounded border border-amber-800/60 bg-amber-950/40 px-2 py-1 text-[11px] font-medium text-amber-200 transition hover:bg-amber-900/50"
                title="20% chance to spawn Death + trigger Panic Attack (TickEvents.onUseTotem)"
              >
                Pop Totem (20%)
              </button>
              <button
                onClick={() => triggerTotem(true)}
                className="rounded border border-red-800/60 bg-red-950/40 px-2 py-1 text-[11px] font-medium text-red-200 transition hover:bg-red-900/50"
              >
                Force Ambush
              </button>
            </div>
            <div className="flex items-center gap-2">
              <button
                onClick={onToggleMute}
                className="rounded border border-stone-700 bg-stone-900 p-1.5 text-stone-300 hover:text-white"
                title={muted ? 'Unmute audio' : 'Mute audio'}
              >
                {muted ? <VolumeX className="h-3.5 w-3.5" /> : <Volume2 className="h-3.5 w-3.5" />}
              </button>
              <button
                onClick={resetArena}
                className="flex items-center gap-1 rounded border border-stone-700 bg-stone-900 px-2.5 py-1 text-[11px] text-stone-200 hover:border-stone-500"
              >
                <RotateCcw className="h-3 w-3" /> Reset
              </button>
            </div>
          </div>

          <div className="relative">
            <canvas
              ref={canvasRef}
              width={ARENA_W}
              height={ARENA_H}
              onClick={handleCanvasClick}
              onMouseMove={(e) => {
                const rect = e.currentTarget.getBoundingClientRect();
                mouseRef.current = {
                  x: ((e.clientX - rect.left) / rect.width) * ARENA_W,
                  y: ((e.clientY - rect.top) / rect.height) * ARENA_H,
                };
              }}
              className="block w-full cursor-crosshair select-none"
            />
            <div className="pointer-events-none absolute bottom-2 left-3 rounded bg-black/65 px-2 py-1 font-mono text-[10px] text-stone-400">
              WASD / Arrows: Move · Click: Attack toward cursor
            </div>
          </div>

          {/* Weapon Hotbar */}
          <div className="flex flex-wrap items-center justify-between gap-2 border-t border-stone-800 bg-[#1a1412] px-3 py-2.5">
            <div className="flex flex-wrap items-center gap-1.5">
              {(
                [
                  { id: 'rapier', label: t('item.pussinboots.rapier'), sub: 'Fast', icon: Sword },
                  { id: 'guitar', label: t('item.pussinboots.guitar'), sub: 'OGG Sound', icon: Sparkles },
                  { id: 'scythe', label: t('item.pussinboots.scythe'), sub: 'High Dmg', icon: Flame },
                  { id: 'bow', label: 'Bow (Indirect)', sub: 'Teleports Death', icon: Target },
                ] as const
              ).map((w) => {
                const Icon = w.icon;
                const active = weapon === w.id;
                return (
                  <button
                    key={w.id}
                    onClick={() => setWeapon(w.id)}
                    className={`flex items-center gap-2 rounded border px-2.5 py-1.5 text-left text-xs transition ${
                      active
                        ? 'border-amber-500 bg-amber-500/15 text-amber-100'
                        : 'border-stone-800 bg-stone-950/70 text-stone-300 hover:border-stone-600'
                    }`}
                  >
                    <Icon className="h-3.5 w-3.5 shrink-0" />
                    <div>
                      <div className="font-medium leading-tight">{w.label}</div>
                      <div className="font-mono text-[10px] text-stone-400">{w.sub}</div>
                    </div>
                  </button>
                );
              })}
            </div>

            {hudState.deathActive && (
              <button
                onClick={toggleDeathHood}
                className="flex items-center gap-1.5 rounded border border-stone-700 bg-stone-900 px-2.5 py-1.5 text-xs text-stone-200 hover:border-red-600"
              >
                <Shield className="h-3.5 w-3.5 text-red-400" />
                {hudState.deathHooded ? 'Remove Hood' : 'Equip Hood'}
              </button>
            )}
          </div>
        </div>

        {/* Right Panel: Spawn Eggs + Special Triggers + Feed */}
        <div className="flex flex-col gap-4">
          <div className="rounded-lg border border-stone-800 bg-[#161110] p-3.5">
            <h3 className="mb-2.5 text-xs font-bold tracking-widest text-amber-400/90 uppercase">
              Spawn Eggs
            </h3>
            <div className="grid grid-cols-1 gap-2">
              {spawnableEggs.map((ent) => (
                <button
                  key={ent.id}
                  onClick={() => spawnEntity(ent.id as EntityKind)}
                  className="flex items-center gap-2.5 rounded border border-stone-800 bg-stone-950/60 px-2.5 py-2 text-left text-xs transition hover:border-amber-600/60 hover:bg-stone-900"
                >
                  <SpawnEggIcon
                    primary={ent.spawnEgg!.primary}
                    secondary={ent.spawnEgg!.secondary}
                    size={24}
                  />
                  <div className="min-w-0 flex-1">
                    <div className="truncate font-medium text-stone-100">
                      {t(ent.langKey)}
                    </div>
                    <div className="font-mono text-[10px] text-stone-400">
                      {ent.stats.maxHealth} HP · {ent.stats.attackDamage} ATK
                    </div>
                  </div>
                </button>
              ))}
            </div>

            <div className="mt-3 border-t border-stone-800 pt-3">
              <div className="mb-2 text-[11px] font-semibold text-stone-300">
                Cat Transformation (MixinEntityCat)
              </div>
              <div className="grid grid-cols-2 gap-2">
                <button
                  onClick={() => spawnEntity('red_cat')}
                  className="rounded border border-orange-900/60 bg-orange-950/30 px-2 py-1.5 text-[11px] font-medium text-orange-200 hover:bg-orange-900/40"
                >
                  + Red Cat
                </button>
                <button
                  onClick={dropHatNearPlayer}
                  className="rounded border border-stone-700 bg-stone-900 px-2 py-1.5 text-[11px] font-medium text-stone-200 hover:border-amber-500 disabled:opacity-45"
                >
                  Drop Hat ({craftedHats})
                </button>
              </div>
            </div>
          </div>

          <div className="flex-1 rounded-lg border border-stone-800 bg-[#161110] p-3.5">
            <h3 className="mb-2 text-xs font-bold tracking-widest text-stone-400 uppercase">
              Combat Log
            </h3>
            <ul className="space-y-1.5 font-mono text-[11px] leading-relaxed text-stone-300">
              {eventFeed.map((line, i) => (
                <li
                  key={i}
                  className={i === 0 ? 'text-amber-200' : 'text-stone-400'}
                >
                  {line}
                </li>
              ))}
            </ul>
          </div>
        </div>
      </div>
    </div>
  );
}
