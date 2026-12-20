/** 時刻を持たない日付（YYYY-MM-DD）。タイムゾーンのずれを避けるため、計算は UTC の Date で行う */
export type CalendarDate = string & { readonly __brand: "CalendarDate" };

const pad = (value: number) => String(value).padStart(2, "0");

function fromUtc(date: Date): CalendarDate {
  return `${date.getUTCFullYear()}-${pad(date.getUTCMonth() + 1)}-${pad(date.getUTCDate())}` as CalendarDate;
}

function toUtc(date: CalendarDate): Date {
  const [year, month, day] = date.split("-").map(Number);
  return new Date(Date.UTC(year, month - 1, day));
}

export function parseCalendarDate(value: string | undefined): CalendarDate | undefined {
  if (!value || !/^\d{4}-\d{2}-\d{2}$/.test(value)) return undefined;
  return fromUtc(toUtc(value as CalendarDate)) === value ? (value as CalendarDate) : undefined;
}

export function localToday(): CalendarDate {
  const now = new Date();
  return `${now.getFullYear()}-${pad(now.getMonth() + 1)}-${pad(now.getDate())}` as CalendarDate;
}

export function addDays(date: CalendarDate, days: number): CalendarDate {
  const utc = toUtc(date);
  utc.setUTCDate(utc.getUTCDate() + days);
  return fromUtc(utc);
}

/** 月を足す。移動先の月にない日（1/31 の 1 か月後など）は月末にする */
export function addMonths(date: CalendarDate, months: number): CalendarDate {
  const utc = toUtc(date);
  const day = utc.getUTCDate();
  const target = new Date(Date.UTC(utc.getUTCFullYear(), utc.getUTCMonth() + months, 1));
  const lastDay = new Date(Date.UTC(target.getUTCFullYear(), target.getUTCMonth() + 1, 0)).getUTCDate();
  target.setUTCDate(Math.min(day, lastDay));
  return fromUtc(target);
}

function weekdayFromMonday(date: CalendarDate): number {
  return (toUtc(date).getUTCDay() + 6) % 7;
}

export const startOfWeek = (date: CalendarDate) => addDays(date, -weekdayFromMonday(date));
export const endOfWeek = (date: CalendarDate) => addDays(date, 6 - weekdayFromMonday(date));

export const isSameMonth = (a: CalendarDate, b: CalendarDate) => a.slice(0, 7) === b.slice(0, 7);

/** 月の表示に使う週の並び。月曜から日曜までの 7 日ずつで、前後の月の日も含む */
export function monthWeeks(month: CalendarDate): CalendarDate[][] {
  const first = `${month.slice(0, 7)}-01` as CalendarDate;
  const last = addDays(addMonths(first, 1), -1);
  const weeks: CalendarDate[][] = [];
  for (let start = startOfWeek(first); start <= last; start = addDays(start, 7)) {
    weeks.push(Array.from({ length: 7 }, (_, i) => addDays(start, i)));
  }
  return weeks;
}

export const formatCalendarDate = (date: CalendarDate) => date.replaceAll("-", "/");

/** Figma の Date Picker に合わせる */
export const formatCalendarMonth = (date: CalendarDate) => `${Number(date.slice(5, 7))}月 ${date.slice(0, 4)}`;

export const dayOfMonth = (date: CalendarDate) => Number(date.slice(8, 10));
