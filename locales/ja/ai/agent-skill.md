---
---





## インストール {#installation}

### Skills.sh {#skillssh}

[skills.sh](https://skills.sh) CLI を使って、リポジトリから Skill をインストールします。
```bash
```
CLI がインストール済みのエージェントを検出し、それぞれに Skill を追加します。

### Clawhub {#clawhub}

OpenClaw を使っている場合は、[Clawhub](https://docs.openclaw.ai/tools/clawhub) からインストールできます。
```bash
```

### 手動ダウンロード {#manual-download}


## 含まれるもの {#whats-inside}

- **`SKILL.md`**：エージェントが最初に読むファイルです。セットアップ、Fetcher の選び方、守るべき安全上のルールを説明しています。例えば、プロンプトインジェクションを防ぐため、CLI コマンドには常に `--ai-targeted` を渡します。
- **`references/`**：ドキュメントページの Markdown 版です。解析、ページ取得、Spider、MCP サーバー、連携機能を扱います。必要なときに読み込むため、それまではエージェントのコンテキストを消費しません。
- **`examples/`**：エージェントがコピーして使える、実行可能なスクリプトです。

