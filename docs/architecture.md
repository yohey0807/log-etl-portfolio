# アーキテクチャ

## 概要
CSVのイベントログを取り込み、PostgreSQLへ保存し、Spring Boot APIから取得する。

## 処理の流れ
1. PythonでサンプルCSVを生成
2. PostgreSQLへインポート
3. Spring Boot APIで取得
4. 必要に応じて集計SQLを実行
