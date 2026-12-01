ALTER TABLE meeting_minutes ADD COLUMN IF NOT EXISTS meeting_id BIGINT;
UPDATE meeting_minutes SET meeting_id = (SELECT id FROM meetings WHERE meetings.tenant_id = meeting_minutes.tenant_id LIMIT 1) WHERE meeting_id IS NULL;
DELETE FROM meeting_minutes WHERE meeting_id IS NULL;
ALTER TABLE meeting_minutes ALTER COLUMN meeting_id SET NOT NULL;
ALTER TABLE meeting_minutes ADD CONSTRAINT fk_meeting_minutes_meeting FOREIGN KEY (meeting_id) REFERENCES meetings (id);
CREATE INDEX IF NOT EXISTS idx_meeting_minutes_meeting ON meeting_minutes (meeting_id);

-- objet/date/debut/lieu sont désormais repris de la Meeting associée (meeting_id), plus jamais
-- ressaisis ni stockés en double sur le PV.
ALTER TABLE meeting_minutes DROP COLUMN IF EXISTS objet;
ALTER TABLE meeting_minutes DROP COLUMN IF EXISTS date;
ALTER TABLE meeting_minutes DROP COLUMN IF EXISTS debut;
ALTER TABLE meeting_minutes DROP COLUMN IF EXISTS lieu;
