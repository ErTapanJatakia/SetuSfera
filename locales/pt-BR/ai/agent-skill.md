---
---





## Instalação {#installation}

### Skills.sh {#skillssh}

Instale a skill a partir do repositório com a CLI do [skills.sh](https://skills.sh):
```bash
```
A CLI detecta os agentes instalados e adiciona a skill a eles.

### Clawhub {#clawhub}

Se você usa OpenClaw, pode instalar a skill pelo [Clawhub](https://docs.openclaw.ai/tools/clawhub):
```bash
```

### Download manual {#manual-download}


## Conteúdo da skill {#whats-inside}

- **`SKILL.md`**: O primeiro arquivo que o agente lê. Explica a configuração, qual fetcher escolher e as regras de segurança que o agente deve seguir. Por exemplo, sempre passar `--ai-targeted` aos comandos da CLI para se proteger contra injeção de instruções.
- **`references/`**: Cópias em Markdown das páginas de documentação sobre extração de dados, obtenção de páginas, spiders, servidor MCP e integrações. São carregadas conforme a necessidade, para não ocupar o contexto do agente antes da hora.
- **`examples/`**: Scripts prontos para executar que o agente pode usar como base.

