---
---





## 安装 {#installation}

### Skills.sh {#skillssh}

使用 [skills.sh](https://skills.sh) CLI 从仓库安装：
```bash
```
CLI 会检测已安装的智能体，并为它们添加该 Skill。

### Clawhub {#clawhub}

如果使用 OpenClaw，可以通过 [Clawhub](https://docs.openclaw.ai/tools/clawhub) 安装：
```bash
```

### 手动下载 {#manual-download}


## 内容 {#whats-inside}

- **`SKILL.md`**：智能体首先读取的入口文件。它介绍设置方法、Fetcher 的选择和必须遵守的安全规则。例如，调用 CLI 命令时始终传入 `--ai-targeted`，以防范提示词注入。
- **`references/`**：文档页面的 Markdown 副本，涵盖解析、页面获取、Spider、MCP 服务器和集成。它们按需加载，使用前不会占用智能体的上下文。
- **`examples/`**：可直接运行的脚本，供智能体参考。

