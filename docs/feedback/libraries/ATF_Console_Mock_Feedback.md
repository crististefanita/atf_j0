<a id="console-and-mock--library-ownership"></a>
<a id="console-și-mock--ownership-ul-bibliotecilor"></a>
# Feedback Console și Mock

<a id="at-a-glance"></a>
<a id="pe-scurt"></a>
<a id="delivered-ownership-contract"></a>
<a id="contractul-de-ownership-livrat"></a>
## Pe scurt

J0 deține sursa comună și testele native. Pentru contractele actuale, consultă [ghidul Console](../../../atf-console/README.md) sau [ghidul Mock](../../../atf-mock/README.md).

<a id="mock-fault-script-111--compare-the-two-existing-failure-fixtures-before-extracting"></a>
<a id="mock-fault-script-111--comparați-cele-două-fixture-uri-de-eșec-existente-înaintea-extracției"></a>
## MOCK-FAULT-SCRIPT-111 — comportamentul comun al fixture-urilor de eșec

**78/100 · Mock.** Fixture-urile TerminalFailureFixtures și ConvergenceFailureFixtures din J2 repetă secvențierea finită a transportului, numărarea expedierilor și finalizarea excepțională. Compară cerințele lor înainte de a extrage o primitivă comună.

- Pentru comportamentul comun, păstrează planul imuabil, starea locală invocării și o excepție nouă la fiecare execuție. Distinge încercările expediate, rutele potrivite și răspunsurile finalizate.
- Păstrează metoda, MIME, autentificarea, query-ul, potrivirea JSON și numerică, ordinea strictă și eșecul la epuizare. Verifică cauza originală, erorile suprimate și sink-urile care eșuează.
- Închide cu probe native de contract și cu ambele matrice J2 pe JAR-ul fizic. J2 deține oracolele SQL, saga și OrderContract.
