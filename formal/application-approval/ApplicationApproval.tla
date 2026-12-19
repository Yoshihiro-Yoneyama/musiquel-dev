------------------------- MODULE ApplicationApproval -------------------------
(* 応募の承認（ApplicationCommandService.approve）と応募（apply）が同時に進むとき。
   募集パートは 1 つ（ドラム）に絞り、募集人数を Capacity とする。
   それぞれのトランザクションを、ロックを取る（Lock）、参加人数を読む（Read）、
   書いてコミットする（Commit）の 3 ステップに分ける。DB は READ COMMITTED なので、
   Read では、ほかのトランザクションがコミットした結果だけが見える。
   承認は募集の行を FOR UPDATE、応募は FOR SHARE でロックする。 *)
EXTENDS Naturals, FiniteSets

CONSTANTS
    Pending0,       \* 初めから承認待ちの応募。募集した人がそれぞれを承認しようとする
    Applicants,     \* 新しく応募する人（応募の ID も同じ値で表す）
    Capacity,       \* 募集人数
    LockOnApprove,  \* TRUE：コードどおり承認で FOR UPDATE を取る
    LockOnApply     \* TRUE：コードどおり応募で FOR SHARE を取る

Apps == Pending0 \cup Applicants
Procs == Pending0 \cup Applicants
NoOne == "none"

VARIABLES
    status,     \* 応募の状況：[Apps -> {"none", "pending", "approved", "rejected"}]
    closed,
    pc,         \* トランザクションの進み："lock" / "read" / "commit" / "done"
    seen,       \* Read で読んだ参加人数
    sawOpen,    \* Read で募集が締められていなかったか
    exclusive,  \* FOR UPDATE を持つトランザクション（いなければ NoOne）
    shared      \* FOR SHARE を持つトランザクション

vars == <<status, closed, pc, seen, sawOpen, exclusive, shared>>

Approved == {a \in Apps : status[a] = "approved"}

Init ==
    /\ status = [a \in Apps |-> IF a \in Pending0 THEN "pending" ELSE "none"]
    /\ closed = FALSE
    /\ pc = [p \in Procs |-> "lock"]
    /\ seen = [p \in Procs |-> 0]
    /\ sawOpen = [p \in Procs |-> FALSE]
    /\ exclusive = NoOne
    /\ shared = {}

ApproveLock(p) ==
    /\ p \in Pending0 /\ pc[p] = "lock"
    /\ IF LockOnApprove
         THEN /\ exclusive = NoOne /\ shared = {}
              /\ exclusive' = p
         ELSE UNCHANGED exclusive
    /\ pc' = [pc EXCEPT ![p] = "read"]
    /\ UNCHANGED <<status, closed, seen, sawOpen, shared>>

ApplyLock(q) ==
    /\ q \in Applicants /\ pc[q] = "lock"
    /\ IF LockOnApply
         THEN /\ exclusive = NoOne
              /\ shared' = shared \cup {q}
         ELSE UNCHANGED shared
    /\ pc' = [pc EXCEPT ![q] = "read"]
    /\ UNCHANGED <<status, closed, seen, sawOpen, exclusive>>

\* countApprovedByInstrument と、募集が締められていないかの確認
Read(p) ==
    /\ pc[p] = "read"
    /\ seen' = [seen EXCEPT ![p] = Cardinality(Approved)]
    /\ sawOpen' = [sawOpen EXCEPT ![p] = ~closed]
    /\ pc' = [pc EXCEPT ![p] = "commit"]
    /\ UNCHANGED <<status, closed, exclusive, shared>>

(* Application.approve の確認、状況が承認待ちのままのときだけの書き換え（update の from）、
   埋まったら残りの承認待ちをお断りにして募集を締める。最後にロックを放す *)
ApproveCommit(p) ==
    /\ p \in Pending0 /\ pc[p] = "commit"
    /\ IF sawOpen[p] /\ seen[p] < Capacity /\ status[p] = "pending"
         THEN IF seen[p] + 1 >= Capacity
                THEN /\ status' = [a \in Apps |->
                                     IF a = p THEN "approved"
                                     ELSE IF status[a] = "pending" THEN "rejected"
                                     ELSE status[a]]
                     /\ closed' = TRUE
                ELSE /\ status' = [status EXCEPT ![p] = "approved"]
                     /\ UNCHANGED closed
         ELSE UNCHANGED <<status, closed>>
    /\ exclusive' = IF exclusive = p THEN NoOne ELSE exclusive
    /\ pc' = [pc EXCEPT ![p] = "done"]
    /\ UNCHANGED <<seen, sawOpen, shared>>

\* Application.apply の確認（締められていない、埋まっていない）と insert
ApplyCommit(q) ==
    /\ q \in Applicants /\ pc[q] = "commit"
    /\ IF sawOpen[q] /\ seen[q] < Capacity
         THEN status' = [status EXCEPT ![q] = "pending"]
         ELSE UNCHANGED status
    /\ shared' = shared \ {q}
    /\ pc' = [pc EXCEPT ![q] = "done"]
    /\ UNCHANGED <<closed, seen, sawOpen, exclusive>>

Next ==
    \E p \in Procs :
        \/ ApproveLock(p) \/ ApplyLock(p) \/ Read(p)
        \/ ApproveCommit(p) \/ ApplyCommit(p)

Spec == Init /\ [][Next]_vars

WithinCapacity == Cardinality(Approved) <= Capacity

FilledIsSettled ==
    (\A p \in Procs : pc[p] = "done") /\ Cardinality(Approved) = Capacity
        => closed /\ \A a \in Apps : status[a] # "pending"
=============================================================================
