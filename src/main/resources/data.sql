INSERT INTO dbo.cards
    (cardholder_name, masked_card_number, card_type, status, credit_limit, created_at, updated_at)
SELECT
    'Test Customer ' + CAST(n.i AS VARCHAR(4)),
    '************' + RIGHT('000' + CAST(n.i AS VARCHAR(4)), 4),
    CHOOSE(n.i % 3 + 1, 'CLASSIC', 'GOLD', 'PLATINUM'),
    'ACTIVE',
    n.i * 1000,
    SYSUTCDATETIME(),
    SYSUTCDATETIME()
FROM (VALUES (1),(2),(3),(4),(5),(6),(7),(8),(9),(10),(11),(12),(13),
             (14),(15),(16),(17),(18),(19),(20),(21),(22),(23),(24),(25)) AS n(i)
WHERE NOT EXISTS (SELECT 1 FROM dbo.cards);
