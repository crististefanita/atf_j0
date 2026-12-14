# Feedback pentru dovezile din rapoartele Android

<a id="at-a-glance"></a>
<a id="pe-scurt"></a>
<a id="decision-and-boundary"></a>
<a id="decizie-și-boundary"></a>
## Pe scurt

Reporting deține publicarea neutră și probele pe sursă și JAR. J4 deține captura pe dispozitiv și acceptanța aplicației. J1 coordonează predarea către consumator.

<a id="observation-routes-and-large-publication-follow-up"></a>
<a id="rute-de-observație-și-urmărirea-publicațiilor-mari"></a>
## Rute de observație

**Deschis · Reporting Tests.** Compară o captură media explicită cu THEN fără comparații. Exercită fluxurile individual și unificat, cu intrări exclusiv OBSERVE. Închide când probe independente arată ce rută publică imaginea și verdictul și ce rută respinge intrările nesusținute.

<a id="report-setup-media-completeness---sample-set-only-with-average"></a>
<a id="report-setup-media-completeness--probă-setup-numai-cu-media"></a>
## REPORT-SETUP-MEDIA-COMPLETENESS

**Deschis · Reporting Tests.** Setup transmite imaginea primită către cerere. [Proba de paritate](../../../atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/lifecycle/UiSetupFallbackParityComponentTest.java) furnizează și alte dovezi.

Califică setup-ul exclusiv media pe sursă și JAR fizic, în ambele renderere. Verifică identitatea PNG și revenirea din viewer la responsabilul corect.

<a id="report-ui-assertion-full-evidence-133---long-values-captured-prior-to-forecast"></a>
<a id="report-ui-assertion-full-evidence-133--valori-lungi-capturate-înainte-de-preview"></a>
<a id="full-assertion-capture--caller-and-renderer-responsibilities"></a>
<a id="capturarea-integrală-a-aserțiunilor--responsabilitățile-callerului-și-rendererului"></a>
## Acceptanța Android

J4 verifică captura de pe dispozitiv înainte de previzualizare și redeschide fiecare valoare integrală în comparația originală. [Contractul Reporting](../../reporting/ATF_Reporting_Contract.md#assertion-value-budget) și [calificarea producătorului](../../../release/reporting-ui-assertions/README.md) acoperă limita comună.

<a id="provenence-of-ui-shares"></a>
<a id="proveniența-acțiunilor-ui"></a>
<a id="mandatory-requirements"></a>
<a id="cerințe-obligatorii"></a>
<a id="j0-minimum-sample-matrix"></a>
<a id="matricea-minimă-de-probă-j0"></a>
<a id="generic-and-handoff-retention"></a>
<a id="restanță-generică-și-handoff"></a>
<a id="report-publication-memory-131---full-copies-of-the-publication"></a>
<a id="report-publication-memory-131--copii-integrale-la-publicare"></a>
<a id="report-action-full-evidence-132---expected--observed-beyond-the-forecast"></a>
<a id="report-action-full-evidence-132--expectedobserved-dincolo-de-preview"></a>
## Contracte comune

[Captură compusă](../../reporting/ATF_Inline_Audit_Contract.md#composite-screenshot-evidence) · [Atribuirea UI](../../../atf-reporting/README.md#neutral-ui-attribution-and-failure-ownership) · [Valorile ACTION și OBSERVE](../../../atf-reporting/README.md#actionobserve--preview-și-valori-complete)

[Criteriul de volum](../ATF_Reporting_Feedback.md#report-component-fragments--costul-multor-corpuri-mici) urmărește măsurarea generică a rendererului. Volumul specific dispozitivului și HTML-ul detașat rămân în acceptanța J4.
