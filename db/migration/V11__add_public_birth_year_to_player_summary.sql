-- 応募者一覧で世代を出すための生まれた年。公開していない人は NULL にして、読み取りモデルにも持たない（PlayerSummaryProjector）
ALTER TABLE musiqul_query.player_summary
    ADD COLUMN public_birth_year SMALLINT;

UPDATE musiqul_query.player_summary s
SET public_birth_year = p.birth_year
FROM musiqul_command.player_profile p
WHERE p.player_id = s.player_id
  AND p.birth_year_public;
