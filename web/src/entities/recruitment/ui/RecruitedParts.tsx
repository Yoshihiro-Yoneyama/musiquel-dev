import { formatPart, isPartFilled, type RecruitedPart } from "../model/recruitment";
import * as styles from "./RecruitedParts.css";

export function RecruitedParts({ parts, markFilled = false, className }: { parts: RecruitedPart[]; markFilled?: boolean; className?: string }) {
  return (
    <ul className={[styles.list, className].filter(Boolean).join(" ")}>
      {parts.map((part) => (
        <li key={part.instrument}>
          {formatPart(part)}
          {markFilled && isPartFilled(part) && "（埋まりました）"}
        </li>
      ))}
    </ul>
  );
}
