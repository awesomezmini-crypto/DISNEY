interface SpawnEggIconProps {
  primary: string;
  secondary: string;
  size?: number;
  className?: string;
}

export function SpawnEggIcon({ primary, secondary, size = 28, className = '' }: SpawnEggIconProps) {
  return (
    <svg
      width={size}
      height={size}
      viewBox="0 0 16 16"
      shapeRendering="crispEdges"
      className={className}
      aria-hidden="true"
    >
      {/* Egg silhouette */}
      <path
        d="M6 1h4v1h2v2h1v3h1v4h-1v2h-1v1h-2v1H6v-1H4v-1H3v-2H2V7h1V4h1V2h2V1z"
        fill={primary}
      />
      {/* Highlight */}
      <rect x="6" y="2" width="2" height="1" fill="rgba(255,255,255,0.22)" />
      <rect x="4" y="4" width="1" height="2" fill="rgba(255,255,255,0.16)" />
      {/* Secondary Minecraft egg spots */}
      <rect x="5" y="4" width="2" height="2" fill={secondary} />
      <rect x="9" y="3" width="2" height="2" fill={secondary} />
      <rect x="4" y="8" width="2" height="3" fill={secondary} />
      <rect x="8" y="7" width="3" height="2" fill={secondary} />
      <rect x="10" y="11" width="2" height="2" fill={secondary} />
      <rect x="6" y="12" width="2" height="2" fill={secondary} />
      {/* Subtle shading */}
      <rect x="6" y="14" width="4" height="1" fill="rgba(0,0,0,0.35)" />
      <rect x="12" y="8" width="1" height="4" fill="rgba(0,0,0,0.25)" />
    </svg>
  );
}
