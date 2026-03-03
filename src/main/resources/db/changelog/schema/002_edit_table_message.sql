ALTER TABLE public.messages
    ADD COLUMN IF NOT EXISTS replied_message_id UUID NULL;
