---
description: "Enchaînez des actions dans le navigateur en un seul appel, accédez aux commandes d’un Shadow DOM fermé et choisissez précisément ce que reçoit votre agent IA."
date: 2026-11-29
---




<!-- more -->

## Enchaîner les actions dans le navigateur en un seul appel {#actions}


Le principe est le même pour une séquence plus longue. Cliquer sur un bouton, attendre cinq secondes, attendre que l’activité réseau se calme, saisir du texte dans un champ, appuyer sur Entrée, puis attendre qu’un élément précis apparaisse. La séquence peut aussi attendre l’événement de chargement de la page. Un seul appel suffit pour le tout, ce qui épargne à l’agent les tokens qu’il dépenserait pour un appel et une réponse à chaque étape. Autant laisser l’agent réfléchir à nouveau lorsqu’il a une nouvelle décision à prendre.

## Atteindre les commandes d’un Shadow DOM fermé {#shadow-dom}


## Choisir ce que reçoit le modèle {#tokens}



## N’ouvrir un navigateur qu’en cas de besoin {#requests}


## Suivre un mouvement et ajuster un glissement avec la v0.5.1 {#motion-and-drag}

**Suivre un mouvement.** Une capture d’écran montre où se trouve un objet en mouvement. Mais dans quel sens se déplace-t-il ? Cela compte pour les commandes qui bougent et pour certains CAPTCHA. Avec `browser_observe`, l’agent peut observer deux secondes d’activité sur la page et recevoir une série d’images horodatées. Il voit ce qui a bougé et à quel moment, puis peut préparer sa prochaine séquence d’actions dans le navigateur.

**Ajuster un curseur sans le relâcher.** Quand vous déplacez la poignée d’un curseur, sa valeur peut changer sous le pointeur. Avec la v0.5.1, l’agent peut garder le bouton de la souris enfoncé d’un appel à l’autre. Il peut lire la valeur en cours de déplacement, déplacer encore un peu la poignée et relâcher le bouton quand il atteint la valeur voulue.

