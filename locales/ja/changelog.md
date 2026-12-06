---
---

# 変更履歴 {#changelog}



**各所の不具合を修正し、使い勝手を改善したメンテナンスリリースです。セキュリティ修正も含まれています 🚀**

!!! warning "警告"

    **Spider、HTTP アップロード、カスタムブラウザのパスに、互換性に影響する変更が 3 件あります。** 更新前に[移行ガイド](migrating-to-v0.5.md#quick-migration-checklist)を確認してください。

### ⚠️ 互換性に影響する変更 {#v0.5.2-breaking-changes}

- **アップロードする本文は送信前に準備してください**。HTTP フェッチャーと Spider のリクエストでは、`data` や `content` に渡すストリーム、および `files` と `multipart` オプションを受け付けなくなりました。エンコードしたバイト列を `content` に渡し、対応する `Content-Type` を指定してください。保存済みのクロールにストリーム形式の本文が含まれる場合は、新しいクロールを開始してください。[アップロードの移行ガイド](migrating-to-v0.5.md#prepare-upload-bodies-before-sending)

### 🐛 バグ修正 {#v0.5.2-bug-fixes}

- **Spider が、本文のバイト列だけが異なる 2 つの POST リクエストを区別できるようになりました**。重複の判定とキャッシュの検索に、HTTP クライアントが送信用に準備した URL、メソッド、本文を使います。同じフォーム項目に複数の値を指定した場合も反映されます。

### ドキュメント {#v0.5.2-docs}



**バージョン番号の変化は小さくても、ブラウザ機能は大きく進化！このバージョンでは、AI エージェントが動きを追いながらドラッグ＆ドロップを操作できます。専用のリモートブラウザセッションを追加し、解析、Spider、プロキシ、シェルの問題も修正しました 🚀**

!!! warning "警告"

    **このリリースには、リモートブラウザへの接続方法に互換性に影響する変更があります。リモートブラウザに接続するには、新しいブラウザセッションクラスが必要になりました。更新前に[リモートセッションの移行ガイド](migrating-to-v0.5.md#move-cdp-connections-to-remote-sessions)を確認してください。**

### 🚀 新機能と使いやすさの改善 {#v0.5.1-new-stuff-and-quality-of-life-changes}

- **AI エージェントが動きを追い、マウスをより細かく操作できるようになりました**（[ドキュメント](ai/mcp-server.md)を参照）：

    - **ページの動きを確認できます**。短い連続画像によって、1 枚のスクリーンショットでは捉えられないアニメーション、動くコントロール、ページの変化をエージェントが理解できます。
    - **ドラッグし、確認し、調整してからドロップできます**。マウスボタンを押したまま要素やスライダーを動かし、その状態でページを確認して、位置を調整してからボタンを放せます。左、右、中央のボタンに対応します。
    - **ログイン済みのリモートブラウザを再利用することも、別のブラウザコンテキストで始めることもできます**。エージェントが作業に合ったセッションを選べます。
    - **ツール説明のトークン使用量を削減しました**。説明を短くし、案内の重複を減らしました。

- **ログイン状態の再利用を選べる専用のリモートブラウザセッションを追加しました**。`RemoteSession` と `AsyncRemoteSession` は、HTTP または WebSocket の CDP エンドポイントを使って、起動済みの Chromium ブラウザに接続します。Cloudflare の解決を含む、通常のステルスセッション機能に対応します。両クラスは対話型シェルでも使えます（[ドキュメント](fetching/stealthy.md#3-cdp-connection)を参照）。

    ```python

    with RemoteSession(cdp_url="http://localhost:9222", new_context=False) as session:
        page = session.fetch("https://example.com")
    ```


- **Spider のログファイルの文字エンコーディングを選べるようになりました**。`log_file_encoding="utf-8"` または別のエンコーディングを指定できます。デフォルトの `None` は Python のデフォルトエンコーディングを使います（[ドキュメント](spiders/advanced.md#logging)を参照）。

### 🐛 バグ修正 {#v0.5.1-bug-fixes}



- **セッションの準備やコンテキストを閉じる処理が失敗した場合のブラウザの後処理を改善しました**。所有するリソースを解放し、借用したリモートコンテキストは開いたまま保持します。



!!! warning "警告"

    **このリリースには互換性に影響する変更が多数あり、ここではすべてを紹介できません。更新前に[v0.5 への移行ガイド](migrating-to-v0.5.md)を確認してください。**

### 🚀 新機能と使いやすさの改善 {#v0.5-new-stuff-and-quality-of-life-changes}

- **AI エージェント向けの MCP サーバーの機能を大幅に増やし、ほぼすべての CAPTCHA を解決できるようになりました**（[ドキュメント](ai/mcp-server.md)を参照）：

    - **ブラウザ上の操作をまとめて実行できます**。フォーム入力、クリック、ホバー、スクロール、キーボード操作、ダイアログ処理、結果の待機を、指定した順番で実行します。さまざまな入力欄とゆっくりした操作に対応し、最初のエラーで操作を停止します。
    - **再読み込みせずに現在のページを読み取り、検索できます**。ページ全体または単一の要素から、HTML、Markdown、テキストを抽出します。検索できるページスナップショットには、要素のロール、名前、位置が表示されます。対象を絞った表示でも、周囲の文脈を保持します。
    - **独自の JavaScript を実行し、必要な部分のスクリーンショットを撮影できます**。ページ自身の JavaScript にアクセスして、非同期処理を含むスクリプトを実行できます。個別の要素、ビューポート、ページ全体を PNG または JPEG で撮影できます。
    - **ネットワーク通信を確認し、ログイン状態を再利用できます**。記録したリクエストとレスポンスを調べ、ブラウザのログイン状態を保存、復元できます。開いた Shadow DOM と閉じた Shadow DOM の中にある要素も操作できます。記録した通信は、セッションを閉じる前に読み取ってください。
    - **トークンの使用量を減らし、エラーをわかりやすくしました**。短いツール説明と共通の案内で重複する文章を減らしました。ブラウザやリクエストの失敗も、役に立つエラーメッセージとともにエージェントに届きます。

- **ページの裏側で発生するリクエストを確認できます**。`record_requests=True` を有効にすると、ページの読み込み、操作、タブをまたいで完了した通信を記録します。リクエストを再送せずに、保存したレスポンスを調べられます（[ドキュメント](fetching/stealthy.md#network-history)を参照）。

    ```python

    with StealthySession(record_requests=True) as session:
        session.fetch("https://example.com", network_idle=True)
        for response in session.network.search(url_pattern=r"/api/", limit=None):
            print(response.url, response.status, response.body)
    ```

    - URL、メソッド、リソースの種類、ステータスで絞り込み、ID で 1 つのレスポンスを取得できます。通常の `Response` API を使って、ヘッダー、送信データ、API レスポンス、HTTP エラー、リダイレクトを確認できます。
    - 対応するテキスト本文をサイズ制限内で保持し、メタデータと、本文を保存できない場合の理由も記録します。既定の上限は 1,000 リクエストです。同期、非同期のセッションに対応し、保存した Python の履歴はセッションを閉じた後も読み取れます。

- **一度保存したログイン状態を、次の実行でも再利用できます**。`save_state(path)` と `load_state(path)` は、Cookie、ローカルストレージ、IndexedDB を Playwright と互換性のある JSON で保存します。同期、非同期のブラウザセッションで利用できます（[ドキュメント](fetching/stealthy.md#save-and-load-session-state)を参照）。
    - ページの取得や再読み込みの前に状態を読み込んでください。起動済みの共有ブラウザコンテキストが必要で、`proxy_rotator` は使用できません。タブ、ブラウザ設定、`sessionStorage` は保存されません。

- **`pierce_shadow=True` で開いた Shadow DOM を抽出できます**。抽出後は、通常どおり CSS や XPath を使えます。ブラウザ Fetcher、セッション、CLI の `--pierce-shadow` オプションで利用できます。実際のページを変更せず、スロットの内容を保持します。取得する HTML には、閉じた Shadow ルートと iframe のドキュメントは含まれません（[ドキュメント](fetching/stealthy.md#shadow-dom)を参照）。

- **Spider がサイトをたどる順序を選べます**。`CrawlSpider` と、`ContentSpider` を含むそのサブクラスでは、`crawl_strategy="bfs"` で先に追加したリクエストから、`"dfs"` で後に追加したリクエストから処理するように設定できます。リクエストの優先度はこの順序より優先され、同時に処理するページの完了順は異なる場合があります（[ドキュメント](spiders/generic-templates.md#crawl-order)を参照）。

### 🐛 バグ修正 {#v0.5-bug-fixes}

- **ブラウザのレスポンスの文字セット解析を改善しました**。大文字と小文字の違い、空白、引用符で囲まれた値を含む宣言にも対応します。




### ドキュメント {#v0.5-docs}

- **Web サイト全体が 10 言語に対応しました**。英語、アラビア語、スペイン語、ブラジルポルトガル語、フランス語、ドイツ語、簡体字中国語、日本語、ロシア語、韓国語で利用できます。ガイド、API リファレンス、チュートリアル、[変更履歴](changelog.md)を翻訳しました。アラビア語の右から左への表示に対応し、言語を切り替えても現在のページとセクションを保持します。
- **ガイド、README の例、セットアップ手順をわかりやすくしました**。チェックポイントのデータ、ブラウザの文字コード、保存した状態、ネットワーク履歴、Shadow DOM、クロール順序について説明しています。
- **Agent Skill と、その例、参考資料、ダウンロード用アーカイブを更新しました**。現在のブラウザと MCP のツールに対応しています。
- **変更履歴を Web サイトに移しました**。各ページの Markdown ソースも参照できるようにしました。

### プロジェクト {#v0.5-project}

- ブラウザ操作、ダイアログ、抽出、スクリーンショット、JavaScript、ネットワーク記録、状態ファイル、Shadow DOM、クローラーの修正に関するテストを増やしました。
- 多言語ドキュメントで共有するビルド設定と、貢献の案内を更新しました。


**今年最大規模のリリースの 1 つです。MCP サーバーを作り直し、1 行で RAG 用の Markdown を生成できるようにしました。Cloudflare チャレンジの解決を改善し、自動操作のためにブラウザタブを開いたままにします 🚀**

!!! warning "警告"


### 🚀 新機能と使いやすさの改善 {#v0.4.15-new-stuff-and-quality-of-life-changes}

- **ブラウザタブを開いたままにして、次のリクエストでも再利用するようになりました**（[ドキュメント](fetching/stealthy.md#session-management)を参照）：
    - すべてのブラウザセッションで、リクエスト後もタブを保持します。次のリクエストでは新しいタブを開かず、空いているタブを再利用します。
    - 各リクエストは、割り当てられたタブに自身の設定（タイムアウト、ヘッダー、リソースのブロック）を適用し直します。そのため、別のリクエストの設定が残ることはありません。
    - エラーが発生したタブは閉じて、新しいタブに置き換えます。新しい `close_pages()` メソッドでは、開いているタブをすべて閉じられます。
    - 取得したページは読み込まれたままなので、次のリクエストの `page_setup` 関数は、別のページに移動する前にそのページ上で動作します。これを使って、複数のリクエストにまたがる自動操作をつなげられます。

- **`Response.markdown()` で、どのページも不要な内容を除いた、LLM で使いやすい Markdown に変換できます**（[ドキュメント](ai/building-rag-systems.md)を参照）：

    ```python

    markdown = Fetcher.get("https://example.com").markdown(main_content_only=True)
    ```

    - MCP サーバーと同じ処理で、スクリプト、スタイル、プロンプトインジェクションに使われる隠れた内容を必ず先に取り除きます。
    - 必要な要素だけを変換するには、`css_selector` を渡します。

- **Web サイト全体をクロールし、RAG パイプライン用の Markdown の文書集合を作る `SiteToMarkdownSpider` テンプレートを追加しました**（[ドキュメント](ai/building-rag-systems.md)を参照）：

    ```python

    class DocsSpider(SiteToMarkdownSpider):
        name = "docs"
        start_urls = ["https://example.com/docs/"]
        allowed_domains = {"example.com"}
        output_dir = "docs_markdown"

    result = DocsSpider().start()
    result.items.to_jsonl("docs.jsonl")
    ```

    - ページごとに `url`/`title`/`markdown` を持つアイテムを 1 つ返します。省略可能な `output_dir` を指定すると、ページごとに Markdown ファイルを 1 つ書き出します。
    - `max_pages` でクロールするページ数を制限できます。`CrawlSpider` を継承しているため、`rules()` を上書きすれば、どのリンクをたどるかを自由に制御できます。

    - 13 個のツールを 2 つのモードに分けました。単発ツール（`fetch`、`bulk_fetch`、`stealthy_fetch`、`bulk_stealthy_fetch`）は毎回専用のブラウザを起動し、実際の既定値を表示します。セッションツールは、一度開いたセッションを使って動作します。
    - 新しい `session_fetch` ツールは、ブラウザセッションを通じてページを取得します。`open_session` はブラウザ単位の設定だけを持ち、セッションに実際に適用された設定を AI エージェントに返すようになりました。
    - `get` ツールを `make_request` に改名し、すべての HTTP メソッドに対応しました。
    - 新しい `open_request_session` と `session_make_request` ツールにより、AI が永続 HTTP セッションを使えます。リクエスト間で Cookie とブラウザのフィンガープリントを保持します。

    - ネットワークからの接続を受け付けるには、`--host 0.0.0.0` を渡します。

### 🐛 バグ修正 {#v0.4.15-bug-fixes}


### ドキュメント {#v0.4.15-docs}

- **Web サイトのセクションを整理しました**。新しい「AI と使う」セクションに、MCP サーバー、新しい [Agent Skill](ai/agent-skill.md) ページ、[RAG システムの構築](ai/building-rag-systems.md)ガイドをまとめました。BeautifulSoup からの移行ガイドは「連携と移行」に移し、Scrapy 連携の隣に置きました。
- **[変更履歴](changelog.md)をリポジトリに追加しました**。これまでのすべてのリリースノートを含みます。


**`uv` でのインストールを修正するための、小さなメンテナンスリリースです 🔧**

### 🐛 バグ修正 {#v0.4.14-bug-fixes}

- **`uv` が既定で v0.4.13 のインストールを拒否し、通知なく古いバージョンに戻る問題を修正しました**。前のリリースは `curl_cffi` のプレリリース版を必要としていましたが、`uv` は明示的に有効にしない限り、プレリリース版を許可しません。


**フィード用 Spider と、より使いやすい MCP サーバーを追加する更新です 🎉**

### 🚀 新機能と使いやすさの改善 {#v0.4.13-new-stuff-and-quality-of-life-changes}

- **フィード用 Spider テンプレートを追加しました**。`XMLFeedSpider` は XML フィード（RSS、Atom、商品フィードなど）のノードを順に処理し、`CSVFeedSpider` は CSV の行を辞書として順に処理します。どちらも gzip 圧縮されたフィードを自動で展開します（[ドキュメント](spiders/generic-templates.md)を参照）。

  ```python

  class RSSSpider(XMLFeedSpider):
      name = "rss"
      start_urls = ["https://example.com/feed.xml"]

      async def parse_node(self, response, node):
          yield {"title": node.findtext("title"), "link": node.findtext("link")}

  result = RSSSpider().start()
  ```

- **MCP サーバーを MCP SDK v2 に更新し、使い方を改善しました**。AI エージェントにツールの効率的な使い方を教える指示を含めました。各ツールがアノテーションを宣言するため、Claude Code などのクライアントは読み取り専用のツールを自動で承認できます。トークンを節約するため、ツールの説明も短くしました。また、サーバーのバージョンとロゴを MCP クライアントに伝えます（[ドキュメント](ai/mcp-server.md)を参照）。

### 🐛 バグ修正 {#v0.4.13-bug-fixes}


### プロジェクト {#v0.4.13-project}



**Spider がクロール先の Web サイトに合わせて、より適切に動作できるようにするリリースです**

### 🚀 新機能と使いやすさの改善 {#v0.4.12-new-stuff-and-quality-of-life-changes}

- **Spider が AutoThrottle で速度を自動調整できるようになりました。** 遅すぎたり、アクセスを拒否されたりする `download_delay` を推測する必要はありません。Spider が各 Web サイトの応答速度を測り、ドメインごとに待機時間を調整します。Web サイトがアクセスを拒否したり、リクエスト数を制限したりすると、待機時間を 2 倍にするか、`Retry-After` ヘッダーで指定された時間だけ待ちます。制限がなくなったら、再び速度を上げます。設定した `download_delay` と robots.txt の `Crawl-delay` は、引き続き待機時間の下限として守られます（[ドキュメント](spiders/advanced.md#autothrottle)を参照）。

    ```python
    class MySpider(Spider):
        name = "adaptive"
        start_urls = ["https://example.com"]
        autothrottle_enabled = True
        autothrottle_start_delay = 2.0
        autothrottle_max_delay = 30.0
        autothrottle_block_backoff = True
    ```

- **結果を CSV と XML に書き出せるようになりました**。従来の JSON/JSONL への書き出しも使えます。アイテムごとにキーが異なっていても、内容を失わずに書き出します。入れ子の値は JSON として書き込みます（[ドキュメント](spiders/getting-started.md)を参照）。

    ```python
    result = MySpider().start()
    result.items.to_csv("products.csv")
    result.items.to_xml("products.xml")
    ```

- **MCP サーバーで認証を必須にできるようになりました**。自分の端末だけで使うのではなく、安全に外部に公開できます。トークンのないリクエストは拒否します。サーバーが応答するホスト名も制限できます（[ドキュメント](ai/mcp-server.md)を参照）。

    ```bash
    ```

- **ブラウザで HTTP 形式の CDP URL を使えるようになりました**。WebSocket 形式だけに限りません。ブラウザサービスが提供する `wss://` エンドポイントに加え、`--remote-debugging-port=9222` で自分で起動した Chrome にも、ブラウザ Fetcher や MCP セッションを接続できます。


### 🐛 バグ修正 {#v0.4.12-bug-fixes}




### パフォーマンス {#v0.4.12-performance}



**初のプラットフォーム別 Spider テンプレート、より速いパーサー、重要な修正を含む更新です 🎉**

### 🚀 新機能と使いやすさの改善 {#v0.4.11-new-stuff-and-quality-of-life-changes}

- **初のプラットフォーム別 Spider テンプレート、`ShopifySpider` を追加しました！** Shopify ストアの JSON API から、すべての商品を抽出できます。Web サイトの HTML を扱う必要はありません。このクラスを継承し、ストアのドメインを設定するだけで使えます（[ドキュメント](spiders/platform-templates.md)を参照）。

  ```python

  class MyStore(ShopifySpider):
      target_website = "example.com"

  result = MyStore().start()
  ```


  ```bash
  ```

### 🤖 使いやすさの改善 {#v0.4.11-quality-of-life-changes}
- **すべてのライブラリの最新版と比較した、新しいベンチマーク結果に更新しました。**
- **貢献ルールを更新しました。**

### 🐛 バグ修正 {#v0.4.11-bug-fixes}



**新しい Scrapy 連携と、コミュニティから寄せられた修正を含む更新です 🎉**

### 🚀 新機能と使いやすさの改善 {#v0.4.10-new-stuff-and-quality-of-life-changes}


    ```python
    import scrapy

    class QuotesSpider(scrapy.Spider):
        name = "quotes"
        start_urls = ["https://quotes.toscrape.com"]

            first_quote = response.find_by_text("The world as we have created it", partial=True)
            for quote in [first_quote, *first_quote.find_similar()]:
                yield {"text": quote.get_all_text(strip=True)}
    ```


### 🐛 バグ修正 {#v0.4.10-bug-fixes}


### ドキュメント {#v0.4.10-docs}



**コミュニティから報告された多くの問題を修正するメンテナンス更新です 🛠️**

### 🚀 新機能と使いやすさの改善 {#v0.4.9-new-stuff-and-quality-of-life-changes}


### 🐛 バグ修正 {#v0.4.9-bug-fixes}


### ドキュメント {#v0.4.9-docs}



**クロールフレームワークをさらに使いやすくする、Spider の大きな更新です 🕷️**

### 🚀 新機能と使いやすさの改善 {#v0.4.8-new-stuff-and-quality-of-life-changes}


    ```python

    extractor = LinkExtractor(allow=r"/posts/", deny_domains=["ads.example.com"])
    ```

- **汎用 Spider テンプレートの `CrawlSpider` と `CrawlRule` を追加しました**。「このパターンに一致するリンクをたどる」といった定型コードを毎回書く必要がなくなります。`rules()` を上書きして `CrawlRule` オブジェクトのリストを返し、それぞれに `LinkExtractor` を組み合わせます（[ドキュメント](spiders/generic-templates.md)を参照）。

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

- **`SitemapSpider` テンプレートを追加しました**。サイトマップや `robots.txt` の URL から直接クロールを開始できます。gzip 圧縮のサイトマップに対応し、多くの制御オプションを備えています。上の **CrawlSpider** の例と同じように、クロールルールで URL の処理先を決めます（[ドキュメント](spiders/generic-templates.md)を参照）。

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

- **適応型の要素再検索で、すべてのメソッドの類似度のしきい値を既定で 40% にしました**。以前の既定値は `0` でした。これにより、適応型機能がより適切に動作します。しきい値を超える要素がない場合は、見つかった最高スコアを警告で伝えるため、必要に応じて `percentage` を意図的に下げられます。


### 🐛 バグ修正 {#v0.4.8-bug-fixes}

- **`Fetcher.configure(...)` が個別のリクエスト呼び出しに適用されない問題を修正しました**。`AsyncFetcher` にも同じ修正を適用しました。
- **適応型スクレイピングエンジンが、類似度の低い一致を通知しない問題を修正しました。** 上のしきい値変更と合わせて、要素の再検索が失敗した場合は、誤解を招く「最も近そうな」要素を返す代わりに警告を出します。

### ドキュメント {#v0.4.8-docs}

- **ドキュメント全体の古いコード例を更新しました**。現在のバージョンに合わせています。
- **ドキュメントサイトでコードをコピーして貼り付けやすくしました**。Agent Skill も整理し、呼び出すたびに使うトークンを減らしました。


**AI エージェントがページを見られるようにする更新です 📸**

### 🚀 新機能と使いやすさの改善 {#v0.4.7-new-stuff-and-quality-of-life-changes}


### 🐛 バグ修正 {#v0.4.7-bug-fixes}


### 翻訳 {#v0.4.7-translations}



**ブラウザのステルス機能、プライバシー、開発のしやすさを改善する更新です 🔒**

### 🚀 新機能と使いやすさの改善 {#v0.4.6-new-stuff-and-quality-of-life-changes}

- **ブラウザ Fetcher に広告ブロックを組み込みました**。`block_ads=True` を渡すと、約 3,500 個の既知の広告・トラッキングドメインへのリクエストをルートのインターセプト段階で止めます。DNS 問い合わせも TCP 接続も行わず、すぐに中止します。`blocked_domains` と組み合わせて、独自のリストも使えます。MCP サーバーと CLI の `--ai-targeted` モードでは自動で有効になり、トークンを節約し、ページの読み込みを速くします。

    ```python
    page = StealthyFetcher.fetch('https://example.com', block_ads=True)
    ```

- **DNS-over-HTTPS に対応しました**。プロキシ使用時の DNS 漏えいを防ぎます。`dns_over_https=True` を渡すと、Cloudflare の DoH を使って DNS 問い合わせを送ります。HTTP 通信がプロキシを通っていても、DNS の名前解決から実際の場所が漏れる問題を防げます。

    ```python
    page = StealthyFetcher.fetch('https://example.com', proxy='http://proxy:8080', dns_over_https=True)
    ```


    ```python
    def capture_websockets(page):
        page.on("websocket", lambda ws: print(f"WS: {ws.url}"))

    page = DynamicFetcher.fetch('https://example.com', page_setup=capture_websockets)
    ```

- **CLI オプション `--block-ads` と `--dns-over-https` を追加しました**。`fetch` と `stealthy-fetch` の両方のコマンドで使えます。

### 🐛 バグ修正 {#v0.4.6-bug-fixes}

- **シェルの関数シグネチャに不足していたパラメーターを追加しました**。対話型シェルの関数シグネチャには、`blocked_domains`、`block_ads`、`retries`、`retry_delay`、`capture_xhr`、`executable_path`、`dns_over_https` が含まれていませんでした。


**Spider 開発者に便利な大きな新機能と、いくつかの重要な修正を含む更新です 🎉**

### 🚀 新機能と使いやすさの改善 {#v0.4.5-new-stuff-and-quality-of-life-changes}

- **Spider の開発モード**：以前は Spider の `parse()` 処理を調整するたびに、対象サーバーに再アクセスする必要がありました。遅いうえに不要な通信が増え、セレクターを調整している間にリクエスト数を制限されることもありました。新しい開発モードでは、最初の実行時にすべてのレスポンスをディスクにキャッシュし、以降はディスクから再利用します。コールバックを何度調整して実行しても、ネットワークリクエストは発生しません。クラス属性を 1 つ設定するだけで有効にできます：

    ```python
    class MySpider(Spider):
        name = "my_spider"
        start_urls = ["https://example.com"]
        development_mode = True

        async def parse(self, response):
            yield {"title": response.css("title::text").get("")}
    ```


- **リダイレクトの既定の動作をより安全にしました**。すべての HTTP Fetcher、MCP サーバー、シェルで、`follow_redirects` の既定値は `"safe"` になりました。リダイレクトは引き続きたどりますが、内部・プライベート IP（ループバック、プライベートネットワーク、リンクローカル）への移動は拒否します。これにより、ユーザーが指定した URL をスクレイピングするときに SSRF を防げます。以前の動作に戻すには `follow_redirects="all"` を渡します。リダイレクトを完全に無効にするには `False` を渡します。

### 🐛 バグ修正 {#v0.4.5-bug-fixes}



**Spider の重要な改善とバグ修正を含む更新です 🎉**

### 🚀 新機能と使いやすさの改善 {#v0.4.4-new-stuff-and-quality-of-life-changes}
- **robots.txt のキャッシュを事前に準備する機能を追加しました**。クロールループが始まる前に、start_urls のすべてのドメインの robots.txt を取得して解析します。各ドメインへの最初のリクエストで待つ必要がなくなります。
- **統計値 `robots_disallowed_count` を追加しました**。`CrawlStats` で、クロール中に robots.txt のルールでブロックされたリクエスト数を記録します。

Web サイトの説明は[こちら](spiders/getting-started.md#robotstxt-compliance)を参照してください。

### 🐛 バグ修正 {#v0.4.4-bug-fixes}
- **静的 Fetcher で不足していた型のアサーションを追加しました**。`curl_cffi` が `None` を `session.request()` から返す場合があり、後続の処理でエラーになっていました。

### その他 {#v0.4.4-other}
- 依存関係を更新しました。最新のフィンガープリントなどを利用できます。
- robots.txt の解析用に、`protego` をオプション依存関係グループ `fetchers` に追加しました。


**多くの重要な変更を含む更新です 🎉**

### 🚀 新機能と使いやすさの改善 {#v0.4.3-new-stuff-and-quality-of-life-changes}
- **新しい MCP ツールを追加しました**。既存のブラウザセッションをすべて一覧表示します。新しいツール群と組み合わせて使います。
- **新しいサニタイザーを追加しました**。隠れた内容や見えない内容を取り除き、一般的なプロンプトインジェクション攻撃から MCP サーバーを守ります。
- **Web スクレイピングコマンドに新しいコマンドラインオプションを追加しました**。`--ai-targeted` を使うと、MCP サーバーと同様に、AI 向けの内容に整え、一般的なプロンプトインジェクション攻撃を防げます。
- MCP サーバーのコードを**整理し直しました**。保守しやすくし、すべてのツールを非同期に統一しました。
- CLI コマンドのコードを**整理し直しました**。保守しやすくし、210 行削減しました。

### 🐛 バグ修正 {#v0.4.3-bug-fixes}
- `get_all` を `getall` に置き換え、`Texthandler` を Selector クラスに合わせました。

### カバレッジとテストの改善 {#v0.4.3-coverage-tests-improvement}

### Agent Skill の改善 {#v0.4.3-agent-skill-improvement}
- Skill がコマンドラインでスクレイピングするときは、`--ai-targeted` オプションを必ず使うようにしました。

### ドキュメントの改善 {#v0.4.3-docs-improvement}
- 中国語と日本語の README で、CJK 文字とラテン文字の間の空白を修正しました。
- 以前の Web サイトのデザインから残っていたリンク切れを修正しました。


**重要な変更を含むメンテナンス更新です**

#### バグ修正 {#v0.4.2-bug-fixes}
- すべてのブラウザで、追加の起動フラグを結合する処理の問題を修正しました。@rostchri に感謝します。

#### その他 {#v0.4.2-other}
- Claude Code / OpenClaw などの AI エージェントツール向けに Agent Skill を追加しました。
- Agent Skill を Clawhub に追加しました。
- すべてのブラウザと Playwright を最新バージョンに更新しました。
- メインの README ファイルにフランス語の翻訳を追加しました。


**多くの重要な変更を含む更新です**

### 🚀 新機能と使いやすさの改善 {#v0.4.1-new-stuff-and-quality-of-life-changes}
- Cloudflare のチャレンジ処理の**速度と効率を改善しました**。速度はほぼ以前の倍になりました。
- サイト本体に移動する前に Cloudflare のページを二度表示するサイトにも対応するよう、**Cloudflare のチャレンジ処理を改善しました**。
- 注入していた JS ファイルを削除し、**ステルスブラウザのステルス性と速度を改善しました**。
- VS Code Copilot などの厳密なツールでも使えるよう、**MCP スキーマの互換性をさらに改善しました**（#150 を解決）。
- `main_content_only` が有効なときに不要な HTML タグを削除することで、**MCP サーバーのトークン使用量を大幅に減らしました**。
- PyPI ページを修正し、MCP サーバーレジストリへの登録に必要なファイルを追加しました。
- コマンドラインの代わりにコードからブラウザの依存関係をインストールする例を追加し、自動化しやすくしました。




### 🕷️ Spider フレームワーク {#v0.4-spider-framework}

`anyio` を基にした新しい非同期クローリングフレームワークです。大規模なスクレイピングを整理して実行できます。

```python

class MySpider(Spider):
  name = "demo"
  start_urls = ["https://example.com/"]

  async def parse(self, response: Response):
      for item in response.css('.product'):
          yield {"title": item.css('h2::text').get()}

MySpider().start()
```

-  **Scrapy に似た Spider API**：`start_urls`、非同期の `parse` コールバック、`Request`/`Response` オブジェクト、優先度付きキューを使って Spider を定義できます。
- **並行クローリング**：同時実行数の上限、ドメインごとの速度制限、ダウンロード間隔を設定できます。
- **複数セッションへの対応**：同じ Spider で、HTTP リクエストとステルス対応のヘッドレスブラウザを共通のインターフェースから使えます。ID でリクエストを各セッションに振り分け、必要になった時点でセッションを初期化することもできます。
- **一時停止と再開**：チェックポイントにクロールの進み具合を保存します。Ctrl+C で安全に終了し、次の起動時に続きから再開できます。
- **ストリーミングモード**：`async for item in spider.stream()` で、取得したデータをその都度受け取れます。リアルタイムの統計もあり、UI、データ処理パイプライン、長時間のクロールに適しています。
- **ブロックされたリクエストの検出**：ブロックされたリクエストを自動で検出し、再試行します。処理はカスタマイズできます。
- **組み込みのエクスポート**：フックと独自のパイプラインで結果を出力できます。組み込みの JSON/JSONL 出力には、それぞれ `result.items.to_json()` / `result.items.to_jsonl()` を使えます。
- **ライフサイクルフック**：`on_start()`、`on_close()`、`on_error()`、`on_scraped_item()` などのフックで、クロールの開始から終了まで制御できます。
- **詳しいクロール統計**：リクエスト、レスポンス、バイト数、ステータスコード、プロキシ、ドメインやセッションごとの内訳、ログレベルごとの件数などを記録します。
- **uvloop 対応**：`use_uvloop=True` を `spider.start()` に渡すと、uvloop が利用可能な場合に非同期処理が速くなります。

Web サイトに詳しい説明の節を追加しました。[こちら](spiders/architecture.md)を参照してください。

### 🔄 プロキシの切り替え {#v0.4-proxy-rotation}

* スレッドセーフなプロキシ切り替えを行う `ProxyRotator` クラスを追加しました。すべての Fetcher とセッションで使えます。

  ```python
  rotator = ProxyRotator(["http://proxy1:8080", "http://proxy2:8080"])
  Fetcher.get(url, proxy_rotator=rotator)
  ```

* **独自の切り替え方法**：プロキシを切り替える処理を自分で定義できます。
* **リクエストごとのプロキシ指定**：`proxy=` を個別の `get()`/`post()`/`fetch()` 呼び出しに渡すと、そのリクエストだけセッションのプロキシ設定を上書きできます。

### 🌐 ブラウザ用 Fetcher の改善 {#v0.4-browser-fetcher-improvements}

* **ドメインのブロック**：新しい `blocked_domains` 引数を `DynamicFetcher`/`StealthyFetcher` に追加しました。指定したドメインへのリクエストをブロックします（サブドメインも自動で対象になります）。
* **自動再試行**：ブラウザ用 Fetcher は、失敗時に再試行するようになりました。`retries`（既定値：3）と `retry_delay`（既定値：1s）で設定でき、プロキシ関連のエラーも検出します。
* **レスポンスのメタデータ**：`Response.meta` 辞書に使用したプロキシを自動で保存し、リクエストのメタデータもまとめます。
* **Response.follow()**：Referer を自動で引き継ぐ次の `Request` オブジェクトを作成します。Spider システム向けの機能です。
* **自動再生の停止**：ブラウザセッションでコンテンツの自動再生をブロックし、以前発生していた問題を防ぎます。
* **速度**：ブラウザの起動フラグを調整し、ステルス性と速度を改善しました。

### 🔧 バグ修正と改善 {#v0.4-bug-fixes-improvements}
- **パーサーの最適化**：繰り返し行う操作を最適化し、性能を改善しました。
- **ページのエラー**：ページでエラーが発生したときにブラウザが閉じない問題を修正しました。
- **空の本文**：本文が空のレスポンスに対応しました。
- **Playwright のイベントループ**：CDP 接続に失敗したときに Playwright のイベントループが閉じない問題を解決しました。
- **型の安全性**：mypy のエラーをすべて修正し、型が付いていなかった関数本体に型ヒントを追加しました。CI ワークフローに mypy と pyright を追加しました。

### ⚠️ 互換性に影響する変更 {#v0.4-breaking-changes}

* **`css_first`/`xpath_first` の削除**：代わりに `css('.selector').first`、`css('.selector')[0]`、または `css('.selector').get()` を使ってください。
* **すべての選択操作が `Selectors` を返します**：`css('::text')`、`xpath('//text()')`、`css('::attr(href)')`、`xpath('//@href')` は、`Selectors` を返すようになりました。テキストノードは `Selector` オブジェクトに包まれ、`tag="#text"` を持ちます。以前の `TextHandlers` は返しません。これにより、選択メソッド全体で API と型ヒントが一貫します。
* **`Response.body` は常に `bytes` です**：以前は `str` または `bytes` でしたが、今後は常に `bytes` を返します。
* **`get()`/`getall()` の動作**：`Selector` では、`get()` が `TextHandler`（シリアライズした HTML またはテキスト値）を返し、`getall()` が `TextHandlers` を返します。別名は `extract_first = get`、`extract = getall` です。古い `get_all()` は `Selectors` から削除しました。
* **`Selectors.first`/`.last`**：安全に要素へアクセスでき、`Selector | None` を返します。`IndexError` は発生しません。
* **内部定数の名前変更**：`DEFAULT_FLAGS` → `DEFAULT_ARGS`、`DEFAULT_STEALTH_FLAGS` → `STEALTH_ARGS`、`HARMFUL_DEFAULT_ARGS` → `HARMFUL_ARGS`、`DEFAULT_DISABLED_RESOURCES` → `EXTRA_RESOURCES`。

### 🔨 その他の変更 {#v0.4-other-changes}

* **依存関係の変更**：`tldextract` を `tld` に置き換えました。内部の `_html_utils.py` を削除して `w3lib.html.replace_entities` を使うようにし、`typing_extensions` を必須の依存関係に追加しました。
* **ドキュメントの全面更新**：MkDocs から Zensical に完全移行し、Spider のドキュメントを追加しました。既存の全ページを更新し、新しい API リファレンスも追加しました。


**v0.3.13 で一部のデバイスに発生した問題を修正する、小さなメンテナンス更新です**

- browserforge を最新バージョンに固定しました。すでに古い browserforge が入っている環境で、古いヘッダーモデルが使われる問題を解決します。


**多くの部分を改善した大きな更新です。必要な対応として、互換性に影響する変更も多く含まれています。更新前に以下を読んでください**


* 以前は `DynamicFetcher` とそのセッションクラスのステルスモードで patchright を使っていました。今回はそれらのステルスモードを削除し、`StealthyFetcher` とそのセッションクラスで patchright を使うようにしました。以下で説明するとおり、多くの改善を加え、patchright を基に全体のステルス性も高めています。

**これにより、`StealthyFetcher` とそのセッションクラスは以前より 101% 速くなり、メモリとディスク容量の使用量が減り、コードも約 400 行短くなりました。何より、Camoufox を使っていたときより安定しています。**


### 互換性に影響する変更 {#v0.3.13-breaking-changes}
1. `stealth` 引数を `DynamicFetcher` とそのセッションクラスから削除し、`hide_canvas` 引数を `StealthyFetcher` とそのセッションクラスへ移しました。
2.  `disable_webgl` 引数を `DynamicFetcher` から `StealthyFetcher` クラスへ移し、`allow_webgl` に名前を変えました。すべてのセッションクラスでも同じ変更を行っています。
3. `StealthyFetcher` は基本的に `DynamicFetcher` の新しいステルス版になりました。そのため、`block_images`、`humanize`、`addons`、`os_randomize`、`disable_ads`、`geoip` を削除しました。Chromium でこれらを再現しようとしましたが、それぞれに問題がありました。v0.4 までの今後のリリースで変わる可能性があります。

続いて良い知らせです。多くの改善と修正を行いました :)

### 改善 {#v0.3.13-improvements}
- すでに説明したように、`StealthyFetcher` とそのセッションクラスは以前より 101% 速くなりました。さらに、`DynamicFetcher` とそのセッションクラスも 20% 速くなりました。
- Cloudflare のチャレンジを処理するアルゴリズムを改善し、より多くの状況に、より速く対応できるようにしました。今回のリファクタリングで、CAPTCHA の処理も以前の倍の速度になります。
- すべての Fetcher のメモリ使用量を減らしました。
- MCP サーバーのトークン使用量が減り、費用を節約できます！
- Docker イメージが 60% 小さくなりました。
- ドキュメントサイト全体を新しい機能に合わせて更新しました。説明を明確にし、多くの節を短くして、例を追加しました。足りなかった引数の説明や API リファレンスの図なども追加し、ほかにも多くの改善を行っています。サイトの読み込みは 130% 速くなり、通信量も減り、SEO も改善しました。

### バグ修正 {#v0.3.13-fixes}
- Web スクレイピングシェルのショートカットに、以前足りなかった引数を追加し、より正確にしました。
- URL が localhost や IP アドレスでも `google_search` が Google の Referer を作っていた問題を修正しました。


### 変更内容 {#v0.3.12-what-s-changed}
- `DynamicSession`/`AsyncDynamicSession` に `timezone_id` 引数を追加しました。使用するプロキシや VPN に合わせてブラウザのタイムゾーンを設定できます。これにより、タイムゾーンの違いからプロキシの使用を検出されるのを防げます。
- レスポンスを JSON に自動変換する処理を改善しました。
- Fetcher のセッションクラスにある内部関数 `__create__` を `start` に変更しました。`with` の外でもセッションを使いやすくなります。
- `curl_cffi` などの依存関係を最新バージョンに更新しました。


### 変更内容 {#v0.3.11-what-s-changed}
- メディアを再生しているサイトなど、安定しないサイトで `network_idle` を使う場合のタイムアウト処理を改善しました。
- Web スクレイピングシェルの `stealthy_fetch` ショートカットの自動補完を修正しました。


**多くの重要な変更と、互換性に影響する可能性がある変更を含むメンテナンス更新です**

- すべてのブラウザ用 Fetcher で、リクエスト単位の設定がセッション単位の設定を上書きする処理の問題を**解決しました**。v0.3 から存在していた問題です。
- Web スクレイピング用の対話型シェルで、ショートカットの関数シグネチャを**修正しました**。シェルで正確に自動補完されるようになりました。この問題も v0.3 から存在していました。
- Maxmind データベースを**更新しました**。`geoip` 引数の動作が `StealthyFetcher` とそのセッションクラスで改善します。
- 使用するすべてのブラウザを最新バージョンに**更新しました**。
- **互換性に影響する変更**：すべての Fetcher を大きくリファクタリングしました。以下の変更により、既存のコードが動かなくなる可能性があります。
    2. すべての Fetcher とそのセッションクラスで引数の検証が大幅に速くなり、全体の速度も向上します。
    3. この改善のため、すべての Fetcher で位置引数として渡せるのは `url` だけになりました。残りはキーワード引数にしてください。たとえば `Fetcher.get('https://google.com', stealthy_headers=True)` と書く必要があり、`Fetcher.get('https://google.com', True)` という書き方は使えません。
    4. v0.3 から、ブラウザ用 Fetcher とそのセッションクラスには不便な違いがありました。リクエストごとのパーサー設定を渡す引数が、Fetcher では `custom_config`、セッションクラスでは `selector_config` でした。今回のリファクタリングで、既存のコードを壊さずに `selector_config` に統一しました。今後は `selector_config` が主な引数になり、`custom_config` も互換性のために使えます。自動補完は `selector_config` のみ対応します。
    5. これらの変更のため、Fetcher の関数の型ヒントを動的に生成するようにしました。IDE で正しく自動補完されない場合は、新しいバージョンを使っているか確認してください。ほぼすべての有名な IDE とエディターでテストしました。

> すべてのベンチマーク表も更新し、同種のライブラリの最新バージョンと現在の結果を比較しています。


**多くの重要な変更を含む更新です**

### 🚀 新機能と使いやすさの改善 {#v0.3.9-new-stuff-and-quality-of-life-changes}
- `impersonate` 引数にブラウザのリストを渡せるようになりました。`Fetcher` と `FetcherSession` は、リクエストごとにリストからブラウザをランダムに選びます。

```python

with FetcherSession(impersonate=['chrome', 'firefox', 'safari']) as s:
```

- `clean` メソッドに引数を追加しました。このメソッドは `TextHandler` にあり、現在のテキストから HTML エンティティを簡単に削除できます。
- ドキュメントを大幅に改善し、多くの部分をより正確に説明しました。メインの `README.md` の自動翻訳も追加しました。

### 🐛 バグ修正 {#v0.3.9-bug-fixes}
- ブラウザ用 Fetcher からレスポンスを取得する処理の大きな問題を修正しました。内容の種類を判定し、HTML の場合に限り、`response.body` にブラウザで描画した内容を入れます。それ以外は、最後のリクエストの元の内容を返します。これにより、バイナリファイルやテキストファイルを HTML タグに包まれずにダウンロードでき、Web サイトの取得では必要な描画済みの内容も得られます。

### 🔨 その他 {#v0.3.9-misc}
- 貢献ガイドを更新し、分かりやすくしました。
- コード品質ツールの実行を必須にする新しいワークフローを追加しました（pre-commit フックと同じツールです）。


**多くの重要な変更を含む更新です**

### 🚀 新機能と使いやすさの改善 {#v0.3.8-new-stuff-and-quality-of-life-changes}
- すべてのブラウザ用 Fetcher で、リクエストの読み込みが終わらないサイトに `network_idle` を使っても、コードがクラッシュしなくなりました。
- ブラウザ用 Fetcher でページ内容を取得・確認する処理を変え、Windows でも Linux/MacOS と同じように安定するようにしました（この動作の違いは、Windows での Playwright の実装が異なるためです）。
- 検証処理全体をリファクタリングし、すべてのブラウザ用 Fetcher のリクエストが 8-15% 速くなりました。
- 新しい `extra_flags` を `DynamicFetcher` とそのセッションに追加しました。ブラウザの起動時に、既存の Chrome フラグに独自のフラグを追加できます。

### 🐛 バグ修正 {#v0.3.8-bug-fixes}
- `load_dom` のスペルミスを DynamicSession の async_fetch 内で修正しました。
- Cloudflare のチャレンジ処理で、解決後も消えない埋め込み CAPTCHA を待ち続ける問題を修正しました。今後は消えるまで 30 秒待ち、その後は消えない種類と判断します（#100 を修正）。

### 🔨 その他 {#v0.3.8-misc}
- Docker イメージを Dockerhub と GitHub のコンテナレジストリに自動で公開するようにし、利用しやすくしました。


**多くの重要な変更を含む更新です**

### 🚀 新機能と使いやすさの改善 {#v0.3.7-new-stuff-and-quality-of-life-changes}
- `solve_cloudflare` の処理を `StealthyFetcher` で作り直し、あらゆる独自実装の Turnstile を解決できるようにしました。
- コード全体をリファクタリングし、Pyright のチェックを通るようにしました。すべての IDE で使い勝手が良くなり、多くのバグも修正されています。
- リクエストの処理を整理し、速くしました（#97 も解決）。
- すべてのブラウザ用セッションクラスに `user_data_dir` を追加しました。以前のセッションのブラウザデータ（Cookie、ストレージなど）を再利用できます。未指定の場合は、以前と同じく、Playwright が実行ごとにランダムなディレクトリを使います。
- 新しい設定項目 `additional_args` を `Dynamic fetcher` とそのセッションクラスに追加しました。Playwright のコンテキストに追加引数を渡せます。以前から `StealthyFetcher` で使えた機能と同じです。
- すべてのブラウザで、最後のナビゲーションレスポンスを取得するルーティング処理を改善しました。以前はブラウザで処理してから渡していましたが、今後はブラウザで処理する前のレスポンスを、そのままパーサーへ渡せます。テキストや JSON のレスポンスで特に役立ちます。

### 🐛 バグ修正 {#v0.3.7-bug-fixes}
- ルーティング処理の変更により、一部の Windows デバイスで不安定なサイトの内容を取得できない問題を解決しました。
- このバージョンのリファクタリングにより、以前は見つけにくかった多くのバグや、一部の IDE の不自然な自動補完も修正しました。
- ドキュメントサイトの多くの問題を修正しました。


### 🚀 新機能 {#v0.3.6-new-stuff}
- `solve_cloudflare` を `StealthyFetcher` とそのセッションクラスで改善し、あらゆる種類の Cloudflare Turnstile/Interstitial チャレンジを解決できるようにしました 🎉
- MCP サーバーで `Streamable HTTP` を使えるようになり、サーバーを簡単に外部へ公開できます。
- Docker 対応を追加しました。リリースごとにイメージを自動でビルドし、Docker Hub に公開します（すべてのブラウザを含みます）。

### 🐛 バグ修正 {#v0.3.6-bug-fixes}
- 一部の状況でパーサーに発生していた文字コードの問題を修正しました（よく見られた `invalid start byte` エラーです）。
- ライブラリの複数の部分を整理し、メモリリークを修正しました。設定によりますが、メモリ使用量が明らかに少なくなります（#92 も解決）。
- コードの多くの部分で型注釈を改善し、IDE を使いやすくしました（#93 も解決）。


**複数の問題を修正する重要なリリースです**

### 🚀 新機能 {#v0.3.5-new-stuff}
- すべてのブラウザ用 Fetcher（`DynamicFetcher`/`StealthyFetcher`/...）とそのセッションクラスで、サイトの取得が 15-20% 速くなりました。
    1. @AbdullahY36 が #87 で処理を改善したことで、ページ管理が大幅に速くなりました。
    2. 全体の検証処理を最適化し、同期取得でのページ作成も改善しました。これらにより速度が大きく向上しています。

- `DynamicFetcher` とそのセッションクラスでは、`rebrowser-playwright` を `PatchRight` に置き換え、ステルスモードを大幅に改善しました。
    1. 以前は `rebrowser-playwright` が、`stealth` と `real_chrome` の両方を有効にすると無効になっていました。組み合わせるとうまく動かなかったためですが、`PatchRight` ではこの問題はありません。
    2. クローズドな Shadow Root も操作できるようになりました。`PatchRight` が自動で対応します。

### 🐛 バグ修正 {#v0.3.5-bug-fixes}
- `re` メソッドを `Selectors` クラスで使ったときのバグを修正しました。
- Web スクレイピングシェルの `uncurl` と `curl2fetcher` が、curl の `--data-raw` フラグを正しく解析しない問題を修正しました。
- Web スクレイピングシェルの `view` コマンドで、サイトの文字コードによって発生するバグを修正しました。
- `mcp` モードと `extract` コマンドに影響する内容変換のバグを修正しました。

### 新しい貢献者 {#v0.3.5-new-contributors}
- @AbdullahY36 が #87 で初めて貢献しました。


**複数の問題を修正する重要なリリースです**

### 🚀 新機能 {#v0.3.4-new-stuff}
- すべての Fetcher のセッションクラスを対話型シェルに追加しました。インポートせずにすぐ使えます。

### 🐛 バグ修正 {#v0.3.4-bug-fixes}
- Windows の Playwright API で、Cloudflare のチャレンジ処理中にページ内容を取得すると起きるバグへの回避策を追加しました。
- 対話型シェルの `view` コマンドの文字コードの問題を修正しました。
- `max_pages` 引数が `AsyncStealthySession` でクラッシュを起こすバグを修正しました。
- 最近の更新により、`html_content` と `prettify` が `Selector` クラスで文字コードによって bytes を返すようになっていた問題を修正しました。どちらも以前と同じく文字列を返します。


- ブラウザ用 Fetcher で既定のタブを閉じる処理を削除しました。この処理がクラッシュを起こしていたためです（Mac では発生せず、Windows と Linux でのみ再現しました）。


v0.3.2 のリリースノート

### 🚀 新機能 {#v0.3.2-new-stuff}

- **セッション内のページごとの設定**：ブラウザ用 Fetcher のセッションクラスで、ページごとに設定を変えられるようになりました。取得時の引数も、セッションの引数と同じように検証します。詳細はドキュメントサイトの[こちら](fetching/stealthy.md#full-list-of-arguments)を参照してください。
    <br>例：

    ```python
    with StealthySession(headless=True, solve_cloudflare=True) as session:
        page = session.fetch('https://nopecha.com/demo/cloudflare', google_search=False)
    ```

- **ブラウザ用 Fetcher の改善**
    - ページの JavaScript の実行完了を待つかどうかを選ぶ設定を追加しました（以前と同じく、既定で有効です）。

        ```python
        with DynamicSession(headless=True, disable_resources=False, network_idle=True) as session:
           page = session.fetch('https://quotes.toscrape.com/', load_dom=False)
        ```

    - `DynamicFetcher` とそのセッションクラスのステルスモードの信頼性が向上しました。
    - `DynamicFetcher` と `StealthyFetcher` のリソース使用量を減らしました（Playwright API の永続コンテキストが開く既定のタブを自動で見つけて閉じます）。
    - ブラウザ用 Fetcher でページを切り替える処理の重要なバグを修正しました。古いページは新しいページに置き換えます（タブを再利用すると、以前の設定が残っている場合があります）。
    - `StealthyFetcher` とそのセッションクラスが少し速くなりました（5%）。

- **`.body` プロパティの改善**：渡された内容を処理せず、そのまま返すようにしました。ファイルのダウンロードや、HTML 以外のリクエストを扱えます。以下は画像をダウンロードする例です。

    ```python

    with open(file='poster.png', mode='wb') as f:
        f.write(page.body)
    ```

### 🐛 バグ修正 {#v0.3.2-bug-fixes}

- **文字コードの問題を解決**：一部のサイトでパーサー、mcp モード、extract コマンドに発生していた複数の文字コードの問題を修正しました（#80 と #81 も解決）。
- **解析速度の向上**：さまざまな変更によりライブラリが速くなり、更新したベンチマークにも結果が表れています。

### 🔨 その他 {#v0.3.2-misc}

- **ベンチマークの更新**：速度の改善を同種のライブラリの最新バージョンと比較するため、性能ベンチマークを更新しました。
- **多くのコードをリファクタリングし、不要なコードをより良い実装に置き換えました**：コードが少なく、明確になり、保守しやすくなりました。
- **YouTube 動画の追加**：MCP のドキュメントに動画を追加しました。
- **新しい Issue テンプレート**：既存のテンプレートを使えないユーザー向けに、簡単なテンプレートを追加しました。
- **CI ワークフローの最適化**：ドキュメントやコード以外のファイルだけが変わった場合は、テストワークフローを実行しません。
- **依存関係の更新**：さまざまな依存関係を最新バージョンに更新しました。
- **コードスタイルの改善**：すべてのファイルに新しい ruff ルールを適用しました。
- **Pre-commit フック**：pre-commit の設定を更新しました。

### 🎯 互換性に影響する変更 {#v0.3.2-breaking-changes}

- `max_pages` 引数を同期版の `StealthySession` から削除し、`DynamicSession` とそろえました（同期版では意味のない設定です）。


2. すべてのブラウザ用 Fetcher とそのセッションクラスに、ページ作成時に実行する JS ファイルを指定する引数を追加しました（#56）。

```python

StealthyFetcher.fetch('https://example.com', init_script="/absolute/path/to/js/script.js")
```


🎉 **大型リリース：アーキテクチャを全面的に刷新**


このリリースには互換性に影響する変更が複数あります。リリースノートをよく確認してください。

### 🚀 主な新機能 {#v0.3-major-new-features}

#### セッションを使うアーキテクチャ {#v0.3-session-based-architecture}
- **新しいセッションクラス**：全面的な書き直しにより、状態を保持するセッションに対応しました。
    - `FetcherSession`：HTTP リクエスト間で状態を保持します。同期コードと非同期コードの両方で使えます。
    - `DynamicSession`/`AsyncDynamicSession`：処理が終わるまでブラウザを開いたまま、自動操作できます。
    - `StealthySession`/`AsyncStealthySession`：処理が終わるまでブラウザを開いたまま、ステルス機能を使えます。
- **非同期のブラウザタブ管理**：新しい `max_pages` 引数でタブのプールを使えます。タブを順に利用して、ブラウザから同時にページを取得します。
- **セッションの同時実行**：互いに独立した複数のセッションを同時に実行できます。

詳しくは、Web サイトの `Fetching` セクションを参照してください。

#### ステルス機能とボット対策への対応を多数追加 {#v0.3-a-lot-of-new-stealth-anti-bot-capabilities}
- **🤖 Cloudflare チャレンジの解決**：`StealthyFetcher` とそのセッションクラスで、[Cloudflare Turnstile チャレンジを自動で解決](fetching/stealthy.md#cloudflare-and-stealth-options)できます。
- **ブラウザのフィンガープリントを再現**：新しくなった [Fetcher](fetching/static.md) クラスで、実際のブラウザの TLS フィンガープリントやバージョンに合ったヘッダーを再現できます。HTTP/3 などにも対応しています。
- **ステルスモードの改善**：`DynamicFetcher` とそのセッションクラスのステルスモードが、より安定して動作するようになりました（別名 `PlayWrightFetcher`）。

#### AI 連携と MCP サーバー {#v0.3-ai-integration-mcp-server}
- **MCP サーバーを内蔵**：Model Context Protocol サーバーを使って、AI による Web スクレイピングを行えます。
- **6 つの強力なツール**：`get`、`bulk_get`、`fetch`、`bulk_fetch`、`stealthy_fetch`、`bulk_stealthy_fetch`
- **内容を効率よく抽出**：Web ページや要素を Markdown や HTML に変換したり、不要な部分を除いたテキストを抽出したりできます。
- **ボット対策の回避**：Cloudflare Turnstile などの保護機能に対応できます。
- **プロキシに対応**：プロキシで匿名性を確保したり、特定の地域からアクセスしたりできます。
- **ブラウザを再現**：TLS フィンガープリントや、ブラウザのバージョンに合った実際のヘッダーなどを再現できます。
- **並行処理**：複数の URL を同時にスクレイピングして、効率を上げられます。
- [そのほかの機能...](ai/mcp-server.md)

#### Web スクレイピング用の新しい対話型シェル {#v0.3-new-interactive-web-scraping-shell}
- **新しいシェル**：`get`、`post`、`put`、`delete`、`fetch`、`stealthy_fetch` など、多くの便利なショートカットを内蔵した独自の IPython シェルです。
- **ページを自動管理**：新しい `page` と `pages` コマンドで、現在のページと、シェルから行ったすべてのリクエストの履歴を自動で保存します。
- **Curl 連携**：`uncurl` と `curl2fetcher` 関数で、ブラウザの DevTools の curl コマンドを `Fetcher` のリクエストに変換できます。
- [そのほかの機能...](cli/interactive-shell.md)

#### プログラミングせずにターミナルからスクレイピング {#v0.3-scrape-from-the-terminal-without-programming}
- **新しい抽出コマンド**：プログラミングせずに、ターミナルでスクレイピングできます。
- **Web ページをダウンロード**し、その内容をファイルに保存します。
- **HTML を読みやすい形式に変換**できます。Markdown に変換する、HTML のまま保存する、ページのテキストだけを抽出する、といった使い方ができます。
- **独自の CSS セレクターに対応**し、ページの特定の部分を抽出できます。
- **HTTP リクエストとブラウザによる取得に対応しています。**
- **細かく設定できます**。独自のヘッダー、Cookie、プロキシなどを指定できます。コードで使えるほぼすべてのオプションを、ターミナルからも使えます。
- [そのほかの機能...](cli/extract-commands.md)

### 🔧 技術的な改善 {#v0.3-technical-improvements}

#### パフォーマンスの改善 {#v0.3-performance-enhancements}
- **Fetcher の速度が 4 倍になりました**。読み間違いではありません！
- **DynamicFetcher が約 60% 高速になりました**。設定、特にステルスモードによって、大きく高速化します。
- **StealthyFetcher が 20–30% 高速になりました**。新しい構造を使い、`Camoufox` の Python インターフェースの代わりに独自の実装を使い始めたためです。
- **主な選択メソッド全体で 50% 以上の高速化**を実現しました（`find_by_text`、`find_similar`、`find_by_regex`、`relocate` など）。🚀
- **CSS/XPath の first メソッドが約 10% 高速になりました**。`css_first` と `xpath_first` は、`css` と `xpath` より速くなりました。
- **内容抽出用の `get_all_text()` メソッドが 40% 高速になりました**。
- **適応型機能で要素を再び見つける処理が 20% 高速になりました**。
- **要素間の移動に使うプロパティを最適化しました**。`next`、`previous`、`below_elements` などが、目に見えて速くなりました。
- **テキストの整形処理が 5 倍高速になりました**。
- **メモリ効率を改善しました**。インポートを最適化し、余分な処理を減らしました。
- **⚡ インポートを高速化しました**。モジュールの読み込みを最適化し、起動時間を短くしました。
- **ベンチマークの改善**：これらの高速化により、ほかのライブラリと比べてもさらに速くなりました。BeautifulSoup の 1775 倍、AutoScraper の 5.1 倍の速度です。[ベンチマーク](benchmarks.md)を参照してください。

#### アーキテクチャ、コード品質、使いやすさ {#v0.3-architecture-code-quality-and-quality-of-life}
- **永続コンテキスト**：すべてのブラウザ Fetcher が、既定で永続コンテキストを使うようになりました。（#64 も解決します）
- **msgspec でブラウザ Fetcher をすばやく検証します**。リクエストの実行前に検証するので、エラーの原因を見つけやすくなりました。
- **Fetcher が返すすべての Cookie** が、その Fetcher で受け付ける形式になりました。取得した Cookie を、すべての Fetcher とセッションクラスに再び渡せます。
- **コードチェックと整形を高速化しました**。`ruff` に移行しています。
- **新しいビルドシステム**：setup.py から pyproject.toml に移行しました。📦
- **GitHub Actions とワークフローを改善し**、開発とテストを進めやすくしました。
- **🎨 型ヒントを改善しました**。現在の Python の標準に沿って全体に型を付け、IDE のサポートと信頼性を高めました。
- **コードを整理しました**。使われないコードを削除し、主要な関数を最適化しました。🧹
- **🚀 後方互換性**：古いコードを引き続き使えるように、ショートカットを追加しました。

### 互換性に影響する変更 {#v0.3-breaking-changes}

#### 必要な Python のバージョン {#v0.3-minimum-python-version}
- **Python 3.10+ が必要です**。Python 3.9 以前のサポートを終了しました。

#### クラスとメソッドの名前 {#v0.3-class-and-method-naming}
名前をより分かりやすく統一し、特に初めて使う人が理解しやすいように変更しました。

- **`Adaptor` → `Selector`**：主要な解析クラスの名前を変更しました（後方互換性のため、引き続き `Adaptor` としてインポートできます）。
- **`Adaptors` → `Selectors`**：コレクションクラスの名前を変更しました（後方互換性のため、引き続き `Adaptors` としてインポートできます）。
- **`auto_match` → `adaptive`**：すべてのメソッドで引数名を変更しました。
- **`adaptor_arguments` → `selector_config`**：設定用の引数名を変更しました。
- **`automatch_domain` → `adaptive_domain`**：ドメイン用の引数名を変更しました。
- **`additional_arguments` → `additional_args`**：引数名を短くしました。
- **⚠️ `text/body` → `content`**：Selector のコンストラクターの引数が、`str` と `bytes` の両方を受け付けるようになりました。
- **`PlayWrightFetcher` → `DynamicFetcher`**：ブラウザを自動操作するクラスの名前を変更しました（後方互換性のため、引き続き `PlayWrightFetcher` としてインポートできます）。
- **DynamicFetcher から NSTBrowser の処理と引数を削除しました**。これらの処理を残す必要がなくなったためです。
- **StealthyFetcher の headless 引数は 'virtual' を受け付けなくなりました**。Camoufox のライブラリは、ブラウザのインストール先とその他の起動オプションを取得するためだけに使っています。

### 🐛 バグ修正 {#v0.3-bug-fixes}

- `get_all_text` が無視するタグ内で、入れ子の子要素を数える処理を修正しました（#61）。
- Python の実行ファイルのパスに空白がある場合のインストールの問題を修正しました（#57）。
- 適応型機能を有効にしたとき、ストレージで再帰処理に伴って起こるスレッドの問題を修正しました。
- `FetcherSession` で Sentinel パターンを使い、引数の優先順位の問題を修正しました。
- `StealthyFetcher` でプロキシの型を扱う処理を修正しました。
- `referer` と `google_search` の引数が競合する問題を修正しました。
- ステルス用スクリプトを非同期で挿入するときの問題を修正しました。



### 変更内容 {#v0.2.99-what-s-changed}
#### 完全なドキュメントを掲載する新しい Web サイト {#v0.2.99-new-full-documentation-website}
- ついにできました 😄 [こちら](index.md)からご覧ください。
#### Fetcher のインポート方法を統一 {#v0.2.99-unified-import-logic-for-fetchers}
#### 互換性に影響する変更：automatch は既定で無効 {#v0.2.99-breaking-change-automatch-is-now-turned-off-by-default}
- Fetcher で automatch を有効にしたり、ほかの解析オプションを設定したりする新しい方法を導入しました。詳しくは[ドキュメント](fetching/choosing.md#parser-configuration-in-all-fetchers)を参照してください。
>  後方互換性のため、以前のインポート方法と処理も使えますが、警告が表示されます。
#### Fetcher に新しいオプションを追加 {#v0.2.99-new-options-added-to-fetchers}
- `StealthyFetcher` と `PlayWrightFetcher` の両方に、取得時の引数 `wait` を追加しました。ページを閉じてレスポンスを返す前に、指定した時間（ミリ秒）だけ待機します。
#### バグ修正 {#v0.2.99-bugs-squashed}
- `async_fetch` でリダイレクトを取得する際のバグを修正しました。`StealthyFetcher` と `PlayWrightFetcher` の両方が対象です。

**_ご支援とご寄付に感謝します！_**



### 変更内容 {#v0.2.98-what-s-changed}
#### メモリ使用量と速度のさまざまな改善 {#v0.2.98-various-memory-usage-and-speed-optimizations}
- すべての選択メソッドのメモリ使用量が以前の約 40% になり、速度も少し上がりました。
- ライブラリのすべてのサブモジュールを必要なときに読み込むようにしました。使うものだけが読み込まれます。たとえば、次のように変わります。
- 前回の更新では、大きなリクエストプールを使う場合のメモリ使用量が以前の約 32% になりました。今回はキャッシュをさらに調整し、使用量をそれよりも減らしました。
- パーサー全体が 2-5% 高速になりました。

**_ご支援とご寄付に感謝します！_**



### 変更内容 {#v0.2.97-what-s-changed}
#### すべての Fetcher でメモリ使用量を削減し、少し高速化 {#v0.2.97-lower-memory-usage-and-small-speed-increase-across-all-fetchers}
- ライブラリ全体でキャッシュサイズに新しい制限を設けました。大量のリクエストや操作を行うとき、メモリ使用量が以前より大きく減ります。
- Fetcher の多くの部分を書き直し、保守しやすくするとともに、少し高速化しました。

#### バグ修正 {#v0.2.97-bugs-fixed}
- `TextHandler` だけをインポートして文字列以外の値を渡すと、空の文字列になるバグを修正しました。現在は `TextHandler` に渡した値を必ず文字列に変換してから、`TextHandler` に変換します。どの値にもこの処理を適用します。名前のとおり、`TextHandler` は文字列を扱うためのものです！（#45）
- AsyncFetcher のほとんどのメソッドで、`retries` 引数が考慮されないバグを修正しました。

#### その他 {#v0.2.97-miscellaneous}
- すべての Fetcher のほとんどの引数について、型ヒントをより明確で正確にしました。

**_ご支援とご寄付に感謝します！_**



### 変更内容 {#v0.2.96-what-s-changed}
2. `TextHandler` のスライスが `TextHandlers` を返すバグを修正し、正しく `TextHandler` を返すようにしました。その型ヒントも修正しました（#41）。



### 変更内容 {#v0.2.95-what-s-changed}
1. `Fetcher` で、`stealthy_headers` 引数が生成したヘッダーが、ユーザーの指定した `Accept` などのヘッダーを上書きするバグを修正しました（#39）。
2. ヘッダーの生成処理を少し改善したので、速度がわずかに上がるはずです。



### 変更内容 {#v0.2.94-what-s-changed}
1. すべての Fetcher に `history` プロパティを追加し、リダイレクトを確認できるようにしました（#32）。
2. `case_sensitive` 引数の処理を、すべての `re`/`re_first` で修正しました。使っていた場合は、コードが返す結果が変わることがあります（期待どおりに動かないと気づいていながら issue を報告しなかったのなら、自業自得かもしれませんね、笑）。
3. 依存関係を更新し、Camoufox エンジン（StealthyFetcher）で `coop` を再び有効にしました。



### 変更内容 {#v0.2.93-what-s-changed}
1. パーサー全体で戻り値の型を統一しました。必ず `Adaptor`、`Adaptors`、`TextHandler`、`TextHandlers`、`None` のいずれかを返します。CSS セレクターの組み合わせなどで結果が混在する場合は、リストを返します。手動の型チェックが減ってコードを書きやすくなり、ライブラリが安定し、いつでもメソッドをつなげて呼び出せます。
2. パーサーの多くの部分、特に `Adaptor` クラスを書き直し、より分かりやすく高速にしました。検索メソッドをはじめ、ほとんどのメソッドとプロパティが 5-40% 高速になりました。中にはさらに大きく改善したものもあり、`find_by_regex` は約 60% 高速になりました！automatch 機能も約 5% 高速になりました。
3. `find_all`/`find` メソッドで、渡したフィルターが OR として扱われる場合と AND として扱われる場合があるバグを修正しました。現在は、返されるすべての要素が、渡したすべてのフィルターを満たす必要があります。
4. 正規表現に関するすべてのメソッドが `TextHandler`/`TextHandlers` を返すようになり、メソッドをつなげて呼び出しやすくなりました。
5. **新しい** `below_elements` プロパティを追加しました。DOM ツリー内で現在の要素より下にあるすべての要素を、`Adaptors` オブジェクトとして返します。
6. HTML ソースを文字列として返していたすべてのメソッドとプロパティが、`TextHandler` を返すようになりました。これにより、正規表現などを簡単に使えます。
7. StealthyFetcher が少し高速になり、ステルス性能も向上しました。**Cloudflare Turnstile** など、iframe 内の CAPTCHA もクリックできるようになりました。
8. ライブラリのほぼ半分で、自動補完と型ヒントを大きく改善しました。特に `Adaptor`、`TextHandler`、`TextHandlers` が対象です。
9. `TextHandler` をスライスしたり、インデックスで参照したり、`split` メソッドを使ったりすると、通常の Python 文字列ではなく、別の `TextHandler` を返すようになりました。ほぼすべての標準的な文字列操作とメソッドが `Texthandler` を返すので、いつでもメソッドや関数をつなげて呼び出せます。
10. 小さなバグや誤記を修正しました。たとえば、Fetcher の async_put が PUT ではなく POST リクエストを送っていました 😶‍🌫️
11. ドキュメントの Web サイトが完成するまでの間に、README を少し改善しました。

バージョン 0.3 までの小さな更新にする予定でしたが、もう少し良くしようと思いました。


### 変更内容 {#v0.2.92-what-s-changed}
- 読み込むページに iframe が多い場合、ブラウザ Fetcher のレスポンスが、より信頼できるデータ元を使うようになりました。
- パーサーの不正確な型ヒントを修正しました。


### 変更内容 {#v0.2.91-what-s-changed}
- 取得を知らせるログが最初のリクエストだけで表示されるバグを修正しました。
- Playwright API はページを開くとき、`goto` に指定した読み込み状態 `["load", "domcontentloaded", "networkidle"]` を満たす最初のレスポンスを返します。そのため、Cloudflare のような待機ページの後で実際のサイトに移動する場合、403 など、最初のステータスコードが返されていました。この更新で、Playwright API を使う `PlaywrightFetcher` と `StealthyFetcher` の両方を修正しました。結果はもう Playwright のこの既定の動作に左右されません。
- `Fetcher` クラスで SOCKS プロキシに対応しました。
- `wait_selector_state` 引数の型ヒントを修正し、自動補完で正しい値が表示されるようにしました。


### 変更内容 {#v0.2.9-what-s-changed}
##### 新機能 {#v0.2.9-new-features}

```python
>> page = await StealthyFetcher().async_fetch('https://www.browserscan.net/bot-detection')  # the async version of fetch
>> page.status == 200
True
```

2. `StealthyFetcher` クラスの取得メソッドに、`geoip` 引数を追加しました。有効にすると、IP アドレスに対応する経度、緯度、タイムゾーン、国、ロケールを自動で使い、WebRTC の IP アドレスを偽装します。対象地域での言語の使用割合に基づいて、ブラウザの言語も選んで偽装します。
3. `retries` 引数を `Fetcher`/`AsyncFetcher` クラスに追加しました。`httpx` で行う各リクエストの再試行回数を設定できます。
4. `url_join` メソッドを `Adaptor` と Fetcher に追加しました。相対 URL を現在の URL と結合し、完全な絶対 URL を生成します！
5. `keep_cdata` メソッドを `Adaptor` と Fetcher に追加しました。必要に応じて、パーサーが CDATA を削除しないようにできます。
6. `Adaptor`/`Response` の `body` メソッドが、可能な場合は生の HTML レスポンスを返すようになりました。ライブラリ内では加工しません。
7. `Response` クラスにログ出力を追加しました。Fetcher を使うと、受け取ったレスポンスの情報がログに表示されます。
例：

   ```python
   >> Fetcher.get('https://books.toscrape.com/index.html')
   [2024-12-16 13:33:36] INFO: Fetched (200) <GET https://books.toscrape.com/index.html> (referer: https://www.google.com/search?q=toscrape)
   >>
   ```

8. `TextHandler` で `.replace()` などの標準的な文字列メソッドを使うと、別の `TextHandler` を返すようになりました。以前は通常の文字列を返していました。
9. ライブラリ全体を大きく高速化し、Fetcher クラス全体のステルス性能も改善しました。
11. 多くのコードを書き直し、適切な場所にキャッシュを使うことで、大量のリクエストをまとめて行う場合の速度が大きく上がりました。

##### 互換性に影響する変更 {#v0.2.9-breaking-changes}
- Python 3.8 のサポートを終了しました。（主な理由は Playwright がサポートを終了したためですが、もともと問題の多いバージョンでした。）
- ライブラリ全体から `debug` 引数を削除しました。デバッグを有効にするには、ライブラリをインポートした後で次を実行してください。

   ```python
   >>> import logging
   ```

##### バグ修正 {#v0.2.9-bugs-squashed}
1. WebGL を既定で有効にしました。多くの保護機能が、WebGL が有効かどうかを確認するようになったためです。
2. ドキュメントと README の誤りや誤記を修正しました。

##### 使いやすさの改善 {#v0.2.9-quality-of-life-changes}
2. テストフォルダーの構成を整理し、新機能のテストを追加しました。すべてのテストを分かりやすく書き直し、カバレッジを上げるためにテストを増やしました。
3. コードの大部分を書き直し、分かりやすく保守しやすくしました。

> これらはすべて 0.3 で追加する予定でしたが、次のバージョンまで時間がかかるため、先に追加することにしました。次は詳細なドキュメントの Web サイトを完成させ、その後でバージョン 0.3 に取り組みます。


### 変更内容 {#v0.2.8-what-s-changed}
- 小さな更新です。コードを使いやすくするために必要な変更を加え、メインの README の誤記を修正しました（#20）。


### 変更内容 {#v0.2.7-what-s-changed}
##### 新機能 {#v0.2.7-new-features}
- `wait_selector` 引数を `StealthyFetcher` と `PlayWrightFetcher` で使う場合、その後に JavaScript が完全に読み込まれて実行されるまで、通常と同じように再び待つようになりました。`network_idle` も使っていれば、それらを待った後で、ネットワークがアイドル状態になるまで再び待ちます。すべての状態をすでに満たしている場合は、もちろん待ちません。
- `StealthyFetcher` で `disable_ads` 引数を使い、広告を許可するかブロックするかを選べるようになりました。既定では有効で、`ublock origin` アドオンをインストールします。
- `PlayWrightFetcher` のロケールを `locale` 引数で設定できるようになりました。既定値は引き続き `en-US` です。
- `Fetcher` の基本的なリクエストで、`http://username:password@localhost:8030` 形式のプロキシを使えるようになりました。
- `PlayWrightFetcher` のステルスモードを少し改善しました。

##### バグ修正と改善 {#v0.2.7-bugs-squashed-improvements}
1. `PlayWrightFetcher` クラスでプロキシを有効にできるかどうかが、`stealth` モードの有効・無効に左右されなくなりました（ご指摘いただいた [@AbdullahY36](https://github.com/AbdullahY36) に感謝します）。


### 変更内容 {#v0.2.6-what-s-changed}
##### 新機能 {#v0.2.6-new-features}
- 実際のブラウザ向けに生成するヘッダーのバージョンを上げました。

##### バグ修正 {#v0.2.6-bugs-squashed}
2. `hide_canvas` 引数を既定で無効にしました。Google の ReCaptcha に検出されるためです。


### 変更内容 {#v0.2.5-what-s-changed}

##### バグ修正 {#v0.2.5-bugs-squashed}
- 'wait_selector' 引数が 1 個を超える要素に一致した場合に起きるエラーを処理するようにしました。`StealthyFetcher` と `PlayWrightFetcher` が対象です。

##### 使いやすさの改善 {#v0.2.5-quality-of-life}
- コードの新しい部分を確認するテストを追加し、テストをスレッドで実行するようにしました。
- Sphinx の apidoc などのツールで正しく表示されるよう、docstring を更新しました。

##### 新しい貢献者 {#v0.2.5-new-contributors}


### 変更内容 {#v0.2.4-what-s-changed}

##### バグ修正 {#v0.2.4-bugs-squashed}
- `network_idle` 引数を使った後でレスポンスのバイト列を取得する際のバグを修正しました。`StealthyFetcher` と `PlayWrightFetcher` の両方が対象です。<br/>このバグで、次のエラーメッセージが出ていました。

    ```
    Response.body: Protocol error (Network.getResponseBody): No resource with given identifier found
    ```



### 変更内容 {#v0.2.3-what-s-changed}

##### バグ修正 {#v0.2.3-bugs-squashed}
- pip でのインストールに関するバグを修正しました。このバグで、PlayWright Fetcher のステルスモードがまったく動作しなくなっていました。


### 変更内容 {#v0.2.2-what-s-changed}
##### 新機能 {#v0.2.2-new-features}
- 作成する `Adaptor` オブジェクトに引数を渡さず、既定値を使いたい場合は、代わりに次のインポートでコードを簡潔にできます。

    ```python
    >> page = Fetcher.get('https://example.com', stealthy_headers=True)
    ```

    それ以外の場合

    ```python
    >> page = Fetcher(auto_match=False).get('https://example.com', stealthy_headers=True)
    ```

##### バグ修正 {#v0.2.2-bugs-squashed}
1. `Response` オブジェクトのバグを修正しました。昨日のパッチ v0.2.1 で入り、一部の入れ子の選択や解析で起きていた問題です。


### 変更内容 {#v0.2.1-what-s-changed}
##### 新機能 {#v0.2.1-new-features}
1. すべての Fetcher が返す `Response` オブジェクトが、`Adaptor` オブジェクトと同じように使えるようになりました。ただし、`status`、`reason`、`cookies`、`headers`、`request_headers` 属性が追加されています。`cookies`、`headers`、`request_headers` は常に `dictionary` 型です。<br/>そのため、次のように書けます。

    ```python
    >> page = Fetcher().get('https://example.com', stealthy_headers=True)
    >> print(page.status)
    200
    >> products = page.css('.product')
    ```

    以前の書き方はこちらです。

    ```python
    >> fetcher = Fetcher().get('https://example.com', stealthy_headers=True)
    >> print(fetcher.status)
    200
    >> page = fetcher.adaptor
    >> products = page.css('.product')
    ```

    ただし、後方互換性のために `.adaptor` プロパティは引き続き使えます。

2. `StealthyFetcher` と `PlayWrightFetcher` の両方で、取得メソッドに `proxy` 引数を渡せるようになりました。文字列か辞書を受け付けます。

##### バグ修正 {#v0.2.1-bugs-squashed}
1. `Fetcher` クラスでヘッダーを渡す際に起きるバグを修正しました。
2. Fetcher クラスが渡す JSON レスポンスを解析する際のバグを修正しました。

##### 使いやすさの改善 {#v0.2.1-quality-of-life-changes}
1. テキストを返す前に HTML コメントを削除しようとしていましたが、一部のケースでエラーが起き、コードも必要以上に複雑になっていました。そのため、lxml の既定の動作に戻しました。**セレクターなど、要素のテキストを使う処理が少し速くなります**。lxml/parsel/scrapy 特有の分かりにくいテキスト分割を避けるため、テキストを返す前に HTML コメントを削除したい場合は、`keep_comments` 引数を既定の True のままにしてください。


### 変更内容 {#v0.2-what-s-changed}
##### 新機能 {#v0.2-new-features}
    - `Fetcher` クラスは、基本的な HTTP リクエストを行います。
    - `StealthyFetcher` クラスは、[ステルス用に修正した Firefox](https://github.com/daijro/camoufox) を使う、完全なステルス機能付きの Fetcher です。
    - `PlayWrightFetcher` クラスは、通常の PlayWright、私が作ったステルスモード付きの PlayWright、CDP 経由の実際のブラウザ、[NSTBrowser](https://app.nstbrowser.io/r/1vO5e5) の [docker browserless](https://hub.docker.com/r/nstbrowser/browserless) で、ブラウザによるリクエストを行えます！
2. 新しい `find_all`/`find` メソッドを追加しました。魔法のように、ページの要素を簡単に探せます！
3. `filter` と `search` メソッドを `Adaptors` クラスに追加しました。複数の `Adaptor` オブジェクトをまとめて操作しやすくなります。
4. 使いやすくするために、`css_first` と `xpath_first` メソッドを追加しました。
5. 新しい `TextHandlers` クラスを追加しました。`TextHandler` オブジェクトをまとめて操作するためのもので、`Adaptors` クラスと同様に使えます。
6. `generate_full_css_selector` と `generate_full_xpath_selector` メソッドを追加しました。

##### バグ修正 {#v0.2-bugs-squashed}
1. `Adaptors` クラスの `re_first` が、内部のすべての `Adaptor` オブジェクトから最初に一致した結果を返すようになりました。以前は誤って、`re_first` の結果をすべての `Adaptor` オブジェクトから返していました。
2. 選択した要素からテキストを返す場合（CSS の `::text` 関数など）、`.css` や `.xpath` などのメソッドで `Adaptor` オブジェクトが返すのは、文字列のリストではなく `TextHandlers` になりました。そのため、`page.css('something::text').re_first(r'regex_pattern').json()` と書けます。以前の `page.css('something::text')[0].re_first(r'regex_pattern').json()` は不要です。
3. `Adaptor`/`Adaptors` の re/re_first の引数を、`TextHandler` と統一しました。`clean_match` と `case_sensitive` 引数を使えます。
4. `auto_match` 引数は `Adaptor` の初期化時に既定で有効になりました。ただし、実際に使うには、要素を選ぶときにも有効にする必要があります。（バグ修正ではなく、設計上の判断です。）

##### 使いやすさの改善 {#v0.2-quality-of-life-changes}
1. `css_selector` と `xpath_selector` を `generate_css_selector` と `generate_xpath_selector` に改名しました。名前を分かりやすくし、コード入力中の自動補完を妨げないようにするためです。
2. 既存コードの多くを `core` サブパッケージに整理し、ほかの設計も見直しました。コードを分かりやすくし、今後の保守を簡単にするためです。
3. テストフォルダーを分かりやすい構成に整理し、新機能のテストを追加しました。GitHub 上で tox 環境をキャッシュするようにして、各コミットの自動テストも高速化しました。


**変更履歴**：

- `keep_comments` 引数が想定どおりに動作しないバグを修正しました。
- テキストを抽出する前に要素から HTML コメントを自動で削除し、Lxml の異なる動作を避けるようにしました。たとえば、次の例です。

    ```python
    >>> page = Adaptor('<span>CONDITION: <!-- -->Excellent</span>', keep_comments=True)
    >>> page.css('span::text')
    ['CONDITION: ', 'Excellent']
    ```

    以前は Lxml の既定の動作によって上の結果になっていましたが、現在は完全なテキスト 'CONDITION: Excellent' を返します。
    parsel\scrapy にも同じ動作があるため、ここで対処したいと考えました。



小さな修正


