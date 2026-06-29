# SecureVault — Local-Only Password Manager (Android)

A privacy-first, **fully offline** password manager for Android. Credentials are
encrypted at rest with a **hardware-backed AES-256-GCM key** from the Android
Keystore and the vault is gated behind **biometric / PIN** authentication. No
network permission, no cloud, no telemetry — your data never leaves the device.

Built with Kotlin, Jetpack Compose, Room, and the Jetpack Security & Biometric
libraries, following an MVVM architecture.

---

## Highlights

| Area | What it demonstrates |
|------|----------------------|
| **Encryption at rest** | Per-field AES-256-GCM via a non-exportable Android Keystore key (TEE/StrongBox backed). Authenticated encryption detects tampering; a random IV per write means identical passwords never produce identical ciphertext. |
| **Authentication** | `BiometricPrompt` (fingerprint/face) with a PBKDF2-hashed PIN fallback. PIN hash + salt live in `EncryptedSharedPreferences`. |
| **Auto-lock** | Vault locks automatically the moment the app is backgrounded, via `ProcessLifecycleOwner`. |
| **Screenshot protection** | `FLAG_SECURE` keeps the vault out of screenshots and the app-switcher thumbnail. |
| **Clipboard hygiene** | Copied passwords are marked sensitive (Android 13+) and auto-cleared after 30s — but only if the user hasn't copied something else in the meantime. |
| **Password tooling** | `SecureRandom` password generator with entropy-based strength meter. |
| **Testing** | JVM unit tests for the generator/strength logic + instrumented tests proving the encrypt → store → decrypt round-trip on a real device. |

## Tech stack

- **Language:** Kotlin
- **UI:** Jetpack Compose (Material 3), single-activity, state-driven navigation
- **Architecture:** MVVM + repository, manual dependency injection
- **Persistence:** Room (stores ciphertext only)
- **Security:** Android Keystore (AES-256-GCM), Jetpack Security
  (`EncryptedSharedPreferences`), AndroidX Biometric, PBKDF2-HMAC-SHA256
- **Async:** Kotlin Coroutines + Flow

## Architecture

```
ui/            Compose screens + ViewModels (lock, vault, edit, generator)
core/          AppContainer (manual DI) + AppLockManager (lock state)
data/
  crypto/      CryptoManager (Keystore AES-GCM), PinManager (PBKDF2 + EncryptedSharedPreferences)
  db/          Room entity, DAO, database
  repository/  CredentialRepository — encrypts on write, decrypts on read
  model/       Plaintext domain model (in memory only)
domain/        Pure-Kotlin PasswordGenerator + PasswordStrength (unit-tested)
util/          ClipboardHelper, BiometricAuth
```

**Data-flow boundary:** the rest of the app only ever sees plaintext
`Credential` objects; the database only ever sees ciphertext. All
encryption/decryption is confined to `CredentialRepository` + `CryptoManager`.

## Security model & trade-offs

- The AES key is generated in and never leaves the Android Keystore, so it can't
  be extracted even on a rooted device.
- `title` and `url` are stored in plaintext so the list can be displayed and
  searched without decrypting every row; `username`, `password`, and `notes` are
  always encrypted. This is a deliberate, documented trade-off.
- There is **no PIN recovery** — losing the PIN means losing the vault. This is
  intentional for a zero-knowledge, local-only design.
- This is a portfolio project demonstrating Android security primitives, not an
  audited production password manager.

## Run it on an emulator

**Prerequisites:** Android Studio (or the Android SDK + an emulator/AVD) and JDK 17+.

```bash
# 1. Start an emulator (or use Android Studio's Device Manager), then:
adb devices                     # confirm a device is attached

# 2. Build + install + launch the debug build
./gradlew installDebug
adb shell am start -n com.example.passwordmanager/.MainActivity
```

Or simply open the project in **Android Studio** and press **Run ▶**.

On first launch you'll set a master PIN. To try biometric unlock on an emulator:
**Settings → Security → Fingerprint**, enroll one, then use
`adb -e emu finger touch 1` to simulate a fingerprint at the prompt.

## Tests

```bash
./gradlew testDebugUnitTest          # pure-logic unit tests (no device needed)
./gradlew connectedDebugAndroidTest  # encryption + Room round-trip on a device/emulator
```

## License

MIT — see [LICENSE](LICENSE).
