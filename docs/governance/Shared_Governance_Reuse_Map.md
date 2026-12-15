# Guvernanță comună — harta reutilizării și autorității

## Pe scurt

Harta indică mecanismele, sursele și deciziile locale din J0, J1, J4, J5, J7, J8 și ATF_AI. Descrie candidați de integrare; recipisele native finale decid acceptanța. O delegare sau o versiune fixată nu declară singură execuția.

Numele API folosesc namespace-ul `atf.governance`, dacă nu este numit Core. Căile sunt relative la proiectul fiecărei secțiuni, niciodată la o stație de lucru.

```mermaid
flowchart LR
    Code["Cod + documente admise"] -->|alimentează| Kit["Mecanisme comune"]
    Policy["Profil local"] -->|constrânge| Kit
    Kit -->|explică| Native["Wrapper nativ + fixture-uri"]
    Native -->|păstrează| Proof["Autoritatea originală a dovezilor"]
```

<details>
<summary>Legendă — delegarea păstrează un oracol independent</summary>

- Motorul comun interpretează intrările și întoarce fapte sau constatări utile.
- Consumatorul furnizează cerințele și păstrează controalele invalide/reparate.
- Recipisa leagă sursele, selecția și rezultatele reale; extragerea nu transferă autoritatea închiderii.

</details>

<details>
<summary>Referințe — implementare și distribuire</summary>

- [Ghidul producătorului](../../atf-governance-kit/README.md).
- [Contractul de distribuire](ATF_Governance_Library.md).
- [Ghidul binarului fixat](../../lib/README.Governance.md).

</details>

## Mecanisme comune

| Mecanism | API comun | Invariantă obligatorie |
|---|---|---|
| Rădăcini literale ale surselor | `sources.SourceInventory`, `SourceRoot` | Fișiere canonice; domeniul obligatoriu nu poate deveni gol |
| Instantaneu Java | `jvm.JavaSourceContext`, `JavaSourceFacts` | Un instantaneu admis al octeților și o operație sintactică |
| Proiecții lexicale Java | `jvm.JavaLexicalFacts` → Core c6 `Regions` | O traducere Unicode și proiecții aliniate |
| Reguli Java | `jvm.JavaDeclarationSpacing`, `jvm.JavaSourceRules`, `jvm.JavaTestDeclarations` | Limitele originale ale declarațiilor, importurilor și codului executabil |
| Implementări copiate | `ownership.LegacyImplementationRules` | Fațadele exacte deleagă; copiile redenumite rămân detectabile |
| Maven și XML | `maven.MavenDependencyRules`, `MavenPolicyRules`, `xml.XmlDocuments` | Regiuni și profiluri explicite; fără rezolvare externă |
| Documentație | `documentation.DocumentationGovernance`, `documentation.profiled.*` | Faptele și mecanismele sunt comune; politica este explicită |
| Dovezi și publicare | `evidence.CanonicalFiles`, `evidence.GitPinnedFiles`, `evidence.CohortRules`, `publication.PublishedLibrary` | Domeniu complet, octeți originali și identitatea reală încărcată |
| Procese native | `evidence.OwnedProcesses` | Oprire limitată a lansatorului și a descendenților observați |
| Cicluri orientate | `graph.DirectedGraphs` | Vârfuri cunoscute, relații explicite și traseu reproductibil al ciclului |
| Rapoarte native | `reports.NativeAnalyzerReports`, `NativeTestReports`, `NativeXmlReports` | Namespace-uri originale, identități complete, contoare și legături cu sursele |
| HTML și proiecții ale edițiilor | `documentation.html.*` | Stiluri/rute exacte, fapte protejate, digest-uri și politică explicită a limbii |
| Niveluri și accesibilitate | `jvm.layers.JavaLayerRules`, `JavaSourceReachability` | Identitatea adnotărilor compuse, contracte moștenite și accesibilitate fără cicluri |

Sursa este în `atf-governance-kit/src/main/java/atf/governance/`. Fixture-urile native sunt în pachetele corespondente din `src/test/java/atf/governance/`.

## Trasee concrete în proiecte

### J0 — producător și framework nativ

Prefix local: `atf-tests/src/test/java/atf/api/tests/governance/`.

| Helper sau intrare locală | Traseu comun și politică păstrată |
|---|---|
| `layers/AtfJavaSourceInventory.java` | Inventar Maven literal; excluderi locale la descoperire |
| `AtfGovernanceTestSupport.java` | Reguli tipizate ale dependențelor directe; relațiile obligatorii rămân locale |
| `AtfSourceReadabilityGovernanceTest.java` | Fapte despre surse și importuri; adaptoarele reporting revizuite rămân locale |
| `layers/AtfTestLayerArchitectureTest.java`, `ConsumerSuiteCoverageGovernanceTest.java` | Model comun în lot; niveluri, porți principale și catalog nativ exact, locale |
| `consumers/ConsumerAuditSourceGraph.java` | Ierarhie/accesibilitate comune; markeri component/reporting și aserțiuni locale |
| `library/GovernanceLibraryAdoptionTest.java` | Inspecție în lot; numai producătorul sursă GovKit este exceptat, iar Core este inspectat |
| Helper-ele de acceptanță `distribution/` | Perechi fizice; politica sursă/binar și controalele API/jdeps rămân locale |

J0 verifică toate cele 13 module ale producătorului. Modulul sursă GovKit deține motoarele comune. Testul nativ respinge o copie ascunsă în Core și acceptă sursa reparată.

### J1 — consumator binar cu controale native păstrate

Prefix local: `atf-tests/src/test/java/atf/api/tests/governance/`.

| Helper sau intrare locală | Traseu comun și politică păstrată |
|---|---|
| `layers/AtfJavaSourceInventory.java` | `SourceInventory`; opționalitatea rădăcinilor configurate este explicită |
| `changes/evidence/EvidenceReports.java`, `quality/QualityReports.java` | Fapte native despre XML, suite și analiză. J1 verifică marcajul dovezii, cazurile selectate și lista claselor. |
| `source/JavaMethodSpacing.java` | `JavaDeclarationSpacing`; profil `ANY_REAL_BLANK` și DTO local |
| `ArchitectureModuleBoundaryTest.java` | Fapte în lot și predicate Maven; limitele modulelor/consolei rămân locale |
| `layers/AtfTestLayerArchitectureTest.java` | Fapte comune de adnotări/tipuri într-un lot sintactic; politică nativă locală |
| `consumers/ConsumerAuditSourceGraph.java` | Moștenire/accesibilitate comune; markeri component/reporting și aserțiuni neauditate locale |
| `library/GovernanceLibraryAdoptionTest.java` | Responsabilitate comună și ținte exacte ale fațadelor; mutația/remedierea nativă rămâne selectată |
| `distribution/` și `atf/libraries/PublicationPairAcceptance.java` | Perechi verificate comun; identificatori de eroare și scheme locale păstrate |

Ultima cale folosește prefixul `atf-tests/src/test/java/`. Consumul binar GovKit nu admite un modul sursă doar pentru că îl numește catalogul producătorului Core.

### J4 — politica surselor JVM și Android

Prefix local: `atf-tests/src/main/java/atf/tests/`.

| Helper local | Traseu comun și politică păstrată |
|---|---|
| `jvm/AtfJavaSourceInventory.java` | Descoperire Maven și fapte literale despre module |
| `jvm/JvmSourceInventory.java` | Rădăcini canonice, suprapunere strictă și reactor; rădăcinile Gradle rămân date furnizate |
| `quality/NativeQualityReports.java` | Fapte comune ale analizoarelor. Whist selectează sursele și clasele compilate, verifică grupurile duplicate și păstrează observațiile la nivel de clasă. |
| `jvm/SourceQualityRules.java` | Fapte comune despre pachete/importuri/namespace-uri; vocabularul nivelurilor și diagnosticul rămân locale |
| `jvm/JavaMethodSpacing.java` | Motor comun al declarațiilor; `BEFORE_LEADING_COMMENTS` păstrează regula revizuită |
| `jvm/JvmArchitecture.java` | Fapte în lot și responsabilitate exactă a namespace-urilor; politica modulelor rămâne în configurația proprie |

Subiectele Android, aserțiunile dispozitivelor și identitățile livrărilor rămân la responsabilul lor. Parsarea generică sau traversarea grafurilor nu devin reguli Android doar fiindcă acel proiect le-a folosit primul.

### J5 — Rentz

Adaptorul nativ verifică fișierele JAR și POM livrate și identitatea claselor încărcate. Admiterea surselor și analiza Java folosesc aceeași bibliotecă precum ceilalți consumatori. Rentz deține selecția suitelor, regulile dintre straturi și excepțiile aplicației.

### J7 — Șah

Adaptorul de documentație citește instrucțiunile Mermaid și observațiile despre legendă cu numerele de linie originale. Proiectul alege documentele analizate și explicația remedierii. Regulile Android și schema dovezilor pentru aserțiunile de șah aparțin proiectului.

### J8 — reguli profilate și revizia dovezilor

Prefix local: `atf-governance/src/main/java/com/atf/governance/`.

| Helper local | Traseu comun și politică păstrată |
|---|---|
| `MavenRules.java`, `MavenProfiles.java` | Algoritmi comuni pentru dependențe/memorie/cerințe; graf, domenii și bugete locale |
| `TechnologyRules.java` | Prezentare tehnologică și versiuni selectate comune; legăturile tehnologie-responsabil rămân locale |
| Fațadele `documentation/` | Diagrame, paritate, feedback și identitate profilate; dicționarele și responsabilii ceruți rămân locali |
| `review/EvidenceFiles.java`, `ExecutionInputs.java` | Fișiere canonice, inventar de arbore și fapte fixate/de cohortă |
| `review/QualityReview.java`, `SelectionEvidenceRules.java` | Verificări comune pentru citări și registre. J8 furnizează axele de revizie, proiecția identităților și bugetele de durată. |
| `ProjectGovernanceTest` | `MavenSourceOwnership` admite Java din modulele declarate. J8 alege modulele, excluderile și granițele SDK și de pachete. |
| `documentation/TestingDocumentationRules.java` | `EvidenceTableRules` admite rândurile vizibile, acoperirea cheilor și proprietatea surselor. J8 furnizează inventarul operațiilor UI și rădăcinile surselor de componentă și Shop. |
| `review/BundleReview.java` | Interpretare XML comună; motorul, metoda, evenimentele și autoritatea dovezilor rămân locale |

Contractul raportului definește comparațiile așteptate și admiterea. Un parser XML, un hash sau o comparație completă de fișiere aparțin în continuare mecanismului comun, nu implementării contractului.

### ATF_AI — adaptoare Java și pachetul versionat de instrumente

Prefix Java local: `atf-governance/src/main/java/com/atf/governance/`.

| Helper sau intrare locală | Traseu comun și politică păstrată |
|---|---|
| `JavaSourceScanner.java`, `JavaTypeReferences.java` | Fapte lexicale/de referință comune; vocabular de compatibilitate păstrat |
| `FrameworkArchitectureRules.java` | Loturi, XML și cicluri comune; graf, politică de runner și așteptări ale modulelor locale |
| `QualityAuditReports.java` | Decodare comună a rapoartelor și identificarea sursei. Proiectul alege modulele, metodele și pragul pentru duplicări. |
| `documentation/DocumentationEditionRules.java`, `DocumentationTranslationRules.java` | Proiecții comune de fișiere complete, HTML/proză și revizie; inventare, markeri, prag de 12 cuvinte și schemă locale |
| `documentation/DocumentationReadabilityRules.java` | Model comun de lizibilitate; rolul documentului și politica strategiei de testare rămân locale |
| `documentation/MarkdownDocumentationRules.java` | Sintaxă comună a referințelor și ID-uri HTML reale; inventar și destinații locale |
| `tools/governance/governance-profile.mjs` | Subiectele locale ale celor 16 cazuri, namespace-uri istorice, lățimi și rute ale responsabililor |
| `tools/testing/evidence.mjs` | Cititoare comune TAP/Surefire; selecția explicită a runnerului, contabilizarea invocărilor repetate și politica de verdict rămân locale |
| `lib/atf-governance-kit/atf-governance-kit-1.0.0-g2-t5-tools.zip` și încărcătorul corespondent | Motoare comune și resurse runtime imuabile, admise prin hash-urile selectate |
| `tools/evidence/evidence-inventory.mjs` | Căi portabile, dimensiuni în octeți și SHA-256 într-un director propriu. Consumatorii aleg directorul și criteriile native de acceptare. |

| Mediu de execuție | Cerință |
| --- | --- |
| Guvernanță | JDK complet 21 sau mai nou |
| Aplicația ATF_AI | Bytecode Java 11 |
| Instrumente opționale | Node.js `>=24.22.3 <25`, motor fixat și profilul consumatorului |

Console c3 și Mock m3 declară Core c5. Profilurile de compatibilitate permit doar trecerea c5→c6 pentru acești doi producători. Publicațiile originale și dovezile separate de API, execuție nativă și compatibilitate binară pentru c6 rămân disponibile.

| Excepție pentru SDK-ul public | Identitate obligatorie |
| --- | --- |
| Tip | `atf.core.files.AtfJavaSourceInventory` |
| Cale | `atf-core/src/main/java/atf/core/files/AtfJavaSourceInventory.java` |
| SHA-256 al sursei canonice UTF-8/LF | `a2318c5b6ae08d8570bd56c35c873a427d137f940232384f45479630dd275cf8` |

`Profile.withImmutableOwners` normalizează sfârșiturile de linie și verifică cele trei câmpuri. O implementare modificată declanșează `GOV-IMMUTABLE-OWNER` și verificările obișnuite ale copiilor istorice. Celelalte clase și căi rămân în perimetrul verificat.

<a id="instrumente-de-calitate-provenite-din-atf_ai"></a>
## Instrumente comune pentru calitatea codului și a testelor

ATF_AI a contribuit cu verificările originale pentru analizoare și cu lansatorul Maven izolat.

| Mecanism comun | Decizia păstrată de consumator |
|---|---|
| `MavenAuditBootstrap` păstrează argumentele Maven între procese | Obiective, durate maxime și păstrarea dovezilor |
| `NativeSourceLocations` identifică fișierele prin căi exacte sau neambigue | Inventarul înghețat al surselor și claselor compilate |
| `ReviewedTestMethods.project` furnizează clasele declaratoare, semnăturile, adnotările și liniile sursă | Vocabularul adnotărilor, semantica lansatorului și identitățile aprobate |
| `NativeAnalyzerDocument` citește octeții originali ai raportului de analiză | Subiectele obligatorii, pragurile și observațiile admisibile |
| `NativeTestReports.selected` citește o singură dată suita Surefire originală și păstrează contoarele exacte, proprietățile și cazurile | Identitățile așteptate, marcajul obligatoriu al motorului și rezultatele acceptate |

Whist poate analiza o observație SpotBugs la nivel de clasă. Un audit atribuit unei surse cere o linie admisă. Ambii consumatori citesc aceeași observație și aplică propriile criterii pentru dovezi.

[Profilul comun](../../atf-governance-kit/toolkit/bundle/tools/quality/rulesets.mjs) reproduce cele opt verificări Checkstyle și cele cinci categorii PMD. Fiecare proiect alege pachetul de cuplare și verifică domeniul în testele native.

- ATF_AI selectează `com.atf.governance`.
- Whist selectează `atf.tests.quality`.

## Autoritatea și fixture-urile originale

| Responsabil | Autoritate păstrată | Motivul păstrării locale |
|---|---|---|
| Producător | Probe native de sintaxă și interpretare, cu un consumator binar fără surse | Califică algoritmul și intrările exacte publicate |
| J0 | Suita nativă completă și căile protejate declarate în `changes/` | Reactorul cu surse verifică regulile consumatorului și modificările protejate |
| J1 | Instantaneele surselor, selecția și rapoartele originale din `changes/evidence/` | Procedura leagă rulările acceptate și respinse de sursele revizuite |
| J4 | Revizia `testchange/`, selectorii originali și recipisele | Modificările protejate și dovezile acceptate sunt autoritate de proiect |
| J5 | `LibraryAdoptionTest` și `TestSourceInventoryTest` | Rentz verifică arhivele livrate și selecția testelor pentru aplicație. |
| J7 | `SharedGovernanceAdoptionTest` și `TestChangeReceipt` | Șah păstrează regulile Android și informațiile obligatorii pentru fiecare caz. |
| J8 | Politica scenariilor Shop și `review/ReviewContract.java` | Verifică selecția aplicației, marcajul motorului și diagnosticele pachetului de dovezi |
| ATF_AI | Fixture-uri Java/Node invalide/reparate și recipisele edițiilor | Păstrează verdictele independente și domeniul real al randării |

Mutarea implementării trebuie să-i păstreze identitatea nativă selectată. Eliminarea unui wrapper, fișier sau membru obligatoriu al suitei trebuie să producă un refuz precis. Un comentariu, un raport vechi sau un container fără teste nu pot înlocui execuția.

## Resurse runtime și ghiduri umane

- Ghidurile README și de integrare au căi EN/RO corespondente și explicații traduse.
- `Report_Contract.md`, `knowledge/atlas-contracts.json`, `assets/atlas.css` și `assets/construction-extent.css` sunt intrări executabile/de citare identificate prin hash-urile arhivei. Păstrează octeți identici între ediții.
- Excepția este un inventar exact de resurse versionate, nu o scutire pentru tot Markdown-ul sau un director întreg de instrumente.
- Testele parserului/încărcătorului nu atestă un Atlas nou, o acceptanță vizuală sau o rulare E2E a produsului.

## Goluri generice rămase

| Sursă observată | Mecanism generic | Următoarea limită necesară |
|---|---|---|
| J0/J1 `AtfGovernanceTestSupport.locateProjectRoot`; AI `GovernanceFiles.root` | Traversare în sus și admiterea lansării lipsă | Locator comun cu predicate locale; păstrează fixture-urile pentru rădăcini greșite |
| Codec-ul JSON AI `review/ProjectReviewInputs.java` | Refuzul duplicatelor, conținutului suplimentar și sintaxei invalide | Parser neutru în revizia responsabilului; păstrează bootstrap-ul CLI și autoritatea schemei |
| Codec-uri ale dovezilor | Mecanisme XML/SHA repetate în afara decodoarelor comune de rapoarte | Deleagă helper-ele runtime obișnuite; orice excepție de bootstrap cere motiv de classpath și fixture echivalent |

Acestea sunt limite urmărite, nu extrageri încheiate. Responsabilul bibliotecii și cel nativ trebuie să convină asupra oracolelor invalide/reparate înaintea altor mutări. Închiderea feedback-ului și notele finale aparțin reviziei calificate.
