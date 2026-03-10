# 🛡️ CipherVault — Android File Encryption App

A military-grade file encryption and decryption Android app with a stunning **cyberpunk / dark-terminal aesthetic**.

---

## ✨ Features

| Feature | Details |
|---|---|
| **Encryption** | AES-256-GCM (authenticated encryption) |
| **Key Derivation** | PBKDF2WithHmacSHA256, 65,536 iterations |
| **IV / Salt** | Randomly generated per operation (16-byte salt, 12-byte IV) |
| **Authentication Tag** | 128-bit GCM tag (detects tampering and wrong passwords) |
| **Output format** | `.vault` files (custom binary format with magic header) |
| **Compatibility** | Android 8.0+ (API 26+) |
| **Design** | Cyberpunk neon-on-black with scan line animations |

---

## 📁 Project Structure

```
CipherVault/
├── app/src/main/
│   ├── java/com/ciphervault/
│   │   ├── MainActivity.java         # Main screen logic & UI
│   │   ├── SplashActivity.java       # Animated splash screen
│   │   ├── CryptoEngine.java         # AES-256-GCM encrypt/decrypt
│   │   ├── FileUtils.java            # File I/O (MediaStore + legacy)
│   │   └── AnimationManager.java     # All UI animations
│   ├── res/
│   │   ├── layout/
│   │   │   ├── activity_main.xml     # Main screen layout
│   │   │   └── activity_splash.xml  # Splash screen layout
│   │   ├── drawable/
│   │   │   ├── ic_shield.xml         # Shield vector icon
│   │   │   ├── ic_file.xml           # File vector icon
│   │   │   ├── bg_card.xml           # Card background
│   │   │   ├── bg_btn_primary.xml    # Neon cyan button
│   │   │   ├── bg_btn_secondary.xml  # Outlined button
│   │   │   ├── bg_progress.xml       # Progress bar
│   │   │   ├── bg_scan_line.xml      # Scan line gradient
│   │   │   ├── bg_shield_glow.xml    # Shield glow effect
│   │   │   ├── bg_status_*.xml       # Status card backgrounds
│   │   │   └── ...
│   │   ├── font/
│   │   │   ├── orbitron_bold.ttf     # ← Download from Google Fonts
│   │   │   └── share_tech_mono.ttf  # ← Download from Google Fonts
│   │   └── values/
│   │       ├── colors.xml            # Cyberpunk color palette
│   │       ├── themes.xml            # Material3 dark theme
│   │       └── strings.xml
│   └── AndroidManifest.xml
├── build.gradle
├── settings.gradle
└── gradle.properties
```

---

## 🚀 Setup Instructions

### 1. Open in Android Studio
```
File → Open → Select the CipherVault/ folder
```

### 2. Download Required Fonts
Go to [Google Fonts](https://fonts.google.com/) and download:
- **Orbitron** → save as `app/src/main/res/font/orbitron_bold.ttf`
- **Share Tech Mono** → save as `app/src/main/res/font/share_tech_mono.ttf`

### 3. Sync & Build
```
File → Sync Project with Gradle Files
Build → Make Project  (Ctrl+F9)
```

### 4. Run
Connect an Android device or start an emulator, then press **Run** (Shift+F10).

---

## 🔐 Encryption Format

Encrypted `.vault` files use this binary layout:

```
┌──────────────────────────────────────────────┐
│  4 bytes   Magic header: 43 56 54 01         │
│            ("CVT" + version byte)            │
├──────────────────────────────────────────────┤
│ 16 bytes   Random SALT (PBKDF2 input)        │
├──────────────────────────────────────────────┤
│ 12 bytes   Random IV (AES-GCM nonce)         │
├──────────────────────────────────────────────┤
│  N bytes   AES-256-GCM ciphertext            │
│           (includes 16-byte auth tag at end) │
└──────────────────────────────────────────────┘
```

**Why GCM?** Unlike CBC, GCM provides **authenticated encryption** — the 128-bit authentication tag ensures:
- Decryption fails immediately on wrong password (no partial decrypt)
- Any tampering with the file is detected

---

## 🎨 Design System

### Color Palette
| Token | Hex | Usage |
|---|---|---|
| `bg_deep` | `#070D1A` | App background |
| `bg_card` | `#0D1829` | Card surfaces |
| `neon_cyan` | `#00E5FF` | Primary accent, icons |
| `neon_green` | `#00FF87` | Success, mode labels |
| `neon_red` | `#FF3D5A` | Error states |
| `text_secondary` | `#7A9EBB` | Body text |

### Fonts
- **Orbitron Bold** — Headers, buttons, title (sci-fi display font)
- **Share Tech Mono** — All body text (terminal monospace)

### Animations
- **Shield pulse** — Continuous gentle scale pulse on header icon
- **Scan line** — Horizontal beam sweeps during processing
- **Button press** — Scale-down/up on tap
- **Shake** — Error feedback on invalid input
- **Fade in** — Status updates and file name reveal
- **Celebration** — Shield burst animation on success

---

## ⚙️ Dependencies

```gradle
implementation 'androidx.appcompat:appcompat:1.7.0'
implementation 'com.google.android.material:material:1.12.0'
implementation 'androidx.constraintlayout:constraintlayout:2.1.4'
```

No third-party crypto libraries — uses Android's built-in `javax.crypto` (BouncyCastle/Conscrypt).

---

## 📋 Permissions

| Permission | Reason |
|---|---|
| `READ_EXTERNAL_STORAGE` | Pick files on Android < 13 |
| `WRITE_EXTERNAL_STORAGE` | Save files on Android < 10 |

Android 10+ uses the **MediaStore Downloads API** (no extra permissions needed).

---

## 🔒 Security Notes

- Passwords are **never stored** — derived key is computed fresh each time
- Salt and IV are **randomly generated** per encryption operation
- PBKDF2 with 65,536 iterations makes brute-force attacks significantly harder
- GCM authentication tag prevents silent decryption of corrupted/tampered files
- Memory is cleared after key derivation (`spec.clearPassword()`)

---

*Built with ❤️ and AES-256*
