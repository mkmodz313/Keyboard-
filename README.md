# MYRA Keyboard (standalone)

- `keyboard/`  : keyboard code, themes, sounds. 30 English + 48 Urdu fonts (`KbFonts.kt`),
                 scrollable full-word suggestions + related emoji pictures (`KbSuggest.kt`, `KbEmojiSuggest.kt`)
- `ui/`        : animated splash + home (picture box, 2 keyboard buttons, WhatsApp contact)
- `ui/SecureArt.kt` : the home picture, hidden inside the code (not a res/ png).
                 Change it with:  `python3 tools/embed_image.py my_picture.png`

Build: `./gradlew assembleDebug` (JDK 17, Android SDK 35).

Added features
- More Urdu fonts: hearts, flowers, stars, crescent, crown, wave, frames ... (`KbFonts.kt`, u14 - u48)
- Symbol pages (emoji panel, last tabs): 200+ stylish hearts (`KbSymbols.kt`), 110+ name styles / bios,
  fancy letters, phonetic, latin, greek, punctuation, technical, maths, braille, kana, Arabic, ornaments
  (6000+ symbols are available; only glyphs the phone can draw are shown) (`KbPages.kt`)
- Voice typing: mic button on the left of the suggestion bar -> speak, text is written automatically.
  Urdu / English / Hindi / Arabic and more (`KbVoice.kt`, `VoicePermissionActivity.kt`).
  Needs internet + the Google speech service; the mic permission is asked once.
