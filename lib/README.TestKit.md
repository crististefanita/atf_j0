<a id="test-kit--junit-classification-and-audit"></a>
<a id="test-kit--clasificare-și-audit-junit"></a>
# Test Kit — clasificare și audit JUnit

<a id="at-a-glance"></a>
<a id="pe-scurt"></a>
## Pe scurt

Kit oferă adnotări, comparații evaluate și lifecycle neutru. JAR-ul nu pornește browser, broker ori ADB și nu publică singur Extent.

| Nevoie | API și limită |
|---|---|
| Nivelul testului | `@AtfUnitTest`, `@AtfComponentTest`, `@AtfIntegrationTest`, `@AtfE2eTest`; clasificare, fără lansare automată. |
| Comparații auditabile | `RecordedAssertions`; verdictul JUnit precede preview-ul 240, care păstrează perechile Unicode complete. |
| Aserțiuni JUnit existente | `AuditedAssertions` în scope-ul adaptorului; diagnostic lazy, identitate și cauză originale. Apelurile JUnit directe nu devin automat auditabile. |
| Valori integrale | `AssertionValueDisplay` poate primi un observer `Projection` cu rol expected/actual și text redactat, înainte de preview; consumerul deține retenția. |
| Faze și cleanup | `ComponentAuditExtension` / `ComponentAuditAdapter`, `TestRunInitialization`, `FailureAwareCleanup`. |
| Politici și resurse | Resolverele `Atf*Policy`; `readResourceUtf8` pentru classpath/JAR, `requiredPath` pentru fișier real. |

<a id="minimal-example"></a>
<a id="exemplu-minim"></a>
## Exemplu minim

Adaptorul deține recorderul și publică rezultatul; o nepotrivire păstrează excepția JUnit originală:

```java
import atf.testkit.assertions.RecordedAssertions;

public static void verifyState(RecordedAssertions audit, String actual) {
    audit.equals("State", "ready", actual);
}
```

<a id="scope-and-integration"></a>
<a id="scope-și-integrare"></a>
## Scope și integrare

- Dependență `atf.api:atf-test-kit` cu versiunea `atf.testkit.version` din POM-ul proiectului. Folosiți scope test în modulele aplicației; compile este justificat numai pentru suportul main al unui modul de test. Nu includeți Kit în APK/aplicație.
- JUnit Jupiter API și Jackson sunt tranzitive. Runnerul declară motorul `junit-jupiter-engine` și selecția sa; adnotarea de nivel nu înlocuiește `@Test` ori extensia consumerului.
- Pentru Extent: adaptorul trimite checks către `AssertionAuditReport`; `AssertionAuditRun` deține sesiunea comună. Kit nu copiază rendererul. [Integrare Reporting](README.Reporting.md#scope-și-integrare).
- Sanitizer-ul se injectează prin `AssertionValueDisplay` înainte de preview. Comparația rulează o dată; valorile stocate sunt limitate și nu constituie arhivă integrală. Unitățile pure își păstrează politica proprie.
- Scope-urile și resursele sunt per invocare; închideți-le și păstrați cauza inițială. Politicile globale nu devin izolate între cititori externi printr-un lock local.

`AtfTestKitConfigurationLoader` verifică și subdirectorul `config` al fiecărui strămoș pentru `atf-test-kit.yaml/yml` sau `atf.yaml/yml`. Căile rămân relative la YAML implicit; `testKit.baseDirectory: project` selectează părintele lui `config`, păstrând containment-ul surselor/resurselor.

---

Mentenanță, cod, teste și feedback: [atf_j0](README.md#mentenanță-și-feedback).

<a id="real-junit-launch-plan"></a>
<a id="planul-real-al-lansării-junit"></a>
## Planul real al lansării JUnit

Pachetul `atf.testkit.launch` observă sesiunea launcherului prin SPI-ul public `LauncherSessionListener`. Nu execută teste și nu deschide resurse consumer. `TestLaunchContext.capture(context)` returnează un `Optional<TestLaunchSnapshot>` imuabil pentru invocarea curentă: selectorii cererii, inventarul filtrat din `TestPlan`, numărul descoperit inițial și înregistrările dinamice la captură.

- Asocierea cererii folosește identitatea configurației planului; o cerere
  străină sau indisponibilă nu înlocuiește proveniența planului executat.
- Suitele transmit contextul exterior numai descendenților reali. Lansările
  independente, repetate și concurente își păstrează scope-ul și cleanup-ul.
- Numărul descoperit include teste dezactivate și exclude înregistrările
  dinamice ulterioare; nu reprezintă numărul de teste trecute sau executate.
- Dacă observerul SPI este dezactivat, captura este absentă. Pentru un plan
  descoperit într-o altă sesiune, inventarul și numărul rămân disponibile, iar proveniența selectorilor spune explicit că cererea nu este disponibilă.
- Dependența `junit-platform-launcher` este opțională; consumerul care lansează
  testele o furnizează. Biblioteca nu depinde de Reporting, UI sau consumeri.

`TestLaunchPlanComponentTest` probează selecții directe și filtrate, scope-uri imbricate/concurente, planuri executate ulterior, teste dezactivate, înregistrări dinamice și absența punții.

[Ghidurile de integrare ale consumerilor](README.md#consumer-guides).
