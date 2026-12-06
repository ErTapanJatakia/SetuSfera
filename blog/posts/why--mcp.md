---
description: "Chain browser actions in one call, reach controls inside closed Shadow DOM, and choose exactly what content reaches your AI agent."
date: 2026-11-29
---




<!-- more -->

## Chain browser actions in one call {#actions}


The same goes for a longer sequence. Click a button, wait five seconds, wait for network activity to settle, type into a field, press Enter, then wait for a specific element to appear. The chain can also wait for the page’s load event. That whole sequence takes one tool call, saving the tokens the agent would spend on a separate call and reply for each step. Let the agent think again when there’s something new to decide.

## Reach controls inside closed Shadow DOM {#shadow-dom}


## Choose what reaches the model {#tokens}



## Use a browser only when you need one {#requests}


## See motion and adjust a drag in v0.5.1 {#motion-and-drag}

**See motion.** A screenshot shows where a moving object is. Which way is it going? That matters for moving controls and some CAPTCHAs. With `browser_observe`, the agent can watch two seconds of page activity and get back a series of timestamped frames. It can see what moved and when, then plan its next chain of browser actions.

**Adjust a slider without letting go.** While you drag a slider, its value can change under your pointer. In v0.5.1 the agent can keep the mouse button held down across tool calls. It can read the value mid-drag, move the handle a little more, and release when it reaches the value it wants.

