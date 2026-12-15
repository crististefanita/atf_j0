# Distribuția Reporting

## Pe scurt

- [Dosarul Reporting curent](1.0.0-j35/README.md)
- [Reporting 1.0.0-j34](1.0.0-j34/README.md)
- [Reporting 1.0.0-j33](1.0.0-j33/README.md)
- [Reporting 1.0.0-j32](1.0.0-j32/README.md)
- [Calificarea J0 anterioară](../reporting-failure-audit/README.md)

[Indexul de release](index.json) leagă fiecare versiune de recipisă. Validează catalogul dintr-un checkout J0 care conține sursa fixată în Git.

```powershell
pwsh -NoProfile -File atf-tests/tools/reporting-release.ps1
```

<a id="reproduce"></a>
<a id="reproducere"></a>
## Reproducerea calificării

- Folosește directoare noi în afara checkout-ului live. Setează `JAVA_HOME` și `PATH` pentru fiecare JDK.
- Pregătește cache-ul de dependențe și pluginuri pentru Maven offline. Furnizează `-MavenCache` când cache-ul este în altă locație.

| Pas | Operator | Dovadă |
|---|---|---|
| Două builduri pe Temurin | [`reporting-build.ps1`](../../atf-tests/tools/reporting-build.ps1) · revizia sursei, versiunea și directorul de lucru | Doi arbori curați și o pereche JAR/POM identică octet cu octet |
| Consumă perechea | [`reporting-consumer.ps1`](../../atf-tests/tools/reporting-consumer.ps1) · directoarele de build și lucru, rutele `physical`, `physical-microsoft` și `j1` | Cazuri native, identitatea instrumentelor și a dependențelor. Ruta `j1` primește și depozitul și revizia J1. |
| Rulează clientul anterior | [`reporting-api-compatibility.ps1`](../../atf-tests/tools/reporting-api-compatibility.ps1) · `-RecordQualification`, ambele perechi și `atf-reporting/target` din al doilea build | Compatibilitate API și exemple Extent/fallback |
| Sigilează și validează | [`reporting-seal.ps1`](../../atf-tests/tools/reporting-seal.ps1) într-un catalog de pregătire, adaugă paginile celor două ediții și rulează [verificatorul și controalele](../../atf-tests/tools/reporting-release.tests.ps1) | Recipisă, dosar portabil și refuzul identităților modificate |
