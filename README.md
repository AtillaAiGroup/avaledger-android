# AvaLedger (آوالجر) — Offline Persian Voice Finance for Android

Speak Persian, keep your books. AvaLedger is an offline-first Android app
that turns spoken Persian commands — «پنجاه هزار تومان هزینه ناهار»,
«دو میلیون حقوق گرفتم» — into confirmed ledger entries, entirely on device.

> Android successor to the earlier iOS build of the alo voice-finance app
> (2.4.2), rebuilt under a new name with a native Kotlin + Jetpack Compose
> codebase. No cloud, no account, no tracking: speech, parsing, storage and
> spoken replies all stay on the phone.

![AvaLedger overview — offline Persian voice command parsed to a confirmed ledger entry](docs/assets/overview.svg)

![AvaLedger architecture — speech, parsing, confirmation, local ledger and spoken reply, all on device](docs/assets/architecture.svg)

## Why

Persian speakers manage money by voice long before they open a spreadsheet.
AvaLedger listens, parses the amount and intent, shows exactly what it
understood, and only writes to the ledger after you confirm — the same
"never guess an amount" rule as the original: ambiguous or malformed
numbers are rejected, not invented.

## Features

- **Persian voice commands** via Android speech recognition (`fa-IR`),
  with an offline-first design and a pluggable on-device ASR slot
  (Whisper-class models) for fully offline builds.
- **Exact money math** — amounts are `BigInteger` تومان end to end;
  no floating-point drift.
- **Confirm-before-save** — every parsed command is shown for manual
  confirmation; nothing is written silently.
- **Local ledger** — Room/SQLite on device, income/expense categories,
  balance and monthly summaries.
- **Spoken reply** — Persian TTS confirms the saved entry and balance.
- **60-second recording cap**, background-cancel, and quiet-speech
  friendly capture, carried over from the iOS build's hardening.

## Architecture

```
app/src/main/java/ir/atillai/avaledger/
  MainActivity.kt          Compose UI: mic, transcript, confirm card, ledger
  voice/SpeechInput.kt     RecognizerIntent (fa-IR) wrapper
  voice/SpeechOutput.kt    TextToSpeech (fa) replies
  parse/PersianCommandParser.kt  amount + intent parsing (mirror of core/)
  data/Ledger.kt           Room entity/DAO/database
core/                      tested pure-Python reference implementation
  avaledger_core/parser.py Persian number words, amounts, intents
  tests/test_parser.py     30+ cases, run with pytest
```

The Python `core/` is the executable specification of the parser: the
Kotlin parser mirrors it rule for rule, and both reject ambiguous input
instead of guessing.

## Build (Android)

Requirements: Android Studio (Ladybug or newer), JDK 17, Android SDK 35.

```bash
git clone https://github.com/AtillaAiGroup/avaledger-android
cd avaledger-android
./gradlew assembleDebug        # debug APK
./gradlew installDebug         # install on a connected device/emulator
```

> Honest status: this repository is the source skeleton + tested parser
> core. It has not been compiled in CI yet and is not on any store.
> Speech recognition uses the device's recognizer; fully-offline ASR
> requires bundling an on-device model (not included — see docs/ROADMAP.md).

## Parser core (Python)

```bash
cd core && python -m pytest -q
python -c "from avaledger_core import parse_command; print(parse_command('پنجاه هزار تومان هزینه ناهار'))"
```

## Privacy

No network permission is requested. Audio, transcripts and the ledger
never leave the device.

## License

MIT — see [LICENSE](LICENSE). By [AtillAI](https://atillai.ir), Tabriz.

---
### فارسی
آوالجر اپ اندرویدی آفلاین مدیریت مالی با صدای فارسی است: فرمان صوتی را
می‌شنود، مبلغ و نوع تراکنش را دقیق (بدون حدس) استخراج می‌کند، پیش از ثبت
تأیید می‌گیرد، در دفتر محلی ذخیره می‌کند و با صدای فارسی پاسخ می‌دهد.
هیچ داده‌ای از گوشی خارج نمی‌شود.
