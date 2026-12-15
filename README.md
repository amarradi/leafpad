<p align="center"><img src="https://github.com/amarradi/leafpad/blob/development/dev/graphics/leaf-512_twig.png" height="100"/></p>

# leafpad

[<img src="https://play.google.com/intl/en_us/badges/images/generic/en-play-badge.png"
     alt="Get it on Google Play"
     height="80" width="220">](https://play.google.com/store/apps/details?id=com.git.amarradi.leafpad)
[<img src="https://fdroid.gitlab.io/artwork/badge/get-it-on.png"
     alt="Get it on F-Droid"
     height="80" width="220">](https://f-droid.org/packages/com.git.amarradi.leafpad/)

### 📱 More apps by Marcus Radisch / Weitere Apps von Marcus Radisch

➡️ [More apps by Marcus Radisch on Google Play](https://play.google.com/store/search?q=pub%3AMarcus%20Radisch&c=apps)  
➡️ [Weitere Apps von Marcus Radisch bei Google Play](https://play.google.com/store/search?q=pub%3AMarcus%20Radisch&c=apps)

Leafpad is a simple notebook. Write, edit and organize your notes – offline, without an account and without access to your personal data.

> **Note:** This Leafpad app for Android is an independent project developed from scratch. It is not related to, based on, or affiliated with [Leafpad](http://tarot.freeshell.org/leafpad/), the lightweight GTK text editor for Linux.

## Features

**Private**
* Works completely offline, no cloud, no tracking
* Your notes are stored only on your device
* Hide notes from prying eyes
* Deleted notes are removed completely

**Write and format**
* Headings, bold, italic, underline and bullet lists
* Formatting bar above the keyboard while writing
* Read mode: notes open nicely formatted, tap "Edit" to change them
* Keep the screen on while reading, e.g. for recipes

**Organize**
* Categories with your own names and colors, as many per note as you like
* Pin important notes to the top
* Sort by date or title
* Switch between list and grid view
* Expand or collapse all notes at once
* Search in titles, text and categories

**More**
* Back up and restore all notes and categories as a ZIP file
* Share notes with other apps, or create notes from text shared with Leafpad
* Create a new note directly from the app icon (long-press)
* Light and dark theme
* Available in many languages – help translate on Weblate

Leafpad is free and open source software.

## Screenshots

| Notes | Grid view | Read mode | Edit mode |
|:---:|:---:|:---:|:---:|
| <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/1.png" width="200" alt="Note list"/> | <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/2.png" width="200" alt="Grid view"/> | <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/4.png" width="200" alt="Read mode"/> | <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/5.png" width="200" alt="Edit mode with formatting bar"/> |
| **Menu & settings** | **Categories** | **Hidden notes** | **Dark theme** |
| <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/3.png" width="200" alt="Menu and settings"/> | <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/6.png" width="200" alt="Manage categories"/> | <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/7.png" width="200" alt="Hidden notes"/> | <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/8.png" width="200" alt="Dark theme"/> |

## Translation
Help translate at <a href='https://hosted.weblate.org/engage/leafpad/'>Weblate</a>

<a href="https://hosted.weblate.org/engage/leafpad/">
<img height="200" src="https://hosted.weblate.org/widget/leafpad/leafpad/open-graph.png" alt="Übersetzungsstatus" />
</a>

## Contributing

Leafpad is written in Java, follows the MVVM pattern and uses Material 3 components. Minimum version is Android 7.1 (API 25).

```bash
./gradlew assembleDebug   # build a debug APK
./gradlew lint            # run Android Lint
./gradlew build           # everything, including lint and the release APK
```

Development happens on the `development` branch. Please create your branch from it and open pull requests against it.

The texts and screenshots for Google Play and F-Droid are in
[`fastlane/metadata/android`](fastlane/metadata/android). Translations of the app itself are done on [Weblate](https://hosted.weblate.org/engage/leafpad/), not in pull requests.

Found a bug or have an idea? Feel free to open an [issue](https://github.com/amarradi/leafpad/issues)
or send a pull request. Guidelines for code style and pull requests are in [CONTRIBUTING.md](CONTRIBUTING.md).

## Support for leafpad
If you would like to support the work on leafpad, you are welcome to do so

via Paypal

<a href="https://www.paypal.com/pool/9rhXDhrRIV?sr=wccr">paypal.me/MarcusRadisch</a>

via Buy me a Coffee

[![BuyMeACoffee](https://raw.githubusercontent.com/pachadotdev/buymeacoffee-badges/main/bmc-donate-yellow.svg)](https://www.buymeacoffee.com/leafpad)

via KO-FI

[![Ko-fi](https://img.shields.io/badge/ko--fi-Buy_me_a_coffee-ff5f5f?logo=ko-fi&style=flat)](https://ko-fi.com/leafpad)

via Liberapay

<a href="https://liberapay.com/amarrradi/donate"><img src="https://img.shields.io/liberapay/goal/amarrradi.svg?logo=liberapay"></a>

Bitcoin (BTC): bc1qqpra3mk4zeufzwf6y6gpeaeaqsl3lp9fjfhjgx

Ethereum (ETH): 0x6071755459d98cAB41826656719Ae4707e5Dd000 

Stellar Lumens (XLM): GAN7UENINMC65PZBA5R5UV7TBZEWJWBG5OP34RI2FVTSUNTVALQTQQQE

Memo ID: 2755499291 

## Thanks
Many thanks for the work on the Leafpad project go to <a href='https://github.com/stdx'>@stdx</a>, <a href='https://github.com/sealor'>@sealor</a>, <a href='https://github.com/alejandromartincarrera'>@alejandromartincarrera</a>, <a href='https://github.com/Swapnilpatil03'>@Swapnilpatil03</a>, Manuel, Emil, Falk, Stephanie and many others.

### Thanks for the translations
Leafpad is translated by volunteers on [Weblate](https://hosted.weblate.org/engage/leafpad/). Thank you all!

| Language | Translators |
|---|---|
| Albanian | Besnik Bleta (@Besnik_b) |
| Arabic | Asaad Zein (@asaadzx), AhmedAwad, AbdoAlrahman Faiad |
| Arabic (Egypt) | Gamal Elshaheed (@said12356) |
| Belarusian | Міхаіл Каралевіч |
| Catalan | Adolfo Jayme Barrientos (@Fito), Toni Gurguí (@tgurgui), Pere Marco Garcia |
| Chinese (Simplified) | 雲の中を漂う船 (@KumoNoFune), imcc (@imcc), qazmko1029 (@qazmko1029), reducedradius |
| Chinese (Traditional) | imcc (@imcc) |
| Czech | MessingWithComputers (@MessingWithComputers), GoodMirek (@GoodMirek) |
| Danish | Isak (@Isak) |
| Dutch | Bert Aarts (@OSSRocks), CouldBeMathijs |
| English | Yurt Page (@yurtpage), zergio inzunza (@n1kf4m3l), Santiago Centeno (@Java16) |
| English (Middle) | ake m |
| Estonian | Priit Jõerüüt (@jrthwlate) |
| Finnish | Random, John Doe |
| French | Leonart (@Leonart), Omgeta (@Omgeta), michte (@michte), David D. (@Dadu042), Ludovic Pagès, Ciel, Sevect (@Sevect), Nioh, Eliaz Chalo (eliman), Igor Condolo |
| German | Blubberland (@Blubberland), Maximilian Hüttner (@MaxHue), David Hermann (@theumis) |
| Gothic | Roel v (@Hrothilas) |
| Greek | Jim Kats (@jimkats1) |
| Hindi | Harshit Sethi (@hstsethi) |
| Hindi (Latin script) | Saurmanđal (@Saurmandal), Aryan Soni |
| Hungarian | Romhányi-Kakucska Viktor |
| Indonesian | Arif Budiman (@arifpedia), toposets (@toposets), Reza Almanda (@rezaalmanda), Antx (@antx) |
| Italian | pastic cerre (@pasti), Akiakizero (@Akiakizero), Davide Secco (@davidesecco) |
| Norwegian Bokmål | kobyon |
| Polish | Matthaiks (@Kityn), Krzysztof Kolumb (@Kolumb76), Eryk Michalak (@gnu-ewm), OskarO 140 (@oskarek.o140) |
| Portuguese | Lucas Alves Rego (@devlulcas), Ettlu selva rula (@Ttormor), Edson Wolf |
| Portuguese (Brazil) | Adriano Camilo, Douglas Eduardo Reis Silva, araujoviana |
| Portuguese (Portugal) | António Oliveira |
| Russian | Kirill Isakov (@crowbar), Yurt Page (@yurtpage), vanapro1 (@vanapro1), Sotski Eugene (@jekakmail), MrSliv69 (@MrSliv69), Steven Barash (@stevenbarash), Rachel Podya, SnIPeRSnIPeR (@SnIPeRSnIPeR), Santiago Centeno (@Java16), Andrei Stepanov, Podovan ibn Aahz, Алексей Корн (@korn3r), Богдан Крюков (Cubey) |
| Serbian | Nbjs (@nbjs) |
| Spanish | Sofia Gutierrez (@SofiaIrina9), Zarahi Ander (@TradZarahi), Francisco Serrador (@fserrador), Santiago Centeno (@Java16), LittleWorm (@LittlerWorm), Marco (@Megido), Jose David M, Francisco Gabriel Chardin (@FranChardin), Leopoldo Antonio Motto Murua (@leomotto), Abraham Mendoza (@1Alide1), zergio inzunza (@n1kf4m3l), gallegonovato, Lucas Vieites, lebxr, Libre, Marco Moreno, Sergio Souto Mourelle |
| Swedish | Luna Jernberg (@bittin), Daniel Wiik |
| Tamil | தமிழ்நேரம் (@TamilNeram), Kolappan N (@kolappan) |
| Turkish | BALITORIUS (@BALITORIUS), s8ni type, Wrapty, 19atlas, Alper Parlak |
| Ukrainian | Максим Горпиніч (@Maksim2005UKR), Stepan Andriiovych (@Stepan) |
| Uzbek | VoxB4 (@voxb4) |

### First version of leafpad
_Many thanks to Dominik Schmidt for providing the initial source code in 2017._


[![GitHub release](https://img.shields.io/github/v/release/amarradi/leafpad)](https://github.com/amarradi/leafpad/releases/latest)
[![License](https://img.shields.io/github/license/amarradi/leafpad)](https://github.com/amarradi/leafpad/blob/main/LICENSE)
[![Top language](https://img.shields.io/github/languages/top/amarradi/leafpad)](https://github.com/amarradi/leafpad)
![F-Droid downloads](https://img.shields.io/badge/dynamic/json?url=https%3A%2F%2Fgithub.com%2Fkitswas%2Ffdroid-metrics-dashboard%2Fraw%2Frefs%2Fheads%2Fmain%2Fprocessed%2Ftotal%2Fcom.git.amarradi.leafpad.json&query=%24.total_downloads&logo=fdroid&label=F-Droid%20downloads)


