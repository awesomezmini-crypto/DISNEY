import { useState } from 'react';
import { ArrowRight, Check, Music, RotateCcw, Sparkles, Volume2 } from 'lucide-react';
import {
  HAT_INGREDIENTS,
  IngredientId,
  ITEMS,
  Locale,
  TRANSLATIONS,
} from '../data/modData';
import { playGuitarSound, playHeartbeatSound } from '../utils/audio';

interface CraftingAndItemsViewProps {
  locale: Locale;
  craftedHats: number;
  collectedDrops: { scythe: number; rapier: number };
  onCraftHat: () => void;
}

const RARITY_COLOR = {
  COMMON: 'text-stone-200 border-stone-700',
  RARE: 'text-sky-300 border-sky-800/70',
  EPIC: 'text-fuchsia-300 border-fuchsia-800/70',
};

export function CraftingAndItemsView({
  locale,
  craftedHats,
  collectedDrops,
  onCraftHat,
}: CraftingAndItemsViewProps) {
  const t = (key: string) => TRANSLATIONS[locale][key] ?? key;

  const [grid, setGrid] = useState<(IngredientId | null)[]>(Array(9).fill(null));
  const [selectedBrush, setSelectedBrush] = useState<IngredientId>('leather');
  const [lastSound, setLastSound] = useState<string>('');

  const counts: Record<IngredientId, number> = {
    feather: 0,
    leather: 0,
    black_dye: 0,
  };
  for (const cell of grid) {
    if (cell) counts[cell]++;
  }

  // Exact shapeless recipe from data/pussinboots/recipes/puss_hat.json
  const canCraft =
    counts.feather === 1 && counts.leather === 4 && counts.black_dye === 1;

  const toggleSlot = (idx: number) => {
    setGrid((prev) => {
      const next = [...prev];
      next[idx] = next[idx] === selectedBrush ? null : selectedBrush;
      return next;
    });
  };

  const autoFill = () => {
    setGrid([
      'feather', 'leather', 'black_dye',
      'leather', 'leather', 'leather',
      null, null, null,
    ]);
  };

  const handleCraft = () => {
    if (!canCraft) return;
    onCraftHat();
    setGrid(Array(9).fill(null));
  };

  return (
    <div className="space-y-6">
      {/* Top Row: Crafting Table + Soundboard */}
      <div className="grid grid-cols-1 gap-5 lg:grid-cols-[1.25fr_0.75fr]">
        {/* Shapeless Crafting Table */}
        <div className="rounded-lg border border-stone-800 bg-[#161110] p-5">
          <div className="mb-4 flex flex-wrap items-center justify-between gap-2">
            <div>
              <h2 className="font-display text-lg font-bold text-stone-100">
                Crafting: {t('item.pussinboots.puss_hat')}
              </h2>
              <p className="font-mono text-xs text-stone-400">
                minecraft:crafting_shapeless · 1× Feather, 4× Leather, 1× Black Dye
              </p>
            </div>
            <div className="flex gap-2">
              <button
                onClick={autoFill}
                className="flex items-center gap-1 rounded border border-amber-700/60 bg-amber-950/40 px-2.5 py-1 text-xs text-amber-200 hover:bg-amber-900/40"
              >
                <Sparkles className="h-3.5 w-3.5" /> Auto-Fill
              </button>
              <button
                onClick={() => setGrid(Array(9).fill(null))}
                className="flex items-center gap-1 rounded border border-stone-700 bg-stone-900 px-2.5 py-1 text-xs text-stone-300 hover:text-white"
              >
                <RotateCcw className="h-3.5 w-3.5" /> Clear
              </button>
            </div>
          </div>

          {/* Ingredient Brush Selector */}
          <div className="mb-4 flex flex-wrap gap-2">
            {HAT_INGREDIENTS.map((ing) => {
              const active = selectedBrush === ing.id;
              const ok = counts[ing.id] === ing.requiredCount;
              return (
                <button
                  key={ing.id}
                  onClick={() => setSelectedBrush(ing.id)}
                  className={`flex items-center gap-2 rounded border px-3 py-1.5 text-xs transition ${
                    active
                      ? 'border-amber-500 bg-amber-500/15 text-white'
                      : 'border-stone-800 bg-stone-950 text-stone-300 hover:border-stone-600'
                  }`}
                >
                  <span
                    className="h-3.5 w-3.5 rounded-sm border border-white/20"
                    style={{ backgroundColor: ing.color }}
                  />
                  <span>{ing.name}</span>
                  <span
                    className={`font-mono text-[11px] ${
                      ok ? 'text-emerald-400' : 'text-stone-400'
                    }`}
                  >
                    {counts[ing.id]}/{ing.requiredCount}
                  </span>
                  {ok && <Check className="h-3 w-3 text-emerald-400" />}
                </button>
              );
            })}
          </div>

          {/* 3x3 Grid -> Result */}
          <div className="flex flex-wrap items-center justify-center gap-6 rounded-lg border border-stone-800 bg-[#0f0c0b] p-5">
            <div className="grid grid-cols-3 gap-2">
              {grid.map((cell, idx) => {
                const ing = HAT_INGREDIENTS.find((i) => i.id === cell);
                return (
                  <button
                    key={idx}
                    onClick={() => toggleSlot(idx)}
                    className="flex h-16 w-16 flex-col items-center justify-center rounded border-2 border-stone-700 bg-[#1e1917] transition hover:border-amber-500/70"
                    title={ing ? `Remove ${ing.name}` : `Place ${selectedBrush}`}
                  >
                    {ing ? (
                      <>
                        <span
                          className="h-7 w-7 rounded border-2 shadow-inner"
                          style={{
                            backgroundColor: ing.color,
                            borderColor: ing.accent,
                          }}
                        />
                        <span className="mt-1 font-mono text-[9px] text-stone-300">
                          {ing.name.split(' ')[0]}
                        </span>
                      </>
                    ) : (
                      <span className="text-[10px] text-stone-600">+</span>
                    )}
                  </button>
                );
              })}
            </div>

            <ArrowRight className="h-7 w-7 text-stone-500" />

            <div className="flex flex-col items-center gap-2">
              <button
                onClick={handleCraft}
                disabled={!canCraft}
                className={`flex h-20 w-20 flex-col items-center justify-center rounded border-2 transition ${
                  canCraft
                    ? 'cursor-pointer border-amber-400 bg-amber-950/50 shadow-lg shadow-amber-900/40 hover:scale-105'
                    : 'cursor-not-allowed border-stone-800 bg-stone-950 opacity-50'
                }`}
              >
                <div className="relative h-9 w-12">
                  <div className="absolute bottom-1 left-0 right-0 h-3 rounded-full bg-stone-900 ring-1 ring-stone-500" />
                  <div className="absolute bottom-3 left-2.5 right-2.5 h-5 rounded-t bg-stone-800 ring-1 ring-stone-600" />
                  <div className="absolute top-0 right-1 h-2.5 w-5 rotate-[-18deg] rounded-full bg-amber-400" />
                </div>
                <span className="mt-1 font-mono text-[10px] text-amber-200">
                  {canCraft ? 'CRAFT' : 'LOCKED'}
                </span>
              </button>
              <div className="font-mono text-xs text-stone-300">
                Owned: <span className="text-amber-300">{craftedHats}</span>
              </div>
              <div className="max-w-[160px] text-center text-[11px] text-stone-400">
                Drop in the Arena near a Red Cat to summon Puss In Boots.
              </div>
            </div>
          </div>
        </div>

        {/* Real OGG Soundboard */}
        <div className="rounded-lg border border-stone-800 bg-[#161110] p-5">
          <h2 className="flex items-center gap-2 font-display text-lg font-bold text-stone-100">
            <Music className="h-4 w-4 text-amber-400" /> Mod Soundboard
          </h2>
          <p className="mt-1 font-mono text-xs text-stone-400">
            Original Vorbis OGG files from sounds.json
          </p>

          <div className="mt-4 space-y-2.5">
            <button
              onClick={() => {
                const pitch = playGuitarSound();
                setLastSound(`pussinboots:item.guitar (pitch ${pitch.toFixed(2)}×)`);
              }}
              className="flex w-full items-center justify-between rounded border border-amber-800/60 bg-amber-950/30 px-3.5 py-3 text-left text-xs transition hover:bg-amber-900/40"
            >
              <div>
                <div className="font-semibold text-amber-100">Guitar Hit (Random Pitch)</div>
                <div className="font-mono text-[10px] text-stone-400">
                  item/guitar.ogg · 0.90–1.20×
                </div>
              </div>
              <Volume2 className="h-4 w-4 text-amber-400" />
            </button>

            <button
              onClick={() => {
                const res = playHeartbeatSound(0);
                setLastSound(`misc/heartbeat_0.ogg (pitch ${res.pitch.toFixed(2)}×)`);
              }}
              className="flex w-full items-center justify-between rounded border border-red-900/60 bg-red-950/30 px-3.5 py-3 text-left text-xs transition hover:bg-red-900/40"
            >
              <div>
                <div className="font-semibold text-red-100">Heartbeat 0</div>
                <div className="font-mono text-[10px] text-stone-400">
                  misc/heartbeat_0.ogg · 0.75–1.00×
                </div>
              </div>
              <Volume2 className="h-4 w-4 text-red-400" />
            </button>

            <button
              onClick={() => {
                const res = playHeartbeatSound(1);
                setLastSound(`misc/heartbeat_1.ogg (pitch ${res.pitch.toFixed(2)}×)`);
              }}
              className="flex w-full items-center justify-between rounded border border-red-900/60 bg-red-950/30 px-3.5 py-3 text-left text-xs transition hover:bg-red-900/40"
            >
              <div>
                <div className="font-semibold text-red-100">Heartbeat 1</div>
                <div className="font-mono text-[10px] text-stone-400">
                  misc/heartbeat_1.ogg · 0.75–1.00×
                </div>
              </div>
              <Volume2 className="h-4 w-4 text-red-400" />
            </button>
          </div>

          {lastSound && (
            <div className="mt-3 rounded border border-stone-800 bg-stone-950 px-3 py-2 font-mono text-[11px] text-amber-200">
              Playing: {lastSound}
            </div>
          )}

          <div className="mt-4 border-t border-stone-800 pt-3">
            <div className="text-xs font-semibold text-stone-300">Arena Loot Collected</div>
            <div className="mt-2 grid grid-cols-2 gap-2 font-mono text-xs">
              <div className="rounded border border-stone-800 bg-stone-950 px-2.5 py-1.5">
                Scythes: <span className="text-fuchsia-300">{collectedDrops.scythe}</span>
              </div>
              <div className="rounded border border-stone-800 bg-stone-950 px-2.5 py-1.5">
                Rapiers: <span className="text-sky-300">{collectedDrops.rapier}</span>
              </div>
            </div>
          </div>
        </div>
      </div>

      {/* Item Specs Grid */}
      <div>
        <h2 className="mb-3 font-display text-lg font-bold text-stone-100">
          Weapons & Equipment
        </h2>
        <div className="grid grid-cols-1 gap-4 md:grid-cols-2 xl:grid-cols-4">
          {ITEMS.map((item) => (
            <div
              key={item.id}
              className={`rounded-lg border bg-[#161110] p-4 ${RARITY_COLOR[item.rarity]}`}
            >
              <div className="flex items-start justify-between gap-2">
                <h3 className="font-display text-base font-bold">
                  {t(item.langKey)}
                </h3>
                <span className="rounded border border-current/30 px-1.5 py-0.5 font-mono text-[10px]">
                  {item.rarity}
                </span>
              </div>
              <div className="mt-0.5 font-mono text-[10px] text-stone-400">
                {item.registryId}
              </div>

              <div className="mt-3 grid grid-cols-2 gap-2 font-mono text-xs text-stone-300">
                <div className="rounded bg-stone-950/70 px-2 py-1.5">
                  <div className="text-[9px] text-stone-500">TYPE</div>
                  {item.category}
                </div>
                <div className="rounded bg-stone-950/70 px-2 py-1.5">
                  <div className="text-[9px] text-stone-500">TIER</div>
                  {item.tier}
                </div>
                {item.attackDamage > 0 && (
                  <>
                    <div className="rounded bg-stone-950/70 px-2 py-1.5">
                      <div className="text-[9px] text-stone-500">DAMAGE</div>
                      {item.attackDamage} (+{item.attackBonus})
                    </div>
                    <div className="rounded bg-stone-950/70 px-2 py-1.5">
                      <div className="text-[9px] text-stone-500">SPEED</div>
                      {item.attackSpeed.toFixed(1)}/s
                    </div>
                  </>
                )}
              </div>

              {item.special && (
                <p className="mt-3 text-xs leading-relaxed text-stone-300">
                  {item.special}
                </p>
              )}
              <div className="mt-2 font-mono text-[10px] text-stone-400">
                Obtain: {item.obtain}
              </div>
            </div>
          ))}
        </div>
      </div>
    </div>
  );
}
