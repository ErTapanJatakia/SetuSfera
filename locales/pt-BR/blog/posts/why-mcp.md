---
description: "Encadeie ações do navegador em uma chamada, acesse controles dentro de um Shadow DOM fechado e escolha exatamente qual conteúdo chega ao seu agente de IA."
date: 2026-11-29
---




<!-- more -->

## Encadeie ações do navegador em uma chamada {#actions}


O mesmo vale para uma sequência mais longa. Clique em um botão, espere cinco segundos, aguarde a atividade de rede se estabilizar, digite em um campo, pressione Enter e espere um elemento específico aparecer. A sequência também pode aguardar o evento de carregamento da página. Tudo isso cabe em uma chamada à ferramenta e economiza os tokens que o agente gastaria com uma chamada e uma resposta para cada etapa. Deixe o agente pensar de novo quando houver uma nova decisão a tomar.

## Alcance controles dentro de um Shadow DOM fechado {#shadow-dom}


## Escolha o que chega ao modelo {#tokens}



## Use o navegador só quando precisar {#requests}


## Observe o movimento e ajuste a posição durante o arraste na v0.5.1 {#motion-and-drag}

**Observe o movimento.** Uma captura de tela mostra onde um objeto em movimento está. Mas para que lado ele está indo? Isso importa ao interagir com controles que se movem e com alguns CAPTCHAs. Com `browser_observe`, o agente pode observar a atividade da página por dois segundos e receber uma sequência de quadros com marcações de tempo. Assim, ele vê o que se moveu e quando, e planeja a próxima sequência de ações no navegador.

**Ajuste o controle deslizante sem soltar o marcador.** Ao arrastar o marcador, o valor sob o ponteiro pode mudar. Na v0.5.1, o agente pode manter o botão do mouse pressionado entre as chamadas à ferramenta. Ele pode ler o valor durante o arraste, mover o marcador mais um pouco e soltá-lo quando chegar ao valor desejado.

