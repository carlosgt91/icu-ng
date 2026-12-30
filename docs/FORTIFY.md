# Fortify findings left unchanged on purpose (tak.gov scan of 1.2.9)

| Category | Where | Why it stays |
|---|---|---|
| Password Management: Password in Comment | `NetworkRtspSource.java`, rootencoder-rtsp `CommandsManager.kt` | A comment that mentions the word; no secret in it. |
| Password Management: Hardcoded Password | `StreamSettingsUrlSwitchTest.java` | Made-up credentials in the URLs a unit test converts. Not shipped in the APK. |
| Weak Cryptographic Hash | `KlvEncoder.java` | SHA-1 builds a version 5 UUID (RFC 4122) for the MIIS identifier. It protects nothing. |
| Weak Encryption: Insecure Mode of Operation | rootencoder-srt `EncryptionUtil.kt` | AES Key Wrap (RFC 3394), as the SRT protocol specifies. |
| Weak Cryptographic Hash, and Insecure PBE Iteration Count | rootencoder-srt `EncryptionUtil.kt` | PBKDF2-HMAC-SHA1 with 2048 iterations is what SRT (HaiCrypt) requires; other values do not interoperate. Use a long passphrase. |

The two findings in rootencoder-rtsp `CryptoUtils.kt` are explained in
[`rootencoder-rtsp/NOTICE.md`](../rootencoder-rtsp/NOTICE.md#static-analysis-takgov-fortify).

Reopen if a RootEncoder update changes these classes.
