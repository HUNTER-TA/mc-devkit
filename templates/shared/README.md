# __DISPLAY_NAME__

__PLATFORM_LABEL__ 向け Minecraft プラグインです。

## 要件

- Java 21+
- ビルド: Docker（`mc-dev` CLI または `./scripts/build-jar.sh`）または JDK 21 環境で `./gradlew build`

## ビルド方法

```bash
# mc-dev CLI がある場合
mc-dev build

# スタンドアロン（Docker のみ）
./scripts/build-jar.sh
```

成果物は `dist/` 配下に `.jar` および `.sha256` として出力されます。

## リリース

`vX.Y.Z` 形式のタグを push すると、GitHub Actions によりテスト・ビルド・`SHA256SUMS.txt` 生成・GitHub Releases 公開が自動実行されます。
