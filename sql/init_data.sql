-- 既存データ削除（必要に応じて）
DELETE FROM event_logs;

-- データ投入
INSERT INTO event_logs (event_time, level, message, source) VALUES
('2026-04-01 09:00:00', 'INFO',  'Application started', 'system'),
('2026-04-01 09:05:10', 'INFO',  'User login success', 'auth'),
('2026-04-01 09:10:22', 'WARN',  'Memory usage high', 'monitor'),
('2026-04-01 09:15:45', 'ERROR', 'Database connection failed', 'backend'),
('2026-04-01 09:20:30', 'INFO',  'Retry connection success', 'backend'),
('2026-04-02 10:00:00', 'INFO',  'Batch job started', 'batch'),
('2026-04-02 10:05:12', 'ERROR', 'File not found', 'batch'),
('2026-04-02 10:10:55', 'INFO',  'File processed', 'batch'),
('2026-04-03 11:00:00', 'INFO',  'API request received', 'api'),
('2026-04-03 11:02:33', 'ERROR', 'Timeout occurred', 'api');
