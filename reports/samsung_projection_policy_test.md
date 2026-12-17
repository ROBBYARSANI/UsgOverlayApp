# Samsung projection policy test

Physical results on SM-T295 Android 11:

- HOME: projection becomes null.
- Direct launch of SonoStar without HOME: projection becomes null by approximately +11 to +30 seconds.
- Recents → SonoStar: projection is already null immediately after selecting the SonoStar card and remains null at +10 seconds.

The archived APK also failed HOME, so this is not demonstrated to be a current-code-only regression. A minimal independent probe and battery-exemption A/B remain outstanding.
