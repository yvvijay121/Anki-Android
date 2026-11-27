# AnkiDroid 2.16.5 — TLS Fix for Old Android (API 21–22)

> **This is an unofficial fork.** It patches AnkiDroid 2.16.5 (the last release supporting Android 5.x / API 21) so that **AnkiWeb sync works on devices with outdated system TLS and CA certificates** — e.g. phones with locked bootloaders that can't update past Android 5.1.

## The problem

Stock AnkiDroid 2.16.5 installs and runs on Android 5.x, but AnkiWeb sync fails with:

```
SSLException while building HttpClient
CertPathValidatorException: Trust anchor for certification path not found
```

The cause: the phone's 2015/2016 system TLS provider and CA trust store are too old to negotiate with AnkiWeb's current certificate chain, and you can't update the OS (locked bootloader, no root).

## The fix

This fork bundles its own modern TLS stack and CA certificates so the app doesn't depend on the OS:

| Component | What it does |
|-----------|-------------|
| **[Conscrypt](https://github.com/nicoulaj/conscrypt) 2.5.2** | Replaces the OS TLS engine — provides TLS 1.3 on Android 5.x |
| **Mozilla CA bundle** (118 root certs) | Bundled in `assets/mozilla-cacerts.pem` so modern CAs are trusted regardless of the OS store |
| **UnifiedTrustManager** | Merges bundled + system CAs, so both old and new roots work |

**Result:** TLS 1.3 negotiated successfully on a Moto E 2015 (XT1526, Android 5.1, API 22, locked bootloader).

## How to use

Download the pre-built APK from [Releases](../../releases), or build it yourself:

```bash
# Requires JDK 17 and Android SDK with compileSdk 33 + NDK 22.0.7026061
git checkout custom-tls-build
./gradlew :AnkiDroid:assembleFullDebug
adb install AnkiDroid/build/outputs/apk/full/debug/AnkiDroid-full-armeabi-v7a-debug.apk
```

The debug APK installs alongside the Play Store version (different package ID: `com.ichi2.anki.debug`).

## Upstream

Based on [ankidroid/Anki-Android](https://github.com/ankidroid/Anki-Android) tag `v2.16.5`. All changes are on the `custom-tls-build` branch.

---

*Original README follows.*

---

<p align="center">
<img src="docs/graphics/logos/banner_readme.png"/>
</p>

# AnkiDroid
A semi-official port of the open source [Anki](https://apps.ankiweb.net/index.html) spaced repetition flashcard system to Android. Memorize anything with AnkiDroid!

<img src="docs/graphics/logos/ankidroid_logo.png" align="right" width="40%" height="100%"></img>

### Features

<div style="display:flex;">
 
- Night mode
- Whiteboard 
- Progress widget
- Detailed statistics
- Syncing with AnkiWeb
- Write answers (optional)
- Text-to-speech integration
- More than 6000 premade decks
- Spaced repetition (supermemo 2 algorithm)
- Supported contents: text, images, sounds, MathJax
- Add cards by intent from other applications like dictionaries

</div>

Install
---------
<div style="display:flex;">

<a href="https://play.google.com/store/apps/details?id=com.ichi2.anki&utm_source=global_co&utm_medium=prtnr&utm_content=Mar2515&utm_campaign=PartBadge&pcampaignid=MKT-Other-global-all-co-prtnr-py-PartBadge-Mar2515-1">
    <img alt="Get it on Google Play" height="80"
        src="docs/graphics/logos/google-badge.png" />
</a>

<a href="https://f-droid.org/repository/browse/?fdid=com.ichi2.anki">
    <img alt="Get it on F-Droid" height="80"
        src="docs/graphics/logos/f-droid-badge.png">
</a>

<a href="http://www.amazon.com/gp/product/B004L1G7T2/ref=mas_pm_ankidroid_flashcards">
    <img alt="Get it on Amazon app store" height="80"
        src="docs/graphics/logos/amazon-badge.png"/>
</a>

<a href="https://appgallery5.huawei.com/#/app/C102711481">
    <img alt="Get it on Huawei app gallery" height="80"
        src="docs/graphics/logos/huawei-badge.png"/>
</a>

</div>

Wiki
----
View [Wiki](https://github.com/ankidroid/Anki-Android/wiki)

Help
----
Check the [user manual](https://ankidroid.org/docs/manual.html) and the wiki for usage instructions. See the [help page](https://ankidroid.org/docs/help.html) 
for how to submit a bug report or contact a project member, etc.

Contribute
----------
You can contribute to AnkiDroid by beta testing, translating, or submitting code. 
See the [contribution wiki page](https://github.com/ankidroid/Anki-Android/wiki/Contributing) for more info.

Join Us On
----------

<a href="https://discord.gg/qjzcRTx"><img src="docs/graphics/logos/discord_logo_color.png" height="50px"/></a>
<a href="https://www.reddit.com/r/Anki"><img src="docs/graphics/logos/reddit_logo_color.png" height="50px"/></a>
<a href="https://www.facebook.com/AnkiDroid/"><img src="docs/graphics/logos/facebook_logo_color.png" height="50px"/></a>
<a href="https://twitter.com/ankidroid"><img src="docs/graphics/logos/twitter_logo_color.png" height="50px"/></a>
<a href="https://forums.ankiweb.net/"><img src="/docs/graphics/logos/anki_forums_logo.png" height="50px"/></a>

## Credits
<!--- Do not rename this section. AnkiDroid contains a deep link to the section
header - see https://github.com/ankidroid/Anki-Android/pull/11803 --->

### Code Contributors

Thanks to these awesome code contributors who keep this project going

<a href="https://github.com/ankidroid/Anki-Android/graphs/contributors"><img src="https://opencollective.com/ankidroid/contributors.svg?width=890&button=false" /></a>

### [Sponsors](https://opencollective.com/ankidroid#sponsor)
<a href="https://opencollective.com/ankidroid/sponsor/0/website" target="_blank"><img src="https://opencollective.com/ankidroid/sponsor/0/avatar.svg"></a>
<a href="https://opencollective.com/ankidroid/sponsor/1/website" target="_blank"><img src="https://opencollective.com/ankidroid/sponsor/1/avatar.svg"></a>
<a href="https://opencollective.com/ankidroid/sponsor/2/website" target="_blank"><img src="https://opencollective.com/ankidroid/sponsor/2/avatar.svg"></a>
<a href="https://opencollective.com/ankidroid/sponsor/3/website" target="_blank"><img src="https://opencollective.com/ankidroid/sponsor/3/avatar.svg"></a>
<a href="https://opencollective.com/ankidroid/sponsor/4/website" target="_blank"><img src="https://opencollective.com/ankidroid/sponsor/4/avatar.svg"></a>
<a href="https://opencollective.com/ankidroid/sponsor/5/website" target="_blank"><img src="https://opencollective.com/ankidroid/sponsor/5/avatar.svg"></a>
<a href="https://opencollective.com/ankidroid/sponsor/6/website" target="_blank"><img src="https://opencollective.com/ankidroid/sponsor/6/avatar.svg"></a>
<a href="https://opencollective.com/ankidroid/sponsor/7/website" target="_blank"><img src="https://opencollective.com/ankidroid/sponsor/7/avatar.svg"></a>
<a href="https://opencollective.com/ankidroid/sponsor/8/website" target="_blank"><img src="https://opencollective.com/ankidroid/sponsor/8/avatar.svg"></a>
<a href="https://opencollective.com/ankidroid/sponsor/9/website" target="_blank"><img src="https://opencollective.com/ankidroid/sponsor/9/avatar.svg"></a>
<a href="https://opencollective.com/ankidroid/sponsor/10/website" target="_blank"><img src="https://opencollective.com/ankidroid/sponsor/10/avatar.svg"></a>
<a href="https://opencollective.com/ankidroid/sponsor/11/website" target="_blank"><img src="https://opencollective.com/ankidroid/sponsor/11/avatar.svg"></a>
<a href="https://opencollective.com/ankidroid/sponsor/12/website" target="_blank"><img src="https://opencollective.com/ankidroid/sponsor/12/avatar.svg"></a>
<a href="https://opencollective.com/ankidroid/sponsor/13/website" target="_blank"><img src="https://opencollective.com/ankidroid/sponsor/13/avatar.svg"></a>
<a href="https://opencollective.com/ankidroid/sponsor/14/website" target="_blank"><img src="https://opencollective.com/ankidroid/sponsor/14/avatar.svg"></a>
<a href="https://opencollective.com/ankidroid/sponsor/15/website" target="_blank"><img src="https://opencollective.com/ankidroid/sponsor/15/avatar.svg"></a>
<a href="https://opencollective.com/ankidroid/sponsor/16/website" target="_blank"><img src="https://opencollective.com/ankidroid/sponsor/16/avatar.svg"></a>
<a href="https://opencollective.com/ankidroid/sponsor/17/website" target="_blank"><img src="https://opencollective.com/ankidroid/sponsor/17/avatar.svg"></a>
<a href="https://opencollective.com/ankidroid/sponsor/18/website" target="_blank"><img src="https://opencollective.com/ankidroid/sponsor/18/avatar.svg"></a>
<a href="https://opencollective.com/ankidroid/sponsor/19/website" target="_blank"><img src="https://opencollective.com/ankidroid/sponsor/19/avatar.svg"></a>
<a href="https://opencollective.com/ankidroid/sponsor/20/website" target="_blank"><img src="https://opencollective.com/ankidroid/sponsor/20/avatar.svg"></a>

### [Backers](https://opencollective.com/ankidroid#backer)

Thank you to all our backers! 🙏

<a href="https://opencollective.com/ankidroid#backers" target="_blank"><img src="https://opencollective.com/ankidroid/backers.svg?width=890"></a>

### [Translators](https://crowdin.com/project/ankidroid/activity-stream)

Thanks to our 1400 translators, for allowing us to be available, partially or totally, in 99 languages as of July 2022.

License
-------
* [GPL-3.0 License](https://github.com/ankidroid/Anki-Android/blob/main/COPYING)
* [AGPL-3.0 Licence](https://github.com/ankitects/anki/blob/main/LICENSE) for some part of the back-end
