#!/usr/bin/env bash
# 応募の承認と応募が同時に進んでも、参加人数が募集人数を超えず、埋まったら締まることを TLC で検証する。
set -euo pipefail

cd "$(dirname "$0")"
JAR="${TLA2TOOLS_JAR:-$HOME/.cache/musiqul-formal/tla2tools-1.7.4.jar}"
JAR_SHA256=936a262061c914694dfd669a543be24573c45d5aa0ff20a8b96b23d01e050e88
if [[ ! -f "$JAR" ]]; then
  echo "TLA+ のツールがありません: $JAR"
  echo "次のコマンドで取得してください（tlaplus の公式リリース v1.7.4）:"
  echo "  mkdir -p ~/.cache/musiqul-formal && curl -fL -o ~/.cache/musiqul-formal/tla2tools-1.7.4.jar https://github.com/tlaplus/tlaplus/releases/download/v1.7.4/tla2tools.jar"
  exit 2
fi
if [[ "$(sha256sum "$JAR" | awk '{print $1}')" != "$JAR_SHA256" ]]; then
  echo "TLA+ のツールのハッシュが v1.7.4 のものと違います: $JAR"
  exit 2
fi

# 設定ファイル、期待する結果（pass か、破れる不変条件の名前）、意味
checks=(
  "Code.cfg|pass|今のコード：参加人数は募集人数を超えず、埋まったら募集が締まり承認待ちが残らない"
  "NoApproveLock.cfg|WithinCapacity|壊した版：承認で募集の行をロックしないと、同時の承認で募集人数を超える"
  "NoApplyLock.cfg|FilledIsSettled|壊した版：応募で募集の行をロックしないと、埋まったあとに承認待ちの応募が残る"
)

status=0
for check in "${checks[@]}"; do
  IFS='|' read -r cfg expected meaning <<<"$check"
  out=$(java -XX:+UseParallelGC -cp "$JAR" tlc2.TLC -config "$cfg" -workers auto -deadlock -cleanup ApplicationApproval.tla 2>&1 || true)
  if grep -q "No error has been found" <<<"$out"; then actual=pass
  elif violated=$(grep -oE "Invariant [A-Za-z]+ is violated" <<<"$out" | head -1); then actual=$(awk '{print $2}' <<<"$violated")
  else actual=error; fi
  states=$(grep -oE "[0-9]+ distinct states found" <<<"$out" | tail -1 || true)
  if [[ "$actual" == "$expected" ]]; then mark=OK; else mark=NG; status=1; fi
  printf '%s  %-18s 期待=%-16s 結果=%-16s %s（%s）\n' "$mark" "$cfg" "$expected" "$actual" "$meaning" "${states:-状態数不明}"
  if [[ "$actual" != pass ]]; then
    printf '%s\n' "$out" | sed -n '/is violated/,/^[0-9]* states generated/p' > "${cfg%.cfg}.trace.txt"
  fi
done
exit $status
