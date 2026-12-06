// Real OGG sound playback with pitch variance matching the original Minecraft Forge mod

const SOUND_PATHS = {
  guitar: '/mod-assets/sounds/item/guitar.ogg',
  heartbeat0: '/mod-assets/sounds/misc/heartbeat_0.ogg',
  heartbeat1: '/mod-assets/sounds/misc/heartbeat_1.ogg',
} as const;

let audioCtx: AudioContext | null = null;
const bufferCache = new Map<string, AudioBuffer>();

function getAudioContext(): AudioContext | null {
  if (typeof window === 'undefined') return null;
  if (!audioCtx) {
    const Ctx = window.AudioContext || (window as unknown as { webkitAudioContext: typeof AudioContext }).webkitAudioContext;
    if (Ctx) {
      audioCtx = new Ctx();
    }
  }
  if (audioCtx && audioCtx.state === 'suspended') {
    audioCtx.resume().catch(() => {});
  }
  return audioCtx;
}

async function loadBuffer(url: string): Promise<AudioBuffer | null> {
  if (bufferCache.has(url)) return bufferCache.get(url)!;
  const ctx = getAudioContext();
  if (!ctx) return null;
  try {
    const res = await fetch(url);
    if (!res.ok) return null;
    const arr = await res.arrayBuffer();
    const decoded = await ctx.decodeAudioData(arr);
    bufferCache.set(url, decoded);
    return decoded;
  } catch {
    return null;
  }
}

async function playOgg(url: string, pitch = 1.0, volume = 0.85): Promise<void> {
  const ctx = getAudioContext();
  if (ctx) {
    const buf = await loadBuffer(url);
    if (buf) {
      const src = ctx.createBufferSource();
      src.buffer = buf;
      src.playbackRate.value = pitch;
      const gain = ctx.createGain();
      gain.gain.value = volume;
      src.connect(gain);
      gain.connect(ctx.destination);
      src.start();
      return;
    }
  }
  // Fallback HTMLAudioElement
  try {
    const el = new Audio(url);
    el.volume = volume;
    el.playbackRate = pitch;
    await el.play();
  } catch {
    // Autoplay blocked or unsupported codec
  }
}

export function playGuitarSound(customPitch?: number): number {
  const pitch = customPitch ?? 0.9 + Math.random() * 0.3; // ItemGuitar.java: RandomUtils.randomFloat(0.9F, 1.2F)
  void playOgg(SOUND_PATHS.guitar, pitch, 0.9);
  return pitch;
}

export function playHeartbeatSound(variant?: 0 | 1, customPitch?: number): { variant: 0 | 1; pitch: number } {
  const v: 0 | 1 = variant ?? (Math.random() < 0.5 ? 0 : 1);
  const pitch = customPitch ?? 0.75 + Math.random() * 0.25; // TickEvents.java: RandomUtils.randomFloat(0.75F, 1.0F)
  void playOgg(v === 0 ? SOUND_PATHS.heartbeat0 : SOUND_PATHS.heartbeat1, pitch, 0.9);
  return { variant: v, pitch };
}

export function playSlashSynth(pitch = 1.95): void {
  const ctx = getAudioContext();
  if (!ctx) return;
  const now = ctx.currentTime;
  const osc = ctx.createOscillator();
  const gain = ctx.createGain();
  osc.type = 'sawtooth';
  osc.frequency.setValueAtTime(320 * (pitch / 1.9), now);
  osc.frequency.exponentialRampToValueAtTime(90, now + 0.09);
  gain.gain.setValueAtTime(0.08, now);
  gain.gain.exponentialRampToValueAtTime(0.001, now + 0.095);
  osc.connect(gain);
  gain.connect(ctx.destination);
  osc.start(now);
  osc.stop(now + 0.1);
}

export function playFireWhooshSynth(): void {
  const ctx = getAudioContext();
  if (!ctx) return;
  const now = ctx.currentTime;
  const bufferSize = ctx.sampleRate * 0.5;
  const buffer = ctx.createBuffer(1, bufferSize, ctx.sampleRate);
  const data = buffer.getChannelData(0);
  for (let i = 0; i < bufferSize; i++) {
    data[i] = (Math.random() * 2 - 1) * Math.exp(-i / (ctx.sampleRate * 0.18));
  }
  const noise = ctx.createBufferSource();
  noise.buffer = buffer;
  const filter = ctx.createBiquadFilter();
  filter.type = 'lowpass';
  filter.frequency.setValueAtTime(900, now);
  filter.frequency.exponentialRampToValueAtTime(160, now + 0.5);
  const gain = ctx.createGain();
  gain.gain.setValueAtTime(0.22, now);
  gain.gain.exponentialRampToValueAtTime(0.001, now + 0.5);
  noise.connect(filter);
  filter.connect(gain);
  gain.connect(ctx.destination);
  noise.start(now);
}
