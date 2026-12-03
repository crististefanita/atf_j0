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
<summary>Legendă — implementare și autoritate</summary>

- Loader-ul verifică arhiva, manifestul complet și octeții extrași înaintea importării codului executabil.
- Profilurile locale aleg subiecții, responsabilii surselor și inventarele de randare; motoarele comune dețin algoritmii.
- Verificările structurale și de dovezi nu certifică înțelegerea business, execuția browser-ului sau completitudinea semantică.

</details>

<details>
<summary>Referințe — surse și controale native</summary>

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
- **Proveniență.** Revizia `1.0.0-g2-t4` are propriul inventar de surse și propriile teste native Node. Publicația Java are un binar și o înregistrare de proveniență separate.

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
<summary>Comenzi — calificarea componentei și împachetare</summary>

```powershell
node --test toolkit/toolkit.test.mjs toolkit/native-test-reports.test.mjs toolkit/quality-profile.test.mjs
node toolkit/pack-toolkit.mjs --out ../target/governance/tools-candidate --version 1.0.0-g2-t4
```

Rulează comenzile din modulul producătorului. Directorul de ieșire trebuie să fie nou. Publicarea sigilează separat sursele canonice și dovezile native înaintea distribuirii arhivei, loader-ului și descriptorului.

</details>

## Configurația comună pentru analiza Java

[Profilul de calitate](bundle/tools/quality/rulesets.mjs) reproduce cele opt verificări Checkstyle și cele cinci categorii PMD din ATF_AI și Whist. Fiecare proiect alege pachetul Java pentru `LoosePackageCoupling`. Comanda `check` identifică primul rând diferit în fiecare fișier. `emit` creează un director nou pentru compararea configurațiilor.

<details>
<summary>Comenzi pentru verificare și generare</summary>

```powershell
node toolkit/bundle/tools/quality/rulesets.mjs check $configDirectory $couplingPackage
node toolkit/bundle/tools/quality/rulesets.mjs emit $newDirectory $couplingPackage
```

</details>
