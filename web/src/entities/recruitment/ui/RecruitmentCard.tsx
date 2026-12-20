"use client";

import Link from "next/link";
import { useId, useState } from "react";
import { formatJstDate } from "@/shared/lib";
import { routes } from "@/shared/config";
import { Button, ButtonLink } from "@/shared/ui/button";
import { Icon } from "@/shared/ui/icon";
import { Tag } from "@/shared/ui/tag";
import {
  genderRequirementLabels,
  formatPart,
  generationLabels,
  instrumentLabels,
  musicGenreLabels,
  type RecruitmentListItem,
} from "../model/recruitment";
import * as styles from "./RecruitmentCard.css";

function headline({ songTitle, artist, genres }: RecruitmentListItem): string {
  return songTitle || artist || genres.map((genre) => musicGenreLabels[genre]).join("・");
}

type RecruitmentCardProps = {
  recruitment: RecruitmentListItem;
  /** apply は応募の画面のカード（Figma の Application Confirmed / Card）。開いたままで、ボタンを出さない */
  variant?: "list" | "apply";
  defaultOpen?: boolean;
};

export function RecruitmentCard({ recruitment, variant = "list", defaultOpen = false }: RecruitmentCardProps) {
  const [opened, setOpen] = useState(defaultOpen);
  const open = variant === "apply" || opened;
  const titleId = useId();
  const detailsId = useId();

  const tagRows = [
    recruitment.parts.map(formatPart),
    recruitment.requiredGenerations.map((generation) => generationLabels[generation]),
    recruitment.requiredGenders.map((gender) => genderRequirementLabels[gender]),
  ].filter((labels) => labels.length > 0);

  return (
    <article className={styles.card[variant]} aria-labelledby={titleId}>
      <h3 id={titleId} className={styles.title}>
        {headline(recruitment)}
      </h3>
      <div className={styles.people}>
        {recruitment.ownerName && (
          <p className={styles.owner}>
            <Link href={routes.playerProfile(recruitment.ownerId)} className={styles.ownerLink}>
              {recruitment.ownerName}
            </Link>
          </p>
        )}
        <p className={styles.name}>
          <Icon name="song-instrument" className={styles.nameIcon} label="コラボ名" />
          {recruitment.name}
        </p>
      </div>
      {tagRows.length > 0 && (
        <div className={styles.tagRows}>
          {tagRows.map((labels) => (
            <div key={labels.join()} className={styles.tagRow}>
              {labels.map((label) => (
                <Tag key={label}>{label}</Tag>
              ))}
            </div>
          ))}
        </div>
      )}
      {open && (
        <div id={detailsId} className={styles.details}>
          <table className={styles.table}>
            <thead>
              <tr>
                <th scope="col" className={styles.headerCell}>募集パート</th>
                <th scope="col" className={styles.headerCountCell}>
                  <span className={styles.countColumn}>募集人数</span>
                </th>
              </tr>
            </thead>
            <tbody>
              {recruitment.parts.map(({ instrument, capacity }) => (
                <tr key={instrument}>
                  <td className={styles.instrumentCell}>{instrumentLabels[instrument]}</td>
                  <td className={styles.countCell}>
                    <span className={styles.countColumn}>{capacity}</span>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
          {recruitment.memo && <p className={styles.memo}>{recruitment.memo}</p>}
        </div>
      )}
      <p className={styles.deadline}>
        <time dateTime={recruitment.deadline.toISOString()}>{formatJstDate(recruitment.deadline)}</time>
      </p>
      {variant === "list" && (
        <div className={styles.actions}>
          <Button variant="secondary" size="small" aria-expanded={open} aria-controls={open ? detailsId : undefined} onClick={() => setOpen(!open)}>
            詳細を見る
          </Button>
          {recruitment.applied ? (
            <Button size="small" disabled>
              応募済み
            </Button>
          ) : (
            !recruitment.mine && (
              <ButtonLink href={routes.applyRecruitment(recruitment.id)} size="small" endIcon="arrow-right">
                応募する
              </ButtonLink>
            )
          )}
        </div>
      )}
    </article>
  );
}
