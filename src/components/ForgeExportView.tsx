import { useMemo, useState } from 'react';
import {
  AlertTriangle,
  CheckCircle2,
  Download,
  FileCode2,
  FolderGit2,
  Package,
  Upload,
} from 'lucide-react';
import {
  BINARY_ASSET_PATHS,
  buildForge1201Zip,
  getForge1201Files,
  MIGRATION_NOTES,
} from '../utils/forge1201Generator';

export function ForgeExportView() {
  const [modVersion, setModVersion] = useState('1.0.0');
  const [forgeVersion, setForgeVersion] = useState('47.2.0');
  const [includeAssets, setIncludeAssets] = useState(true);
  const [skillsApiFile, setSkillsApiFile] = useState<File | null>(null);
  const [downloading, setDownloading] = useState(false);
  const [lastExport, setLastExport] = useState<string | null>(null);

  const files = useMemo(
    () => getForge1201Files(modVersion, forgeVersion),
    [modVersion, forgeVersion]
  );
  const [selectedPath, setSelectedPath] = useState(files[0].path);
  const activeFile = files.find((f) => f.path === selectedPath) ?? files[0];

  const handleDownload = async () => {
    setDownloading(true);
    try {
      const { blob, filename, fileCount } = await buildForge1201Zip({
        modVersion: modVersion.trim() || '1.0.0',
        forgeVersion: forgeVersion.trim() || '47.2.0',
        includeAssets,
        skillsApiFile,
      });
      const url = URL.createObjectURL(blob);
      const a = document.createElement('a');
      a.href = url;
      a.download = filename;
      document.body.appendChild(a);
      a.click();
      a.remove();
      URL.revokeObjectURL(url);
      setLastExport(`Downloaded ${filename} (${fileCount} files).`);
    } finally {
      setDownloading(false);
    }
  };

  return (
    <div className="space-y-6">
      {/* Banner + Export Controls */}
      <div className="rounded-lg border border-amber-700/50 bg-[#18120f] p-5">
        <div className="flex flex-wrap items-start justify-between gap-4">
          <div className="max-w-2xl">
            <div className="flex items-center gap-2 font-mono text-xs text-amber-400">
              <Package className="h-4 w-4" />
              MINECRAFT 1.20.1 · FORGE {forgeVersion} · JAVA 17
            </div>
            <h2 className="mt-1 font-display text-2xl font-bold text-stone-100">
              Forge 1.20.1 Project & GitHub JAR Builder
            </h2>
            <p className="mt-2 text-sm leading-relaxed text-stone-300">
              Downloads a complete Forge 1.20.1 Gradle project with all ported Java classes,
              original <code className="font-mono text-xs text-amber-200">.png</code>/{' '}
              <code className="font-mono text-xs text-amber-200">.ogg</code> assets, and a{' '}
              <code className="font-mono text-xs text-amber-200">.github/workflows/build-jar.yml</code>{' '}
              workflow that automatically compiles and outputs the finished playable{' '}
              <code className="font-mono text-xs text-emerald-300">.jar</code> on GitHub Actions.
            </p>
          </div>

          <button
            onClick={handleDownload}
            disabled={downloading}
            className="flex items-center gap-2 rounded-lg border border-amber-400 bg-amber-600 px-5 py-3 text-sm font-semibold text-stone-950 shadow-lg shadow-amber-950/50 transition hover:bg-amber-500 disabled:opacity-60"
          >
            <Download className="h-4 w-4" />
            {downloading ? 'Bundling Project…' : 'Download 1.20.1 GitHub Project (.zip)'}
          </button>
        </div>

        {/* Options Row */}
        <div className="mt-5 grid grid-cols-1 gap-3 border-t border-stone-800 pt-4 md:grid-cols-4">
          <label className="block text-xs">
            <span className="font-mono text-stone-400">Mod Version</span>
            <input
              value={modVersion}
              onChange={(e) => setModVersion(e.target.value)}
              className="mt-1 w-full rounded border border-stone-700 bg-stone-950 px-2.5 py-1.5 font-mono text-xs text-stone-100 focus:border-amber-500 focus:outline-none"
            />
          </label>
          <label className="block text-xs">
            <span className="font-mono text-stone-400">Forge Version</span>
            <input
              value={forgeVersion}
              onChange={(e) => setForgeVersion(e.target.value)}
              className="mt-1 w-full rounded border border-stone-700 bg-stone-950 px-2.5 py-1.5 font-mono text-xs text-stone-100 focus:border-amber-500 focus:outline-none"
            />
          </label>
          <label className="flex flex-col justify-between text-xs">
            <span className="font-mono text-stone-400">Bundle SkillsAPI .jar (optional)</span>
            <div className="mt-1 flex items-center gap-2 rounded border border-dashed border-stone-700 bg-stone-950 px-2.5 py-1.5 text-stone-300 hover:border-amber-500">
              <Upload className="h-3.5 w-3.5 shrink-0 text-amber-400" />
              <span className="truncate font-mono text-[11px]">
                {skillsApiFile ? skillsApiFile.name : 'Choose skillsapi*.jar'}
              </span>
              <input
                type="file"
                accept=".jar"
                className="hidden"
                onChange={(e) => setSkillsApiFile(e.target.files?.[0] ?? null)}
              />
            </div>
          </label>
          <label className="flex items-center gap-2.5 self-end rounded border border-stone-800 bg-stone-950 px-3 py-2 text-xs text-stone-200">
            <input
              type="checkbox"
              checked={includeAssets}
              onChange={(e) => setIncludeAssets(e.target.checked)}
              className="accent-amber-500"
            />
            <span>Include {BINARY_ASSET_PATHS.length} PNG & OGG assets</span>
          </label>
        </div>

        {lastExport && (
          <div className="mt-3 flex items-center gap-2 rounded border border-emerald-800/70 bg-emerald-950/30 px-3 py-2 font-mono text-xs text-emerald-300">
            <CheckCircle2 className="h-4 w-4 shrink-0" />
            <span>{lastExport}</span>
          </div>
        )}

        {/* Honest 3-step note */}
        <div className="mt-4 flex items-start gap-2.5 rounded border border-amber-900/60 bg-black/40 p-3 text-xs text-stone-300">
          <AlertTriangle className="mt-0.5 h-4 w-4 shrink-0 text-amber-400" />
          <div className="space-y-1 leading-relaxed">
            <div className="font-semibold text-amber-200">
              How GitHub builds your finished <code>.jar</code>:
            </div>
            <p>
              Because browsers and this Node.js container do not include Java 17 / ForgeGradle, this export downloads the ready-to-compile Gradle project. Push it to your GitHub repo with your{' '}
              <code className="font-mono text-amber-100">libs/skillsapi-*.jar</code> and your original encrypted{' '}
              <code className="font-mono text-amber-100">.geo.json</code> /{' '}
              <code className="font-mono text-amber-100">.animation.json</code> files, then download the compiled{' '}
              <code className="font-mono text-emerald-300">pussinboots-1.20.1-{modVersion}.jar</code> from the GitHub <strong>Actions</strong> tab (or push a <code className="font-mono">v{modVersion}</code> tag to attach it directly to a Release).
            </p>
          </div>
        </div>
      </div>

      {/* 1.19.2 -> 1.20.1 Porting Checklist */}
      <div className="rounded-lg border border-stone-800 bg-[#161110] p-5">
        <h3 className="mb-3 flex items-center gap-2 font-display text-base font-bold text-stone-100">
          <FolderGit2 className="h-4 w-4 text-amber-400" />
          1.19.2 → 1.20.1 Forge API Changes Applied ({MIGRATION_NOTES.length})
        </h3>
        <div className="overflow-x-auto rounded border border-stone-800 bg-stone-950/60">
          <table className="w-full text-left text-xs">
            <thead className="border-b border-stone-800 bg-stone-900 font-mono text-[11px] text-stone-400">
              <tr>
                <th className="px-3 py-2 font-medium">1.19.2 API</th>
                <th className="px-3 py-2 font-medium">1.20.1 Replacement</th>
                <th className="px-3 py-2 font-medium">Files</th>
                <th className="px-3 py-2 font-medium">Why</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-stone-800/60 text-stone-300">
              {MIGRATION_NOTES.map((note) => (
                <tr key={note.from}>
                  <td className="px-3 py-2 font-mono text-[11px] text-red-300/90">{note.from}</td>
                  <td className="px-3 py-2 font-mono text-[11px] text-emerald-300">{note.to}</td>
                  <td className="px-3 py-2 font-mono text-[11px] text-amber-200">{note.file}</td>
                  <td className="px-3 py-2 text-stone-400">{note.reason}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>

      {/* Interactive Generated File Browser */}
      <div className="grid grid-cols-1 gap-4 lg:grid-cols-[310px_1fr]">
        <div className="max-h-[480px] overflow-y-auto rounded-lg border border-stone-800 bg-[#161110] p-3">
          <div className="mb-2 px-1 font-mono text-[11px] font-semibold tracking-wider text-stone-400 uppercase">
            Included Files ({files.length})
          </div>
          <div className="space-y-1">
            {files.map((f) => {
              const active = f.path === activeFile.path;
              const short = f.path.replace('src/main/java/org/astemir/pussinboots/', 'java/…/').replace('src/main/resources/', 'res/');
              return (
                <button
                  key={f.path}
                  onClick={() => setSelectedPath(f.path)}
                  className={`flex w-full items-center gap-2 rounded border px-2.5 py-1.5 text-left font-mono text-[11px] transition ${
                    active
                      ? 'border-amber-500/80 bg-amber-500/15 text-amber-100'
                      : 'border-transparent text-stone-300 hover:bg-stone-900'
                  }`}
                  title={f.path}
                >
                  <FileCode2 className="h-3.5 w-3.5 shrink-0 text-stone-400" />
                  <span className="truncate">{short}</span>
                </button>
              );
            })}
          </div>
        </div>

        <div className="flex max-h-[480px] flex-col overflow-hidden rounded-lg border border-stone-800 bg-[#110d0c]">
          <div className="border-b border-stone-800 bg-[#1a1412] px-4 py-2.5">
            <div className="font-mono text-xs font-semibold text-amber-200">
              {activeFile.path}
            </div>
            <div className="mt-0.5 text-xs text-stone-400">{activeFile.summary}</div>
          </div>
          <pre className="flex-1 overflow-auto p-4 font-mono text-[11px] leading-relaxed text-stone-200">
            <code>{activeFile.content}</code>
          </pre>
        </div>
      </div>
    </div>
  );
}
