// Next.js の外では useRouter が例外を投げるので、画面を移さない代わりのものを使う
import { createContext, useContext } from "react";

const router = { push() {}, replace() {}, refresh() {}, back() {}, forward() {}, prefetch() {} };

/** 今の画面のパス。AppSidebar を <PathnameContext.Provider value="/applications"> で囲むと、その項目が選択中の見た目になる */
export const PathnameContext = createContext<string | null>(null);

export const useRouter = () => router;
export const usePathname = () => useContext(PathnameContext);
