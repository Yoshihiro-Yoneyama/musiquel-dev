// 列挙値と文字数の上限は API のドメインモデル（msq.musiqulapi.domain.model.collab.recruitment）に合わせる

export const INSTRUMENTS = [
  "VOCAL",
  "GUITAR",
  "ELECTRIC_BASE",
  "DRUM",
  "KEY_BOARD",
  "PIANO",
  "VIOLIN",
  "OTHER",
] as const;
export type Instrument = (typeof INSTRUMENTS)[number];

export const MUSIC_GENRES = ["ROCK", "J_POP", "ANIME", "JAZZ", "CLASSIC", "METAL", "OTHER"] as const;
export type MusicGenre = (typeof MUSIC_GENRES)[number];

export const GENERATIONS = ["TEEN", "TWENTIES", "THIRTIES", "FORTIES", "FIFTIES", "MORE_THAN_SIXTIES"] as const;
export type Generation = (typeof GENERATIONS)[number];

export const GENDER_REQUIREMENTS = ["MALE_ONLY", "FEMALE_ONLY", "OTHER"] as const;
export type GenderRequirement = (typeof GENDER_REQUIREMENTS)[number];

export const instrumentLabels: Record<Instrument, string> = {
  VOCAL: "ボーカル",
  GUITAR: "ギター",
  ELECTRIC_BASE: "ベース",
  DRUM: "ドラム",
  KEY_BOARD: "キーボード",
  PIANO: "ピアノ",
  VIOLIN: "バイオリン",
  OTHER: "その他",
};

export const musicGenreLabels: Record<MusicGenre, string> = {
  ROCK: "ロック",
  J_POP: "J-POP",
  ANIME: "アニメ",
  JAZZ: "ジャズ",
  CLASSIC: "クラシック",
  METAL: "メタル",
  OTHER: "その他",
};

export const generationLabels: Record<Generation, string> = {
  TEEN: "10代",
  TWENTIES: "20代",
  THIRTIES: "30代",
  FORTIES: "40代",
  FIFTIES: "50代",
  MORE_THAN_SIXTIES: "60代以上",
};

export const genderRequirementLabels: Record<GenderRequirement, string> = {
  // Figma の募集の作成画面の表示に合わせる（OTHER は「不問」と決めた）
  MALE_ONLY: "男性",
  FEMALE_ONLY: "女性",
  OTHER: "不問",
};

/** API の募集の値オブジェクト（recruitment/ValueObjects.kt）と同じ上限 */
export const RECRUITMENT_LIMITS = {
  nameMaxLength: 100,
  songTitleMaxLength: 500,
  artistMaxLength: 100,
  memoMaxLength: 2000,
  instrumentCountMax: 99,
} as const;

/** オーナーはログイン中のプレイヤーとして API 側で決まる */
export type NewRecruitment = {
  name: string;
  songTitle: string;
  artist: string;
  genres: MusicGenre[];
  ownerInstruments: Instrument[];
  /** 1 つ以上 */
  recruitedInstruments: Partial<Record<Instrument, number>>;
  requiredGenerations: Generation[];
  requiredGenders: GenderRequirement[];
  deadline: Date;
  memo: string;
};

export type RecruitmentListItem = {
  id: string;
  ownerId: string;
  /** 募集者がプロフィールを登録していなければ null */
  ownerName: string | null;
  name: string;
  songTitle: string;
  artist: string;
  genres: MusicGenre[];
  ownerInstruments: Instrument[];
  parts: RecruitedPart[];
  requiredGenerations: Generation[];
  requiredGenders: GenderRequirement[];
  deadline: Date;
  memo: string;
  mine: boolean;
  /** 自分が承認待ちか参加中の応募をしているか */
  applied: boolean;
};

export type RecruitmentStatus = "OPEN" | "CLOSE";

export type RecruitedPart = { instrument: Instrument; approved: number; capacity: number };

export const isPartFilled = (part: RecruitedPart): boolean => part.approved >= part.capacity;

export const formatPart = (part: RecruitedPart): string => `${instrumentLabels[part.instrument]} ${part.approved}/${part.capacity}`;

export type MyRecruitment = {
  id: string;
  name: string;
  songTitle: string;
  artist: string;
  status: RecruitmentStatus;
  deadline: Date;
  parts: RecruitedPart[];
  pendingCount: number;
};

export type ApplicationStatus = "PENDING" | "APPROVED" | "REJECTED";

export type Applicant = {
  applicationId: string;
  applicantId: string;
  /** プロフィールを登録していなければ null */
  name: string | null;
  instrument: Instrument;
  /** プロフィールを登録していないか、生まれた年を公開していなければ null */
  generation: Generation | null;
  appliedAt: Date;
  status: ApplicationStatus;
};
