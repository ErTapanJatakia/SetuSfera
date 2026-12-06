---
description: "Führen Sie mehrere Browseraktionen mit einem Aufruf aus, erreichen Sie Bedienelemente in einem geschlossenen Shadow DOM und legen Sie fest, was Ihr KI-Agent zu sehen bekommt."
date: 2026-11-29
---




<!-- more -->

## Mehrere Browseraktionen mit einem Aufruf ausführen {#actions}


Dasselbe gilt für längere Abläufe. Auf eine Schaltfläche klicken, fünf Sekunden warten, warten, bis sich die Netzwerkaktivität beruhigt hat, Text in ein Feld eingeben, die Eingabetaste drücken und warten, bis ein bestimmtes Element erscheint. Der Ablauf kann auch auf das Ladeereignis der Seite warten. Für all das reicht ein Werkzeugaufruf. Das spart die Tokens, die der Agent sonst für einen eigenen Aufruf und die Antwort bei jedem Schritt verbrauchen würde. Der Agent kann wieder nachdenken, sobald es etwas Neues zu entscheiden gibt.

## Bedienelemente in einem geschlossenen Shadow DOM erreichen {#shadow-dom}


## Festlegen, was das Modell zu sehen bekommt {#tokens}



## Den Browser erst öffnen, wenn er gebraucht wird {#requests}


## Mit v0.5.1 Bewegungen erkennen und beim Ziehen nachjustieren {#motion-and-drag}

**Bewegungen erkennen.** Ein Screenshot zeigt, wo sich ein bewegtes Objekt befindet. Aber in welche Richtung bewegt es sich? Bei beweglichen Bedienelementen und manchen CAPTCHAs kommt es genau darauf an. Mit `browser_observe` kann der Agent das Geschehen auf der Seite zwei Sekunden lang beobachten und erhält eine Reihe von Einzelbildern mit Zeitstempeln. Er sieht, was sich wann bewegt hat, und kann die nächste Folge von Browseraktionen planen.

**Einen Schieberegler anpassen, ohne loszulassen.** Wenn Sie einen Schieberegler ziehen, kann sich sein Wert unter dem Mauszeiger ändern. Mit v0.5.1 kann der Agent die Maustaste über mehrere Werkzeugaufrufe hinweg gedrückt halten. Er kann den Wert während des Ziehens ablesen, den Griff ein Stück weiterschieben und die Taste beim gewünschten Wert loslassen.

