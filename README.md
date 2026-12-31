<div align="center">

<br/>

<img src="Logo.png" alt="RessoChord logo" width="180" />

# RessoChord

### Vertical Feed Music Player for YouTube Music

[![License: GPL v3](https://img.shields.io/github/license/ydvsatyam/RessoChord?style=for-the-badge&labelColor=0d1117)](LICENSE)
[![Releases](https://img.shields.io/github/v/release/ydvsatyam/RessoChord?include_prereleases&style=for-the-badge&labelColor=0d1117)](https://github.com/ydvsatyam/RessoChord/releases)
[![Platform](https://img.shields.io/badge/Platform-Android-3DDC84?style=for-the-badge&logo=android&logoColor=white&labelColor=0d1117)](#build-from-source)
[![Kotlin](https://img.shields.io/badge/Kotlin-Jetpack%20Compose-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white&labelColor=0d1117)](#build-from-source)

<br/>

[**Preview**](#preview) · [**Download**](#download) · [**Features**](#features) · [**Build from Source**](#build-from-source) · [**License**](#license)

</div>

---

<div align="center">

<h2><a id="preview"></a>Preview</h2>

<table>
  <tr>
    <td align="center">
      <img src="docs/resso_player_preview.jpg" alt="RessoChord Feed Player" width="240" /><br/>
      <sub><b>Vertical Feed &amp; Synced Lyrics</b></sub>
    </td>
    <td align="center">
      <img src="docs/resso_player_paused.jpg" alt="RessoChord Paused State" width="240" /><br/>
      <sub><b>Daily Mix &amp; Playback Controls</b></sub>
    </td>
    <td align="center">
      <img src="docs/resso_player_queue.jpg" alt="RessoChord Up Next Queue" width="240" /><br/>
      <sub><b>Up Next Queue Sheet</b></sub>
    </td>
  </tr>
</table>

</div>

---

## <a id="download"></a>Download

Grab the latest APK from the [**Releases**](https://github.com/ydvsatyam/RessoChord/releases) page.

---

## <a id="features"></a>Features

- **Vertical Swipeable Feed Player**: Swipe up or down through your playback queue in a full-screen `VerticalPager` feed with smooth `graphicsLayer` scale/fade transitions and pre-composed adjacent cards.
- **Inline Synced Lyrics**: Real-time synced lyrics overlaid directly over full-bleed album artwork—tap any lyric line to seek straight to that timestamp.
- **Right-Side Action Rail**: Quick one-thumb controls for **Like**, **Shuffle**, **Repeat**, **Queue** (`Up Next` bottom sheet), and **More** options.
- **YouTube Music Sign-In & Streaming**: Sign in with your Google account for personalized playlists, library, and streaming, alongside local audio playback and offline downloads.
- **Switchable Player Style**: Toggle **Resso-style feed player** on or off anytime under **Settings → Appearance**.
- **Audio & Playback Engine**: Gapless playback, crossfade, Automix, equalizer, bit-perfect USB DAC output, scrobbling, and dynamic artwork theming.

---

## <a id="build-from-source"></a>Build from Source

Requirements: **JDK 17** and **Android SDK**.

```bash
git clone https://github.com/ydvsatyam/RessoChord.git
cd RessoChord
./gradlew :app:assembleProdDebug
```

---

## <a id="license"></a>License

RessoChord is free software licensed under the **GNU General Public License v3.0 (GPLv3)**. See [LICENSE](LICENSE) for the full text.
