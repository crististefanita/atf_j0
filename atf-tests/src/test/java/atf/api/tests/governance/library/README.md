# Guvernanță comună — politica locală

## Pe scurt

Librăria deține algoritmii comuni; modulul local deține inventarul obligatoriu,
profilul documentației și selecția JUnit. Niciun wrapper nu înlocuiește probele
native sau regulile specifice proiectului.

```mermaid
flowchart LR
    Library["Algoritmi comuni"] -->|livrează| Wrapper["Wrapper local"]
    Policy["Politică locală"] -->|configurează| Wrapper
    Wrapper -->|produce| Finding["Diagnostic util"]
```

<details>
<summary>Legendă — aceeași regulă, responsabilități distincte</summary>

- Librăria implementează parsarea și regulile portabile.
- Politica locală declară fișierele obligatorii, limba și excepțiile aprobate.
- Wrapperul păstrează selecția JUnit și mesajele cu fișier, linie, regulă și remediu.

</details>

## Granița de responsabilitate

| Contract | Owner | Dovadă locală |
|---|---|---|
| stil, densitate, structură, diagrame și linkuri | `atf-governance-kit` | wrapper-ele documentației și fixture-urile păstrate |
| fișiere incluse, limba și orientarea README | consumerul | `DocumentationGovernanceSupport`, politica de limbă |
| module declarate și publicarea sursă/binar | consumerul | `GovernanceDeployment`, testul de adopție |
| afirmații despre aplicație, biblioteci și UI | ownerul local | testele factuale și arhitecturale existente |
| rădăcină validă și surse obligatorii populate | consumerul | `ProjectSourceScopeGovernanceTest` |

## Extensii și refuzuri

- O regulă reutilizabilă intră în librărie împreună cu fixture invalid și reparat.
- O regulă locală rămâne lângă owner: descrie motivul, inventarul, diagnosticul și selecția din suită.
- Un profil explicit poate configura limba sau legenda; nu ascunde un document lipsă ori un gate dezactivat.
- Producătorul sursă păstrează navigarea spre indexul workspace-urilor; consumerii păstrează povestea proprie, inventarul modulelor și afirmațiile despre bibliotecile consumate.
- Verificările de sursă cer o rădăcină de proiect recunoscută și fișiere Java ale proiectului. Controlul de limbă citește și scripturile modulului.
- Controlul importurilor Reporting cere surse de test când reactorul deține suita Reporting. Un consumator binar poate omite suita prin declarația de distribuție.

Profilul curent al producătorului sursă este `ADJACENT`: păstrează corpul legendelor aprobate și
impune legenda colapsată imediat lângă diagramă. Consumerul folosește `COMPOSITE`, cu
bullets și proză limitată; alți apelanți folosesc `BULLET_ONLY`. Înăsprirea unui profil
aprobat cere probe proprii invalide și reparate, fără schimbări implicite la migrare.

## Diagnostic și remediu

| Simptom | Interpretare | Acțiune |
|---|---|---|
| `DOC-STYLE-*`, `DOC-PROSE-*` | documentul încalcă regula comună | corectează conținutul; păstrează fixture-ul negativ |
| `DOC-DIAG-*`, `DOC-LEGEND-*` | diagrama sau legenda nu respectă profilul declarat | simplifică relațiile și explică legenda lângă diagramă |
| `GOV-ROOT`, `SOURCE-INVENTORY-EMPTY` | gate-ul nu are un proiect valid și surse de verificat | repară rădăcina și intrările, fără excluderi implicite |
| `GOV-CODESOURCE`, `GOV-PUBLICATION` | codul încărcat nu este publicația selectată | restabilește perechea JAR/POM și proveniența ei |

Testul de adopție execută un exemplu invalid și reparat în motorul importat,
verifică originea fizică a clasei și refuză implementări paralele în namespace-ul
comun. Aceste dovezi completează regresiile native; nu certifică randarea HTML
sau un flux al aplicației.

## Ghiduri

- [Contractul librăriei comune](../../../../../../../../../docs/governance/ATF_Governance_Library.md)
- [Publicația selectată](../../../../../../../../../lib/README.Governance.md)
- [Modulul de guvernanță](../../../../../../../../README.md)
