# API仕様

## GET /api/events
イベントログを全件取得する。

### レスポンス例
```json
[
  {
    "id": 1,
    "eventTime": "2026-04-01T10:00:00",
    "userId": "user001",
    "eventType": "click",
    "page": "/home",
    "durationSec": 12
  }
]

---

#### sql/schema.sql
最初のテーブル定義を書きます。

```sql
CREATE TABLE event_logs (
    id SERIAL PRIMARY KEY,
    event_time TIMESTAMP NOT NULL,
    user_id VARCHAR(50) NOT NULL,
    event_type VARCHAR(50) NOT NULL,
    page VARCHAR(255),
    duration_sec INTEGER
);
