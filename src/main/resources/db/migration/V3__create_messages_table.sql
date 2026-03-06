-- V3: Create messages and message_recipients tables
CREATE TABLE messages (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    title VARCHAR(500) NOT NULL,
    encrypted_content TEXT,
    message_type VARCHAR(20) NOT NULL DEFAULT 'TEXT',
    is_enabled BOOLEAN NOT NULL DEFAULT TRUE,
    attachment_url VARCHAR(1000),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE message_recipients (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    message_id UUID NOT NULL REFERENCES messages(id) ON DELETE CASCADE,
    contact_id UUID NOT NULL REFERENCES contacts(id) ON DELETE CASCADE,
    UNIQUE(message_id, contact_id)
);

CREATE INDEX idx_messages_user_id ON messages(user_id);
CREATE INDEX idx_message_recipients_message_id ON message_recipients(message_id);
CREATE INDEX idx_message_recipients_contact_id ON message_recipients(contact_id);
