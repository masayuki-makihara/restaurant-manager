# Restaurant Manager

小規模な居酒屋向けに、注文受付・在庫確認・売上集計をまとめた個人開発のREST APIです。注文を登録すると商品の残数が減り、売上と粗利益に反映されます。商品別の集計はCSVでダウンロードできます。

**Java 21 / Spring Boot 4.2.1 / Spring MVC / Maven Wrapper**

## 開発の背景

米国で約6年間、飲食店で接客や調理補助を経験しました。少人数で営業する店では、注文を受けながら残り何食を提供できるか把握し、閉店後には売上を集計する必要があります。

そこで、注文を一度入力すれば、営業中の在庫確認と閉店後の集計の両方に使える仕組みを作りました。例えば、焼き鳥30本のうち25本を販売すると、残り5本が在庫アラートに表示され、売上4,500円と粗利益3,150円が記録されます。

> 現在はローカルで動作する試作版です。注文履歴と在庫はメモリ上で管理し、再起動すると初期状態に戻ります。集計範囲は起動後に受け付けた注文です。

## 起動方法

GitとJDK 21を使用します。初回はMavenと依存ライブラリのダウンロードにネットワーク接続が必要です。以下はmacOSでの手順です。

```bash
git clone https://github.com/masayuki-makihara/restaurant-manager.git
cd restaurant-manager
./mvnw clean test
./mvnw spring-boot:run -Dspring-boot.run.main-class=com.makihara.restaurantmanager.RestaurantManagerApplication
```

[メニュー一覧](http://localhost:8080/api/menu)で5商品が表示されれば起動成功です。サーバーは起動したまま、別のターミナルで次の操作を試してください。終了するときは起動したターミナルで Control + C を押します。

## 注文からCSV出力まで試す

起動直後の状態で、焼き鳥を25本注文します。POSTを送るたびに注文処理が実行されます。

```bash
curl -i -X POST http://localhost:8080/api/orders \
  -H 'Content-Type: application/json' \
  -d '{"menuId":1,"quantity":25}'
```

続いて在庫アラートと売上を確認し、実行中のディレクトリにCSVを保存します。

```bash
curl http://localhost:8080/api/inventory/alerts
curl http://localhost:8080/api/sales
curl -fOJ http://localhost:8080/api/sales/csv
```

焼き鳥の残数が5本になり、売上集計は次の値になります。

```json
{
  "orderCount": 1,
  "totalSales": 4500,
  "totalCost": 1350,
  "totalGrossProfit": 3150,
  "costRate": 30.0,
  "grossProfitMargin": 70.0
}
```

ここで焼き鳥をさらに10本注文すると、在庫不足のため **HTTP 409 Conflict** が返ります。売上は4,500円、注文件数は1件のままです。

## API一覧

ベースURLは `http://localhost:8080` です。金額は円、率はパーセントで返します。

| メソッド | パス | 内容 |
|---|---|---|
| GET | `/api/menu` | 商品名・販売単価・在庫・単位 |
| POST | `/api/orders` | 商品番号と数量を指定して注文を登録 |
| GET | `/api/orders` | 注文日時・商品・数量・金額の履歴 |
| GET | `/api/inventory` | 全商品の残数と販売状況 |
| GET | `/api/inventory/alerts` | 残数1〜5の「在庫わずか」と残数0の「売り切れ」 |
| GET | `/api/sales` | 注文件数・売上・原価・粗利益・原価率・粗利益率 |
| GET | `/api/sales/csv` | 商品別集計のCSVダウンロード |

注文時はJSONで `menuId` と `quantity` を送ります。現在の商品番号は、1が焼き鳥、2が唐揚げ、3が生ビール、4が枝豆、5が刺身盛りです。

## 設計とコード構成

コンソール版で作成した商品・注文・集計の処理をクラスに分割し、Spring MVCのコントローラーから利用できるようにしました。

```mermaid
flowchart TD
    A["Postman・ブラウザ・curl"] --> B["Controller層"]
    B --> C["OrderService"]
    C --> D["InventoryService"]
    D --> E["MenuItem の在庫"]
    C --> F["Order の履歴"]
    F --> G["SalesService"]
    G --> H["売上集計 JSON"]
    G --> I["CsvExporter"]
    E --> I
    I --> J["商品別 CSV"]
```

[Javaソース](src/main/java/com/makihara/restaurantmanager/)の主な構成です。

| パッケージ | 役割 |
|---|---|
| `config` | AppConfigで初期設定を管理 |
| `controller` | メニュー・注文・在庫・売上のHTTPリクエストを処理 |
| `model` | MenuItemとOrderで商品と注文を表現 |
| `service` | InventoryService、OrderService、SalesServiceで在庫更新・注文登録・売上集計を担当 |
| `util` | CsvExporterでCSVを生成 |
| `console` | コンソール版の起動と入出力 |

### 実装で工夫した点

- **在庫不足時の処理** — 在庫を超える注文は履歴に追加せず、売上への誤計上を防ぎます。
- **売上集計** — 注文履歴をもとに集計します。売上が0円のときは原価率・粗利益率をともに0.0として返し、ゼロ除算を避けます。
- **CSVの共通化** — コンソール版のファイル保存とWeb版のダウンロードで同じ生成処理を使用します。Web版は日本語の文字化けを抑えるため、BOM付きUTF-8で出力します。

## 動作確認

`./mvnw clean test` でSpring Bootの起動テスト1件が成功しました。以下はPostmanとブラウザで注文・在庫・売上の連携を手動で確認し、NumbersでCSVと照合した結果です。

初期状態から各商品を1回ずつ注文しました。金額の単位は円です。

| 商品 | 販売数量 | 売上 | 粗利益 | 残り在庫 |
|---|---:|---:|---:|---:|
| 焼き鳥 | 25本 | 4,500 | 3,150 | 5本 |
| 唐揚げ | 10皿 | 5,000 | 3,500 | 10皿 |
| 生ビール | 40杯 | 22,000 | 15,400 | 0杯 |
| 枝豆 | 3皿 | 1,050 | 840 | 22皿 |
| 刺身盛り | 12皿 | 11,760 | 7,056 | 3皿 |
| **合計** | **5件の注文** | **44,310** | **29,946** | — |

売上APIの原価合計は14,364円、原価率は約32.42%、粗利益率は約67.58%でした。在庫アラートには焼き鳥・生ビール・刺身盛りの3商品が表示されました。

## 現在の制約と今後の開発

商品と初期在庫はコード内で設定しています。現在の在庫は商品単位で、食材別の在庫や消費期限は管理していません。認証は未実装のため、ローカルでの検証を想定しています。

1. PostgreSQLとSpring Data JPAを導入し、再起動後も注文履歴と在庫を保持する。
2. 在庫不足・売り切れ・売上集計のテストを自動化する。
3. タブレットから注文を登録できる画面と、スタッフの認証機能を追加する。
4. 食材の期限管理や食品ロスの集計、Slackへの在庫通知に対応する。

## 開発者

[Masayuki Makihara](https://github.com/masayuki-makihara)
