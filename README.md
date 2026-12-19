# Simple Dice

A simple Android dice roller, written in Java (Gradle, Android Studio), with a red and black theme.

## Features

- Roll 1 to 5 six-sided dice. Use the **+** button at the top to add a die and **−** to remove one.
- Tap the dice or press **ROLL** to roll. The total is shown under the dice.
- Short shuffle animation, dice-rolling sound and haptic feedback on each roll.
- Mute button (bottom left) turns the sound off; the choice is remembered.

## Credits

Dice sounds: [Casino Audio](https://kenney.nl/assets/casino-audio) by Kenney (kenney.nl),
released under [CC0](https://creativecommons.org/publicdomain/zero/1.0/).

Volume icons: [Material Icons](https://github.com/google/material-design-icons) by Google,
released under the [Apache License 2.0](LICENSES/Apache-2.0.txt).

## How random is it?

Every die is rolled with `java.security.SecureRandom`, which on Android draws from the
kernel's entropy pool (`/dev/urandom`) instead of a time-seeded pseudo-random sequence.
`SecureRandom.nextInt(6)` uses rejection sampling, so each face has exactly a 1-in-6
chance (no modulo bias), and every die is rolled independently. See
[DiceRoller.java](android/app/src/main/java/com/arismggr/simpledice/DiceRoller.java).

## Build and install

1. Open the `android/` folder in Android Studio.
2. Connect your phone with USB debugging on, pick it in the device list, and press **Run**.
3. To get an APK instead: **Build > Build App Bundle(s) / APK(s) > Build APK(s)**.

From the command line (in `android/`): `.\gradlew installDebug` on Windows, `./gradlew installDebug` on macOS/Linux.
Run the unit tests with `.\gradlew test` (or `./gradlew test`).

Requires Android 8.0 (API 26) or newer.

## Limitations

- Six-sided dice only, up to 5 at a time.
- The release build is signed with the debug key: fine for your own phone, not for the Play Store.

## License

MIT, see [LICENSE](LICENSE).
