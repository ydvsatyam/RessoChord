<div align="center">

<br/>
<br/>

<img src="Logo.png" alt="RessoChord app icon" width="200" />

# RessoChord

### Aesthetic YouTube Music Client with a Resso-Style Vertical Feed Player

> Forked from [TeamBitChord/BitChord](https://github.com/TeamBitChord/BitChord) under **GNU GPLv3**. Adds a Resso-style vertical swipeable feed player (`RessoPlayerScreen`) with inline synced lyrics, right-side action rail, and blended RessoChord branding.

<br/>

<img src="docs/resso_player_preview.jpg" alt="RessoChord Feed Player Preview" width="320" />

### What's New in RessoChord
- **Resso-Style Vertical Feed Player (`RessoPlayerScreen`)**: Swipe up/down through your queue with smooth `VerticalPager` transitions, full-bleed artwork, inline synced lyrics (tap to seek), and a right-side action rail (Like, Shuffle, Repeat, Queue, More).
- **Settings Toggle**: Switch anytime between BitChord's default player and **Resso-style feed player** under **Settings → Appearance**.
- **RessoChord Branding**: Blended RessoChord logo ([Logo.png](Logo.png)) and adaptive launcher icon.

<br/>

[![Latest release](https://img.shields.io/github/v/release/TeamBitChord/BitChord?style=for-the-badge&labelColor=0d1117)](https://github.com/TeamBitChord/BitChord/releases)
[![License](https://img.shields.io/github/license/TeamBitChord/BitChord?style=for-the-badge&labelColor=0d1117)](https://github.com/TeamBitChord/BitChord/blob/main/LICENSE)
[![Downloads](https://img.shields.io/github/downloads/TeamBitChord/BitChord/total?style=for-the-badge&labelColor=0d1117)](https://github.com/TeamBitChord/BitChord/releases)
[![Listening now](https://api.bitchord.kushagrasingh.in/api/stats/live/badge.svg)](https://api.bitchord.kushagrasingh.in/api/stats/live)

<br/>

[**Features**](#features) · [**License**](#license)

<br/>

<a href="https://fmhy.net/mobile#youtube-music" target="_blank" rel="noopener noreferrer"><img src="https://cdn.jsdelivr.net/gh/JMcrafter26/badges@main/src/assets/available/fmhy/cozy.svg" alt="Featured on FMHY" height="55"/></a>

</div>

> [!IMPORTANT]
> BitChord is not affiliated with, endorsed by, or connected to YouTube or Google in any way. Use it at your own discretion.

---

<div align="center">

<h1><a id="features"></a>Features</h1>

<table>
  <tr>
    <td width="50%" valign="top">

#### Playback
- **Search, browse and play** anything available on YouTube Music.
- **Hi-Res lossless audio** — FLAC/ALAC from a configured module source, with YouTube Music as fallback.
- **Gapless playback with true crossfade**, adjustable 0–12s.
- **Automix [Beta]** — DJ-style transitions with beat-matching and tempo-stretching.
- **Offline downloads** — save tracks with embedded metadata.
- **Local music library** integration.
- **Background playback** via a proper foreground media session.
- **Apple-like lyrics animation** — credit to [binimum](https://github.com/binimum/am-lyrics).

#### Connectivity & Accounts
- **Sign in with your Google account** for personalized content.
- **Spotify integration** — connect your account to play your playlists and Liked Songs.
- **Discord Rich Presence** — in-app login, live track/artist/album and progress.
- **Scrobbling** to Last.fm and ListenBrainz.
- **Pluggable sources** — add, edit, test and health-check module sources.
- **Proxy support** — HTTP and SOCKS5 proxies with optional authentication, plus per-source overrides. [Details](docs/PROXY.md).

    </td>
    <td width="50%" valign="top">

#### Experience
- **Animated album canvas** — motion artwork on the now-playing screen.
- **Word-synced lyrics** — word/syllable-level highlighting from multiple sources.
- **Lyrics providers** — credit to [lrc.red](https://lrc.red), [BiniLyrics](https://github.com/binimum), [BetterLyrics](https://github.com/better-lyrics/better-lyrics), [LyricsPlus](https://github.com/ibratabian17/YouLyPlus), [SimpMusic](https://github.com/maxrave-dev/SimpMusic), [Unison](https://unison.boidu.dev), [Megalobiz](https://www.megalobiz.com), [KuGou](https://www.kugou.com), [LRCLIB](https://lrclib.net) and [Genius](https://genius.com).
- **Dynamic, artwork-driven theming** — Material palette extracted from album art.
- **Frosted-glass UI** — Telegram-style translucent bars via Haze, Material 3 theming.

#### Controls & Tweaks
- **Per-network audio quality** — separate quality ceilings for Wi-Fi and mobile data.
- **Playback speed control** (0.5×–2.0×) and **skip silence**.
- **Sleep timer** — fixed presets or "stop after this track".
- **System equalizer** integration.
- **Bit-perfect USB exclusive output** — sends lossless tracks to a USB DAC unchanged, at each track's own rate and bit depth. Thanks to [Mornye](https://github.com/mornyeapp/Mornye) for the reference.
- **Stats for nerds** — codec, bit depth, sample rate, and more on the now-playing screen.

    </td>
  </tr>
</table>

</div>

---

<div align="center">

<h1><a id="license"></a>License</h1>

This project is licensed under the **GNU General Public License v3.0 (GPLv3)**. See the [LICENSE](LICENSE) file for details.

</div>
