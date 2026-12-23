// web/ はアプリで dist を持たないため、/design-sync が読むライブラリ（JS・CSS・型）を web/build/ds に作る。
// 実行：node .design-sync/lib-build/build.mjs
import { execFileSync } from "node:child_process";
import { readdirSync, readFileSync, rmSync, writeFileSync } from "node:fs";
import { createRequire } from "node:module";
import { dirname, join, relative } from "node:path";
import { fileURLToPath, pathToFileURL } from "node:url";

const here = dirname(fileURLToPath(import.meta.url));
const root = join(here, "../..");
const web = join(root, "web");
const src = join(web, "src");
const out = join(web, "build/ds");

// このファイルは web/ の外にあるので、パッケージは web/node_modules から解決する
const require = createRequire(join(web, "package.json"));
const { build, esmExternalRequirePlugin } = await import(pathToFileURL(join(web, "node_modules/vite/dist/node/index.js")).href);
const { vanillaExtractPlugin } = require("@vanilla-extract/vite-plugin");

process.chdir(web);
rmSync(out, { recursive: true, force: true });

// テーマの変数だけは --color-background のような読める名前にして、デザインから var() で使えるようにする
const identifiers = ({ hash, filePath, debugId }) => {
  if (filePath.endsWith("theme/theme.css.ts")) return debugId.replace(/_/g, "-");
  const file = filePath.split("/").pop().replace(/\.css\.ts$/, "");
  return [file, debugId, hash].filter(Boolean).join("_");
};

await build({
  root: web,
  configFile: false,
  logLevel: "warn",
  define: { "process.env.NODE_ENV": '"production"', "process.env": "{}" },
  resolve: {
    alias: [
      { find: /^@\/shared\/api$/, replacement: join(here, "api.ts") },
      { find: /^@\//, replacement: `${src}/` },
      { find: /^next\/image$/, replacement: join(here, "next-image.ts") },
      { find: /^next\/navigation$/, replacement: join(here, "next-navigation.ts") },
    ],
  },
  plugins: [
    vanillaExtractPlugin({ identifiers }),
    // next の CommonJS にある require("react") も外部の import にする
    esmExternalRequirePlugin({ external: [/^react(\/.*)?$/, /^react-dom(\/.*)?$/] }),
  ],
  build: {
    outDir: out,
    minify: false,
    cssMinify: false,
    // 画面の部品が公開 API（index.ts）経由で読み込む API クライアント・Firebase・zod は表示に使わないので、使われなければ捨てる
    rolldownOptions: {
      checks: { moduleLevelDirective: false },
      treeshake: { moduleSideEffects: (id) => !/\/web\/src\/.*\/api\/|\/node_modules\/(@?firebase|zod)\//.test(id) },
    },
    lib: { entry: join(here, "entry.ts"), formats: ["es"], fileName: () => "index.js", cssFileName: "components" },
  },
});

writeFileSync(join(out, "styles.css"), readFileSync(join(here, "base.css"), "utf8") + readFileSync(join(out, "components.css"), "utf8"));
rmSync(join(out, "components.css"));

const tsconfig = join(web, "build/ds.tsconfig.json");
writeFileSync(
  tsconfig,
  JSON.stringify({
    extends: "../tsconfig.json",
    compilerOptions: {
      noEmit: false, emitDeclarationOnly: true, declaration: true, incremental: false,
      rootDir: root, outDir: join(out, "types"),
      typeRoots: [join(web, "node_modules/@types")], types: ["node"],
      paths: { "@/*": [`${src}/*`] },
    },
    include: [join(here, "entry.ts"), join(web, "image-types.d.ts")],
  }),
);
execFileSync(process.execPath, [join(web, "node_modules/typescript/bin/tsc"), "-p", tsconfig], { stdio: "inherit" });
rmSync(tsconfig);

// 出力した型は tsconfig の paths を使えない場所で読まれるので、@/ を相対パスにする
const types = join(out, "types");
for (const file of readdirSync(types, { recursive: true })) {
  if (!file.endsWith(".d.ts")) continue;
  const path = join(types, file);
  writeFileSync(
    path,
    readFileSync(path, "utf8").replace(/(["'])@\/([^"']+)\1/g, (_, q, target) => {
      const rel = relative(dirname(path), join(types, "web/src", target));
      return `${q}${rel.startsWith(".") ? rel : `./${rel}`}${q}`;
    }),
  );
}
writeFileSync(join(out, "index.d.ts"), 'export * from "./types/.design-sync/lib-build/entry";\n');

// 変換ツールは package.json の types から部品の一覧と props を読む
const { name, version } = JSON.parse(readFileSync(join(web, "package.json"), "utf8"));
writeFileSync(
  join(out, "package.json"),
  JSON.stringify({ name, version, private: true, type: "module", main: "./index.js", module: "./index.js", types: "./index.d.ts", style: "./styles.css" }, null, 2) + "\n",
);
