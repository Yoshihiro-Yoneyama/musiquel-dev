import { generationLabels, instrumentLabels } from "@/entities/recruitment";
import type { PublicProfile } from "@/entities/player";
import { Tag } from "@/shared/ui/tag";
import * as styles from "./PlayerProfileView.css";

export function PlayerProfileView({ profile }: { profile: PublicProfile }) {
  return (
    <div className={styles.root}>
      <h1 className={styles.name}>{profile.name}</h1>
      <p className={styles.collabCount}>
        コラボ参加数 <strong className={styles.count}>{profile.collabCount}</strong> コラボ
      </p>
      <div className={styles.tagRows}>
        {profile.generation && (
          <div className={styles.tagRow}>
            <Tag>{generationLabels[profile.generation]}</Tag>
          </div>
        )}
        <div className={styles.tagRow}>
          {profile.instruments.map((instrument) => (
            <Tag key={instrument}>{instrumentLabels[instrument]}</Tag>
          ))}
        </div>
      </div>
      {profile.introduction && <p className={styles.introduction}>{profile.introduction}</p>}
    </div>
  );
}
