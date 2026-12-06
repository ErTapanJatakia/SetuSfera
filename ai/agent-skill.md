---
---





## Installation

### Skills.sh

Install the skill from the repository with the [skills.sh](https://skills.sh) CLI:
```bash
```
The CLI detects the agents you have installed and adds the skill to them.

### Clawhub

If you use OpenClaw, you can install the skill through [Clawhub](https://docs.openclaw.ai/tools/clawhub):
```bash
```

### Manual download


## What's inside

- **`SKILL.md`**: The entry point the agent reads first. It covers setup, which fetcher to choose, and the safety rules the agent must follow, like always passing `--ai-targeted` to the CLI commands for prompt injection protection.
- **`references/`**: Markdown mirrors of the documentation pages (parsing, fetching, spiders, MCP server, and integrations), loaded on demand so they don't consume the agent's context until needed.
- **`examples/`**: Ready-to-run scripts the agent can copy from.

