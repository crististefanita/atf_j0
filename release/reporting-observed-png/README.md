# Ownerul capturii PNG observate

## Pe scurt

Fixture-ul atribuie ordinaluri distincte unor checkpointuri cu același titlu și folosește două PNG-uri valide. Inspectorul compară ownerul declarat, acțiunea observată, legenda și octeții originali în Extent și fallback.

| Dovadă | Ce verifică |
|---|---|
| [Recipisa de calificare](verification.json) | Revizia și arhiva sursei, JAR/POM candidat, rezultatele native și rularea clientului din catalog |
| [Rapoartele Extent și fallback](samples.zip) | Rapoartele sintetice originale generate pe JAR-ul fizic |
| [Proba component permanentă](../../atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/inspection/profile/ObservedScreenshotProfileComponentTest.java) | Captura lipsă, legenda sau ownerul străin, octeții invalizi ori înlocuiți, schimbul între PNG-uri, acțiunea greșită sau ambiguă și referința canonică greșită |

[Contractul capturii observate](../../docs/reporting/ATF_Inline_Audit_Contract.md#observed-png-ownership)
