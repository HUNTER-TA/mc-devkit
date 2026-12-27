# mc-devkit

Minecraft プラグイン（Paper / Purpur / Velocity、Java 21 & Kotlin 対応）の開発・ビルド・テスト・ローカル検証・リリースを統一管理する汎用開発ツールキットです。
フォークまたはクローンするだけで、自身の GitHub アカウント（GitHub Container Registry / GitHub Actions / GitHub Pages Maven）向けにそのまま運用できます。

## 提供コンポーネント

1. **共通 Docker ビルダーイメージ**: `ghcr.io/<owner>/mc-plugin-builder:jdk21`
   - JDK 21 (Temurin) + Gradle 8.12.1
   - ホスト環境に JDK や Gradle を導入せず、全プラグインで同一のクリーンなビルド環境を共有
2. **GitHub Actions Reusable Workflows**:
   - `<owner>/mc-devkit/.github/workflows/reusable-mc-ci.yml@v1`
   - `<owner>/mc-devkit/.github/workflows/reusable-mc-release.yml@v1`
   - タグ push でテスト・Shadow JAR ビルド・`SHA256SUMS.txt` 生成・カテゴリ別リリースノート自動生成・GitHub Releases 公開まで完全自動化
3. **共通ユーティリティライブラリ（JAR）**: `io.github.<owner>:mc-devkit-common:0.1.0`
   - パッケージ名: `dev.mcdevkit.common`
   - Maven URL: `https://<owner>.github.io/mc-devkit/maven`
   - 外部ランタイム依存ゼロ（Adventure `MiniMessage` 整形・`SemVer` 比較・オンデマンド `GitHubUpdateChecker`）
4. **統一 CLI（`mc-dev`） & 新規プラグイン雛形（Paper / Velocity × Java / Kotlin）**
5. **オンデマンド Docker テストサーバー連携（`mc-dev server` / `mc-dev deploy`）**

## クイックスタート

```bash
# リポジトリをクローンして CLI を PATH へリンク
git clone https://github.com/<owner>/mc-devkit.git
cd mc-devkit
mkdir -p ~/.local/bin
ln -sf "$(pwd)/cli/mc-dev" ~/.local/bin/mc-dev

# 環境診断
mc-dev doctor

# 新規プラグインを作成（Paper + Java 21 が既定）
mc-dev new my-plugin --display-name MyPlugin

# Kotlin や Velocity プラグインを作成する場合
mc-dev new my-kotlin-plugin --type paper --lang kotlin --display-name MyKotlinPlugin
mc-dev new my-proxy-plugin --type velocity --lang java --display-name MyProxyPlugin

# 共通ライブラリ (mc-devkit-common) を最初から組み込む場合
mc-dev new my-plugin --display-name MyPlugin --with-common

# プラグインディレクトリ内でビルド・テスト
mc-dev build
mc-dev test
mc-dev check

# ローカル検証サーバーのオンデマンド起動・配備・RCON確認・停止
mc-dev server up --type paper --mc-version 1.21.4
mc-dev deploy --restart
mc-dev server rcon "plugins"
mc-dev server logs -f
mc-dev server down

# リリース（テスト・ビルド → タグ作成 → push → GitHub Actions 監視）
mc-dev release v1.0.0
mc-dev release v1.0.0 --notes-file release-notes.md

# 全プラグインの依存バージョン統一チェック
mc-dev deps check
```

## フォークして自分の環境で運用する場合

1. 本リポジトリを自分の GitHub アカウントへフォークします。
2. リポジトリ設定（Settings → Pages）で `gh-pages` ブランチを公開対象に設定します。
3. GitHub Actions の `Publish Minecraft Plugin Builder Image` と `Test & Publish mc-devkit-common Maven Repo` を実行すると、以下が自動的にあなたのアカウント配下へ配信されます：
   - Docker イメージ: `ghcr.io/<your-owner>/mc-plugin-builder:jdk21`
   - Maven リポジトリ: `https://<your-owner>.github.io/mc-devkit/maven` (`io.github.<your-owner>:mc-devkit-common`)

## 主な環境変数（任意で上書き可能）

| 環境変数 | 説明 | 既定値 |
| :--- | :--- | :--- |
| `MC_PLUGINS_DIR` | プラグイン群を配置する親ディレクトリ | `mc-devkit` の親ディレクトリ |
| `MC_DEVKIT_REPO` | Reusable Workflow 等の参照元リポジトリ (`<owner>/<repo>`) | `mc-devkit` の `origin` リモートから自動検出 |
| `MC_GITHUB_OWNER` | 既定の GitHub オーナー名 | `MC_DEVKIT_REPO` または `gh` ログインユーザーから自動検出 |
| `MC_BUILDER_IMAGE` | 使用する Docker ビルダーイメージ | `ghcr.io/<owner>/mc-plugin-builder:jdk21` |
| `MC_GRADLE_CACHE` | 共通 Gradle キャッシュディレクトリ | `~/.cache/mc-gradle` |
| `MC_TEST_SERVER_DIR` | ローカルテストサーバーのデータ保存先 | `~/.cache/mc-devkit/test-server` |
| `MC_DEFAULT_VERSION` | Paper 新規作成・テストサーバーの既定 MC バージョン | `1.21.4` |
| `GH_BIN` | 使用する `gh` CLI バイナリのパス | `PATH` 上の `gh` |
