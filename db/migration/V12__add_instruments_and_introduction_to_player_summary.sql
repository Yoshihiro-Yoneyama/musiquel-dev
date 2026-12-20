-- 公開プロフィールに出す楽器と自己紹介。プロフィールを保存したときのイベントで更新する（PlayerSummaryProjector）
ALTER TABLE musiqul_query.player_summary
    ADD COLUMN instruments  TEXT[] NOT NULL DEFAULT '{}',
    ADD COLUMN introduction TEXT   NOT NULL DEFAULT '';

UPDATE musiqul_query.player_summary s
SET introduction = p.introduction,
    instruments  = COALESCE((SELECT array_agg(i.instrument::text ORDER BY i.instrument)
                             FROM musiqul_command.player_profile_instrument i
                             WHERE i.player_id = p.player_id), '{}')
FROM musiqul_command.player_profile p
WHERE p.player_id = s.player_id;
