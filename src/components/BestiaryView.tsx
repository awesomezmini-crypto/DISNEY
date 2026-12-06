import { useState } from 'react';
import { Eye, Film, Shield, Sword, Zap } from 'lucide-react';
import { ENTITIES, Locale, TRANSLATIONS } from '../data/modData';
import { SpawnEggIcon } from './SpawnEggIcon';

interface BestiaryViewProps {
  locale: Locale;
}

export function BestiaryView({ locale }: BestiaryViewProps) {
  const t = (key: string) => TRANSLATIONS[locale][key] ?? key;
  const [selectedId, setSelectedId] = useState(ENTITIES[0].id);
  const [texIdx, setTexIdx] = useState(0);

  const entity = ENTITIES.find((e) => e.id === selectedId) ?? ENTITIES[0];
  const activeTex = entity.textures[texIdx] ?? entity.textures[0];

  const handleSelect = (id: typeof selectedId) => {
    setSelectedId(id);
    setTexIdx(0);
  };

  return (
    <div className="grid grid-cols-1 gap-5 lg:grid-cols-[260px_1fr]">
      {/* Entity List */}
      <div className="space-y-2">
        {ENTITIES.map((ent) => {
          const active = ent.id === entity.id;
          return (
            <button
              key={ent.id}
              onClick={() => handleSelect(ent.id)}
              className={`flex w-full items-center gap-3 rounded-lg border px-3 py-3 text-left transition ${
                active
                  ? 'border-amber-500/80 bg-[#201714] text-white'
                  : 'border-stone-800 bg-[#161110] text-stone-300 hover:border-stone-600'
              }`}
            >
              {ent.spawnEgg ? (
                <SpawnEggIcon
                  primary={ent.spawnEgg.primary}
                  secondary={ent.spawnEgg.secondary}
                  size={28}
                />
              ) : (
                <div className="flex h-7 w-7 items-center justify-center rounded bg-red-950/70 text-red-400">
                  <Zap className="h-4 w-4" />
                </div>
              )}
              <div className="min-w-0">
                <div className="truncate font-display text-sm font-bold">
                  {t(ent.langKey)}
                </div>
                <div className="truncate font-mono text-[10px] text-stone-400">
                  {ent.registryId}
                </div>
              </div>
            </button>
          );
        })}

        {/* Panic Attack Effect Card */}
        <div className="mt-4 rounded-lg border border-red-900/50 bg-[#190e0e] p-3.5">
          <div className="flex items-center gap-3">
            <img
              src="/mod-assets/textures/mob_effect/panic_attack.png"
              alt="Panic Attack Icon"
              className="pixelated h-10 w-10 rounded border border-red-800/60 bg-black/50 p-1"
            />
            <div>
              <div className="font-display text-sm font-bold text-red-300">
                {t('effect.pussinboots.panic_attack')}
              </div>
              <div className="font-mono text-[10px] text-red-400/80">
                HARMFUL · -10% Speed
              </div>
            </div>
          </div>
          <p className="mt-2.5 text-xs leading-relaxed text-stone-300">
            Cancels all player healing, shakes camera FOV, dims the sky, pulses a dark overlay, and plays heartbeat audio every 20 ticks.
          </p>
        </div>
      </div>

      {/* Entity Detail */}
      <div className="space-y-5 rounded-lg border border-stone-800 bg-[#161110] p-5">
        <div className="flex flex-wrap items-start justify-between gap-4 border-b border-stone-800 pb-4">
          <div>
            <div className="font-mono text-xs text-amber-400">{entity.role}</div>
            <h2 className="mt-0.5 font-display text-2xl font-bold text-stone-100">
              {t(entity.langKey)}
            </h2>
            <p className="mt-2 max-w-2xl text-sm leading-relaxed text-stone-300">
              {entity.summary}
            </p>
          </div>
          <div className="rounded border border-stone-800 bg-stone-950 px-3 py-2 font-mono text-xs text-stone-300">
            Hitbox: {entity.hitbox.width} × {entity.hitbox.height} blocks
          </div>
        </div>

        {/* Attributes Row */}
        <div className="grid grid-cols-2 gap-3 sm:grid-cols-3 lg:grid-cols-6">
          {[
            { label: 'Max Health', val: entity.stats.maxHealth },
            { label: 'Attack Dmg', val: entity.stats.attackDamage },
            { label: 'Speed', val: entity.stats.movementSpeed },
            { label: 'Armor', val: entity.stats.armor },
            { label: 'Follow Range', val: entity.stats.followRange },
            { label: 'KB Resist', val: entity.stats.knockbackResistance },
          ].map((st) => (
            <div
              key={st.label}
              className="rounded border border-stone-800 bg-stone-950/70 p-2.5"
            >
              <div className="text-[10px] tracking-wide text-stone-400 uppercase">
                {st.label}
              </div>
              <div className="mt-0.5 font-mono text-base font-semibold text-amber-200">
                {st.val}
              </div>
            </div>
          ))}
        </div>

        {/* Texture Viewer + Mechanics */}
        <div className="grid grid-cols-1 gap-5 xl:grid-cols-[300px_1fr]">
          <div className="rounded-lg border border-stone-800 bg-stone-950 p-3.5">
            <div className="mb-2 flex items-center justify-between text-xs text-stone-400">
              <span className="flex items-center gap-1.5 font-medium text-stone-200">
                <Eye className="h-3.5 w-3.5 text-amber-400" />
                Original Texture Sheet
              </span>
              <span className="font-mono text-[10px]">{activeTex.size}</span>
            </div>
            <div className="flex aspect-square items-center justify-center overflow-hidden rounded border border-stone-800 bg-[#0d0a09] p-3">
              <img
                src={activeTex.path}
                alt={`${t(entity.langKey)} - ${activeTex.label}`}
                className="pixelated h-full w-full object-contain"
              />
            </div>
            {entity.textures.length > 1 && (
              <div className="mt-2.5 flex flex-wrap gap-1.5">
                {entity.textures.map((tx, idx) => (
                  <button
                    key={tx.path}
                    onClick={() => setTexIdx(idx)}
                    className={`rounded border px-2 py-1 text-[11px] transition ${
                      idx === texIdx
                        ? 'border-amber-500 bg-amber-500/15 text-amber-200'
                        : 'border-stone-800 bg-stone-900 text-stone-400 hover:text-stone-200'
                    }`}
                  >
                    {tx.label}
                  </button>
                ))}
              </div>
            )}
            <p className="mt-2 font-mono text-[10px] text-stone-500">
              Note: 3D .geo.json models use encrypted SkillsAPI format (isEncrypted = true) and cannot be loaded directly in WebGL.
            </p>
          </div>

          <div className="space-y-4">
            <div>
              <h3 className="mb-2 flex items-center gap-1.5 text-xs font-bold tracking-widest text-amber-400 uppercase">
                <Shield className="h-3.5 w-3.5" /> Source Mechanics & Drops
              </h3>
              <ul className="space-y-2 text-sm text-stone-300">
                {entity.mechanics.map((m, i) => (
                  <li
                    key={i}
                    className="rounded border border-stone-800/80 bg-stone-950/50 px-3 py-2 text-xs leading-relaxed"
                  >
                    {m}
                  </li>
                ))}
              </ul>
              <div className="mt-2.5 flex items-center gap-2 text-xs text-stone-400">
                <Sword className="h-3.5 w-3.5 text-amber-400" />
                <span>Drops:</span>
                <span className="font-mono text-stone-200">{entity.drops.join(', ')}</span>
              </div>
            </div>

            {entity.animations.length > 0 && (
              <div>
                <h3 className="mb-2 flex items-center gap-1.5 text-xs font-bold tracking-widest text-stone-400 uppercase">
                  <Film className="h-3.5 w-3.5" /> Registered Animations ({entity.animations.length})
                </h3>
                <div className="max-h-56 overflow-y-auto rounded border border-stone-800 bg-stone-950/60">
                  <table className="w-full text-left font-mono text-[11px]">
                    <thead className="sticky top-0 border-b border-stone-800 bg-stone-900 text-stone-400">
                      <tr>
                        <th className="px-3 py-1.5 font-medium">Animation ID</th>
                        <th className="px-3 py-1.5 font-medium">Duration</th>
                        <th className="px-3 py-1.5 font-medium">Mode</th>
                        <th className="px-3 py-1.5 font-medium">Layer</th>
                      </tr>
                    </thead>
                    <tbody className="divide-y divide-stone-800/60 text-stone-300">
                      {entity.animations.map((anim) => (
                        <tr key={anim.id}>
                          <td className="px-3 py-1.5 text-amber-100">{anim.id}</td>
                          <td className="px-3 py-1.5">{anim.duration.toFixed(2)}s</td>
                          <td className="px-3 py-1.5 text-stone-400">{anim.loop}</td>
                          <td className="px-3 py-1.5 text-stone-400">{anim.layer}</td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  );
}
