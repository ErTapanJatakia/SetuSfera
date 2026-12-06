---
---





## Instalación {#installation}

### Skills.sh {#skillssh}

Instala la skill desde el repositorio con la CLI de [skills.sh](https://skills.sh):
```bash
```
La CLI detecta los agentes que tienes instalados y les añade la skill.

### Clawhub {#clawhub}

Si usas OpenClaw, puedes instalar la skill desde [Clawhub](https://docs.openclaw.ai/tools/clawhub):
```bash
```

### Descarga manual {#manual-download}


## Contenido {#whats-inside}

- **`SKILL.md`**: El archivo que el agente lee primero. Explica la configuración, qué fetcher elegir y las reglas de seguridad que debe seguir. Por ejemplo, añadir siempre `--ai-targeted` a los comandos de la CLI para protegerse de la inyección de instrucciones.
- **`references/`**: Copias en Markdown de las páginas de documentación sobre extracción de datos, obtención de páginas, spiders, el servidor MCP e integraciones. Se cargan cuando hacen falta para no ocupar el contexto del agente antes de tiempo.
- **`examples/`**: Scripts listos para ejecutar que el agente puede usar como base.

