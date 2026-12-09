# 🌿 Contributing to Leafpad

Thank you for your interest in contributing to Leafpad!
Whether you fix a bug, improve the UI, translate, write documentation or suggest a new idea, you are very welcome here.

This guide helps you get started and keeps the process smooth for everyone.

---

## 🤝 General Guidelines

- **Be respectful and kind** in discussions and reviews.
- **Communicate clearly and constructively.**
- **You don't need to be an expert.** Beginners are welcome!
- Keep contributions **focused** and **tested**.
- Respect the project's goals: Leafpad stays **simple, offline and private**. No tracking, no ads, no accounts, no network access.

---

## 🌍 Translations

Translations are done on **[Weblate](https://hosted.weblate.org/engage/leafpad/)**, not via pull requests.
Weblate syncs the translations into this repository automatically.

- Only edit `app/src/main/res/values/strings.xml` (English) in pull requests. All other `values-*` folders are managed by Weblate.
- When you add a new string, give it a clear name and, if the meaning isn't obvious, a short comment for translators.
- The texts for Google Play and F-Droid are in [`fastlane/metadata/android`](fastlane/metadata/android).

---

## 🐞 Bugs and Ideas

Open an [issue](https://github.com/amarradi/leafpad/issues/new/choose) and pick one of the templates:

- **Bug report**: what happened, steps to reproduce, what you expected, your device and Android version, the Leafpad version (shown in the menu).
- **Feature request**: the problem you want to solve and your idea for a solution.
- **Question**: anything else.

Please search the existing issues first to avoid duplicates.

---

## 🛠️ Code Contributions

### Getting started

You need Android Studio (or the Android SDK) and JDK 17.

```bash
git clone https://github.com/amarradi/leafpad.git
cd leafpad
git checkout development
./gradlew assembleDebug   # build a debug APK
./gradlew lint            # run Android Lint
./gradlew build           # everything, including lint and the release APK
```

### Project structure

Leafpad is written in **Java**, follows the **MVVM** pattern and uses **Material 3** components. Minimum version is Android 7.1 (API 25).

| Package | Contents |
|---|---|
| `com.git.amarradi.leafpad` | Activities (`MainActivity`, `NoteEditActivity`, …) |
| `model` | Room database, entities, DAOs and repositories |
| `viewmodel` | ViewModels between UI and repositories |
| `adapter` | RecyclerView adapters |
| `fragment` | Fragments and bottom sheets |
| `helper` / `util` | Formatting, dialogs, sharing, notifications and other helpers |
| `backup` | ZIP backup and restore |

### Code guidelines

- Write Java. Please don't introduce Kotlin without discussing it first.
- Follow the existing code style and naming conventions.
- Keep logic out of the UI layer: put it into ViewModels, repositories or helpers.
- Never hardcode user-visible text. Use string resources.
- If you change the Room database schema, add a migration so existing notes are kept.
- If you change the backup format, keep restoring older backups working.
- Test your changes on a real device or emulator, in light and dark theme.

---

## 🔀 Pull Requests

Development happens on the **`development`** branch.

1. Create your branch from `development`:
   ```bash
   git checkout development
   git pull origin development
   git checkout -b fix/short-description
   ```
2. Make your changes: **one feature or fix per pull request**.
3. Before opening the pull request, update your branch:
   ```bash
   git fetch origin
   git rebase origin/development
   ```
4. Make sure `./gradlew build` passes.
5. Open the pull request **against `development`** and describe:
   - what you changed and why
   - how you tested it
   - screenshots for UI changes
   - the related issue, e.g. `Fixes #123`

Write commit messages in English and in the imperative, e.g. `Add grid view for categories`.

---

## 📝 Other Contributions

All help is welcome:

- Improving icons, colors or accessibility
- Improving documentation
- Testing new versions and reporting problems
- Rating the app or telling others about it

---

## 📄 License

By contributing, you agree that your contributions are published under the [GNU General Public License v3.0](LICENSE).

Thank you for helping make Leafpad better! 💚
