# AGENTS.md — mc-devkit

このリポジトリは、複数の Minecraft プラグイン（Paper / Purpur / Velocity、Public / Private 両方）で共通利用できる **ビルド・CI/CD・共通ライブラリ・テンプレート・オンデマンド検証サーバー基盤** を提供します。

---

## 1. コンポーネント構成

| パス | 役割 | 配信先 |
| :--- | :--- | :--- |
| `docker/Dockerfile` | 共通ビルド環境（JDK 21 Temurin + Gradle 8.12.1） | `ghcr.io/<owner>/mc-plugin-builder:jdk21` |
| `.github/workflows/reusable-mc-{ci,release}.yml` | 各プラグインから `uses:` で呼び出す共通 CI / Release ワークフロー | GitHub Actions (`@v1` タグ参照) |
| `libraries/mc-devkit-common/` | 共通ユーティリティライブラリ（MiniMessage 整形 / SemVer / GitHub 更新チェック / `dev.mcdevkit.common`） | GitHub Pages Maven (`https://<owner>.github.io/mc-devkit/maven`) |
| `cli/mc-dev` | ローカル統一 CLI（`~/.local/bin/mc-dev` へ symlink） | ローカル開発環境 |
| `templates/{paper,velocity}-{java,kotlin}/` | 新規プラグイン標準雛形（Version Catalog & Shadow JAR 組み込み済み） | `mc-dev new` |
| `templates/versions-master.toml` | 全プラグイン共通の推奨バージョン基準表 | `mc-dev deps check` |

---

## 2. 変更時の必須ルール（不変条件）

1. **Reusable Workflow の後方互換性を維持する**
   - 既存プラグインは `@v1` タグで呼び出すため、`reusable-mc-{ci,release}.yml` の既存入力パラメータ名を破壊的に変更しないこと。新規オプションは必ずデフォルト値付きの任意パラメータとして追加する。
2. **特定個人・特定サーバー環境へのハードコード禁止**
   - 特定の GitHub アカウント名、ローカル絶対パス、特定サーバー環境（ホスト IP / 固有サーバー構成）をコード・テンプレート・ドキュメントに直書きしないこと。環境依存値は `git remote` / `GITHUB_REPOSITORY_OWNER` / 環境変数から動的解決する。
3. **`mc-devkit-common` の軽量性・安全性**
   - Paper / Velocity のランタイムに標準同梱される Adventure API（`compileOnly`）および JDK 21 標準 API のみを使用し、余計な外部ランタイム依存を追加しないこと。
   - 更新チェック（`GitHubUpdateChecker`）は常駐ポーリングせずオンデマンド実行とし、リダイレクト時に初期ホスト以外へ `Authorization` ヘッダを送らないこと。
   - ライブラリ変更時は必ず `./gradlew --no-daemon check` を通過させてから公開する。
4. **Maven リポジトリの過去バージョン保持**
   - `gh-pages` ブランチの `maven/` へ直接追記公開することで、旧バージョン参照中のプラグインを壊さないこと。
5. **リソース効率とテストサーバー運用**
   - ローカルテストサーバー（`mc-dev server up`）は必ず `--restart=no` とリソース上限付きでオンデマンド起動し、検証完了後は `mc-dev server down` で停止する。
6. **機密情報の絶対非コミット**
   - Public リポジトリであるため、パスワード・PAT・RCON 認証情報の実値等を一切含めないこと。
