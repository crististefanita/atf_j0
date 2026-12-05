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

- **Execuție.** Manifestul indică versiunea Node folosită la calificare, 24.22.3, și intervalul acceptat.
- **Cache.** Încărcătorul extrage arhiva în `target/govtools` folosind versiunea și digestul. Un fișier modificat sau un director străin este respins.
- **Proveniență.** Fiecare revizie a instrumentelor are propriul inventar de surse și propriile teste native Node. Publicația Java are un binar și o înregistrare de proveniență separate.

<a id="profiles-and-native-checks"></a>
## Profiluri și verificări native

| Suprafața motorului | Mecanism reutilizabil | Politica proiectului |
|---|---|---|
| Randarea documentației | Consistența surselor, resurselor și măsurătorilor | Module, limbi, lățimi desktop și responsabili |
| Auditul raportului nativ | Parsare XML/HTML, identitatea sursei și responsabilitatea metodelor | Subiecți existenți, responsabilii validărilor și fazele pregătirii |
| Rezultate native ale testelor | Parsează TAP și Surefire, apoi reconciliază rapoartele cu rezultatele observate | Runnere selectate, căile rapoartelor și verdictele bazate pe dovezi |
| Înțelegerea proiectului | Legarea surselor și dovezilor, regăsire, diagrame și randare | Fapte revizuite, inventare de cazuri și necunoscute explicite |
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

Rulează comenzile din modulul producătorului. Alege o revizie nefolosită și un director de ieșire nou. Publicarea sigilează separat sursele canonice și dovezile native înaintea distribuirii arhivei, loader-ului și descriptorului.

</details>

## Inventarul fișierelor de dovezi

Într-o revizie care îl oferă, încarcă [inventarul dovezilor](bundle/tools/evidence/evidence-inventory.mjs) prin toolkitul fixat. Apelează `inventoryEvidence(directory, {excludeFiles})` pentru un director de dovezi înghețat, în afara copiei surselor.

| Nivel | Responsabilitate |
|---|---|
| Consumator | Alege rădăcina dovezilor și declară fișierele recipisei care trebuie excluse. |
| Toolkit | Citește incremental fișierele obișnuite și întoarce căile relative sortate, dimensiunile și valorile SHA-256. |
| Consumator | Leagă valorile de selecția proprie și decide dacă dovezile originale respectă contractul. |

Excluderile numesc fișiere individuale. Sunt respinse legăturile, excluderile de directoare și modificările în timpul citirii unui fișier. Directoarele goale nu adaugă rânduri. Apelantul îngheață, păstrează și verifică recipisa completă.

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

Suitele consumatorilor apelează loader-ul fixat cu `project-documents`, copia locală, numele repository-ului și contul GitHub.
Descriptorul se află în `config/atf-documentation-tools.json`. Rulează verificarea într-o copie izolată, cu versiunea Node declarată în descriptor.
Arhiva se extrage în `target/govtools` al copiei respective.

O arhivă publicată de surse poate califica ruta exactă a unei dependențe mai vechi.
Manifestul consemnează commitul comparat. Metadatele Gradle instalate trebuie să lege sursele indexate și binarul prin SHA-256.

[Contractul matricei](bundle/tools/governance/test-level-matrix.mjs) compară tabelul vizibil cu patru niveluri cu inventarul nativ furnizat de runnerul local.
Proiecția HTML are legendă de tabel, antete de rând și de coloană și etichete de stare lizibile.

Pentru calificarea nativă, declară `config/atf-native-test-matrix.json` cu ghidul, limba și modulele Maven. Alege câte un test din modulul propriu pentru fiecare nivel activ.
Folosește numele calificat al tipului Java, un `#method` opțional și `@suite.xml` pentru TestNG. Selectorul `@explicit` indică o selecție Maven TestNG existentă după numele testului.
Comanda `test-matrix` verifică profilul față de reactorul Maven și declarațiile de test din JDK înainte de a compara ghidul.

Rulează [controalele pozitive și negative](project-documentation.test.mjs) în staging izolat.
