-- Phase 3 migration: post-fight highlights (Option C: keep URL + local path + normalized source)
CREATE TABLE IF NOT EXISTS fight_highlight (
	id INT PRIMARY KEY AUTO_INCREMENT,
	fight_result_id INT NOT NULL,
	video_local_path VARCHAR(512) NULL,
	video_url VARCHAR(512) NULL,
	normalized_source VARCHAR(512) NULL,
	updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
	CONSTRAINT uq_fight_highlight_fight_result UNIQUE (fight_result_id),
	CONSTRAINT fk_fight_highlight_result FOREIGN KEY (fight_result_id) REFERENCES fight_result(id)
);

-- Backfill canonical source for existing rows when upgrading.
UPDATE fight_highlight
SET normalized_source = COALESCE(NULLIF(TRIM(video_url), ''), NULLIF(TRIM(video_local_path), ''))
WHERE normalized_source IS NULL OR TRIM(normalized_source) = '';


