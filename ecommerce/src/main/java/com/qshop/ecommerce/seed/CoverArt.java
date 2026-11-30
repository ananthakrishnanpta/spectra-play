package com.qshop.ecommerce.seed;

public final class CoverArt {

    private CoverArt() {
    }

    public static String svg(String category, String accent, String caption) {
        String motif = switch (category) {
            case "Audio" -> """
                    <path d="M92 118c0-38 28-62 68-62s68 24 68 62v28h-28v-28c0-22-16-36-40-36s-40 14-40 36v28H92z" fill="none" stroke="%s" stroke-width="8"/>
                    <rect x="78" y="140" width="36" height="28" rx="8" fill="%s"/>
                    <rect x="206" y="140" width="36" height="28" rx="8" fill="%s"/>
                    """.formatted(accent, accent, accent);
            case "Keyboards" -> """
                    <rect x="54" y="78" width="212" height="92" rx="14" fill="none" stroke="%s" stroke-width="8"/>
                    <g fill="%s">
                      <rect x="74" y="96" width="18" height="18" rx="3"/>
                      <rect x="100" y="96" width="18" height="18" rx="3"/>
                      <rect x="126" y="96" width="18" height="18" rx="3"/>
                      <rect x="152" y="96" width="18" height="18" rx="3"/>
                      <rect x="178" y="96" width="18" height="18" rx="3"/>
                      <rect x="204" y="96" width="18" height="18" rx="3"/>
                      <rect x="86" y="124" width="18" height="18" rx="3"/>
                      <rect x="112" y="124" width="70" height="18" rx="3"/>
                      <rect x="190" y="124" width="18" height="18" rx="3"/>
                    </g>
                    """.formatted(accent, accent);
            case "Mice" -> """
                    <path d="M160 64c-36 0-58 28-58 64v28c0 22 18 36 58 36s58-14 58-36v-28c0-36-22-64-58-64z" fill="none" stroke="%s" stroke-width="8"/>
                    <path d="M160 72v52" stroke="%s" stroke-width="6"/>
                    """.formatted(accent, accent);
            case "Controllers" -> """
                    <rect x="48" y="92" width="224" height="72" rx="36" fill="none" stroke="%s" stroke-width="8"/>
                    <circle cx="108" cy="128" r="8" fill="%s"/>
                    <circle cx="128" cy="112" r="8" fill="%s"/>
                    <circle cx="128" cy="144" r="8" fill="%s"/>
                    <circle cx="148" cy="128" r="8" fill="%s"/>
                    <circle cx="214" cy="118" r="10" fill="none" stroke="%s" stroke-width="6"/>
                    <circle cx="238" cy="140" r="10" fill="none" stroke="%s" stroke-width="6"/>
                    """.formatted(accent, accent, accent, accent, accent, accent, accent);
            case "Displays" -> """
                    <rect x="48" y="58" width="224" height="132" rx="12" fill="none" stroke="%s" stroke-width="8"/>
                    <path d="M128 190h64M160 190v18" stroke="%s" stroke-width="8" stroke-linecap="round"/>
                    """.formatted(accent, accent);
            case "Streaming" -> """
                    <rect x="70" y="70" width="180" height="112" rx="16" fill="none" stroke="%s" stroke-width="8"/>
                    <circle cx="160" cy="126" r="28" fill="none" stroke="%s" stroke-width="8"/>
                    <circle cx="160" cy="126" r="10" fill="%s"/>
                    """.formatted(accent, accent, accent);
            case "Handhelds" -> """
                    <rect x="96" y="52" width="128" height="156" rx="22" fill="none" stroke="%s" stroke-width="8"/>
                    <rect x="114" y="74" width="92" height="58" rx="8" fill="%s" opacity="0.85"/>
                    <circle cx="132" cy="164" r="10" fill="%s"/>
                    <circle cx="188" cy="164" r="10" fill="none" stroke="%s" stroke-width="6"/>
                    """.formatted(accent, accent, accent, accent);
            default -> """
                    <rect x="78" y="70" width="164" height="28" rx="8" fill="%s"/>
                    <rect x="78" y="110" width="120" height="16" rx="8" fill="%s" opacity="0.7"/>
                    <rect x="78" y="136" width="88" height="16" rx="8" fill="%s" opacity="0.45"/>
                    """.formatted(accent, accent, accent);
        };
        return """
                <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 320 220">
                  <rect width="320" height="220" fill="#f4f1ea"/>
                  <rect x="16" y="16" width="288" height="188" rx="18" fill="none" stroke="%s" stroke-opacity="0.35"/>
                  %s
                  <text x="24" y="196" fill="#1c1917" font-family="sans-serif" font-size="13">%s</text>
                </svg>
                """.formatted(accent, motif, escape(caption));
    }

    private static String escape(String value) {
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
