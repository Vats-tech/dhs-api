-- V6: Convert all TIMESTAMP columns to TIMESTAMP WITH TIME ZONE (TIMESTAMPTZ) for proper UTC handling
-- This migration ensures all datetime values are stored with timezone info

-- Users table
ALTER TABLE users 
  ALTER COLUMN last_check_in TYPE TIMESTAMP WITH TIME ZONE,
  ALTER COLUMN created_at TYPE TIMESTAMP WITH TIME ZONE USING created_at AT TIME ZONE 'UTC',
  ALTER COLUMN updated_at TYPE TIMESTAMP WITH TIME ZONE USING COALESCE(updated_at, CURRENT_TIMESTAMP) AT TIME ZONE 'UTC';

-- Contacts table
ALTER TABLE contacts 
  ALTER COLUMN created_at TYPE TIMESTAMP WITH TIME ZONE USING created_at AT TIME ZONE 'UTC';

-- Messages table
ALTER TABLE messages 
  ALTER COLUMN created_at TYPE TIMESTAMP WITH TIME ZONE USING created_at AT TIME ZONE 'UTC',
  ALTER COLUMN updated_at TYPE TIMESTAMP WITH TIME ZONE USING COALESCE(updated_at, CURRENT_TIMESTAMP) AT TIME ZONE 'UTC';

-- Switch config table (only has deadline columns, no audit timestamps)
ALTER TABLE switch_config 
  ALTER COLUMN next_deadline TYPE TIMESTAMP WITH TIME ZONE,
  ALTER COLUMN warning_sent_at TYPE TIMESTAMP WITH TIME ZONE,
  ALTER COLUMN triggered_at TYPE TIMESTAMP WITH TIME ZONE;

-- Delivery log table
ALTER TABLE delivery_log 
  ALTER COLUMN sent_at TYPE TIMESTAMP WITH TIME ZONE,
  ALTER COLUMN created_at TYPE TIMESTAMP WITH TIME ZONE USING created_at AT TIME ZONE 'UTC';

-- Activity log table
ALTER TABLE activity_log 
  ALTER COLUMN created_at TYPE TIMESTAMP WITH TIME ZONE USING created_at AT TIME ZONE 'UTC';

