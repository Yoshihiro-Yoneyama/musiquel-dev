import type { Generation, Instrument } from "@/entities/recruitment/@x/player";

export const PLAYER_NAME_MAX_LENGTH = 20;
export const BIRTH_YEAR_MIN = 1900;
export const INTRODUCTION_MAX_LENGTH = 500;

export type PlayerProfile = {
  name: string;
  birthYear: number;
  /** 公開すると、ほかの利用者には年代だけを見せる */
  birthYearPublic: boolean;
  instruments: Instrument[];
  introduction: string;
};

export type Me = { playerId: string; profile: PlayerProfile | null };

export type PublicProfile = {
  playerId: string;
  name: string;
  /** 生まれた年を公開していなければ null */
  generation: Generation | null;
  instruments: Instrument[];
  introduction: string;
  /** 承認された応募の数 */
  collabCount: number;
};
