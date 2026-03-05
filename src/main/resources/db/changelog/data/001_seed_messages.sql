-- Liquibase formatted SQL
-- changeset seed:001_seed_messages

-- =============================================
-- Seed Users
-- =============================================
INSERT INTO public.users (id, username, email, password_hash, full_name, bio, is_active, role, created_at, updated_at)
VALUES
    ('a0000000-0000-0000-0000-000000000001', 'alice', 'alice@example.com', '$2a$10$dummyhashAlice', 'Alice Nguyen', 'Hello, I am Alice!', TRUE, 'USER', NOW() - INTERVAL '10 days', NOW() - INTERVAL '10 days'),
    ('a0000000-0000-0000-0000-000000000002', 'bob',   'bob@example.com',   '$2a$10$dummyhashBob',   'Bob Tran',    'Hey there, Bob here.', TRUE, 'USER', NOW() - INTERVAL '10 days', NOW() - INTERVAL '10 days')
ON CONFLICT (id) DO NOTHING;

-- =============================================
-- Seed Conversation
-- =============================================
INSERT INTO public.conversations (id, created_at)
VALUES ('c0000000-0000-0000-0000-000000000001', NOW() - INTERVAL '5 days')
ON CONFLICT (id) DO NOTHING;

-- =============================================
-- Seed Conversation Members
-- =============================================
INSERT INTO public.conversation_members (id, conversation_id, user_id, joined_at)
VALUES
    ('cc000000-0000-0000-0000-000000000001', 'c0000000-0000-0000-0000-000000000001', 'a0000000-0000-0000-0000-000000000001', NOW() - INTERVAL '5 days'),
    ('cc000000-0000-0000-0000-000000000002', 'c0000000-0000-0000-0000-000000000001', 'a0000000-0000-0000-0000-000000000002', NOW() - INTERVAL '5 days')
ON CONFLICT (id) DO NOTHING;

-- =============================================
-- Seed Messages (some with replied_message_id)
-- =============================================
INSERT INTO public.messages (id, conversation_id, sender_id, content, message_type, replied_message_id, created_at)
VALUES
    ('dd000000-0000-0000-0000-000000000001', 'c0000000-0000-0000-0000-000000000001', 'a0000000-0000-0000-0000-000000000001', 'Hey Bob, how are you?',          'TEXT', NULL,                                   NOW() - INTERVAL '5 days' + INTERVAL '1 minute'),
    ('dd000000-0000-0000-0000-000000000002', 'c0000000-0000-0000-0000-000000000001', 'a0000000-0000-0000-0000-000000000002', 'Hi Alice! I''m doing great!',    'TEXT', NULL,                                   NOW() - INTERVAL '5 days' + INTERVAL '2 minutes'),
    ('dd000000-0000-0000-0000-000000000003', 'c0000000-0000-0000-0000-000000000001', 'a0000000-0000-0000-0000-000000000001', 'Glad to hear it!',               'TEXT', 'dd000000-0000-0000-0000-000000000002', NOW() - INTERVAL '5 days' + INTERVAL '3 minutes'),
    ('dd000000-0000-0000-0000-000000000004', 'c0000000-0000-0000-0000-000000000001', 'a0000000-0000-0000-0000-000000000002', 'What are you up to today?',      'TEXT', NULL,                                   NOW() - INTERVAL '5 days' + INTERVAL '4 minutes'),
    ('dd000000-0000-0000-0000-000000000005', 'c0000000-0000-0000-0000-000000000001', 'a0000000-0000-0000-0000-000000000001', 'Just coding some Spring Boot!',  'TEXT', NULL,                                   NOW() - INTERVAL '5 days' + INTERVAL '5 minutes'),
    ('dd000000-0000-0000-0000-000000000006', 'c0000000-0000-0000-0000-000000000001', 'a0000000-0000-0000-0000-000000000002', 'Nice! Send me the repo link.',   'TEXT', 'dd000000-0000-0000-0000-000000000005', NOW() - INTERVAL '5 days' + INTERVAL '6 minutes'),
    ('dd000000-0000-0000-0000-000000000007', 'c0000000-0000-0000-0000-000000000001', 'a0000000-0000-0000-0000-000000000001', 'Check out github.com/alice/app', 'TEXT', NULL,                                   NOW() - INTERVAL '5 days' + INTERVAL '7 minutes'),
    ('dd000000-0000-0000-0000-000000000008', 'c0000000-0000-0000-0000-000000000001', 'a0000000-0000-0000-0000-000000000002', 'Awesome, starred it!',           'TEXT', 'dd000000-0000-0000-0000-000000000007', NOW() - INTERVAL '5 days' + INTERVAL '8 minutes'),
    ('dd000000-0000-0000-0000-000000000009', 'c0000000-0000-0000-0000-000000000001', 'a0000000-0000-0000-0000-000000000001', 'Thanks Bob!',                    'TEXT', NULL,                                   NOW() - INTERVAL '5 days' + INTERVAL '9 minutes'),
    ('dd000000-0000-0000-0000-000000000010', 'c0000000-0000-0000-0000-000000000001', 'a0000000-0000-0000-0000-000000000002', 'Catch you later!',               'TEXT', NULL,                                   NOW() - INTERVAL '5 days' + INTERVAL '10 minutes')
ON CONFLICT (id) DO NOTHING;
