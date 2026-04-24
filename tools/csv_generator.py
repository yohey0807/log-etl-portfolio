import csv
from datetime import datetime, timedelta
import random

rows = []
base_time = datetime(2026, 4, 1, 9, 0, 0)

event_types = ["view", "click", "login", "logout", "purchase"]
pages = ["/home", "/products", "/cart", "/checkout", "/mypage"]

for i in range(100):
    rows.append([
        (base_time + timedelta(seconds=i * 30)).strftime("%Y-%m-%d %H:%M:%S"),
        f"user{random.randint(1, 20):03}",
        random.choice(event_types),
        random.choice(pages),
        random.randint(1, 300)
    ])

with open("/home/yohei/work/log-etl-portfolio/data/sample/event_logs.csv", "w", newline="", encoding="utf-8") as f:
    writer = csv.writer(f)
    writer.writerow(["event_time", "user_id", "event_type", "page", "duration_sec"])
    writer.writerows(rows)

print("CSV generated.")
