INSERT INTO payments (guid, inquiry_ref_id, amount, currency, transaction_ref_id, status, note, created_at, update_at)
VALUES ('00000000-0000-0000-0000-000000000001', '11111111-1111-1111-1111-111111111111', 100.00, 'USD',
        '22222222-2222-2222-2222-222222222222', 'PENDING', 'Test payment 1', '2023-01-01 10:00:00',
        '2023-01-01 10:00:00');

INSERT INTO payments (guid, inquiry_ref_id, amount, currency, transaction_ref_id, status, note, created_at, update_at)
VALUES ('00000000-0000-0000-0000-000000000002', '33333333-3333-3333-3333-333333333333', 200.00, 'EUR',
        '44444444-4444-4444-4444-444444444444', 'APPROVED', 'Test payment 2', '2023-01-02 10:00:00',
        '2023-01-02 10:00:00');

INSERT INTO payments (guid, inquiry_ref_id, amount, currency, transaction_ref_id, status, note, created_at, update_at)
VALUES ('00000000-0000-0000-0000-000000000003', '55555555-5555-5555-5555-555555555555', 300.00, 'GBP',
        '66666666-6666-6666-6666-666666666666', 'DECLINED', 'Test payment 3', '2023-01-03 10:00:00',
        '2023-01-03 10:00:00');