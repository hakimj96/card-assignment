IF OBJECT_ID('dbo.cards', 'U') IS NULL
CREATE TABLE dbo.cards (
    id                 BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY,
    cardholder_name    VARCHAR(100)   NOT NULL,
    masked_card_number VARCHAR(19)    NOT NULL,
    card_type          VARCHAR(20)    NOT NULL,
    status             VARCHAR(20)    NOT NULL,
    credit_limit       DECIMAL(15, 2) NOT NULL,
    created_at         DATETIME2      NOT NULL,
    updated_at         DATETIME2      NOT NULL
);
