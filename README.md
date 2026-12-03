# Unicode Hex IME

[English](#english) | [日本語](#日本語)

---

## English

A joke Android keyboard (IME) for typing Unicode characters directly by their hexadecimal code point.

### Layout

A 4×5 grid. The left 4×4 block holds the hex digits `0`–`F`; the right column holds four function keys.

```
0 1 2 3 | 5
4 5 6 7 | ␣
8 9 A B | ⌫
C D E F | ⏎
```

### How it works

- Type **4 hex digits** and the matching Unicode character is committed automatically.
  - Example: `3` `0` `4` `2` → あ (U+3042)
- Digits typed so far are shown as underlined composing text.
- **`5` key** (top right): the next conversion waits for **5 digits** instead of 4. The key lights up orange, and returns to normal after one conversion. Press it again to cancel.
  - Example: `5`, then `1` `F` `6` `0` `0` → 😀 (U+1F600)
- **␣**: commits a space (pending digits are discarded).
- **⌫**: deletes the last pending digit; if none, acts as a normal Backspace.
- **⏎**: performs the editor action (search, send, etc.) if the field has one; otherwise inserts a newline.
- Invalid code points (surrogates `D800`–`DFFF`, or above `10FFFF`) are discarded.

### Build

#### Android Studio

1. Open this folder in Android Studio and let Gradle sync.
2. Set the run configuration's **Launch Options** to **Nothing** (the app has no Activity).
3. Run it on a device or emulator.

#### GitHub Actions

1. Push this repository to GitHub (branch `main`).
2. Open the **Actions** tab. The "Build APK" workflow runs on every push, or manually via **Run workflow**.
3. When it finishes, download the `UnicodeHexIME-debug` artifact. It contains `app-debug.apk`.

The Gradle wrapper is not included; the workflow uses Gradle 8.7 directly.

### Enable the keyboard

1. Install the APK (allow "install unknown apps" if prompted).
2. Go to **Settings → Keyboard management** (the exact name varies by device) and enable **Unicode直接入力**.
3. Switch to it using the keyboard switcher.

### Notes

- The debug APK is signed with an auto-generated debug key. In GitHub Actions the key differs per build, so updating over an earlier install may fail; uninstall the old one first.
- Requires Android 7.0 (API 24) or later.

---

## 日本語

16進数のコードポイントを入力して、Unicode文字を直接入力するジョークAndroidキーボード(IME)です。

### レイアウト

縦4×横5のマス目です。左の4×4に `0`〜`F` が並び、右の列に4つの機能キーがあります。

```
0 1 2 3 | 5
4 5 6 7 | ␣
8 9 A B | ⌫
C D E F | ⏎
```

### 使い方

- 16進数を **4桁** 入力すると、対応するUnicode文字が自動で確定します。
  - 例: `3` `0` `4` `2` → あ (U+3042)
- 入力途中の桁は、下線付きの未確定文字として表示されます。
- **`5` キー**(右上): 次の1回だけ、4桁ではなく **5桁** 入力で変換します。押すとオレンジに光り、1回変換すると元に戻ります。もう一度押すと取り消せます。
  - 例: `5` を押してから `1` `F` `6` `0` `0` → 😀 (U+1F600)
- **␣**: スペースを入力します(未確定の桁は破棄されます)。
- **⌫**: 未確定の桁があれば最後の1桁を消し、なければ通常のBackspaceとして動作します。
- **⏎**: 入力欄にアクション(検索、送信など)があればそれを実行し、なければ改行します。
- 不正なコードポイント(サロゲート領域 `D800`〜`DFFF`、`10FFFF` 超)は破棄されます。

### ビルド方法

#### Android Studio

1. このフォルダをAndroid Studioで開き、Gradle Syncを待ちます。
2. 実行構成の **Launch Options** を **Nothing** にします(このアプリにはActivityがありません)。
3. 実機またはエミュレータで実行します。

#### GitHub Actions

1. このリポジトリをGitHubにpushします(ブランチは `main`)。
2. **Actions** タブを開きます。「Build APK」はpushのたびに自動で走り、**Run workflow** から手動実行もできます。
3. 完了後、Artifactsの `UnicodeHexIME-debug` をダウンロードします。中に `app-debug.apk` が入っています。

Gradle Wrapperは含まれていません。ワークフローではGradle 8.7を直接指定しています。

### キーボードの有効化

1. APKをインストールします(「提供元不明のアプリ」の許可が求められる場合があります)。
2. **設定 → キーボードの管理**(名称は端末により異なります)で「Unicode直接入力」を有効にします。
3. キーボード切替でこのキーボードを選びます。

### 補足

- デバッグ版APKは、自動生成されたデバッグ用の鍵で署名されます。GitHub Actionsではビルドごとに鍵が変わるため、以前のAPKへの上書きインストールに失敗することがあります。その場合は、古いほうをアンインストールしてください。
- Android 7.0(API 24)以降が必要です。
