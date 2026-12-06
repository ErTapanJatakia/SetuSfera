---
description: "Encadena acciones en el navegador en una sola llamada, accede a los controles de un Shadow DOM cerrado y elige qué contenido recibe tu agente de IA."
date: 2026-11-29
---




<!-- more -->

## Encadena acciones en el navegador en una sola llamada {#actions}


Lo mismo vale para una secuencia más larga. Haz clic en un botón, espera cinco segundos, espera a que se estabilice la actividad de red, escribe en un campo, pulsa Intro y espera a que aparezca un elemento concreto. La secuencia también puede esperar al evento de carga de la página. Todo eso cabe en una sola llamada a la herramienta y ahorra los tokens que el agente gastaría en una llamada y una respuesta por cada paso. Deja que el agente vuelva a pensar cuando tenga algo nuevo que decidir.

## Accede a los controles de un Shadow DOM cerrado {#shadow-dom}


## Elige qué recibe el modelo {#tokens}



## Usa el navegador solo cuando haga falta {#requests}


## Observa el movimiento y ajusta un arrastre con la v0.5.1 {#motion-and-drag}

**Observa el movimiento.** Una captura de pantalla muestra dónde está un objeto en movimiento. ¿Pero hacia dónde va? Eso importa cuando los controles se mueven y también en algunos CAPTCHA. Con `browser_observe`, el agente puede observar la página durante dos segundos y recibir una serie de imágenes con marcas de tiempo. Así puede ver qué se ha movido y cuándo, y planificar la siguiente secuencia de acciones en el navegador.

**Ajusta un control deslizante sin soltarlo.** Al arrastrar el control, su valor puede cambiar bajo el puntero. Con la v0.5.1, el agente puede mantener pulsado el botón del ratón entre llamadas a la herramienta. Puede leer el valor mientras arrastra, mover el control un poco más y soltar el botón cuando alcance el valor que busca.

