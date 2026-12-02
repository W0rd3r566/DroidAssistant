# DroidAssistant

An open-source Android assistant and system diagnostics client, based on [MD3 Agent](https://github.com/huecoder/MD3-Agent) by huecoder. Modified for DroidAssistant on 2026-12-02.

- Bring your own OpenAI-compatible, Anthropic or Gemini API key.
- Original chat, file, Termux, Python and device integration with user-controlled permissions.
- Local read-only system dashboard and consent-gated system snapshot tool.
- Android 10+ (arm64-v8a), Material 3 Expressive.
- Per-app power history and automatic system optimization are not implemented in v0.1.0.

## Downloads and source

See [DroidAssistant releases](https://github.com/W0rd3r566/DroidAssistant/releases). App ID: `dev.w0rd3r.droidassistant`. Install signed release builds; subsequent versions must keep this same app ID and signing certificate, with increasing versionCode.

Release signing certificate SHA-256:

```
cb008995cc135df3c309f66ca49963120806ae0b917e03057245c268e19b0ae3
```

The signing key must remain private. Configure a single GitHub Actions secret DROID_SIGNING_BUNDLE containing the base64-encoded private ZIP with release.jks, password.txt and alias.txt. Run the release workflow on main with publish enabled to publish the first version. The inherited release workflow tests the project, builds a release APK, checks the certificate and publishes tagged releases. Use JDK 17 and Android SDK platform 37. See the [upstream documentation](https://github.com/huecoder/MD3-Agent) for original features and build details.

## Privacy and permissions

The app is a client, not a hosted service. Selected model providers receive chat messages and approved tool outputs. System diagnostics are local until an AI tool call is approved. Retain the operating system's protections and grant optional capabilities only when needed.

## License and credits

GNU GPL-3.0. Original work: huecoder and MD3 Agent contributors. See [LICENSE](LICENSE) and [THIRD_PARTY.md](THIRD_PARTY.md). Original third-party notices and trademarks are retained.
