import { useEffect, useState } from 'react';
import { BookOpen, Globe, Hammer, HeartPulse, Package, Swords } from 'lucide-react';
import { ArenaView } from './components/ArenaView';
import { BestiaryView } from './components/BestiaryView';
import { CraftingAndItemsView } from './components/CraftingAndItemsView';
import { ForgeExportView } from './components/ForgeExportView';
import { Locale, TRANSLATIONS } from './data/modData';
import { playHeartbeatSound } from './utils/audio';

type TabId = 'arena' | 'bestiary' | 'crafting' | 'export';

export default function App() {
  const [tab, setTab] = useState<TabId>('export');
  const [locale, setLocale] = useState<Locale>('en_us');
  const [panicTicks, setPanicTicks] = useState(0);
  const [panicPhase, setPanicPhase] = useState(0);
  const [muted, setMuted] = useState(false);
  const [craftedHats, setCraftedHats] = useState(1);
  const [collectedDrops, setCollectedDrops] = useState({ scythe: 0, rapier: 0 });

  const t = (key: string) => TRANSLATIONS[locale][key] ?? key;

  // TickEvents.java: 20 ticks/sec Panic Attack countdown + heartbeat every 20 ticks
  useEffect(() => {
    if (panicTicks <= 0) return;
    const interval = window.setInterval(() => {
      setPanicTicks((prev) => {
        if (prev <= 1) return 0;
        if (prev % 20 === 0 && !muted) {
          playHeartbeatSound();
        }
        return prev - 1;
      });
      setPanicPhase((p) => p + 1);
    }, 50);
    return () => window.clearInterval(interval);
  }, [panicTicks > 0, muted]);

  // ClientEvents.java:109-120 exact camera tremor & zoom pulse during Panic Attack
  const panicActive = panicTicks > 0;
  const shakeX = panicActive ? Math.cos(panicPhase * 0.15) * 4 : 0;
  const shakeY = panicActive ? Math.sin(panicPhase * 0.25) * 3 : 0;
  const zoom = panicActive ? 1 + Math.sin(panicPhase * 0.225) * 0.012 : 1;
  const overlayAlpha = panicActive ? 0.14 + Math.sin(panicPhase / 2) * 0.07 : 0;

  return (
    <div className="relative min-h-screen overflow-x-hidden bg-[#0e0b0a] text-[#f3ece4]">
      {/* Panic Attack pulsing vignette overlay (ClientEvents.onRenderGuiPost) */}
      {panicActive && (
        <div
          className="pointer-events-none fixed inset-0 z-50 transition-opacity duration-75"
          style={{
            background: `radial-gradient(circle, rgba(0,0,0,${overlayAlpha}) 35%, rgba(69,10,10,${overlayAlpha + 0.32}) 100%)`,
          }}
        />
      )}

      <div
        className="transition-transform duration-75"
        style={
          panicActive
            ? { transform: `translate3d(${shakeX}px, ${shakeY}px, 0) scale(${zoom})` }
            : undefined
        }
      >
        {/* Header */}
        <header className="border-b border-stone-800/90 bg-[#140f0e]">
          <div className="mx-auto flex max-w-6xl flex-wrap items-center justify-between gap-4 px-4 py-4">
            <div className="flex items-center gap-3">
              <div className="flex h-10 w-10 items-center justify-center rounded-lg border border-amber-700/60 bg-gradient-to-br from-amber-600/30 to-red-900/40">
                <Swords className="h-5 w-5 text-amber-400" />
              </div>
              <div>
                <h1 className="font-display text-lg font-extrabold tracking-wide text-stone-100 sm:text-xl">
                  {t('entity.pussinboots.puss_in_boots')}
                </h1>
                <p className="font-mono text-[11px] text-stone-400">
                  Minecraft 1.19.2 Forge Mod · Web Edition (by Astemir)
                </p>
              </div>
            </div>

            <div className="flex flex-wrap items-center gap-2">
              <button
                onClick={() => setPanicTicks(panicActive ? 0 : 400)}
                className={`flex items-center gap-1.5 rounded border px-3 py-1.5 text-xs font-medium transition ${
                  panicActive
                    ? 'border-red-500 bg-red-600/25 text-red-200'
                    : 'border-stone-700 bg-stone-900 text-stone-300 hover:border-red-700 hover:text-red-200'
                }`}
              >
                <HeartPulse className={`h-3.5 w-3.5 ${panicActive ? 'animate-pulse text-red-400' : ''}`} />
                <span>
                  {t('effect.pussinboots.panic_attack')}
                  {panicActive ? ` (${Math.ceil(panicTicks / 20)}s)` : ''}
                </span>
              </button>

              <button
                onClick={() => setLocale((l) => (l === 'en_us' ? 'ru_ru' : 'en_us'))}
                className="flex items-center gap-1.5 rounded border border-stone-700 bg-stone-900 px-2.5 py-1.5 font-mono text-xs text-stone-200 hover:border-amber-600"
                title="Switch mod localization (en_us.json / ru_ru.json)"
              >
                <Globe className="h-3.5 w-3.5 text-amber-400" />
                {locale === 'en_us' ? 'EN' : 'RU'}
              </button>
            </div>
          </div>

          {/* Navigation Tabs */}
          <div className="mx-auto flex max-w-6xl gap-1 overflow-x-auto px-4">
            {(
              [
                { id: 'arena', label: 'Combat Arena', icon: Swords },
                { id: 'bestiary', label: 'Bestiary & Textures', icon: BookOpen },
                { id: 'crafting', label: 'Items, Crafting & Audio', icon: Hammer },
                { id: 'export', label: 'Forge 1.20.1 Export', icon: Package },
              ] as const
            ).map((item) => {
              const Icon = item.icon;
              const active = tab === item.id;
              return (
                <button
                  key={item.id}
                  onClick={() => setTab(item.id)}
                  className={`flex items-center gap-2 border-b-2 px-4 py-2.5 text-xs font-semibold tracking-wide transition sm:text-sm ${
                    active
                      ? 'border-amber-500 text-amber-300'
                      : 'border-transparent text-stone-400 hover:text-stone-200'
                  }`}
                >
                  <Icon className="h-4 w-4" />
                  {item.label}
                </button>
              );
            })}
          </div>
        </header>

        {/* Main Content */}
        <main className="mx-auto max-w-6xl px-4 py-6">
          {tab === 'arena' && (
            <ArenaView
              locale={locale}
              panicTicks={panicTicks}
              onTriggerPanic={setPanicTicks}
              craftedHats={craftedHats}
              onConsumeHat={() => setCraftedHats((h) => Math.max(0, h - 1))}
              onCollectDrop={(kind) =>
                setCollectedDrops((prev) => ({ ...prev, [kind]: prev[kind] + 1 }))
              }
              muted={muted}
              onToggleMute={() => setMuted((m) => !m)}
            />
          )}

          {tab === 'bestiary' && <BestiaryView locale={locale} />}

          {tab === 'crafting' && (
            <CraftingAndItemsView
              locale={locale}
              craftedHats={craftedHats}
              collectedDrops={collectedDrops}
              onCraftHat={() => setCraftedHats((h) => h + 1)}
            />
          )}

          {tab === 'export' && <ForgeExportView />}
        </main>
      </div>
    </div>
  );
}
