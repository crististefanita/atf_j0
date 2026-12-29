<a id="atf-best-practices--index-and-governance"></a>
<a id="bune-practici-atf--index-și-guvernanță"></a>
# Bune practici ATF — index și guvernanță

Acesta este punctul de intrare pentru regulile transversale ATF. Nu duplică reguli de cod sau reguli editoriale; trimite către documentul care deține fiecare contract. Contractele stabile sunt protejate de testele și guard-urile lor, iar feedback-ul rămâne registrul dinamic al gap-urilor.

<a id="at-a-glance"></a>
<a id="pe-scurt"></a>
## Pe scurt

Regulile se împart în trei proprietari: cod și arhitectură, documentație și feedback dinamic. Fiecare regulă stabilă are un singur owner și o dovadă verificabilă.

<a id="choosing-a-document"></a>
<a id="cum-alegi-documentul"></a>
## Cum alegi documentul

| Întrebarea | Document owner | Conține |
|---|---|---|
| Cum proiectez modulele, clasele și testele? | [README_Atf_CodeBestPractices.md](README_Atf_CodeBestPractices.md) | OOP, boundary-uri, modele, constante, CSS/JavaScript, layere de test |
| Cum aleg layer-ul și dovedesc o schimbare? | [ATF_TestingStrategy.md](../execution/ATF_TestingStrategy.md) | matrice module × layer, proof UI/API și selecția testelor |
| Cum scriu și mențin documentația? | [README_Atf_DocumentationBestPractices.md](README_Atf_DocumentationBestPractices.md) | structură, diagrame, tabele, naming, feedback și linkuri |
| Ce gap-uri sunt încă active? | [feedback/README.md](../feedback/README.md) | ToDo-uri, owneri și criterii de închidere |
| Care este arhitectura modulelor? | [ATF_Architecture.md](../architecture/ATF_Architecture.md) | module, dependențe și direcția boundary-urilor |
| Cum se verifică build-ul și sincronizarea? | [ATF_Build_And_Execution_Safety.md](../execution/ATF_Build_And_Execution_Safety.md) | staging, build, browser gate și sync live |

<a id="shared-rule-stable-contract-dynamic-feedback"></a>
<a id="regula-comună-contract-stabil-feedback-dinamic"></a>
## Regula comună: contract stabil, feedback dinamic

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Live[Cod + POM + teste live] -->|stabilește| Contract[Contract stabil]
    Contract -->|alimentează| Gate[Test sau guard]
    Gate -->|documentează| Owner[README owner]
    Gate -. gap reproductibil .-> Feedback[Feedback activ]
    Feedback -. dovadă nouă .-> Live
```

<details>
<summary><strong>Legendă — ce rămâne stabil și ce se actualizează</strong></summary>

- codul și testele live sunt sursa de adevăr;
- README-ul ownerului descrie comportamentul stabil;
- testul sau guard-ul protejează afirmația;
- feedback-ul păstrează numai ce mai trebuie decis sau implementat și se poate
  actualiza, restrânge sau închide dinamic;
- README-urile normative și testele-gate existente nu se schimbă incidental;
  schimbarea lor cere cerință, aprobare, motiv și dovadă nouă;
- rezultatele unui run nu devin documentație permanentă.

</details>

<a id="quick-checklist"></a>
<a id="checklist-rapid"></a>
## Checklist rapid

- [ ] Am identificat owner-ul înainte să schimb codul sau documentația.
- [ ] Regula există într-un singur document normativ.
- [ ] Există test, guard sau criteriu de acceptare verificabil.
- [ ] Nu am modificat un README normativ sau un gate existent fără scope și
      aprobare explicită.
- [ ] Nu am introdus cale absolută, timestamp, nume de artifact sau număr de
      teste care poate deveni învechit.
- [ ] Feedback-ul conține doar gap-ul rămas, nu o copie a regulii închise.
- [ ] Linkurile sunt relative și rezistă mutării checkout-ului.

Pentru implementare se citește documentul ownerului, apoi README-ul modulului afectat. Acest index trebuie să rămână scurt și stabil.

<a id="verifying-the-rule-at-its-owner"></a>
<a id="verificarea-regulii-la-owner"></a>
## Verificarea regulii la owner

| Ce schimbi | Probă de pornire | Limită |
|---|---|---|
| Cod și boundary | [WholeAtfGovernanceSuiteTest](../../atf-tests/src/test/java/atf/api/tests/governance/WholeAtfGovernanceSuiteTest.java) | verifică regula guvernată, nu toate comportamentele aplicației |
| README și legende | [Validatorii documentari](README_Atf_DocumentationBestPractices.md#verificarea-editorială-la-owner) | structura validă cere în continuare confruntare cu sursa live |
| Test protejat | [Politica testChanges](../../atf-tests/README.md#guvernanța-schimbării-testelor) | o schimbare editorială nu autorizează relaxarea testului |

Gate-ul se execută în [TMP](../execution/ATF_Build_And_Execution_Safety.md), prin comanda [ATF Tests](../../atf-tests/README.md#verificare-rapidă). Nu copiați checklist-ul în README-ul fiecărui modul; documentați acolo doar aplicarea lui concretă.
