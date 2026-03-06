-- V4: Create switch_config table
CREATE TABLE switch_config (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL UNIQUE REFERENCES users(id) ON DELETE CASCADE,
    inactivity_days INT NOT NULL DEFAULT 30,
    warning_days_before INT NOT NULL DEFAULT 5,
    status VARCHAR(20) NOT NULL DEFAULT 'DISARMED',
    next_deadline TIMESTAMP,
    warning_sent_at TIMESTAMP,
    triggered_at TIMESTAMP
);

CREATE INDEX idx_switch_config_user_id ON switch_config(user_id);
CREATE INDEX idx_switch_config_status ON switch_config(status);
CREATE INDEX idx_switch_config_next_deadline ON switch_config(next_deadline);
