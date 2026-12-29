# Instrumente de guvernanță

<a id="prezentare"></a>
## Pe scurt

Clasificatorul tools împachetează motoarele Node reutilizabile separat de biblioteca Java. Proiectul păstrează testele native, punctele de intrare subțiri și politica explicită. Încărcarea arhivei tools ZIP nu cere o instalare Java.

## Admitere și execuție

```mermaid
flowchart LR
    Pin["Descriptor fixat"] -->|verifică| Loader["Loader independent"]
    Loader -->|admite| Bundle["Arhivă tools completă"]
    Profile["Politica proiectului"] -->|configurează| Engine["Motor comun"]
    Bundle -->|furnizează| Engine
    Engine -->|returnează| Finding["Constatare și remediere"]
```

<details>
<summary><strong>Legendă — implementare și autoritate</strong></summary>

- Loader-ul verifică arhiva, manifestul complet și octeții extrași înaintea importării codului executabil.
- Profilurile locale aleg subiecții, responsabilii surselor și inventarele de randare; motoarele comune dețin algoritmii.
- Verificările structurale și de dovezi nu certifică înțelegerea business, execuția browser-ului sau completitudinea semantică.

</details>

<details>
<summary><strong>Referințe — surse și controale native</strong></summary>

[Loader](tools-loader.mjs), [packer](pack-toolkit.mjs), [controale de componentă](toolkit.test.mjs) și [context de politică](bundle/runtime/context.mjs).

</details>

## Contractul distribuției

| Artefact | Responsabilitate | Limită |
|---|---|---|
| tools ZIP | Motoare ESM, stiluri și resurse de cunoaștere | Revizie tools imuabilă și sigiliu de sursă explicite |
| tools-loader.mjs | Admiterea ZIP și extragere sigură | Consumatorul verifică SHA-256 fixat înaintea importării |
| manifest.json | Hash-uri sortate, puncte de intrare și resurse | Fără fișiere suplimentare, linkuri sau căi care ies din domeniu |
| Wrapper local | Rute, profiluri și descoperire nativă | Fără motor copiat sau revenire la sursele producătorului |

- **Execuție.** Manifestul indică intervalul Node acceptat și runtime-ul folosit la calificarea arhivei.
- **Cache.** Încărcătorul extrage arhiva în `target/govtools` folosind versiunea și digestul. Un fișier modificat sau un director străin este respins.
- **Proveniență.** Reconstruiește din sursa sigilată cu runtime-ul de calificare. Compară ZIP-ul, loaderul, manifestul și punctele de intrare cu dovezile producătorului. O identitate nouă a pachetului cere o revizie distinctă. [Calificarea arhivei producătorului](../../release/library-distribution/README.md#tools-identity)

<a id="profiles-and-native-checks"></a>
## Profiluri și verificări native

| Suprafața motorului | Mecanism reutilizabil | Politica proiectului |
|---|---|---|
| Randarea documentației | Consistența surselor, resurselor și măsurătorilor | Module, limbi, lățimi desktop și responsabili |
| Auditul raportului nativ | Parsare XML/HTML, identitatea sursei și responsabilitatea metodelor | Subiecți existenți, responsabilii validărilor și fazele pregătirii |
| Rezultate native ale testelor | Parsează TAP și Surefire, apoi reconciliază rapoartele cu rezultatele observate | Runnere selectate, căile rapoartelor și verdictele bazate pe dovezi |
| [Înțelegerea proiectului și calibrarea diagramelor](bundle/atf-atlas/Report_Contract.md#artifact-audit-and-calibration) | Legarea surselor și dovezilor, regăsire, diagrame și randare | Fapte revizuite, inventare de cazuri și necunoscute explicite |
| Colectarea artefactelor | Căi canonice și structura publicației | Ieșiri selectate și dovezi păstrate ale aplicației |

[Cititoarele rezultatelor native](bundle/tools/evidence/native-test-reports.mjs) exportă `readNodeTap` și `readSurefireXml`. Resping planurile ori contoarele contradictorii și păstrează fiecare invocare Surefire, inclusiv numele repetate ale metodelor TestNG. Consumatorii leagă faptele interpretate de propria selecție de teste și de politica lor de dovezi.

Contextul păstrează API-urile sincrone și izolează profilurile proiectelor concurente. Probele de browser păstrează sursa autonomă pentru serializarea funcției originale în inspecția nativă. Trecerea unui fixture de componentă nu este execuție de browser.

- Profilurile de publicare pot admite directoare de dovezi cu responsabil separat; rapoartele rămân independente de acele fișiere. Implicit se păstrează structura strictă dedicată rapoartelor.
- `verifyFacade` compară legăturile exportate efectiv cu modulul comun admis. O funcție copiată este refuzată chiar dacă returnează aceeași valoare în fixture; remedierea restabilește exportul comun real.
- Verificarea acoperă exporturile executabile declarate. Nu compară sintaxa JavaScript arbitrară și nu certifică efecte CLI fără legătură; proiectele păstrează fixture-urile native pentru comportament și punctele de intrare.

<details>
<summary><strong>Comenzi — calificarea componentei și împachetare</strong></summary>

```powershell
node --test toolkit/toolkit.test.mjs toolkit/native-test-reports.test.mjs toolkit/quality-profile.test.mjs
node toolkit/pack-toolkit.mjs --out ../target/governance/tools-candidate --version $toolsRevision
```

Rulează comenzile din modulul producătorului. Alege o revizie nefolosită și un director de ieșire nou. Folosește `--install-directory lib/atf-governance-kit` pentru J0 sau `--install-directory config/atf-governance-tools` pentru toolkitul selectat prin configurație. Valoarea implicită `lib` deservește consumatorii cu pachete plate. Publicarea sigilează separat sursele canonice și dovezile native înaintea distribuirii arhivei, loader-ului și descriptorului.

</details>

<a id="test-report-storage"></a>

## Unde păstrăm rapoartele de testare

Catalogul se află în [`artifacts/README.md`](../../artifacts/README.md). Fiecare proiect indică setările reale ale runnerului și directoarele cu rezultatele native în `config/atf-report-artifacts.json`.

- **Verificare.** Controlul comun respinge o destinație din afara `artifacts`, o legătură către alt director sau o regulă Git care ar include ieșirile generate.
- **Păstrare.** Colectorul copiază fișierele originale într-un director nou din `artifacts/runs/<run-id>` și scrie inventarul. Verdictul aparține runnerului nativ.

```powershell
node atf-governance-kit/toolkit/bundle/tools/governance/report-artifacts.mjs check .
node atf-governance-kit/toolkit/bundle/tools/governance/report-artifacts.mjs retain . <run-id> [native-run-root]
```

[Probe de acceptare și respingere](report-artifacts.test.mjs) · [Acțiunea comună GitHub](../../.github/actions/report-artifacts/action.yml)

## Inventarul fișierelor de dovezi

Într-o revizie care îl oferă, încarcă [inventarul dovezilor](bundle/tools/evidence/evidence-inventory.mjs) prin toolkitul fixat. Apelează `inventoryEvidence(directory, {excludeFiles})` pentru un director de dovezi înghețat, în afara copiei surselor.

| Nivel | Responsabilitate |
|---|---|
| Consumator | Alege rădăcina dovezilor și declară fișierele recipisei care trebuie excluse. |
| Toolkit | Citește incremental fișierele obișnuite și întoarce căile relative sortate, dimensiunile și valorile SHA-256. |
| Consumator | Leagă valorile de selecția proprie și decide dacă dovezile originale respectă contractul. |

- Numește fișierele individuale de exclus. Legăturile, directoarele și fișierele modificate în timpul citirii sunt respinse.
- Directoarele goale nu adaugă rânduri. Apelantul fixează, păstrează și verifică recipisa completă.

## Configurația comună pentru analiza Java

[Profilul de calitate](bundle/tools/quality/rulesets.mjs) reproduce cele opt verificări Checkstyle și cele cinci categorii PMD din ATF_AI și Whist. Fiecare proiect alege pachetul Java pentru `LoosePackageCoupling`.

- `check` indică primul rând diferit în fiecare fișier.
- `emit` generează ambele fișiere într-un director nou pentru comparație.

<details>
<summary><strong>Comenzi pentru verificare și generare</strong></summary>

```powershell
node toolkit/bundle/tools/quality/rulesets.mjs check $configDirectory $couplingPackage
node toolkit/bundle/tools/quality/rulesets.mjs emit $newDirectory $couplingPackage
```

</details>

<a id="local-project-references-and-testing-matrices"></a>
## Referințe locale între proiecte și matrice de testare

Verificatorul citește proveniența locală selectată și recalculează amprentele artefactului instalat și ale POM-ului. El admite rutele către producători pe baza dovezilor și poate enumera responsabilii disponibili.

~~~powershell
node toolkit/bundle/tools/governance/project-references.mjs <project-root> <repository> <github-owner> [documents...]
~~~

Indică documentele pentru o verificare punctuală. În lipsa selecției, comanda verifică ghidurile active și raportează rutele blocate, dependențele verificate și perechile instalate cu proveniență incompletă.

Sursele oferă aceste verificări pentru calificarea candidatului. Consumatorii publici folosesc o revizie al cărei manifest include punctele de intrare.

| Verificare | Intrarea consumatorului | Rezultat |
|---|---|---|
| `project-documents` | Copia locală, numele depozitului și contul GitHub | Rute verificate și proveniența dependențelor |
| [Matricea nivelurilor de testare](bundle/tools/governance/test-level-matrix.mjs) | Ghidul și inventarul nativ | Tabel validat și HTML accesibil |

- Folosește `config/atf-documentation-tools.json` și versiunea Node declarată, într-o copie izolată. Lansatorul extrage arhiva în `target/govtools`.
- O arhivă de surse poate califica o rută veche. Manifestul consemnează commitul comparat. Metadatele Gradle leagă sursele și binarul prin SHA-256.
- Pune ghidul, limba, modulele Maven și câte un test nativ per nivel activ în `config/atf-native-test-matrix.json`.
- Folosește tipul Java calificat, opțional `#method`, și `@suite.xml` pentru TestNG. Folosește `@explicit` pentru o selecție Maven TestNG existentă. Comanda `test-matrix` verifică reactorul și declarațiile JDK înainte de a verifica ghidul.

Rulează [controalele pozitive și negative](project-documentation.test.mjs) în staging izolat.
