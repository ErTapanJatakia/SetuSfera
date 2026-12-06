---
---

# Änderungsverlauf {#changelog}



**Ein Wartungsupdate mit vielen Fehlerbehebungen, Verbesserungen und einigen Sicherheitsupdates 🚀**

!!! warning "Warnung"

    **Drei inkompatible Änderungen betreffen Spider, HTTP-Uploads und die Angabe eines eigenen Browserpfads.** Lesen Sie vor dem Update den [Migrationsleitfaden](migrating-to-v0.5.md#quick-migration-checklist).

### ⚠️ Inkompatible Änderungen {#v0.5.2-breaking-changes}

- **Bereiten Sie die Upload-Daten vor dem Senden vor.** HTTP-Fetcher und Spider-Anfragen akzeptieren keine Streams mehr in `data` oder `content`. Auch die Optionen `files` und `multipart` entfallen. Übergeben Sie die kodierten Bytes in `content` und setzen Sie den passenden `Content-Type`. Enthält ein gespeicherter Crawl Anfragen mit Streams als Body, starten Sie einen neuen Crawl. [Migrationsleitfaden für Uploads](migrating-to-v0.5.md#prepare-upload-bodies-before-sending).

### 🐛 Fehlerbehebungen {#v0.5.2-bug-fixes}

- **Spider erkennen zwei POST-Anfragen jetzt als verschieden, wenn nur die Rohdaten im Body abweichen.** Die Duplikaterkennung und die Suche im Cache verwenden URL, Methode und Body in der Form, die der HTTP-Client für den Versand vorbereitet. Das gilt auch für Formularfelder mit mehreren Werten.

### Dokumentation {#v0.5.2-docs}



**Kleiner Versionssprung, großes Browser-Upgrade! Mit dieser Version können KI-Agenten Bewegungen verfolgen und Drag-and-drop steuern. Dazu kommen eigene Klassen für entfernte Browser-Sitzungen und Korrekturen für Parser, Spider, Proxys und die Shell 🚀**

!!! warning "Warnung"

    **Diese Version enthält inkompatible Änderungen an Verbindungen zu entfernten Browsern. Für Verbindungen zu entfernten Browsern ist jetzt eine neue Browser-Sitzungsklasse erforderlich. Lesen Sie vor dem Update den [Migrationsleitfaden für entfernte Sitzungen](migrating-to-v0.5.md#move-cdp-connections-to-remote-sessions).**

### 🚀 Neuerungen und Verbesserungen der Bedienung {#v0.5.1-new-stuff-and-quality-of-life-changes}

- **KI-Agenten können jetzt Bewegungen verfolgen und die Maus genauer steuern** (siehe [Dokumentation](ai/mcp-server.md)):

    - **Die Seite in Bewegung beobachten**: Eine kurze Bildfolge hilft dem Agenten, Animationen, bewegte Bedienelemente und Änderungen zu verstehen, die ein einzelner Screenshot übersehen kann.
    - **Ziehen, prüfen, anpassen und ablegen**: Eine Maustaste gedrückt halten, ein Element oder einen Schieberegler bewegen, die Seite bei gedrückter Taste prüfen, dann die Position anpassen und loslassen. Unterstützt die linke, rechte und mittlere Maustaste.
    - **Einen entfernten Browser mit bestehender Anmeldung wiederverwenden** oder mit einem getrennten Browser-Kontext starten. So kann der Agent die passende Sitzung für die Aufgabe wählen.
    - **Weniger Tokens für Werkzeugbeschreibungen verbrauchen**, dank kürzerer Texte und weniger wiederholter Hinweise.

- **Eigene Klassen für entfernte Browser-Sitzungen mit Kontrolle über die Wiederverwendung von Anmeldungen**. `RemoteSession` und `AsyncRemoteSession` verbinden sich über einen HTTP- oder WebSocket-CDP-Endpunkt mit einem bestehenden Chromium-Browser. Sie unterstützen die üblichen Funktionen der Stealth-Sitzungen, einschließlich des Lösens von Cloudflare-Prüfungen. Beide Klassen sind auch in der interaktiven Shell verfügbar. (Siehe [Dokumentation](fetching/stealthy.md#3-cdp-connection))

    ```python

    with RemoteSession(cdp_url="http://localhost:9222", new_context=False) as session:
        page = session.fetch("https://example.com")
    ```


- **Die Kodierung der Protokolldatei eines Spiders wählen**, mit `log_file_encoding="utf-8"` oder einer anderen Kodierung. Der Standardwert `None` behält Pythons Standardkodierung bei. (Siehe [Dokumentation](spiders/advanced.md#logging))

### 🐛 Fehlerbehebungen {#v0.5.1-bug-fixes}



- **Die Ressourcenbereinigung des Browsers verbessert, wenn das Einrichten einer Sitzung oder das Schließen eines Kontexts fehlschlägt**. Eigene Ressourcen werden freigegeben, während übernommene entfernte Kontexte offen bleiben.



!!! warning "Warnung"

    **Diese Version enthält so viele inkompatible Änderungen, dass sie hier nicht alle aufgeführt werden können. Lesen Sie vor dem Update den [Leitfaden zur Migration auf v0.5](migrating-to-v0.5.md).**

### 🚀 Neuerungen und Verbesserungen der Bedienung {#v0.5-new-stuff-and-quality-of-life-changes}

- **Ein deutlich leistungsfähigerer MCP-Server für KI-Agenten, der fast jedes CAPTCHA lösen kann** (siehe [Dokumentation](ai/mcp-server.md)):

    - **Vollständige Browser-Abläufe**: Formulare ausfüllen, klicken, den Mauszeiger über Elemente bewegen, scrollen, die Tastatur verwenden, Dialoge bedienen und auf Ergebnisse warten, alles in einer geordneten Folge. Unterstützt verschiedene Feldtypen und langsamere Interaktionen. Die Aktionen stoppen beim ersten Fehler.
    - **Die aktuelle Seite ohne Neuladen lesen und durchsuchen**: HTML, Markdown oder Text aus einer ganzen Seite oder einem einzelnen Element extrahieren. Durchsuchbare Seitenansichten zeigen Rollen, Namen und Positionen der Elemente. Gezielte Ansichten behalten den umgebenden Kontext bei.
    - **Eigenes JavaScript ausführen und gezielte Screenshots aufnehmen**: Skripte ausführen, auch mit asynchronen Vorgängen und Zugriff auf das JavaScript der Seite. Einzelne Elemente, den sichtbaren Bereich oder die ganze Seite als PNG oder JPEG aufnehmen.
    - **Netzwerkaktivität prüfen und Anmeldungen wiederverwenden**: Aufgezeichnete Anfragen und Antworten untersuchen, den Anmeldestatus des Browsers speichern und wiederherstellen und mit Elementen in offenem oder geschlossenem Shadow DOM interagieren. Lesen Sie den aufgezeichneten Datenverkehr, bevor Sie die Sitzung schließen.
    - **Weniger Tokens verwenden und klarere Fehler erhalten**: Kürzere Werkzeugbeschreibungen und gemeinsame Hinweise vermeiden Wiederholungen. Fehler bei Browsern und Anfragen erreichen die Agenten mit hilfreichen Meldungen.

- **Sehen Sie die Anfragen hinter der Seite**. Aktivieren Sie `record_requests=True`, um abgeschlossenen Datenverkehr über Ladevorgänge, Aktionen und Tabs hinweg aufzuzeichnen. Prüfen Sie dann die gespeicherten Antworten, ohne Anfragen erneut zu senden. (Siehe [Dokumentation](fetching/stealthy.md#network-history))

    ```python

    with StealthySession(record_requests=True) as session:
        session.fetch("https://example.com", network_idle=True)
        for response in session.network.search(url_pattern=r"/api/", limit=None):
            print(response.url, response.status, response.body)
    ```

    - Nach URL, Methode, Ressourcentyp oder Status filtern und eine einzelne Antwort anhand ihrer ID abrufen. Header, gesendete Daten, API-Antworten, HTTP-Fehler und Weiterleitungen über die gewohnte `Response`-API prüfen.
    - Speichert unterstützte Textkörper innerhalb der Größenlimits sowie Metadaten und einen Grund, wenn ein Antwortkörper nicht gespeichert werden kann. Das Standardlimit beträgt 1.000 Anfragen. Funktioniert mit synchronen und asynchronen Sitzungen. Der gespeicherte Python-Verlauf bleibt nach dem Schließen lesbar.

- **Speichern Sie eine Anmeldung einmal und verwenden Sie sie bei weiteren Läufen wieder**. `save_state(path)` und `load_state(path)` speichern Cookies, lokalen Speicher und IndexedDB in Playwright-kompatiblem JSON. Sowohl synchrone als auch asynchrone Browser-Sitzungen unterstützen sie. (Siehe [Dokumentation](fetching/stealthy.md#save-and-load-session-state))
    - Laden Sie den Zustand, bevor Sie eine Seite abrufen oder neu laden. Erfordert einen gestarteten, gemeinsam genutzten Browser-Kontext ohne `proxy_rotator`. Tabs, Browser-Einstellungen und `sessionStorage` werden nicht gespeichert.

- **Extrahieren Sie offenes Shadow DOM mit `pierce_shadow=True`** und verwenden Sie anschließend CSS oder XPath wie gewohnt. Verfügbar in Browser-Fetchern, Sitzungen und über die CLI-Option `--pierce-shadow`. Behält Slot-Inhalte bei, ohne die aktive Seite zu ändern. Geschlossene Wurzeln und iframe-Dokumente sind in der HTML-Erfassung nicht enthalten. (Siehe [Dokumentation](fetching/stealthy.md#shadow-dom))

- **Wählen Sie, wie Ihr Spider eine Website durchsucht**. `CrawlSpider` und seine Unterklassen, darunter `ContentSpider`, unterstützen `crawl_strategy="bfs"`, um die ältesten Anfragen zuerst einzuplanen, oder `"dfs"` für die neuesten zuerst. Die Priorität hat weiterhin Vorrang. Parallel verarbeitete Seiten können in einer anderen Reihenfolge fertig werden. (Siehe [Dokumentation](spiders/generic-templates.md#crawl-order))

### 🐛 Fehlerbehebungen {#v0.5-bug-fixes}

- **Verbessertes Parsen der Zeichensatzangaben in Browser-Antworten**, auch bei unterschiedlicher Groß- und Kleinschreibung, Leerzeichen oder Werten in Anführungszeichen.




### Dokumentation {#v0.5-docs}

- **Die gesamte Website spricht jetzt zehn Sprachen**: Englisch, Arabisch, Spanisch, brasilianisches Portugiesisch, Französisch, Deutsch, vereinfachtes Chinesisch, Japanisch, Russisch und Koreanisch. Leitfäden, API-Referenzen, Tutorials und der [Änderungsverlauf](changelog.md) sind übersetzt. Arabisch unterstützt die Leserichtung von rechts nach links. Beim Sprachwechsel bleiben Seite und Abschnitt erhalten.
- **Klarere Leitfäden, README-Beispiele und Einrichtungsschritte**, die Checkpoint-Daten, Browser-Kodierungen, gespeicherten Zustand, Netzwerkverlauf, Shadow DOM und Crawl-Reihenfolge abdecken.
- **Den Agent Skill aktualisiert**, einschließlich Beispielen, Referenzen und herunterladbarem Archiv, für die aktuellen Browser- und MCP-Werkzeuge.
- **Den Änderungsverlauf auf die Website verschoben** und Zugriff auf den Markdown-Quelltext jeder Seite hinzugefügt.

### Projekt {#v0.5-project}

- Tests für Browser-Aktionen, Dialoge, Extraktion, Screenshots, JavaScript, Netzwerkaufzeichnung, Zustandsdateien, Shadow DOM und Crawler-Korrekturen erweitert.
- Gemeinsame Build-Konfiguration der mehrsprachigen Dokumentation und Hinweise für Beiträge aktualisiert.


**Eine der größten Veröffentlichungen dieses Jahres: ein überarbeiteter MCP-Server, Markdown für RAG mit einer Zeile Code, besseres Lösen von Cloudflare-Prüfungen und Browser-Tabs, die für die Automatisierung offen bleiben 🚀**

!!! warning "Warnung"


### 🚀 Neuerungen und Verbesserungen der Bedienung {#v0.4.15-new-stuff-and-quality-of-life-changes}

- **Browser-Tabs bleiben jetzt offen und werden für weitere Anfragen wiederverwendet** (siehe [Dokumentation](fetching/stealthy.md#session-management)):
    - Alle Browser-Sitzungen behalten ihre Tabs nach einer Anfrage. Die nächste Anfrage nutzt einen freien Tab, statt einen neuen zu öffnen.
    - Jede Anfrage wendet ihre eigenen Einstellungen (Zeitlimits, Header und Ressourcensperren) erneut auf den zugewiesenen Tab an. So gelangen keine Einstellungen von einer Anfrage in die nächste.
    - Tabs mit Fehlern werden geschlossen und ersetzt. Die neue Methode `close_pages()` schließt alle offenen Tabs.
    - Die abgerufene Seite bleibt geladen. Eine Funktion `page_setup` in der nächsten Anfrage läuft deshalb auf dieser Seite, bevor der Browser zu einer anderen wechselt. Damit lassen sich Automatisierungsschritte über mehrere Anfragen verknüpfen.

- **Wandeln Sie jede Seite mit `Response.markdown()` in sauberes Markdown für LLMs um** (siehe [Dokumentation](ai/building-rag-systems.md)):

    ```python

    markdown = Fetcher.get("https://example.com").markdown(main_content_only=True)
    ```

    - Skripte, Stile und versteckte Inhalte für Prompt Injection werden immer zuerst entfernt, mit derselben Bereinigung wie im MCP-Server.
    - Übergeben Sie `css_selector`, um nur die benötigten Elemente umzuwandeln.

- **Neue Vorlage `SiteToMarkdownSpider`, um eine ganze Website zu crawlen und eine Markdown-Sammlung für RAG-Pipelines zu erstellen** (siehe [Dokumentation](ai/building-rag-systems.md)):

    ```python

    class DocsSpider(SiteToMarkdownSpider):
        name = "docs"
        start_urls = ["https://example.com/docs/"]
        allowed_domains = {"example.com"}
        output_dir = "docs_markdown"

    result = DocsSpider().start()
    result.items.to_jsonl("docs.jsonl")
    ```

    - Liefert einen Datensatz pro Seite mit `url`/`title`/`markdown`. Der optionale Parameter `output_dir` schreibt eine Markdown-Datei pro Seite.
    - `max_pages` begrenzt den Crawl. Da die Vorlage auf `CrawlSpider` aufbaut, haben Sie durch Überschreiben von `rules()` volle Kontrolle über die verfolgten Links.

    - Die 13 Werkzeuge sind jetzt in zwei Modi aufgeteilt: Werkzeuge für einzelne Aufrufe (`fetch`, `bulk_fetch`, `stealthy_fetch`, `bulk_stealthy_fetch`), die immer ihren eigenen Browser starten und ihre tatsächlichen Standardwerte anzeigen, sowie Sitzungswerkzeuge, die eine einmal geöffnete Sitzung nutzen.
    - Das neue Werkzeug `session_fetch` ruft Seiten über eine Browser-Sitzung ab. `open_session` enthält jetzt nur noch Einstellungen auf Browser-Ebene und gibt dem KI-Agenten die tatsächlich verwendeten Einstellungen der Sitzung zurück.
    - Das Werkzeug `get` wurde in `make_request` umbenannt und unterstützt jetzt jede HTTP-Methode.
    - Die neuen Werkzeuge `open_request_session` und `session_make_request` geben der KI dauerhafte HTTP-Sitzungen, die Cookies und den Browser-Fingerprint zwischen Anfragen behalten.

    - Übergeben Sie `--host 0.0.0.0`, um Verbindungen aus dem Netzwerk anzunehmen.

### 🐛 Fehlerbehebungen {#v0.4.15-bug-fixes}


### Dokumentation {#v0.4.15-docs}

- **Die Website-Bereiche wurden neu geordnet**: Der neue Bereich „Mit KI verwenden“ enthält den MCP-Server, die neue Seite zum [Agent Skill](ai/agent-skill.md) und die Anleitung zum [Aufbau von RAG-Systemen](ai/building-rag-systems.md). Die Anleitung zum Wechsel von BeautifulSoup steht jetzt neben der Scrapy-Integration unter „Integrationen und Migrationen“.
- **Ein [Änderungsverlauf](changelog.md) wurde hinzugefügt**, der die Hinweise zu allen bisher veröffentlichten Versionen im Repository enthält.


**Ein schnelles Wartungsupdate zur Behebung der Installation mit `uv` 🔧**

### 🐛 Fehlerbehebungen {#v0.4.14-bug-fixes}

- **Behoben: `uv` weigerte sich standardmäßig, v0.4.13 zu installieren, und wechselte ohne Hinweis zu einer älteren Version**. Die vorherige Version verlangte eine Vorabversion von `curl_cffi`. `uv` erlaubt das nur, wenn es ausdrücklich aktiviert wird.


**Ein neues Update mit Feed-Spidern und einem intelligenteren MCP-Server 🎉**

### 🚀 Neuerungen und Verbesserungen der Bedienung {#v0.4.13-new-stuff-and-quality-of-life-changes}

- **Neue Spider-Vorlagen für Feeds**. `XMLFeedSpider` durchläuft die Knoten beliebiger XML-Feeds (RSS, Atom, Produkt-Feeds usw.), und `CSVFeedSpider` durchläuft CSV-Zeilen als Dictionaries. Beide entpacken mit gzip komprimierte Feeds automatisch. (Siehe [Dokumentation](spiders/generic-templates.md))

  ```python

  class RSSSpider(XMLFeedSpider):
      name = "rss"
      start_urls = ["https://example.com/feed.xml"]

      async def parse_node(self, response, node):
          yield {"title": node.findtext("title"), "link": node.findtext("link")}

  result = RSSSpider().start()
  ```

- **Der MCP-Server wurde auf MCP SDK v2 umgestellt und verbessert**. Er enthält jetzt Anweisungen, die Ihrem KI-Agenten die effiziente Nutzung der Werkzeuge erklären. Jedes Werkzeug gibt Annotationen an, damit Clients wie Claude Code rein lesende Werkzeuge automatisch genehmigen können. Kürzere Beschreibungen sparen Tokens, und der Server meldet seine Version und sein Logo an MCP-Clients. (Siehe [Dokumentation](ai/mcp-server.md))

### 🐛 Fehlerbehebungen {#v0.4.13-bug-fixes}


### Projekt {#v0.4.13-project}



**Eine Version, mit der Ihre Spider intelligenter auf die gecrawlten Websites reagieren**

### 🚀 Neuerungen und Verbesserungen der Bedienung {#v0.4.12-new-stuff-and-quality-of-life-changes}

- **Spider können ihre Geschwindigkeit jetzt mit AutoThrottle selbst anpassen.** Statt einen `download_delay` zu schätzen, der entweder zu langsam ist oder zu einer Sperre führt, misst der Spider die Antwortgeschwindigkeit jeder Website und passt die Wartezeit pro Domain selbst an. Sobald eine Website Sie sperrt oder die Anfragerate begrenzt, verdoppelt er die Wartezeit (oder wartet genau so lange, wie der Header `Retry-After` verlangt), bis das aufhört. Danach wird er wieder schneller. Ihr `download_delay` und jeder `Crawl-delay` aus robots.txt gelten weiterhin als Mindestwert. (Siehe [Dokumentation](spiders/advanced.md#autothrottle))

    ```python
    class MySpider(Spider):
        name = "adaptive"
        start_urls = ["https://example.com"]
        autothrottle_enabled = True
        autothrottle_start_delay = 2.0
        autothrottle_max_delay = 30.0
        autothrottle_block_backoff = True
    ```

- **Exportieren Sie Ihre Ergebnisse als CSV und XML**, zusätzlich zu den bisherigen JSON/JSONL-Exporten. Auch Datensätze mit unterschiedlichen Schlüsseln werden ohne Verluste exportiert. Verschachtelte Werte werden als JSON geschrieben. (Siehe [Dokumentation](spiders/getting-started.md))

    ```python
    result = MySpider().start()
    result.items.to_csv("products.csv")
    result.items.to_xml("products.xml")
    ```

- **Der MCP-Server kann jetzt eine Authentifizierung verlangen**. So können Sie ihn sicher bereitstellen, statt ihn nur auf Ihrem eigenen Rechner zu betreiben. Jede Anfrage ohne Token wird abgelehnt. Sie können auch einschränken, auf welche Hostnamen der Server antwortet. (Siehe [Dokumentation](ai/mcp-server.md))

    ```bash
    ```

- **Browser akzeptieren jetzt CDP-URLs über HTTP**, nicht nur über WebSocket. Neben den `wss://`-Endpunkten verwalteter Browser-Anbieter können Sie jeden Browser-Fetcher oder jede MCP-Sitzung mit einem selbst gestarteten Chrome mit `--remote-debugging-port=9222` verbinden.


### 🐛 Fehlerbehebungen {#v0.4.12-bug-fixes}




### Leistung {#v0.4.12-performance}



**Ein großes Update mit der ersten Spider-Vorlage für eine Plattform, einem schnelleren Parser und wichtigen Fehlerbehebungen 🎉**

### 🚀 Neuerungen und Verbesserungen der Bedienung {#v0.4.11-new-stuff-and-quality-of-life-changes}

- **`ShopifySpider`, die erste Spider-Vorlage für eine Plattform, wurde hinzugefügt!** Extrahieren Sie alle Produkte eines Shopify-Shops über dessen JSON-API, ohne das HTML der Website zu verwenden. Erstellen Sie eine Unterklasse, setzen Sie die Shop-Domain, und schon sind Sie fertig (siehe [Dokumentation](spiders/platform-templates.md))

  ```python

  class MyStore(ShopifySpider):
      target_website = "example.com"

  result = MyStore().start()
  ```


  ```bash
  ```

### 🤖 Verbesserungen der Bedienung {#v0.4.11-quality-of-life-changes}
- **Die Benchmarks wurden mit neuen Zahlen und den neuesten Versionen aller Bibliotheken aktualisiert.**
- **Die Beitragsregeln wurden aktualisiert**

### 🐛 Fehlerbehebungen {#v0.4.11-bug-fixes}



**Ein neues Update mit einer neuen Scrapy-Integration und mehreren Korrekturen aus der Community 🎉**

### 🚀 Neuerungen und Verbesserungen der Bedienung {#v0.4.10-new-stuff-and-quality-of-life-changes}


    ```python
    import scrapy

    class QuotesSpider(scrapy.Spider):
        name = "quotes"
        start_urls = ["https://quotes.toscrape.com"]

            first_quote = response.find_by_text("The world as we have created it", partial=True)
            for quote in [first_quote, *first_quote.find_similar()]:
                yield {"text": quote.get_all_text(strip=True)}
    ```


### 🐛 Fehlerbehebungen {#v0.4.10-bug-fixes}


### Dokumentation {#v0.4.10-docs}



**Ein Wartungsupdate mit vielen Fehlerbehebungen zu Meldungen aus der Community 🛠️**

### 🚀 Neuerungen und Verbesserungen der Bedienung {#v0.4.9-new-stuff-and-quality-of-life-changes}


### 🐛 Fehlerbehebungen {#v0.4.9-bug-fixes}


### Dokumentation {#v0.4.9-docs}



**Ein großes Spider-Update, das das Crawl-System weiter verbessert 🕷️**

### 🚀 Neuerungen und Verbesserungen der Bedienung {#v0.4.8-new-stuff-and-quality-of-life-changes}


    ```python

    extractor = LinkExtractor(allow=r"/posts/", deny_domains=["ads.example.com"])
    ```

- **Die allgemeinen Spider-Vorlagen `CrawlSpider` und `CrawlRule` wurden hinzugefügt**. Sie müssen damit nicht mehr immer denselben Code für „Links verfolgen, die zu diesem Muster passen“ schreiben. Überschreiben Sie `rules()`, um eine Liste von `CrawlRule`-Objekten zurückzugeben, die jeweils mit einem `LinkExtractor` verbunden sind. (Siehe [Dokumentation](spiders/generic-templates.md))

    ```python

    class QuotesSpider(CrawlSpider):
        name = "blog"
        start_urls = ["https://quotes.toscrape.com/"]

        def rules(self):
            return [
                CrawlRule(LinkExtractor(allow=r"/author/"), callback=self.parse_author),
                CrawlRule(LinkExtractor(allow=r"/page/\d+/")),  # pagination, no callback
            ]

        async def parse_author(self, response):
            yield {
                "name": response.css(".author-title::text").get(),
                "birthday": response.css(".author-born-date::text").get(),
                "url": response.url,
            }
    ```

- **Die Vorlage `SitemapSpider` wurde hinzugefügt**. Sie startet einen Crawl direkt aus einer Sitemap oder über URLs zu `robots.txt`-Dateien. Sie verarbeitet gzip-komprimierte Sitemaps und bietet viele Einstellmöglichkeiten. URLs werden über die Crawl-Regeln zugeordnet, wie oben für **CrawlSpider** gezeigt. (Siehe [Dokumentation](spiders/generic-templates.md))

    ```python

    class NewsSitemap(SitemapSpider):
        name = "news"
        sitemap_urls = ["https://example.com/robots.txt"]

        def rules(self):
            return [
                CrawlRule(LinkExtractor(allow=r"/articles/"), callback=self.parse_article),
            ]

        async def parse_article(self, response):
            yield {"url": response.url, "title": response.css("h1::text").get()}
    ```

- **Das adaptive Wiederfinden nutzt jetzt in allen Methoden standardmäßig eine Ähnlichkeitsschwelle von 40 %** statt `0`. Dadurch arbeitet die adaptive Funktion besser. Wenn kein Element den Grenzwert überschreitet, zeigt eine Warnung jetzt den höchsten gefundenen Wert an. So können Sie `percentage` bei Bedarf bewusst senken.


### 🐛 Fehlerbehebungen {#v0.4.8-bug-fixes}

- **Behoben: `Fetcher.configure(...)` wurde nicht auf Aufrufe einzelner Anfragen angewendet**. Dieselbe Korrektur gilt für `AsyncFetcher`.
- **Die adaptive Scraping-Engine warnt jetzt bei schwachen Übereinstimmungen.** Zusammen mit der geänderten Schwelle erhalten Sie bei fehlgeschlagenem Wiederfinden jetzt eine Warnung statt eines irreführenden Elements als „beste Schätzung“.

### Dokumentation {#v0.4.8-docs}

- **Ältere Codebeispiele wurden in der gesamten Dokumentation aktualisiert**, damit sie zur aktuellen Version passen.
- **Das Kopieren und Einfügen von Code auf der Dokumentationswebsite wurde verbessert**, und der Agent Skill wurde gekürzt, damit er bei jedem Aufruf weniger Tokens benötigt.


**Ein Update, mit dem Ihre KI-Agenten Seiten sehen können 📸**

### 🚀 Neuerungen und Verbesserungen der Bedienung {#v0.4.7-new-stuff-and-quality-of-life-changes}


### 🐛 Fehlerbehebungen {#v0.4.7-bug-fixes}


### Übersetzungen {#v0.4.7-translations}



**Ein Update mit Schwerpunkt auf Browser-Tarnung, Datenschutz und der Arbeit von Entwicklern 🔒**

### 🚀 Neuerungen und Verbesserungen der Bedienung {#v0.4.6-new-stuff-and-quality-of-life-changes}

- **Integrierter Werbeblocker für Browser-Fetcher hinzugefügt**. Übergeben Sie `block_ads=True`, um Anfragen an etwa 3.500 bekannte Werbe- und Tracking-Domains direkt beim Abfangen der Route zu blockieren: kein DNS, kein TCP, sofortiger Abbruch. Mit `blocked_domains` können Sie eigene Listen ergänzen. Der MCP-Server und der CLI-Modus `--ai-targeted` schalten dies automatisch ein, um Tokens zu sparen und Seiten schneller zu laden.

    ```python
    page = StealthyFetcher.fetch('https://example.com', block_ads=True)
    ```

- **Unterstützung für DNS-over-HTTPS hinzugefügt**, um DNS-Lecks bei der Nutzung von Proxys zu vermeiden. Übergeben Sie `dns_over_https=True`, um DNS-Anfragen über Cloudflares DoH-Dienst zu leiten. So wird Ihr echter Standort nicht durch die DNS-Auflösung sichtbar, auch wenn Ihr HTTP-Verkehr durch einen Proxy läuft.

    ```python
    page = StealthyFetcher.fetch('https://example.com', proxy='http://proxy:8080', dns_over_https=True)
    ```


    ```python
    def capture_websockets(page):
        page.on("websocket", lambda ws: print(f"WS: {ws.url}"))

    page = DynamicFetcher.fetch('https://example.com', page_setup=capture_websockets)
    ```

- **Die CLI-Optionen `--block-ads` und `--dns-over-https` wurden hinzugefügt**, sowohl für `fetch` als auch für `stealthy-fetch`.

### 🐛 Fehlerbehebungen {#v0.4.6-bug-fixes}

- **Fehlende Parameter in den Shell-Signaturen wurden ergänzt**. In den Funktionssignaturen der interaktiven Shell fehlten `blocked_domains`, `block_ads`, `retries`, `retry_delay`, `capture_xhr`, `executable_path` und `dns_over_https`.


**Ein Update mit einer großen Erleichterung für Spider-Entwickler und einigen wichtigen Fehlerbehebungen 🎉**

### 🚀 Neuerungen und Verbesserungen der Bedienung {#v0.4.5-new-stuff-and-quality-of-life-changes}

- **Entwicklungsmodus für Spider**: Änderungen an der `parse()`-Logik eines Spiders erforderten bisher bei jedem Lauf neue Zugriffe auf die Zielserver. Das ist langsam, erzeugt unnötigen Verkehr und kann dazu führen, dass der Server Ihre Anfragerate begrenzt, während Sie noch an den Selektoren arbeiten. Der neue Entwicklungsmodus speichert beim ersten Lauf jede Antwort auf der Festplatte und liest sie bei späteren Läufen wieder von dort. So können Sie Ihre Callbacks ändern und beliebig oft neu starten, ohne eine einzige Netzwerkanfrage zu senden. Aktivieren Sie ihn mit einem Klassenattribut:

    ```python
    class MySpider(Spider):
        name = "my_spider"
        start_urls = ["https://example.com"]
        development_mode = True

        async def parse(self, response):
            yield {"title": response.css("title::text").get("")}
    ```


- **Sicherere Weiterleitungen als Standard**: `follow_redirects` hat jetzt bei allen HTTP-Fetchern, im MCP-Server und in der Shell den Standardwert `"safe"`. Weiterleitungen werden weiterhin verfolgt, aber Ziele mit internen oder privaten IP-Adressen (Loopback, private Netzwerke, Link-Local) werden abgelehnt. Das schützt vor SSRF beim Scraping von URLs, die Benutzer eingeben. Übergeben Sie `follow_redirects="all"` für das bisherige Verhalten oder `False`, um Weiterleitungen ganz abzuschalten.

### 🐛 Fehlerbehebungen {#v0.4.5-bug-fixes}



**Ein neues Update mit wichtigen Spider-Verbesserungen und Fehlerbehebungen 🎉**

### 🚀 Neuerungen und Verbesserungen der Bedienung {#v0.4.4-new-stuff-and-quality-of-life-changes}
- **Der robots.txt-Cache wird jetzt vorab gefüllt**. Alle robots.txt-Dateien der Domains aus start_urls werden vor Beginn der Crawl-Schleife abgerufen und geparst. So gibt es bei der ersten Anfrage an eine Domain keine zusätzliche Wartezeit.
- **Die neue Statistik `robots_disallowed_count` wurde zu `CrawlStats` hinzugefügt**, um die während eines Crawls durch robots.txt-Regeln blockierten Anfragen zu zählen.

Weitere Informationen finden Sie auf der Website [hier](spiders/getting-started.md#robotstxt-compliance)

### 🐛 Fehlerbehebungen {#v0.4.4-bug-fixes}
- **Eine fehlende Typprüfung im statischen Fetcher wurde ergänzt**. `curl_cffi` konnte den Wert `None` aus `session.request()` zurückgeben, was später zu Fehlern führte.

### Weitere Änderungen {#v0.4.4-other}
- Die Abhängigkeiten wurden aktualisiert, einschließlich der neuesten Fingerprints und weiterer Bestandteile.
- `protego` wurde als neue Abhängigkeit in der optionalen Gruppe `fetchers` hinzugefügt, um robots.txt zu parsen.


**Ein neues Update mit vielen wichtigen Änderungen 🎉**

### 🚀 Neuerungen und Verbesserungen der Bedienung {#v0.4.3-new-stuff-and-quality-of-life-changes}
- **Ein neues MCP-Werkzeug wurde hinzugefügt**, das alle vorhandenen Browser-Sitzungen auflistet. Es ist für die Nutzung mit den neuen Werkzeugen gedacht.
- **Eine neue Bereinigung wurde hinzugefügt**, um den MCP-Server durch das Entfernen versteckter oder unsichtbarer Inhalte vor üblichen Prompt-Injection-Angriffen zu schützen.
- **Eine neue Kommandozeilenoption namens `--ai-targeted` wurde hinzugefügt**, um die Ausgabe der Web-Scraping-Befehle für KI aufzubereiten und wie beim MCP-Server vor üblichen Prompt-Injection-Angriffen zu schützen.
- **Der Code des MCP-Servers wurde umstrukturiert**, um die Wartung zu vereinfachen. Alle Werkzeuge arbeiten jetzt asynchron.
- **Der Code der CLI-Befehle wurde umstrukturiert**, um die Wartung zu vereinfachen und ihn um 210 Zeilen zu kürzen.

### 🐛 Fehlerbehebungen {#v0.4.3-bug-fixes}
- `get_all` wurde durch `getall` in `Texthandler` ersetzt, um zur Klasse Selector zu passen.

### Verbesserungen der Tests und Testabdeckung {#v0.4.3-coverage-tests-improvement}

### Verbesserungen am Agent Skill {#v0.4.3-agent-skill-improvement}
- Der Skill muss jetzt beim Scraping über die Kommandozeile die Option `--ai-targeted` verwenden.

### Verbesserungen der Dokumentation {#v0.4.3-docs-improvement}
- Abstände zwischen CJK- und lateinischen Zeichen in den chinesischen und japanischen READMEs wurden korrigiert.
- Defekte Links aus dem alten Website-Design wurden korrigiert.


**Ein neues Wartungsupdate mit wichtigen Änderungen**

#### Fehlerbehebungen {#v0.4.2-bug-fixes}
- Ein Problem beim Zusammenfügen zusätzlicher Startoptionen wurde in allen Browsern behoben. Danke @rostchri

#### Sonstige Änderungen {#v0.4.2-other}
- Ein Agent Skill für Claude Code / OpenClaw und andere Werkzeuge für KI-Agenten wurde hinzugefügt.
- Der Agent Skill wurde zu Clawhub hinzugefügt.
- Alle Browser und Playwright wurden auf die neuesten Versionen aktualisiert.
- Eine französische Übersetzung der Haupt-README wurde hinzugefügt.


**Ein neues Update mit vielen wichtigen Änderungen**

### 🚀 Neuerungen und Verbesserungen der Bedienung {#v0.4.1-new-stuff-and-quality-of-life-changes}
- **Schnellere und effizientere Lösung** von Cloudflare-Challenges. Sie ist jetzt fast doppelt so schnell.
- **Verbesserte Lösung von Cloudflare-Challenges** für Websites, die manchmal zweimal die Cloudflare-Seite anzeigen, bevor sie zur eigentlichen Website weiterleiten.
- **Bessere Tarnung und höhere Geschwindigkeit des getarnten Browsers** durch das Entfernen der injizierten JS-Dateien.
- **Noch bessere Übereinstimmung des MCP-Schemas mit dem Protokoll**, damit VS Code Copilot und andere streng prüfende Werkzeuge es akzeptieren. (Behebt #150 )
- **Deutlich geringerer Token-Verbrauch des MCP-Servers**, weil unnötige HTML-Tags bei aktivierter Option `main_content_only` entfernt werden.
- Die PyPI-Seite wurde korrigiert. Dateien zur Registrierung des MCP-Servers im MCP-Serververzeichnis wurden hinzugefügt.
- Ein neues Codebeispiel zeigt, wie Sie die Browser-Abhängigkeiten per Code statt über die Kommandozeile installieren, um die Automatisierung zu erleichtern.




### 🕷️ Spider-Framework {#v0.4-spider-framework}

Ein neues asynchrones Crawling-Framework auf Basis von `anyio` für strukturiertes Scraping in großem Umfang:

```python

class MySpider(Spider):
  name = "demo"
  start_urls = ["https://example.com/"]

  async def parse(self, response: Response):
      for item in response.css('.product'):
          yield {"title": item.css('h2::text').get()}

MySpider().start()
```

-  **Spider-API ähnlich wie in Scrapy**: Definieren Sie Spider mit `start_urls`, asynchronen `parse`-Callbacks, `Request`/`Response`-Objekten und einer Prioritätswarteschlange.
- **Gleichzeitiges Crawling**: Einstellbare Grenzen für gleichzeitige Anfragen, Drosselung je Domain und Wartezeiten zwischen Downloads.
- **Unterstützung mehrerer Sitzungen**: Einheitliche Schnittstelle für HTTP-Anfragen und getarnte Browser ohne sichtbares Fenster in einem Spider. Leiten Sie Anfragen anhand der ID an verschiedene Sitzungen weiter. Sitzungen lassen sich bei Bedarf starten.
- **Pausieren und Fortsetzen**: Der Zustand des Crawls wird mit Checkpoints gespeichert. Drücken Sie Ctrl+C für ein geordnetes Beenden und starten Sie dann erneut, um an derselben Stelle fortzufahren.
- **Streaming-Modus**: Empfangen Sie extrahierte Einträge sofort über `async for item in spider.stream()`, mit Statistiken in Echtzeit. Ideal für Benutzeroberflächen, Pipelines und lange Crawls.
- **Erkennung blockierter Anfragen**: Blockierte Anfragen werden automatisch erkannt und wiederholt. Die Logik ist anpassbar.
- **Integrierter Export**: Exportieren Sie Ergebnisse über Hooks und Ihre eigene Pipeline oder nutzen Sie den integrierten JSON/JSONL-Export mit `result.items.to_json()` bzw. `result.items.to_jsonl()`.
- **Hooks für den Lebenszyklus**: `on_start()`, `on_close()`, `on_error()`, `on_scraped_item()` und weitere Hooks bieten volle Kontrolle über den Ablauf des Crawls.
- **Detaillierte Crawl-Statistiken**: Verfolgen Sie Anfragen, Antworten, Bytes, Statuscodes, Proxys, Details je Domain und Sitzung, die Anzahl der Logmeldungen je Stufe und mehr.
- **uvloop-Unterstützung**: Übergeben Sie `use_uvloop=True` an `spider.start()`, um die asynchrone Ausführung zu beschleunigen, wenn uvloop verfügbar ist.

Ein neuer Abschnitt auf der Website enthält alle Details. Klicken Sie [hier](spiders/architecture.md)

### 🔄 Proxy-Rotation {#v0.4-proxy-rotation}

* Neue Klasse `ProxyRotator` mit threadsicherer Rotation. Sie funktioniert mit allen Fetchern und Sitzungen:

  ```python
  rotator = ProxyRotator(["http://proxy1:8080", "http://proxy2:8080"])
  Fetcher.get(url, proxy_rotator=rotator)
  ```

* **Eigene Rotationsstrategien**: Erstellen Sie Ihre eigene Logik zur Proxy-Rotation
* **Proxy je Anfrage ersetzen**: Übergeben Sie `proxy=` an einen einzelnen Aufruf von `get()`/`post()`/`fetch()`, um für diese Anfrage einen anderen Proxy als den der Sitzung zu verwenden.

### 🌐 Verbesserungen an Browser-Fetchern {#v0.4-browser-fetcher-improvements}

* **Domains blockieren**: Neuer Parameter `blocked_domains` in `DynamicFetcher`/`StealthyFetcher`, um Anfragen an bestimmte Domains zu blockieren. Subdomains werden automatisch einbezogen.
* **Automatische Wiederholungen**: Browser-Fetcher wiederholen fehlgeschlagene Anfragen jetzt mit den Parametern `retries` (Standard: 3) und `retry_delay` (Standard: 1s). Dazu gehört die Erkennung von Proxy-Fehlern.
* **Antwortmetadaten**: Das Dictionary `Response.meta` speichert automatisch den verwendeten Proxy und übernimmt die Metadaten der Anfrage.
* **Response.follow()**: Erstellen Sie `Request`-Objekte für Folgeanfragen mit automatischer Referer-Verwaltung. Diese Funktion ist für das Spider-System vorgesehen.
* **Keine automatische Wiedergabe**: Browser-Sitzungen blockieren jetzt automatisch abgespielte Inhalte, die zuvor Probleme verursacht haben.
* **Geschwindigkeit**: Bessere Tarnung und höhere Geschwindigkeit durch angepasste Browser-Startoptionen.

### 🔧 Fehlerbehebungen und Verbesserungen {#v0.4-bug-fixes-improvements}
- **Parser-Optimierung**: Der Parser wurde für wiederholte Vorgänge optimiert, um die Leistung zu verbessern.
- **Fehlerhafte Seiten**: Ein Fehler wurde behoben, durch den der Browser bei Seitenfehlern nicht geschlossen wurde.
- **Leerer Inhalt**: Antworten mit leerem Body werden verarbeitet.
- **Playwright-Schleife**: Ein Problem wurde behoben, bei dem die Playwright-Schleife nach einer fehlgeschlagenen CDP-Verbindung offen blieb
- **Typsicherheit**: Alle mypy-Fehler wurden behoben. Typannotationen wurden in bisher untypisierten Funktionskörpern ergänzt. mypy und pyright wurden zum CI-Workflow hinzugefügt.

### ⚠️ Inkompatible Änderungen {#v0.4-breaking-changes}

* **`css_first`/`xpath_first` entfernt**: Verwenden Sie stattdessen `css('.selector').first`, `css('.selector')[0]` oder `css('.selector').get()`.
* **Alle Auswahlmethoden geben jetzt `Selectors` zurück**: `css('::text')`, `xpath('//text()')`, `css('::attr(href)')` und `xpath('//@href')` geben jetzt `Selectors` zurück, wobei Textknoten in `Selector`-Objekte mit `tag="#text"` eingebettet werden. Zuvor wurde `TextHandlers` zurückgegeben. Das vereinheitlicht die API über alle Auswahlmethoden und Typannotationen hinweg.
* **`Response.body` ist immer `bytes`**: Zuvor konnte der Wert `str` oder `bytes` sein. Jetzt wird immer `bytes` zurückgegeben.
* **Verhalten von `get()`/`getall()`**: Bei `Selector` gibt `get()` ein `TextHandler`-Objekt zurück, also serialisiertes HTML oder einen Textwert. `getall()` gibt `TextHandlers` zurück. Aliase: `extract_first = get`, `extract = getall`. Das alte `get_all()` von `Selectors` wurde entfernt.
* **`Selectors.first`/`.last`**: Sicherer Zugriff, der `Selector | None` zurückgibt, statt `IndexError` auszulösen.
* **Interne Konstanten umbenannt**: `DEFAULT_FLAGS` → `DEFAULT_ARGS`, `DEFAULT_STEALTH_FLAGS` → `STEALTH_ARGS`, `HARMFUL_DEFAULT_ARGS` → `HARMFUL_ARGS`, `DEFAULT_DISABLED_RESOURCES` → `EXTRA_RESOURCES`.

### 🔨 Sonstige Änderungen {#v0.4-other-changes}

* **Geänderte Abhängigkeiten**: `tldextract` wurde durch `tld` ersetzt. Die interne Datei `_html_utils.py` wurde zugunsten von `w3lib.html.replace_entities` entfernt. `typing_extensions` ist jetzt zwingend erforderlich.
* **Überarbeitete Dokumentation**: Vollständiger Wechsel von MkDocs zu Zensical, ein neuer Abschnitt zur Spider-Dokumentation, aktualisierte bestehende Seiten und neue API-Referenzen.


**Ein kleines Wartungsupdate für Probleme, die mit v0.3.13 auf einigen Geräten aufgetreten sind**

- Die neueste browserforge-Version wurde fest vorgegeben, um Probleme mit alten Header-Modellen bei Benutzern zu lösen, die bereits eine alte browserforge-Version installiert hatten.


**Ein großes Update mit vielen Verbesserungen in vielen Bereichen, aber auch mit zahlreichen begründeten inkompatiblen Änderungen. Lesen Sie die folgenden Hinweise vor dem Update**


* Bisher haben wir patchright im Tarnmodus von `DynamicFetcher` und seinen Sitzungsklassen verwendet. Dieser Modus wurde dort entfernt. Stattdessen verwenden wir patchright jetzt in `StealthyFetcher` und seinen Sitzungsklassen, mit SEHR VIELEN Verbesserungen, wie Sie sehen werden. Sie verbessern die Tarnung zusätzlich zu den Funktionen von patchright.

**Dadurch sind `StealthyFetcher` und seine Sitzungsklassen 101 % schneller, benötigen weniger Arbeitsspeicher und Speicherplatz und haben etwa ~400 Codezeilen weniger. Vor allem sind sie stabiler als bei der früheren Verwendung von Camoufox.**


### Inkompatible Änderungen {#v0.3.13-breaking-changes}
1. Das Argument `stealth` wurde aus `DynamicFetcher` und seiner Sitzungsklasse entfernt. `hide_canvas` wurde nach `StealthyFetcher` und in dessen Sitzungsklassen verschoben.
2.  Das Argument `disable_webgl` wurde von `DynamicFetcher` in die Klasse `StealthyFetcher` verschoben und in `allow_webgl` umbenannt. Das gilt auch für alle Sitzungsklassen.
3. Die Klasse `StealthyFetcher` ist jetzt im Wesentlichen die neue getarnte Version von `DynamicFetcher`. Daher wurden diese Argumente entfernt: `block_images`, `humanize`, `addons`, `os_randomize`, `disable_ads` und `geoip`. Ich habe versucht, sie in Chromium nachzubilden, aber jedes davon hatte ein eigenes Problem. Das könnte sich in kommenden Versionen vor v0.4 ändern.

Nun zu den guten Nachrichten: Wir haben vieles verbessert und behoben :)

### Verbesserungen {#v0.3.13-improvements}
- Sie wissen bereits, dass `StealthyFetcher` und seine Sitzungsklassen jetzt 101 % schneller sind. Auch `DynamicFetcher` und seine Sitzungsklasse sind jetzt 20 % schneller.
- Der Algorithmus zum Lösen von Cloudflare-Challenges wurde verbessert, um schneller fertig zu werden und mehr Fälle abzudecken. Dank der überarbeiteten Struktur können Sie außerdem eine doppelt so schnelle Captcha-Lösung erwarten!
- Alle Fetcher benötigen jetzt weniger Arbeitsspeicher.
- Der MCP-Server verbraucht weniger Tokens und spart dadurch mehr Geld!
- Das Docker-Image ist jetzt 60 % kleiner.
- Die gesamte Dokumentationswebsite wurde um die neuen Funktionen ergänzt. Gleichzeitig wurden Erklärungen verständlicher, viele Abschnitte kürzer und weitere Beispiele sowie fehlende Argumente ergänzt. Die API-Referenz erhielt Diagramme, dazu kamen viele weitere Verbesserungen. Die Website lädt jetzt 130 % schneller, verbraucht weniger Daten und ist besser für SEO geeignet.

### Fehlerbehebungen {#v0.3.13-fixes}
- Fehlende Argumente wurden in den Kurzbefehlen der Web-Scraping-Shell ergänzt. Die Kurzbefehle wurden außerdem genauer gemacht.
- Ein Problem wurde behoben, bei dem `google_search` auch für localhost- oder IP-URLs einen Google-Referer erzeugte.


### Was sich geändert hat {#v0.3.12-what-s-changed}
- Die Klassen `DynamicSession`/`AsyncDynamicSession` haben ein neues Argument namens `timezone_id`. Damit können Sie die Zeitzone des Browsers an die des verwendeten Proxys oder VPNs anpassen. Websites können den Proxy dann nicht anhand unterschiedlicher Zeitzonen erkennen.
- Die automatische Umwandlung von Antworten in JSON wurde verbessert.
- Die interne Funktion `__create__` wurde in den Sitzungsklassen der Fetcher in `start` umbenannt, um die Verwendung außerhalb des `with`-Kontexts zu erleichtern.
- `curl_cffi` und weitere Abhängigkeiten wurden auf die neuesten Versionen aktualisiert.


### Was sich geändert hat {#v0.3.11-what-s-changed}
- Die Behandlung von Zeitüberschreitungen wurde verbessert, wenn `network_idle` auf instabilen Websites verwendet wird, etwa auf Seiten mit laufender Medienwiedergabe.
- Die Autovervollständigung für den Kurzbefehl `stealthy_fetch` in der Web-Scraping-Shell wurde korrigiert


**Ein Wartungsupdate mit vielen wichtigen und möglicherweise inkompatiblen Änderungen**

- **Ein Logikproblem behoben**, das seit v0.3 beim Überschreiben von Sitzungsparametern durch Anfrageparameter in allen Browser-Fetchern bestand
- **Die Signaturen der Kurzbefehle korrigiert** in der interaktiven Web-Scraping-Shell. Dadurch funktioniert ihre Autovervollständigung vollständig. Auch dieses Problem bestand seit v0.3.
- **Die Maxmind-Datenbank aktualisiert**, was das Argument `geoip` von `StealthyFetcher` und seinen Sitzungsklassen verbessert.
- **Alle verwendeten Browser aktualisiert** auf die neuesten verfügbaren Versionen.
- **INKOMPATIBLE ÄNDERUNGEN**: Alle Fetcher wurden umfassend überarbeitet. Daraus ergeben sich einige interessante Änderungen, die Ihren Code beeinträchtigen könnten:
    2. Die Validierung aller Fetcher und ihrer Sitzungsklassen ist deutlich schneller, was auch ihre Gesamtgeschwindigkeit verbessert.
    3. Dafür akzeptieren die Fetcher keine Positionsargumente außer `url` mehr. Alle übrigen Argumente müssen mit ihrem Namen übergeben werden. Verwenden Sie also `Fetcher.get('https://google.com', stealthy_headers=True)` statt `Fetcher.get('https://google.com', True)`, falls Sie das aus irgendeinem Grund bisher so gemacht haben!
    4. Seit v0.3 gab es einen störenden Unterschied zwischen Browser-Fetchern und ihren Sitzungsklassen: Das Argument für Parser-Einstellungen je Anfrage hieß `custom_config`, in den Sitzungsklassen dagegen `selector_config`. Durch die Überarbeitung konnten wir den Namen zu `selector_config` vereinheitlichen, ohne Ihren Code zu beschädigen. Der Hauptname ist jetzt `selector_config`, das alte Argument `custom_config` bleibt aus Kompatibilitätsgründen unterstützt. Autovervollständigung gibt es nur für `selector_config`.
    5. Dafür mussten auch die Typannotationen der Fetcher-Funktionen dynamisch erzeugt werden. Falls die Autovervollständigung in Ihrer IDE nicht richtig funktioniert, stellen Sie sicher, dass Sie eine aktuelle Version verwenden. Wir haben fast alle bekannten IDEs und Editoren getestet.

> Wir haben auch alle Benchmark-Tabellen mit den aktuellen Zahlen im Vergleich zu den neuesten Versionen aller alternativen Bibliotheken aktualisiert.


**Ein neues Update mit vielen wichtigen Änderungen**

### 🚀 Neuerungen und Verbesserungen der Bedienung {#v0.3.9-new-stuff-and-quality-of-life-changes}
- Das Argument `impersonate` in `Fetcher` und `FetcherSession` akzeptiert jetzt eine Browser-Liste. Die Bibliothek wählt daraus bei jeder Anfrage zufällig einen Browser aus.

```python

with FetcherSession(impersonate=['chrome', 'firefox', 'safari']) as s:
```

- Ein neues Argument der Methode `clean` in `TextHandler` entfernt HTML-Entitäten einfach aus dem aktuellen Text.
- Große Verbesserungen an der Dokumentation mit genaueren Erklärungen vieler Bereiche und automatischen Übersetzungen der Hauptdatei `README.md`.

### 🐛 Fehlerbehebungen {#v0.3.9-bug-fixes}
- Ein großes Problem beim Abrufen von Antworten mit Browser-Fetchern wurde behoben. Eine intelligente Erkennung des Inhaltstyps stellt jetzt sicher, dass `response.body` nur bei HTML den vom Browser gerenderten Inhalt enthält. Andernfalls enthält es den Rohinhalt der letzten Anfrage. So können Sie Binär- und Textdateien herunterladen, ohne dass sie in HTML-Tags verpackt werden. Gleichzeitig können Sie weiterhin den gerenderten Inhalt einer Website abrufen, wenn Sie ihn benötigen.

### 🔨 Sonstige Änderungen {#v0.3.9-misc}
- Der Leitfaden für Beiträge wurde verständlicher und einfacher gestaltet.
- Ein neuer Workflow erzwingt die Verwendung der Werkzeuge zur Codequalität. Es sind dieselben wie bei den Pre-commit-Hooks.


**Ein neues Update mit vielen wichtigen Änderungen**

### 🚀 Neuerungen und Verbesserungen der Bedienung {#v0.3.8-new-stuff-and-quality-of-life-changes}
- Bei allen Browser-Fetchern führen Websites, deren Anfragen nie fertig laden, mit `network_idle` nicht mehr zum Absturz des Codes.
- Die Logik zum Sammeln und Prüfen von Seiteninhalten in Browser-Fetchern wurde geändert, damit Browser unter Windows so stabil wie unter Linux/MacOS laufen. Dieser Verhaltensunterschied liegt an der anderen Implementierung von Playwright unter Windows.
- Die gesamte Validierungslogik wurde überarbeitet, wodurch Anfragen aller Browser-Fetcher 8-15 % schneller sind
- Die neue Option `extra_flags` in `DynamicFetcher` und seiner Sitzung erlaubt zusätzliche eigene Chrome-Startoptionen neben den bestehenden Optionen.

### 🐛 Fehlerbehebungen {#v0.3.8-bug-fixes}
- Ein Tippfehler in `load_dom` in der Methode async_fetch von DynamicSession wurde korrigiert
- Ein Problem beim Lösen von Cloudflare-Challenges wurde behoben: Bei eingebetteten Captchas, die nach dem Lösen sichtbar bleiben, wurde endlos auf ihr Verschwinden gewartet. Nach 30 Sekunden wird nun angenommen, dass es sich um diesen Captcha-Typ handelt (Behebt #100 )

### 🔨 Sonstige Änderungen {#v0.3.8-misc}
- Das Docker-Image wird jetzt zur einfacheren Nutzung automatisch auf Dockerhub und in der Container-Registry von GitHub veröffentlicht.


**Ein neues Update mit vielen wichtigen Änderungen**

### 🚀 Neuerungen und Verbesserungen der Bedienung {#v0.3.7-new-stuff-and-quality-of-life-changes}
- Das Argument `solve_cloudflare` in `StealthyFetcher` wurde überarbeitet, um alle Arten eigener Turnstile-Implementierungen lösen zu können.
- Der gesamte Code wurde überarbeitet, um die Prüfungen von Pyright zu bestehen. Das verbessert die Arbeit in allen IDEs und behebt viele Fehler.
- Die Anfragelogik wurde übersichtlicher und schneller gestaltet (Behebt auch #97 )
- Die neue Option `user_data_dir` in allen Browser-Sitzungsklassen ermöglicht es, Browserdaten aus früheren Sitzungen wiederzuverwenden, etwa Cookies und gespeicherte Daten. Ohne diese Option verwendet Playwright bei jedem Start wie bisher ein zufälliges Verzeichnis.
- Die neue Anpassungsoption `additional_args` in `Dynamic fetcher` und seiner Sitzungsklasse erlaubt zusätzliche Argumente für den Playwright-Kontext. Das war zuvor bereits mit `StealthyFetcher` möglich.
- Die Routing-Logik zur Erfassung der letzten Navigationsantwort wurde für alle Browser verbessert. Rohe Antworten können jetzt an den Parser gehen, bevor der Browser sie verarbeitet, statt wie bisher zuerst im Browser verarbeitet zu werden. Das ist besonders für Text- und JSON-Antworten hilfreich.

### 🐛 Fehlerbehebungen {#v0.3.7-bug-fixes}
- Die überarbeitete Routing-Logik behebt ein Problem beim Abrufen instabiler Websites auf einigen Windows-Geräten.
- Die Überarbeitungen dieser Version beheben viele zuvor schwer erkennbare Fehler sowie ungewöhnliche Probleme mit der Autovervollständigung in einigen IDEs.
- Viele Korrekturen an der Dokumentationswebsite


### 🚀 Neuerungen {#v0.3.6-new-stuff}
- Das Argument `solve_cloudflare` in `StealthyFetcher` und seinen Sitzungsklassen wurde verbessert, um alle Arten von Turnstile- und Cloudflare-Zwischenseiten-Challenges zu lösen 🎉
- Der MCP-Server kann jetzt `Streamable HTTP` verwenden, damit Sie ihn einfach über das Netzwerk bereitstellen können.
- Docker-Unterstützung wurde hinzugefügt. Bei jeder Veröffentlichung wird automatisch ein Image mit allen Browsern erstellt und auf Docker Hub veröffentlicht

### 🐛 Fehlerbehebungen {#v0.3.6-bug-fixes}
- Ein Kodierungsproblem im Parser wurde behoben, das in einigen Fällen auftrat: der bekannte Fehler `invalid start byte`
- Mehrere Teile der Bibliothek wurden umstrukturiert, um Speicherlecks zu beheben. Je nach Konfiguration wird jetzt deutlich weniger Speicher benötigt (Behebt auch #92 )
- Typannotationen wurden in vielen Teilen des Codes verbessert, um die Arbeit in der IDE zu erleichtern (Behebt auch #93 )


**Eine notwendige Version, die mehrere Probleme behebt**

### 🚀 Neuerungen {#v0.3.5-new-stuff}
- Alle Browser-Fetcher (`DynamicFetcher`/`StealthyFetcher`/...) und ihre Sitzungsklassen rufen Websites jetzt 15-20 % schneller ab:
    1. Die Seitenverwaltung ist dank der verbesserten Logik von @AbdullahY36 in #87 deutlich schneller
    2. Die allgemeine Validierungslogik und die Erstellung von Seiten für synchrone Abrufe wurden optimiert. Zusammen bringen diese Änderungen große Geschwindigkeitsgewinne

- Große Verbesserungen am Tarnmodus von `DynamicFetcher` und seinen Sitzungsklassen durch den Ersatz von `rebrowser-playwright` durch `PatchRight`:
    1. Vor diesem Update wurde `rebrowser-playwright` deaktiviert, wenn Sie `stealth` und `real_chrome` aktivierten, weil beide nicht gut zusammenarbeiteten. Mit `PatchRight` besteht dieses Problem nicht mehr
    2. Sie können jetzt mit geschlossenen Shadow Roots interagieren, da `PatchRight` automatisch mit ihnen umgehen kann.

### 🐛 Fehlerbehebungen {#v0.3.5-bug-fixes}
- Ein Fehler bei der Verwendung der Methode `re` aus der Klasse `Selectors` wurde behoben.
- Ein Fehler in den Befehlen `uncurl` und `curl2fetcher` der Web-Scraping-Shell wurde behoben, durch den die curl-Option `--data-raw` falsch verarbeitet wurde.
- Ein Fehler im Befehl `view` der Web-Scraping-Shell wurde behoben, dessen Auftreten von der Kodierung der Website abhing.
- Ein Fehler bei der Inhaltskonvertierung wurde behoben, der den Modus `mcp` und die Befehle `extract` betraf.

### Neue Mitwirkende {#v0.3.5-new-contributors}
- @AbdullahY36 hat mit #87 erstmals beigetragen


**Eine notwendige Version, die mehrere Probleme behebt**

### 🚀 Neuerungen {#v0.3.4-new-stuff}
- Alle Sitzungsklassen der Fetcher wurden zur interaktiven Shell hinzugefügt und sind dort ohne Import sofort verfügbar.

### 🐛 Fehlerbehebungen {#v0.3.4-bug-fixes}
- Eine Umgehung für einen Fehler in der Playwright-API unter Windows wurde hinzugefügt, der beim Abrufen von Inhalten während der Lösung von Cloudflare-Challenges auftrat.
- Ein Kodierungsproblem im Befehl `view` der interaktiven Shell wurde behoben
- Ein Fehler im Argument `max_pages` von `AsyncStealthySession` wurde behoben, der den Code abstürzen ließ.
- Ein Problem der letzten Updates wurde behoben, bei dem die Eigenschaften `html_content` und `prettify` von `Selector` abhängig von der Kodierung Bytes zurückgaben. Beide geben wieder Strings zurück.


- Die Logik zum Schließen des Standardtabs in Browser-Fetchern wurde entfernt, da sie einen Absturz auslöste. Das trat nicht auf dem Mac auf und konnte nur unter Windows und Linux reproduziert werden


Versionshinweise für v0.3.2

### 🚀 Neuerungen {#v0.3.2-new-stuff}

- **Konfiguration je Seite in Sitzungen**: Die Sitzungsklassen der Browser-Fetcher erlauben jetzt getrennte Einstellungen für jede Seite. Alle Parameter für einzelne Abrufe werden wie Sitzungsparameter validiert. Weitere Details stehen [hier](fetching/stealthy.md#full-list-of-arguments) auf der Dokumentationswebsite
    <br>Beispiel:

    ```python
    with StealthySession(headless=True, solve_cloudflare=True) as session:
        page = session.fetch('https://nopecha.com/demo/cloudflare', google_search=False)
    ```

- **Verbesserte Browser-Fetcher**
    - Eine neue Option steuert, ob auf das Ende der JavaScript-Ausführung auf einer Seite gewartet wird. Sie ist wie bisher standardmäßig aktiviert

        ```python
        with DynamicSession(headless=True, disable_resources=False, network_idle=True) as session:
           page = session.fetch('https://quotes.toscrape.com/', load_dom=False)
        ```

    - Der Tarnmodus in `DynamicFetcher` und seinen Sitzungsklassen ist jetzt zuverlässiger.
    - `DynamicFetcher` und `StealthyFetcher` benötigen weniger Ressourcen, indem sie den von persistenten Playwright-Kontexten geöffneten Standardtab automatisch finden und schließen
    - Ein wichtiger Logikfehler bei der Seitenrotation der Browser-Fetcher wurde behoben. Vorherige Seiten werden jetzt durch neue ersetzt, weil wiederverwendete Tabs noch durch frühere Einstellungen beeinflusst sein konnten
    - `StealthyFetcher` und seine Sitzungsklassen sind jetzt etwas schneller (5 %)

- **Verbesserte Eigenschaft `.body`**: Sie gibt den übergebenen Inhalt jetzt unverändert und ohne Verarbeitung zurück. Das ermöglicht Dateidownloads und Anfragen ohne HTML-Antwort. Hier ist ein Beispiel für den Download eines Bildes:

    ```python

    with open(file='poster.png', mode='wb') as f:
        f.write(page.body)
    ```

### 🐛 Fehlerbehebungen {#v0.3.2-bug-fixes}

- **Kodierungsprobleme behoben**: Mehrere Kodierungsprobleme mit einigen Websites im Parser, im Modus mcp und in den extract-Befehlen wurden behoben (Behebt auch #80 und #81)
- **Schnelleres Parsen**: Viele Änderungen in verschiedenen Bereichen machen die Bibliothek schneller. Das zeigen auch die aktualisierten Benchmarks

### 🔨 Sonstige Änderungen {#v0.3.2-misc}

- **Aktualisierte Benchmarks**: Die Leistungsmessungen wurden aktualisiert, um die aktuellen Geschwindigkeitsgewinne mit den neuesten Versionen ähnlicher Bibliotheken zu vergleichen
- **Viel Code überarbeitet und ungenutzten Code durch bessere Implementierungen ersetzt**: Weniger und übersichtlicherer Code, einfachere Wartung
- **YouTube-Video hinzugefügt**: Die MCP-Dokumentation wurde um Videoinhalte ergänzt.
- **Neue Issue-Vorlage**: Eine einfache Vorlage für Benutzer, die die bestehenden Vorlagen nicht nutzen können.
- **CI-Workflow optimiert**: Der Test-Workflow überspringt jetzt Ausführungen, wenn nur die Dokumentation oder andere Dateien ohne Code geändert wurden.
- **Abhängigkeiten aktualisiert**: Verschiedene Abhängigkeiten wurden auf die neuesten Versionen aktualisiert.
- **Codestil verbessert**: Neue ruff-Regeln wurden auf alle Dateien angewendet.
- **Pre-commit-Hooks**: Die Pre-commit-Konfiguration wurde aktualisiert.

### 🎯 Inkompatible Änderungen {#v0.3.2-breaking-changes}

- Der Parameter `max_pages` wurde aus der synchronen Version von `StealthySession` entfernt, um das Verhalten an `DynamicSession` anzugleichen. In der synchronen Version ist er nicht sinnvoll


2. Alle Browser-Fetcher und ihre Sitzungsklassen haben ein neues Argument für eine JS-Datei, die beim Erstellen der Seite ausgeführt wird (#56) :

```python

StealthyFetcher.fetch('https://example.com', init_script="/absolute/path/to/js/script.js")
```


🎉 **Große Version - Vollständige Überarbeitung der Architektur**


Diese Version enthält mehrere inkompatible Änderungen. Bitte lesen Sie die Versionshinweise sorgfältig.

### 🚀 Wichtige neue Funktionen {#v0.3-major-new-features}

#### Architektur auf Basis von Sitzungen {#v0.3-session-based-architecture}
- **Neue Sitzungsklassen**: Vollständig neu geschrieben, mit Unterstützung für dauerhafte Sitzungen
    - `FetcherSession` - HTTP-Anfragen mit dauerhaftem Zustand, sowohl für synchronen als auch für asynchronen Code
    - `DynamicSession`/`AsyncDynamicSession` - Browser-Automatisierung, bei der der Browser offen bleibt, bis Sie fertig sind
    - `StealthySession`/`AsyncStealthySession` - Browser-Nutzung im Stealth-Modus, bei der der Browser offen bleibt, bis Sie fertig sind
- **Asynchrone Verwaltung von Browser-Tabs**: Das neue Argument `max_pages` stellt einen Pool von Tabs bereit, die für gleichzeitige Browser-Abrufe abwechselnd genutzt werden
- **Gleichzeitige Sitzungen**: Führen Sie mehrere voneinander getrennte Sitzungen gleichzeitig aus

Weitere Informationen finden Sie im Abschnitt `Fetching` auf der Website.

#### Viele neue Funktionen zur Tarnung und gegen Bot-Erkennung {#v0.3-a-lot-of-new-stealth-anti-bot-capabilities}
- **🤖 Cloudflare-Prüfungen lösen**: Automatisches [Lösen von Cloudflare-Turnstile-Prüfungen](fetching/stealthy.md#cloudflare-and-stealth-options) in `StealthyFetcher` und seinen Sitzungsklassen
- **Browser-Fingerprints nachbilden**: Die vollständig neue Klasse [Fetcher](fetching/static.md) bildet TLS-Fingerprints echter Browser nach, erzeugt zur Browserversion passende Header und unterstützt HTTP/3 und mehr
- **Verbesserter Stealth-Modus**: Der Stealth-Modus von `DynamicFetcher` und seinen Sitzungsklassen ist jetzt robuster und zuverlässiger (auch als `PlayWrightFetcher` bekannt)

#### KI-Integration und MCP-Server {#v0.3-ai-integration-mcp-server}
- **Integrierter MCP-Server**: Ein Server für das Model Context Protocol für KI-gestütztes Web-Scraping
- **6 leistungsfähige Werkzeuge**: `get`, `bulk_get`, `fetch`, `bulk_fetch`, `stealthy_fetch`, `bulk_stealthy_fetch`
- **Intelligente Inhaltsextraktion**: Wandeln Sie Webseiten oder Elemente in Markdown oder HTML um, oder extrahieren Sie eine bereinigte Fassung des Textinhalts
- **Bot-Schutz umgehen**: Bewältigen Sie Cloudflare Turnstile und andere Schutzmaßnahmen
- **Proxy-Unterstützung**: Nutzen Sie Proxys für Anonymität und Anfragen aus bestimmten Regionen
- **Browser nachbilden**: Bilden Sie echte Browser mit TLS-Fingerprints, echten Headern passend zur Browserversion und mehr nach
- **Parallele Verarbeitung**: Lesen Sie mehrere URLs gleichzeitig aus, um effizienter zu arbeiten
- [und mehr...](ai/mcp-server.md)

#### Neue interaktive Shell für Web-Scraping {#v0.3-new-interactive-web-scraping-shell}
- **Eine neue Shell**: Eine angepasste IPython-Shell mit vielen praktischen integrierten Kurzbefehlen wie `get`, `post`, `put`, `delete`, `fetch` und `stealthy_fetch`
- **Intelligente Seitenverwaltung**: Die neuen Befehle `page` und `pages` speichern automatisch die aktuelle Seite und den Verlauf aller Anfragen aus der Shell
- **Curl-Integration**: Wandeln Sie curl-Befehle aus den DevTools des Browsers mit den Funktionen `uncurl` und `curl2fetcher` in `Fetcher`-Anfragen um
- [und mehr...](cli/interactive-shell.md)

#### Websites im Terminal auslesen, ohne zu programmieren {#v0.3-scrape-from-the-terminal-without-programming}
- **Neue Extract-Befehle**: Web-Scraping im Terminal ohne Programmierung
- **Lädt Webseiten herunter** und speichert ihren Inhalt in Dateien.
- **Wandelt HTML in lesbare Formate um**, etwa Markdown, behält es als HTML bei oder extrahiert nur den Textinhalt der Seite.
- **Unterstützt eigene CSS-Selektoren**, um bestimmte Teile der Seite zu extrahieren.
- **Verarbeitet HTTP-Anfragen und Seitenabrufe über Browser.**
- **Umfassend anpassbar** mit eigenen Headern, Cookies, Proxys und weiteren Optionen. Fast alle Optionen, die im Code verfügbar sind, können Sie auch im Terminal nutzen.
- [und mehr...](cli/extract-commands.md)

### 🔧 Technische Verbesserungen {#v0.3-technical-improvements}

#### Leistungsverbesserungen {#v0.3-performance-enhancements}
- **Fetcher ist jetzt 4-mal schneller** - Ja, Sie haben richtig gelesen!
- **DynamicFetcher ist jetzt etwa 60 % schneller** - Je nach Konfiguration deutlich schneller, besonders im Stealth-Modus
- **StealthyFetcher ist jetzt 20–30 % schneller** - Dank der neuen Struktur und unserer eigenen Implementierung, die wir nun statt der Python-Schnittstelle von `Camoufox` einsetzen
- **Zusammen 50 % oder mehr Geschwindigkeitsgewinn** bei den wichtigsten Auswahlmethoden (`find_by_text`, `find_similar`, `find_by_regex`, `relocate` usw.) 🚀
- **Etwa 10 % mehr Geschwindigkeit bei CSS/XPath-Methoden für den ersten Treffer** - `css_first` und `xpath_first` sind jetzt schneller als `css` und `xpath`
- **Die Methode `get_all_text()` ist 40 % schneller** bei der Inhaltsextraktion
- **20 % mehr Geschwindigkeit** beim adaptiven Wiederfinden von Elementen
- **Navigationseigenschaften optimiert** - Eigenschaften wie `next`, `previous`, `below_elements` und weitere sind jetzt spürbar schneller
- **5-mal schnellere Textbereinigung**
- **Geringerer Speicherbedarf** durch optimierte Imports und weniger Verwaltungsaufwand
- **⚡ Blitzschnelle Imports**: Kürzere Startzeit durch optimiertes Laden von Modulen

#### Architektur, Codequalität und Bedienung {#v0.3-architecture-code-quality-and-quality-of-life}
- **Dauerhafter Kontext**: Alle Browser-Fetcher verwenden jetzt standardmäßig einen dauerhaften Kontext. (Löst auch #64)
- **Schnelle Prüfung aller Browser-Fetcher mit msgspec**, bevor Anfragen ausgeführt werden. So lassen sich Fehler leichter finden.
- **Alle Cookies**, die Fetcher zurückgeben, entsprechen jetzt dem Format, das derselbe Fetcher akzeptiert. Sie können Cookies also abrufen und erneut an alle Fetcher und ihre Sitzungsklassen übergeben.
- **Schnellere Codeprüfung und Formatierung** durch den Wechsel zu `ruff`
- **Modernes Build-System**: Wechsel von setup.py zu pyproject.toml 📦
- **Bessere GitHub Actions und Workflows** für einfachere Entwicklung und Tests
- **🎨 Verbesserte Typangaben**: Vollständige Typangaben nach modernen Python-Standards für bessere IDE-Unterstützung und mehr Zuverlässigkeit
- **Aufgeräumter Code**: Nicht mehr genutzten Code entfernt und Kernfunktionen optimiert 🧹
- **🚀 Abwärtskompatibilität**: Kurzformen ergänzt, damit älterer Code weiter funktioniert

### Inkompatible Änderungen {#v0.3-breaking-changes}

#### Erforderliche Python-Version {#v0.3-minimum-python-version}
- **Python 3.10+ erforderlich**: Python 3.9 und ältere Versionen werden nicht mehr unterstützt

#### Namen von Klassen und Methoden {#v0.3-class-and-method-naming}
Diese Umbenennungen sollen die Namen klarer und einheitlicher machen, besonders für neue Nutzer.

- **`Adaptor` → `Selector`**: Die zentrale Parser-Klasse wurde umbenannt (kann zur Abwärtskompatibilität weiterhin als `Adaptor` importiert werden)
- **`Adaptors` → `Selectors`**: Die Sammlungsklasse wurde umbenannt (kann zur Abwärtskompatibilität weiterhin als `Adaptors` importiert werden)
- **`auto_match` → `adaptive`**: Parameter in allen Methoden umbenannt
- **`adaptor_arguments` → `selector_config`**: Konfigurationsparameter umbenannt
- **`automatch_domain` → `adaptive_domain`**: Domain-Parameter umbenannt
- **`additional_arguments` → `additional_args`**: Parametername verkürzt
- **⚠️ `text/body` → `content`**: Der Parameter des Selector-Konstruktors akzeptiert jetzt sowohl `str` als auch `bytes`
- **`PlayWrightFetcher` → `DynamicFetcher`**: Die Klasse für Browser-Automatisierung wurde umbenannt (kann zur Abwärtskompatibilität weiterhin als `PlayWrightFetcher` importiert werden)
- **DynamicFetcher enthält die NSTBrowser-Logik und ihre Argumente nicht mehr**, da es keinen Sinn mehr hat, sie beizubehalten.
- **Das Argument headless von StealthyFetcher akzeptiert 'virtual' nicht mehr**, da wir die Camoufox-Bibliothek nur noch verwenden, um den Installationspfad des Browsers und die übrigen Startoptionen zu ermitteln

### 🐛 Fehlerbehebungen {#v0.3-bug-fixes}

- Das Zählen verschachtelter Kindelemente in ignorierten Tags für `get_all_text` korrigiert (#61)
- Installationsprobleme durch Leerzeichen im Pfad zur ausführbaren Python-Datei behoben (#57)
- Threading-Probleme im Speichersystem bei der Verarbeitung von Rekursionen mit aktivierter adaptiver Funktion behoben
- Probleme mit der Rangfolge von Argumenten in `FetcherSession` durch das Sentinel-Muster behoben
- Die Verarbeitung von Proxy-Typen in `StealthyFetcher` korrigiert
- Konflikte zwischen den Argumenten `referer` und `google_search` behoben
- Probleme beim asynchronen Einfügen von Skripten zur Tarnung behoben



### Was sich geändert hat {#v0.2.99-what-s-changed}
#### Neue Website mit vollständiger Dokumentation {#v0.2.99-new-full-documentation-website}
- Ja, endlich 😄 Schauen Sie [hier](index.md) vorbei
#### Einheitliche Import-Logik für Fetcher {#v0.2.99-unified-import-logic-for-fetchers}
#### Inkompatible Änderung: automatch ist jetzt standardmäßig deaktiviert {#v0.2.99-breaking-change-automatch-is-now-turned-off-by-default}
- Es gibt jetzt eine neue Vorgehensweise, um automatch oder andere Parser-Optionen über Fetcher zu aktivieren. Einzelheiten finden Sie auf der [Dokumentationsseite](fetching/choosing.md#parser-configuration-in-all-fetchers).
>  Die alten Imports und die alte Logik bleiben zur Abwärtskompatibilität nutzbar, geben aber eine Warnung aus.
#### Neue Optionen für Fetcher {#v0.2.99-new-options-added-to-fetchers}
- Sowohl `StealthyFetcher` als auch `PlayWrightFetcher` haben jetzt beim Abrufen das neue Argument `wait`. Damit wartet der Fetcher eine bestimmte Zeit in Millisekunden, bevor er die Seite schließt und die Antwort zurückgibt.
#### Fehlerbehebungen {#v0.2.99-bugs-squashed}
- Einen Fehler beim Erfassen von Weiterleitungen in `async_fetch` in den Klassen `StealthyFetcher` und `PlayWrightFetcher` behoben.

**_Vielen Dank für Ihre Unterstützung und Spenden!_**



### Was sich geändert hat {#v0.2.98-what-s-changed}
#### Verschiedene Verbesserungen bei Speicherbedarf und Geschwindigkeit {#v0.2.98-various-memory-usage-and-speed-optimizations}
- Alle Auswahlmethoden benötigen nur noch etwa 40 % des bisherigen Speichers und sind etwas schneller.
- Alle Untermodule der Bibliothek werden jetzt erst bei Bedarf geladen. Sie laden also nur, was Sie verwenden. Zum Beispiel:
- Durch das letzte Update benötigte die Bibliothek bei einem großen Anfrage-Pool nur noch etwa 32 % des bisherigen Speichers. Jetzt haben wir den Cache weiter angepasst, um noch weniger zu verbrauchen.
- Der Parser ist insgesamt um 2-5 % schneller

**_Vielen Dank für Ihre Unterstützung und Spenden!_**



### Was sich geändert hat {#v0.2.97-what-s-changed}
#### Weniger Speicherbedarf und etwas mehr Geschwindigkeit bei allen Fetchern. {#v0.2.97-lower-memory-usage-and-small-speed-increase-across-all-fetchers}
- Neue Grenzen für die Cache-Größe in der gesamten Bibliothek senken den Speicherbedarf deutlich, wenn Sie viele Anfragen oder Operationen ausführen.
- Große Teile der Fetcher wurden überarbeitet, um die Wartung zu erleichtern und die Geschwindigkeit etwas zu erhöhen.

#### Fehlerbehebungen {#v0.2.97-bugs-fixed}
- Einen Fehler in `TextHandler` behoben: Wenn die Klasse allein importiert wurde, wandelte sie Werte, die keine Zeichenketten waren, in eine leere Zeichenkette um. Jetzt wird jeder Wert für `TextHandler` zuerst in eine Zeichenkette und dann in `TextHandler` umgewandelt. Das gilt für jeden übergebenen Wert. Schließlich soll `TextHandler`, wie der Name sagt, nur mit Zeichenketten arbeiten! (#45 )
- Einen Fehler behoben, bei dem die `retries`-Argumente in den meisten Methoden von AsyncFetcher nicht berücksichtigt wurden.

#### Sonstiges {#v0.2.97-miscellaneous}
- Die Typangaben für die meisten Argumente aller Fetcher wurden klarer und genauer gemacht.

**_Vielen Dank für Ihre Unterstützung und Spenden!_**



### Was sich geändert hat {#v0.2.96-what-s-changed}
2. Einen Fehler in `TextHandler` behoben, bei dem Slicing ein `TextHandlers`-Objekt statt eines `TextHandler`-Objekts zurückgab. Auch die Typangabe wurde korrigiert (#41 )



### Was sich geändert hat {#v0.2.95-what-s-changed}
1. Einen Fehler in `Fetcher` behoben, bei dem die mit dem Argument `stealthy_headers` erzeugten Header einige vom Nutzer gesetzte Header wie `Accept` überschrieben (#39 )
2. Die Erzeugung der Header etwas verbessert. Das sollte die Geschwindigkeit leicht erhöhen.



### Was sich geändert hat {#v0.2.94-what-s-changed}
1. Die Eigenschaft `history` für alle Fetcher ergänzt, um Weiterleitungen anzuzeigen (#32 )
2. Die Logik des Arguments `case_sensitive` für alle `re`/`re_first`-Methoden korrigiert. Wenn Sie dieses Argument genutzt haben, kann Ihr Code jetzt andere Ergebnisse liefern (aber vielleicht haben Sie das verdient, wenn Sie den Fehler bemerkt und kein Issue eröffnet haben, LOL).
3. Abhängigkeiten aktualisiert und `coop` in der Camoufox-Engine (StealthyFetcher) wieder aktiviert.



### Was sich geändert hat {#v0.2.93-what-s-changed}
1. Der Rückgabetyp ist jetzt im gesamten Parser einheitlich. Sie erhalten immer einen dieser Typen: `Adaptor`, `Adaptors`, `TextHandler`, `TextHandlers`, `None` oder eine Liste bei gemischten Ergebnissen, etwa durch einen kombinierten CSS-Selektor. Das erleichtert das Programmieren mit weniger manuellen Typprüfungen, macht die Bibliothek stabiler und ermöglicht immer das Verketten von Methoden.
2. Große Teile des Parsers, besonders die Klasse `Adaptor`, wurden überarbeitet und sind jetzt übersichtlicher und vor allem schneller. Fast alle Methoden und Eigenschaften, besonders die Suchmethoden, sind jetzt 5-40 % schneller. Manche haben noch mehr zugelegt: `find_by_regex` ist etwa 60 % schneller! Die automatch-Funktion ist etwa 5 % schneller.
3. Logikfehler in den Methoden `find_all`/`find` behoben, durch die übergebene Filter manchmal mit ODER und manchmal mit UND verknüpft wurden. Jetzt müssen alle zurückgegebenen Elemente alle übergebenen Filter erfüllen.
4. Alle Methoden für reguläre Ausdrücke geben jetzt `TextHandler`/`TextHandlers` zurück, damit sich Methoden leichter verketten lassen.
5. **Die neue Eigenschaft** `below_elements` ergänzt. Sie gibt ein `Adaptors`-Objekt mit allen Elementen unterhalb des aktuellen Elements im DOM-Baum zurück.
6. Alle Methoden und Eigenschaften, die HTML-Quelltext als Zeichenkette zurückgaben, geben ihn jetzt als `TextHandler` zurück. So können Sie darauf leichter reguläre Ausdrücke und weitere Funktionen anwenden.
7. StealthyFetcher ist jetzt etwas schneller und besser getarnt. Außerdem können Sie jetzt auf Captchas in iframes klicken, etwa auf **Cloudflare Turnstile**.
8. Die automatische Vervollständigung und die Typangaben wurden in fast der Hälfte der Bibliothek deutlich verbessert, besonders bei `Adaptor`, `TextHandler` und `TextHandlers`.
9. Ein `TextHandler` gibt beim Slicing, bei Indexzugriffen oder bei Verwendung der Methode `split` jetzt ein weiteres `TextHandler`-Objekt statt einer normalen Python-Zeichenkette zurück. Fast alle üblichen Zeichenkettenoperationen und Methoden geben jetzt weitere `Texthandler`-Objekte statt normaler Zeichenketten zurück, damit sich Methoden und Funktionen immer verketten lassen.
10. Einige kleine Fehler und Tippfehler behoben. Zum Beispiel führte Fetcher async_put eine POST-Anfrage statt einer PUT-Anfrage aus 😶‍🌫️
11. Die README etwas verbessert, bis ich die Dokumentationswebsite fertig habe.

Dies sollte nur ein kleines Update vor Version 0.3 werden, aber ich wollte es noch etwas besser machen.


### Was sich geändert hat {#v0.2.92-what-s-changed}
- Antworten von Browser-Fetchern nutzen jetzt zuverlässigere Datenquellen, wenn die geladene Seite viele iframes enthält.
- Eine ungenaue Typangabe im Parser korrigiert.


### Was sich geändert hat {#v0.2.91-what-s-changed}
- Einen Fehler behoben, bei dem die Protokollmeldung zum Seitenabruf nur bei der ersten Anfrage erschien.
- Beim Aufrufen einer Seite gibt die Playwright-API standardmäßig die erste Antwort zurück, die den an `goto` übergebenen Ladezustand `["load", "domcontentloaded", "networkidle"]` erfüllt. Wenn eine Website zuerst eine Warteseite wie die von Cloudflare zeigt und danach zur eigentlichen Website weiterleitet, gibt Playwright den ersten Statuscode zurück, etwa 403. Dieses Update löst das Problem für `PlaywrightFetcher` und `StealthyFetcher`, die beide die Playwright-API nutzen. Das Ergebnis hängt also nicht mehr vom Standardverhalten von Playwright ab.
- Unterstützung für SOCKS-Proxys in der Klasse `Fetcher` ergänzt.
- Die Typangabe des Arguments `wait_selector_state` korrigiert, damit die automatische Vervollständigung die richtigen möglichen Werte anzeigt.


### Was sich geändert hat {#v0.2.9-what-s-changed}
##### Neue Funktionen {#v0.2.9-new-features}
1. Die **lang erwartete** Unterstützung für asynchronen Code ist da! Es gibt jetzt die Klasse `AsyncFetcher` als asynchrone Variante von `Fetcher`. Außerdem haben `StealthyFetcher` und `PlayWrightFetcher` die neue Methode `async_fetch` mit denselben Optionen.

```python
>> page = await StealthyFetcher().async_fetch('https://www.browserscan.net/bot-detection')  # the async version of fetch
>> page.status == 200
True
```

2. Die Klasse `StealthyFetcher` hat jetzt das Argument `geoip` in ihren Abrufmethoden. Wenn es aktiviert ist, verwendet die Klasse automatisch Längengrad, Breitengrad, Zeitzone, Land und regionale Einstellungen der IP-Adresse und passt dann die WebRTC-IP-Adresse entsprechend an. Sie bestimmt außerdem die Browsersprache anhand der Verteilung der Sprachen in der Zielregion und stellt sie entsprechend ein.
3. Das Argument `retries` zu den Klassen `Fetcher`/`AsyncFetcher` hinzugefügt. Damit können Sie festlegen, wie oft jede über `httpx` ausgeführte Anfrage erneut versucht wird.
4. Die Methode `url_join` zu `Adaptor` und den Fetchern hinzugefügt. Sie verbindet eine relative URL mit der aktuellen URL zu einer vollständigen absoluten URL!
5. Die Methode `keep_cdata` zu `Adaptor` und den Fetchern hinzugefügt, damit Sie bei Bedarf verhindern können, dass der Parser CDATA entfernt.
6. In `Adaptor`/`Response` gibt die Methode `body` jetzt nach Möglichkeit die rohe HTML-Antwort zurück, ohne sie in der Bibliothek zu verarbeiten.
7. Protokollierung zur Klasse `Response` hinzugefügt. Wenn Sie Fetcher verwenden, erhalten Sie jetzt eine Protokollmeldung mit Informationen zur Antwort.
Beispiel:

   ```python
   >> Fetcher.get('https://books.toscrape.com/index.html')
   [2024-12-16 13:33:36] INFO: Fetched (200) <GET https://books.toscrape.com/index.html> (referer: https://www.google.com/search?q=toscrape)
   >>
   ```

8. Wenn Sie übliche Zeichenkettenmethoden auf einem `TextHandler` verwenden, etwa `.replace()`, erhalten Sie jetzt ein weiteres `TextHandler`-Objekt. Zuvor wurde eine normale Zeichenkette zurückgegeben.
9. Deutliche Geschwindigkeitsverbesserungen in der gesamten Bibliothek und insgesamt bessere Tarnung in den Fetcher-Klassen.
11. Da große Teile des Codes überarbeitet wurden und Caching an den richtigen Stellen eingesetzt wird, sind viele Anfragen auf einmal jetzt deutlich schneller.

##### Inkompatible Änderungen {#v0.2.9-breaking-changes}
- Python 3.8 wird nicht mehr unterstützt. (Hauptsächlich, weil Playwright die Unterstützung beendet hat, aber diese Version war ohnehin problematisch.)
- Das Argument `debug` wurde aus der gesamten Bibliothek entfernt. Wenn Sie Debugging aktivieren möchten, führen Sie nach dem Import der Bibliothek Folgendes aus:

   ```python
   >>> import logging
   ```

##### Fehlerbehebungen {#v0.2.9-bugs-squashed}
1. WebGL ist jetzt standardmäßig aktiviert, da viele Schutzsysteme inzwischen prüfen, ob es aktiviert ist.
2. Einige Fehler und Tippfehler in der Dokumentation und README korrigiert.

##### Verbesserungen der Bedienung {#v0.2.9-quality-of-life-changes}
2. Den Testordner übersichtlicher aufgebaut und Tests für die neuen Funktionen ergänzt. Alle Tests wurden übersichtlicher neu geschrieben und weitere Tests für eine höhere Abdeckung hinzugefügt.
3. Einen großen Teil des Codes überarbeitet, damit er übersichtlicher und leichter zu warten ist.

> All diese Änderungen waren ursprünglich für 0.3 geplant. Ich habe sie aber schon hier aufgenommen, weil es bis zur nächsten Version noch etwas dauern wird. Als Nächstes werde ich die ausführliche Dokumentationswebsite fertigstellen und dann an Version 0.3 arbeiten.


### Was sich geändert hat {#v0.2.8-what-s-changed}
- Dieses kleine Update enthält einige wichtige Verbesserungen für die Nutzung des Codes und korrigiert einen Tippfehler in der Haupt-README (#20).


### Was sich geändert hat {#v0.2.7-what-s-changed}
##### Neue Funktionen {#v0.2.7-new-features}
- In `StealthyFetcher` können Sie mit dem Argument `disable_ads` jetzt Werbung zulassen oder blockieren. Die Option ist standardmäßig aktiviert und installiert die Erweiterung `ublock origin`.
- Die regionalen Einstellungen von `PlayWrightFetcher` können Sie jetzt mit dem Argument `locale` festlegen. Der Standardwert bleibt `en-US`.
- Einfache Anfragen über `Fetcher` akzeptieren jetzt Proxys im Format `http://username:password@localhost:8030`.
- Der Stealth-Modus von `PlayWrightFetcher` wurde etwas verbessert.

##### Fehlerbehebungen und Verbesserungen {#v0.2.7-bugs-squashed-improvements}
1. Die Aktivierung von Proxys in der Klasse `PlayWrightFetcher` hängt jetzt nicht mehr davon ab, ob der Modus `stealth` aktiviert ist (danke an [@AbdullahY36](https://github.com/AbdullahY36) für den Hinweis).


### Was sich geändert hat {#v0.2.6-what-s-changed}
##### Neue Funktionen {#v0.2.6-new-features}
- Die Versionsangabe der für echte Browser erzeugten Header erhöht.

##### Fehlerbehebungen {#v0.2.6-bugs-squashed}
2. Das Argument `hide_canvas` ist jetzt standardmäßig deaktiviert, da Googles ReCaptcha es erkennt.


### Was sich geändert hat {#v0.2.5-what-s-changed}

##### Fehlerbehebungen {#v0.2.5-bugs-squashed}
- Einen Fehler beim Argument 'wait_selector' behoben, wenn es mehr als 1 Element fand. Dies betrifft die Klassen `StealthyFetcher` und `PlayWrightFetcher`.

##### Verbesserungen der Bedienung {#v0.2.5-quality-of-life}
- Weitere Tests für neue Teile des Codes ergänzt. Die Tests werden jetzt in Threads ausgeführt.
- Ich habe die Docstrings angepasst, damit Sphinx apidoc und ähnliche Werkzeuge sie korrekt darstellen können.

##### Neue Mitwirkende {#v0.2.5-new-contributors}


### Was sich geändert hat {#v0.2.4-what-s-changed}

##### Fehlerbehebungen {#v0.2.4-bugs-squashed}
- Einen Fehler beim Abrufen der Antwort-Bytes nach Verwendung des Arguments `network_idle` in den Klassen `StealthyFetcher` und `PlayWrightFetcher` behoben. <br/> Er verursachte die folgende Fehlermeldung:

    ```
    Response.body: Protocol error (Network.getResponseBody): No resource with given identifier found
    ```



### Was sich geändert hat {#v0.2.3-what-s-changed}

##### Fehlerbehebungen {#v0.2.3-bugs-squashed}
- Einen Fehler bei der Installation mit pip behoben, durch den der Stealth-Modus des PlayWright-Fetchers überhaupt nicht funktionierte.


### Was sich geändert hat {#v0.2.2-what-s-changed}
##### Neue Funktionen {#v0.2.2-new-features}
- Wenn Sie dem erzeugten `Adaptor`-Objekt keine Argumente übergeben und die Standardwerte nutzen möchten, können Sie für übersichtlicheren Code stattdessen diesen Import verwenden

    ```python
    >> page = Fetcher.get('https://example.com', stealthy_headers=True)
    ```

    Andernfalls

    ```python
    >> page = Fetcher(auto_match=False).get('https://example.com', stealthy_headers=True)
    ```

##### Fehlerbehebungen {#v0.2.2-bugs-squashed}
1. Einen Fehler mit dem `Response`-Objekt behoben, der gestern mit Patch v0.2.1 eingeführt wurde und in manchen Fällen bei verschachtelter Auswahl oder Analyse auftrat.


### Was sich geändert hat {#v0.2.1-what-s-changed}
##### Neue Funktionen {#v0.2.1-new-features}
1. Das von allen Fetchern zurückgegebene `Response`-Objekt entspricht jetzt dem `Adaptor`-Objekt, hat aber zusätzlich diese Attribute: `status`, `reason`, `cookies`, `headers` und `request_headers`. Die Attribute `cookies`, `headers` und `request_headers` sind immer vom Typ `dictionary`. <br/>Ihr Code kann jetzt also so aussehen:

    ```python
    >> page = Fetcher().get('https://example.com', stealthy_headers=True)
    >> print(page.status)
    200
    >> products = page.css('.product')
    ```

    Statt wie bisher

    ```python
    >> fetcher = Fetcher().get('https://example.com', stealthy_headers=True)
    >> print(fetcher.status)
    200
    >> page = fetcher.adaptor
    >> products = page.css('.product')
    ```

    Die Eigenschaft `.adaptor` funktioniert zur Abwärtskompatibilität aber weiterhin.

2. Die Klassen `StealthyFetcher` und `PlayWrightFetcher` akzeptieren jetzt beim Abrufen ein Argument `proxy`, das eine Zeichenkette oder ein Dictionary sein kann.

##### Fehlerbehebungen {#v0.2.1-bugs-squashed}
1. Einen Fehler beim Übergeben von Headern mit der Klasse `Fetcher` behoben.
2. Einen Fehler beim Parsen von JSON-Antworten aus Fetcher-Klassen behoben.

##### Verbesserungen der Bedienung {#v0.2.1-quality-of-life-changes}


### Was sich geändert hat {#v0.2-what-s-changed}
##### Neue Funktionen {#v0.2-new-features}
    - Die Klasse `Fetcher` für einfache HTTP-Anfragen
    - Die Klasse `StealthyFetcher` ist ein vollständig getarnter Fetcher, der eine [zur Tarnung angepasste Firefox-Version](https://github.com/daijro/camoufox) nutzt.
    - Die Klasse `PlayWrightFetcher` ermöglicht Browser-Anfragen mit unverändertem PlayWright, mit meinem Stealth-Modus für PlayWright, mit echten Browsern über CDP und mit [NSTBrowser](https://app.nstbrowser.io/r/1vO5e5) über dessen [Docker-Browserless-Image](https://hub.docker.com/r/nstbrowser/browserless)!
2. Die völlig neuen Methoden `find_all`/`find` hinzugefügt, mit denen Sie Elemente auf der Seite ganz einfach wie durch dunkle Magie finden!
3. Die Methoden `filter` und `search` zur Klasse `Adaptors` hinzugefügt, um Gruppen von `Adaptor`-Objekten leichter gemeinsam zu verarbeiten.
4. Die Methoden `css_first` und `xpath_first` für eine einfachere Nutzung hinzugefügt.
5. Den neuen Klassentyp `TextHandlers` hinzugefügt. Damit können Sie `TextHandler`-Objekte gemeinsam verarbeiten, ähnlich wie mit der Klasse `Adaptors`.
6. Die Methoden `generate_full_css_selector` und `generate_full_xpath_selector` hinzugefügt.

##### Fehlerbehebungen {#v0.2-bugs-squashed}
1. Die Klasse `Adaptors` gibt mit `re_first` jetzt das erste passende Ergebnis aus allen enthaltenen `Adaptor`-Objekten zurück. Zuvor gab sie fälschlicherweise die Ergebnisse von `re_first` aller `Adaptor`-Objekte zurück.
2. Wenn Sie Text aus ausgewählten Elementen abrufen, etwa mit der CSS-Funktion `::text` über Methoden wie `.css` oder `.xpath`, gibt das `Adaptor`-Objekt jetzt `TextHandlers` statt einer Liste von Zeichenketten zurück. Sie können also jetzt `page.css('something::text').re_first(r'regex_pattern').json()` statt `page.css('something::text')[0].re_first(r'regex_pattern').json()` verwenden.
3. Die Argumente von re/re_first in `Adaptor`/`Adaptors` stimmen jetzt mit denen von `TextHandler` überein. Sie haben also jetzt die Argumente `clean_match` und `case_sensitive`.
4. Das Argument `auto_match` ist jetzt bei der Initialisierung von `Adaptor` standardmäßig aktiviert. Sie müssen es aber weiterhin bei der Elementauswahl aktivieren, wenn Sie die Funktion nutzen möchten. (Kein Fehler, sondern eine Designentscheidung.)

##### Verbesserungen der Bedienung {#v0.2-quality-of-life-changes}
1. Die Methoden `css_selector` und `xpath_selector` in `generate_css_selector` und `generate_xpath_selector` umbenannt. Das macht die Namen klarer und stört die automatische Vervollständigung beim Programmieren nicht mehr.
2. Den größten Teil des alten Codes in ein Unterpaket `core` verschoben und weitere Designentscheidungen getroffen, um den Code übersichtlicher und die spätere Wartung einfacher zu machen.
3. Den Testordner übersichtlicher aufgebaut und Tests für die neuen Funktionen ergänzt. Außerdem werden tox-Umgebungen jetzt auf GitHub zwischengespeichert, damit die automatischen Tests bei jedem Commit schneller laufen.


**Änderungsverlauf**:

- Einen Fehler behoben, bei dem das Argument `keep_comments` nicht wie vorgesehen funktionierte.
- Die Textfunktion so angepasst, dass sie HTML-Kommentare vor dem Extrahieren des Textes automatisch aus Elementen entfernt, um das abweichende Verhalten von Lxml zu vermeiden. Zum Beispiel:

    ```python
    >>> page = Adaptor('<span>CONDITION: <!-- -->Excellent</span>', keep_comments=True)
    >>> page.css('span::text')
    ['CONDITION: ', 'Excellent']
    ```

    Dies war zuvor wegen des Standardverhaltens von Lxml das Ergebnis. Jetzt wird der vollständige Text 'CONDITION: Excellent' zurückgegeben.
    Dieses Verhalten ist auch aus parsel\scrapy bekannt. Deshalb wollte ich es hier abfangen.



Kleine Korrekturen


