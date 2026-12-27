# AGENTS.md — __DISPLAY_NAME__

本プロジェクトは `mc-devkit`（`__DEVKIT_REPO__`）の標準構成をベースにしています。

## 1. プロジェクト概要

- **プラグイン名**: __DISPLAY_NAME__ (`__PLUGIN_SLUG__`)
- **パッケージ**: `__PACKAGE_NAME__`
- **プラットフォーム / 言語**: __PLATFORM_LABEL__ / __LANG_LABEL__ (Java 21 / Gradle Version Catalog)

## 2. ビルド・テスト・ローカル検証・リリース

```bash
# テスト + ビルド（dist/__PLUGIN_SLUG__-*.jar + .sha256 生成）
mc-dev build

# 単体テストのみ
mc-dev test

# オンデマンド検証サーバー起動 → 配備 → RCON/ログ確認 → 停止
mc-dev server up --type __PLATFORM__
mc-dev deploy --restart
mc-dev server logs -f
mc-dev server down

# リリース（タグ作成 → push → GitHub Releases 自動公開）
mc-dev release v1.0.0
```
