---
---





## Installation {#installation}

### Skills.sh {#skillssh}

Installieren Sie den Skill aus dem Repository mit der CLI von [skills.sh](https://skills.sh):
```bash
```
Die CLI erkennt Ihre installierten Agenten und fügt ihnen den Skill hinzu.

### Clawhub {#clawhub}

Wenn Sie OpenClaw nutzen, können Sie den Skill über [Clawhub](https://docs.openclaw.ai/tools/clawhub) installieren:
```bash
```

### Manueller Download {#manual-download}


## Inhalt des Skills {#whats-inside}

- **`SKILL.md`**: Die Datei, die der Agent zuerst liest. Sie erklärt die Einrichtung, die Auswahl des Fetchers und die Sicherheitsregeln. Zum Beispiel muss der Agent bei CLI-Befehlen immer `--ai-targeted` verwenden, um sich vor Prompt Injection zu schützen.
- **`references/`**: Markdown-Kopien der Dokumentation zu Parsing, Fetchern, Spidern, dem MCP-Server und Integrationen. Sie werden erst bei Bedarf geladen und belegen vorher keinen Platz im Kontext des Agenten.
- **`examples/`**: Sofort ausführbare Skripte, die der Agent als Vorlage verwenden kann.

