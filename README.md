# Currency Converter

An Android widget that converts currencies in two seconds, with no ads and no account.

## Usage

- **Tap a row on the widget** to open the converter, ready to type in that currency.
- **Type an amount** to update every other currency. The keypad also does calculations: `12.5 × 3 + 4`.
- **✓** closes the sheet and shows the amount on the widget. Dragging the sheet down closes it too.
- **The pencil** lets you add, remove and reorder currencies (about 150 available).
- **⟳** refreshes the rates.

The widget is resizable and shows as many currencies as its height allows.

## Installation

1. Get `CurrencyConverter.apk` from the [Releases](../../releases), or from the files produced by the latest run in the [Actions](../../actions) tab.
2. Open it on the phone and allow installation from this source.
3. Long-press the home screen → **Widgets** → **Currency Converter**.

Requires Android 8.0 or later.

## Exchange rates

Rates come from Coinbase's public API, which is free and needs no key:
`https://api.coinbase.com/v2/exchange-rates?currency=USD`

A single call returns every currency; conversions then go through the dollar. Rates are refreshed:

- when the converter opens, if they are more than 5 minutes old;
- about once an hour in the background (Android may delay this to save battery);
- on demand with ⟳.

Without a connection, the last known rates are used. The dot is green if the rates are less than 2 hours old, and orange if they are older or the last refresh failed.

These are market rates: a bank or an exchange office will apply its own.

## Development

The project is written in Kotlin and uses **no external libraries**, only the Android APIs. The APK is under 1 MB.

| File | Role |
| --- | --- |
| `ConverterWidget.kt` | The home screen widget |
| `MainActivity.kt` | The converter and its keypad |
| `EditCurrenciesActivity.kt` | Choosing and ordering currencies |
| `Calculator.kt` | Input and calculations |
| `Formats.kt` | Display of amounts, rates and times |
| `RatesApi.kt`, `Rates.kt` | The Coinbase call and the conversions |
| `RefreshJob.kt` | The hourly refresh |
| `Store.kt` | Data saved on the phone |
| `Currencies.kt` | The list of currencies |

With JDK 17 or later and the Android 36 SDK (Android Studio installs both):

```bash
./gradlew testDebugUnitTest   # tests
./gradlew assembleRelease     # app/build/outputs/apk/release/app-release.apk
```

To add a currency, put its flag in `app/src/main/res/drawable-nodpi/` and add a line to `Currencies.kt`.

### Signing

Android only accepts an update signed with **the same key** as the installed version. The key is not in this repository, which is public: keep it somewhere safe.

- **On a computer**: put `devises.jks` at the project root with a `keystore.properties` file containing `storeFile=devises.jks` and `password=…`. Git ignores both files.
- **On GitHub**: in *Settings → Secrets and variables → Actions*, create `KEYSTORE_BASE64` (the base64-encoded `.jks` file) and `KEYSTORE_PASSWORD`.

Without the key, the APK is signed with a debug key: it installs, but cannot update a version signed with the real key.

### Publishing a version

Increase `versionCode` and `versionName` in `app/build.gradle.kts` and push to `main`. GitHub Actions runs the tests, builds the signed APK and publishes it as a new release. Nothing is published if that version already exists or if the signing secrets are missing.

## Credits

Flags: [circle-flags](https://github.com/HatScripts/circle-flags), MIT license ([text](docs/circle-flags-LICENSE.md)).
