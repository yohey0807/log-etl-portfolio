# Log ETL Portfolio（イベントログ管理API）

## 📌 概要

本プロジェクトは、イベントログを管理・分析するためのバックエンドAPIです。
Spring Boot と PostgreSQL を使用し、ログの登録・検索・集計機能を実装しています。

実務を意識した設計として、以下を重視しています。

* Controller / Service / Repository の3層構成
* DTOによる入出力分離
* バリデーション
* 例外ハンドリング
* ページング対応
* テスト（MockMvc）

---

## 🛠 使用技術

* Java 17 / 21
* Spring Boot
* Spring Data JPA
* PostgreSQL
* Maven
* JUnit 5
* MockMvc

---

## 🏗 アーキテクチャ

```
Client
  ↓
Controller（API受付）
  ↓
Service（ビジネスロジック）
  ↓
Repository（DBアクセス）
  ↓
PostgreSQL
```

---

## 📦 機能一覧

### ■ イベントログ管理

* 一覧取得（ページング対応）
* 1件取得
* 新規登録
* 更新
* 削除

### ■ 検索

* level指定検索（INFO / WARN / ERROR）
* 日時範囲検索
* level + 日時範囲の組み合わせ検索

### ■ 集計

* level別件数取得

---

## 🧪 品質面（実装済み）

### ■ バリデーション

* eventTime: 必須
* level: 必須（enum）
* message: 必須・文字数制限あり
* source: 必須・文字数制限あり

### ■ 例外ハンドリング

以下を統一形式で返却

* 400: バリデーションエラー / 不正リクエスト
* 404: データ未存在
* 500: 想定外エラー

#### レスポンス例（404）

```json
{
  "timestamp": "2026-04-05T10:00:00",
  "status": 404,
  "error": "NOT_FOUND",
  "message": "Event not found. id=999"
}
```

#### レスポンス例（400）

```json
{
  "timestamp": "2026-04-05T10:00:00",
  "status": 400,
  "error": "BAD_REQUEST",
  "message": "Validation failed",
  "details": {
    "message": "message is required"
  }
}
```

---

## 🔗 API一覧

### 一覧取得（ページング）

```
GET /api/events?page=0&size=3&sort=eventTime,desc
```

---

### 1件取得

```
GET /api/events/{id}
```

---

### 登録

```
POST /api/events
```

```json
{
  "eventTime": "2026-04-04T19:30:00",
  "level": "INFO",
  "message": "Manual test event",
  "source": "curl"
}
```

---

### 更新

```
PUT /api/events/{id}
```

---

### 削除

```
DELETE /api/events/{id}
```

---

### 条件検索

```
GET /api/events/search?level=ERROR&from=2026-04-01T00:00:00&to=2026-04-03T23:59:59
```

---

### 件数集計

```
GET /api/events/count-by-level
```

---

## 🗄 DB設計

### event_logs テーブル

| カラム名       | 型         | 説明                     |
| ---------- | --------- | ---------------------- |
| id         | BIGINT    | 主キー                    |
| event_time | TIMESTAMP | 発生日時                   |
| level      | VARCHAR   | ログレベル（INFO/WARN/ERROR） |
| message    | TEXT      | メッセージ                  |
| source     | VARCHAR   | 発生元                    |

---

## 🚀 起動方法

### 1. PostgreSQL起動

```
sudo systemctl start postgresql
```

### 2. DB作成

```sql
CREATE DATABASE log_portfolio;
```

### 3. application.yaml設定

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/log_portfolio
    username: postgres
    password: postgres
```

### 4. アプリ起動

```
mvn spring-boot:run
```

---

## 🧪 テスト

### 実施内容

* 一覧取得
* 1件取得
* 登録
* 削除
* バリデーションエラー
* 404エラー

### 実行

```
mvn test
```

---

## 💡 設計ポイント

* DTOによりAPI入出力と内部モデルを分離
* enumを使用して型安全性を確保
* 例外ハンドリングを共通化し、レスポンス形式を統一
* ページング対応により大量データを考慮
* MockMvcでAPIテストを実施

---

## 🔧 今後の改善予定

* Swagger / OpenAPI対応
* Docker対応
* CSVインポート機能（ETL）
* 検索APIのページング対応
* ER図・構成図の追加

---

## 👤 作成者

ozaki yohei

feature work
