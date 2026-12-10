# チャット型日記

チャットのメッセージを送るように、日付ごとの出来事を記録できるAndroidアプリです。カレンダーから日付を選び、その日の記録を一覧で振り返れます。アプリ本体は `LiveDialyApp` ディレクトリにあります。

## 公開履歴

過去にGoogle Playでリリースしていましたが、現在はストアから削除されています。

- 公開先: [Google Play ストア](https://play.google.com/store/apps/details?id=com.kintomo.livedialyapp)

## 主な機能

- カレンダーで日付を選び、その日の日記を表示・追加する
- 記録のある日付をカレンダー上に表示する
- 当日の投稿には時刻、過去・未来の日付への投稿にはそれぞれ「既読」「未読」を表示する
- 「楽しかった」を含む投稿時にアニメーションを表示する
- メニューからプライバシーポリシーをWebViewで開く
- リリースビルドでバナー広告を表示する

日記は端末内のRoomデータベースに保存されます。現状、投稿の編集・削除やアカウント間の同期機能は実装されていません。

## 技術構成

| 項目 | 内容 |
| --- | --- |
| 言語・UI | Kotlin 1.5.20、Android Views / XML、RecyclerView、Material Components |
| 対応OS | Android 8.0（API 26）以上 |
| SDK | compileSdk / targetSdk 33 |
| ビルド | Android Gradle Plugin 7.0.3、Gradle Wrapper 7.0.2、Java 8互換のバイトコード |
| データ保存 | Room 2.4.2（SQLite）、Kotlin kapt |
| カレンダー | Applandeo Material Calendar View 1.7.0 |
| 外部サービス | Google Mobile Ads、Firebase Analytics、Firebase Crashlytics |
| テスト | JUnit、AndroidX Test、Espresso |

画面と操作は `MainActivity` が担当し、`RecyclerAdapter` / `DiaryViewHolder` が日記の一覧を描画します。`db` パッケージのEntity、DAO、`AppDatabase` が保存と取得を担当します。データベースのスキーマは `app/schemas` に出力され、現在の実装ではバージョン2から3への自動マイグレーションが定義されています。

## セットアップと実行

1. Android StudioとJDK 11を用意し、Android SDK Platform 33をインストールします。
2. Android Studioで `LiveDialyApp` をプロジェクトとして開き、Gradleの同期を実行します。必要に応じてAndroid SDKの場所を設定してください。
3. Google Servicesプラグインが `app/google-services.json` を使用します。このファイルはGitに含めていないため、自分のFirebaseプロジェクトで使用するビルドのアプリケーションIDに対応する設定ファイルを取得して配置してください。デバッグビルドのIDには `.debug` が付加されます。
4. API 26以上のエミュレーターまたはAndroid端末を選び、`app` を実行します。

コマンドラインでは `LiveDialyApp` ディレクトリからGradle Wrapperを使用できます。

```powershell
cd LiveDialyApp
.\gradlew.bat assembleDebug
.\gradlew.bat testDebugUnitTest
```

macOS / Linuxではそれぞれ `./gradlew assembleDebug`、`./gradlew testDebugUnitTest` を実行します。端末またはエミュレーターを接続した状態では、`connectedDebugAndroidTest` で計測テストを実行できます。広告はデバッグビルドでは初期化・読み込みされません。

## ディレクトリ構成

```text
LiveDialyApp/
├── app/
│   ├── src/main/java/com/kintomo/livedialyapp/  # 画面、一覧、データベース
│   ├── src/main/res/                            # レイアウト、画像、文字列など
│   ├── src/test/                                # ローカル単体テスト
│   ├── src/androidTest/                         # Android計測テスト
│   ├── schemas/                                 # Roomスキーマ
│   └── build.gradle                             # アプリのビルド設定
├── gradle/wrapper/                              # Gradle Wrapper設定
├── build.gradle                                 # プロジェクトのビルド設定
└── settings.gradle                              # リポジトリ・モジュール設定
```
