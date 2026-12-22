-------------------------- MODULE RecruitmentPaging --------------------------
(* GET /api/recruitments の keyset ページング。
   SearchRecruitmentsQueryServiceImpl.search の 1 回の呼び出しを、1 つの SQL として
   一度に評価する 1 ステップ（Fetch）で表す。ページの間に、読み取りモデルへの追加
   （CollabForSearchProjector.insertOpen）、締め切り（close）、締切日の編集
   （updateEditableFields）、パートが埋まる承認（ApplicationCommandService.approve）、
   時間の経過（Instant.now()）が任意の順で入る。 *)
EXTENDS Integers, Sequences, FiniteSets

CONSTANTS
    Ids,            \* 募集の ID（大小を比べられる値。コードの UUID の順の代わり）
    Deadlines,      \* 締切日の値
    MaxTime,        \* 時間の上限（モデルを有限にするため）
    Limit,          \* 1 ページの件数（コードは 20。モデルは小さくする）
    AllowEdit,      \* 締切日の編集を含めるか（今は編集の API がない）
    TieBreakById    \* TRUE：コードどおり（締切日、ID）で比べる。FALSE：締切日だけで比べる壊した版

NoCursor == <<>>

VARIABLES
    recs,         \* 読み取りモデルの行：[Ids -> [exists, status, deadline, space]]
    now,          \* Instant.now()
    phase,        \* 利用者の読み込み："idle" / "reading" / "done"
    filtered,     \* 楽器で絞り込んだ読み込みか
    cursor,       \* 続きの位置（最後に返した 1 件の <<締切日, ID>>）
    seen,         \* 返した ID の並び（全ページ）
    initialOpen,  \* 読み始めたときに募集中で締め切り前だった ID
    disturbed,    \* 読んでいる間に締め切り・編集・締切日の経過があった ID
    filledDuring, \* 絞り込んだ読み込みの間に、検索した楽器のパートが埋まった ID
    finalOpen     \* 最後のページを取ったときに募集中で締め切り前だった ID

vars == <<recs, now, phase, filtered, cursor, seen, initialOpen, disturbed, filledDuring, finalOpen>>

(* space：検索した楽器のどれかが、承認済みの数（application_for_list の APPROVED）が
   定員より少ないパートとして残っているか。ページの取得と同じ SQL の中で数える。
   検索した楽器を募集していない募集は、絞り込んだ読み込みでは存在しない募集と同じに見えるので
   モデルに入れず、Init と Insert では space = TRUE にする。 *)
VisibleWith(f, id) ==
    /\ recs[id].exists /\ recs[id].status = "OPEN" /\ recs[id].deadline > now
    /\ f => recs[id].space

Visible(id) == VisibleWith(filtered, id)

Key(id) == <<recs[id].deadline, id>>

KeyLess(a, b) == a[1] < b[1] \/ (a[1] = b[1] /\ a[2] < b[2])

\* row(DEADLINE, RECRUITMENT_ID).gt(cursor.deadline, cursor.id)
AfterCursor(id) ==
    \/ cursor = NoCursor
    \/ IF TieBreakById THEN KeyLess(cursor, Key(id)) ELSE cursor[1] < recs[id].deadline

Candidates == {id \in Ids : Visible(id) /\ AfterCursor(id)}

\* orderBy(DEADLINE, RECRUITMENT_ID) で並べた候補
Sorted(S) ==
    CHOOSE s \in [1..Cardinality(S) -> S] :
        /\ \A i, j \in 1..Cardinality(S) : i # j => s[i] # s[j]
        /\ \A i \in 1..(Cardinality(S) - 1) : KeyLess(Key(s[i]), Key(s[i + 1]))

Take(s, n) == [i \in 1..(IF Len(s) < n THEN Len(s) ELSE n) |-> s[i]]

Range(s) == {s[i] : i \in DOMAIN s}

Init ==
    /\ recs \in [Ids -> [exists : BOOLEAN, status : {"OPEN", "CLOSE"}, deadline : Deadlines, space : {TRUE}]]
    /\ now = 0
    /\ phase = "idle"
    /\ filtered = FALSE
    /\ cursor = NoCursor
    /\ seen = <<>>
    /\ initialOpen = {}
    /\ disturbed = {}
    /\ filledDuring = {}
    /\ finalOpen = {}

Begin ==
    /\ phase = "idle"
    /\ phase' = "reading"
    /\ \E f \in BOOLEAN :
        /\ filtered' = f
        /\ initialOpen' = {id \in Ids : VisibleWith(f, id)}
    /\ UNCHANGED <<recs, now, cursor, seen, disturbed, filledDuring, finalOpen>>

\* limit(Limit + 1) で 1 件多く取り、Limit を超えたら最後の 1 件を続きの位置にする
Fetch ==
    /\ phase = "reading"
    /\ LET all == Sorted(Candidates)
           page == Take(all, Limit)
       IN /\ seen' = seen \o page
          /\ IF Len(all) > Limit
                THEN /\ cursor' = Key(page[Len(page)])
                     /\ UNCHANGED <<phase, finalOpen>>
                ELSE /\ phase' = "done"
                     /\ finalOpen' = {id \in Ids : Visible(id)}
                     /\ UNCHANGED cursor
    /\ UNCHANGED <<recs, now, filtered, initialOpen, disturbed, filledDuring>>

Touch(ids) == IF phase = "reading" THEN disturbed' = disturbed \cup ids ELSE UNCHANGED disturbed

Insert(id, d) ==
    /\ ~recs[id].exists
    /\ recs' = [recs EXCEPT ![id] = [exists |-> TRUE, status |-> "OPEN", deadline |-> d, space |-> TRUE]]
    /\ UNCHANGED <<now, phase, filtered, cursor, seen, initialOpen, disturbed, filledDuring, finalOpen>>

(* 承認ですべてのパートが埋まったとき（approve の recruitment.close）。このとき
   検索した楽器のパートも埋まっているが、締め切った募集はどちらの読み込みでも見えないので space は変えない。 *)
Close(id) ==
    /\ recs[id].exists /\ recs[id].status = "OPEN"
    /\ recs' = [recs EXCEPT ![id].status = "CLOSE"]
    /\ Touch({id})
    /\ UNCHANGED <<now, phase, filtered, cursor, seen, initialOpen, filledDuring, finalOpen>>

Edit(id, d) ==
    /\ AllowEdit
    /\ recs[id].exists /\ recs[id].deadline # d
    /\ recs' = [recs EXCEPT ![id].deadline = d]
    /\ Touch({id})
    /\ UNCHANGED <<now, phase, filtered, cursor, seen, initialOpen, filledDuring, finalOpen>>

(* 承認で、検索した楽器のうち空きのある最後のパートが埋まり、募集は締め切られないとき。
   ApplicationForListProjector が同じトランザクションで APPROVED を書く。
   読み込みの間に限るのは、読む前に埋まった募集は、検索した楽器を募集していない
   募集と同じく存在しない募集と見分けがつかず、絞り込まない読み込みと読み終わったあとでは
   space を誰も読まず、ほかで起こしても状態が増えるだけだから。 *)
FillPart(id) ==
    /\ phase = "reading" /\ filtered
    /\ recs[id].exists /\ recs[id].status = "OPEN" /\ recs[id].space
    /\ recs' = [recs EXCEPT ![id].space = FALSE]
    /\ filledDuring' = filledDuring \cup {id}
    /\ UNCHANGED <<now, phase, filtered, cursor, seen, initialOpen, disturbed, finalOpen>>

Tick ==
    /\ now < MaxTime
    /\ now' = now + 1
    /\ Touch({id \in Ids : recs[id].deadline = now + 1})
    /\ UNCHANGED <<recs, phase, filtered, cursor, seen, initialOpen, filledDuring, finalOpen>>

Next ==
    \/ Begin
    \/ Fetch
    \/ \E id \in Ids, d \in Deadlines : Insert(id, d) \/ Edit(id, d)
    \/ \E id \in Ids : Close(id) \/ FillPart(id)
    \/ Tick

Spec == Init /\ [][Next]_vars

-----------------------------------------------------------------------------
\* 同じ募集を 2 回返さない
NoDuplicate == \A i, j \in DOMAIN seen : i # j => seen[i] # seen[j]

\* 読み始めから終わりまで、募集中で締め切り前のまま変化しなかった募集は、すべて返す
\* （絞り込んだ読み込みでは、検索した楽器のパートが埋まった募集も変化したものとみなす）
NoMissForStable == phase = "done" => (initialOpen \ (disturbed \cup filledDuring)) \subseteq Range(seen)

\* 誤った性質：パートが埋まった募集も変化しなかったものと数えると、抜けがある
NoMissIgnoringFill == phase = "done" => (initialOpen \ disturbed) \subseteq Range(seen)

\* ご依頼の文面どおりの性質：最後のページを取ったときに募集中で締め切り前の募集は、途中で追加されたものも含めてすべて返す
NoMissLiteral == phase = "done" => finalOpen \subseteq Range(seen)
=============================================================================
