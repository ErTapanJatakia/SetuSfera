---
---





## Installation {#installation}

### Skills.sh {#skillssh}

Installez la skill depuis le dépôt avec la CLI de [skills.sh](https://skills.sh) :
```bash
```
La CLI détecte les agents installés et leur ajoute la skill.

### Clawhub {#clawhub}

Si vous utilisez OpenClaw, vous pouvez installer la skill avec [Clawhub](https://docs.openclaw.ai/tools/clawhub) :
```bash
```

### Téléchargement manuel {#manual-download}


## Contenu de la skill {#whats-inside}

- **`SKILL.md`** : Le premier fichier que l’agent lit. Il présente la configuration, le choix du fetcher et les règles de sécurité à suivre. Par exemple, toujours passer `--ai-targeted` aux commandes de la CLI pour se protéger contre l’injection d’instructions.
- **`references/`** : Des copies en Markdown des pages de documentation sur l’analyse, la récupération de pages, les spiders, le serveur MCP et les intégrations. Elles sont chargées à la demande pour ne pas occuper le contexte de l’agent avant d’être utiles.
- **`examples/`** : Des scripts prêts à exécuter dont l’agent peut s’inspirer.

