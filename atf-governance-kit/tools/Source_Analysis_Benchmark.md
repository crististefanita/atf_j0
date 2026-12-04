<a id="source-analysis-comparison"></a>
# Comparația analizei surselor

Ambele moduri folosesc același profil neutru de responsabilitate, fără admiteri specifice proiectului pentru fațade sau SDK-uri imuabile. Constatările compară echivalența mecanismelor; adaptoarele native ale fiecărui proiect califică separat politica și verdictul efectiv.

GOV-006 compară același inventar admis de fișiere în două JVM-uri noi. Modul per fișier creează o operație de compilator pentru fiecare sursă. Modul în lot creează una singură pentru întreaga invocare. Ambele execută aceeași proiecție de fapte și aceleași reguli pentru implementările vechi.

| Măsură | Acceptanță |
| --- | --- |
| Căi admise și hash-uri ale surselor | Identice înainte și după ambele moduri |
| Digest-uri ale faptelor și constatărilor | Identice în ambele moduri |
| Operații reale ale compilatorului | Numărul fișierelor față de exact una |
| Timp scurs | Dovadă observată; fără prag de succes dependent de calculator |
| Suma vârfurilor pool-urilor heap | Suma vârfurilor raportate; nu memoria heap simultană sau RSS-ul procesului |

Folosiți JAR-urile publicate Governance Kit și Core în classpath. Compilați sursa cu Java 21, apoi rulați fiecare mod într-o JVM separată, cu aceleași setări de heap. Transmiteți rădăcina proiectului și un fișier UTF-8 nevid, cu căi Java explicite relative la proiect, câte una pe linie. Păstrați inventarul, hash-urile fișierelor, identitatea runtime-ului, comenzile și rezultatele JSON originale lângă recipisa calificării, în afara surselor proiectului.

```text
SourceAnalysisBenchmark per-file <project> <inventory.txt>
SourceAnalysisBenchmark batch <project> <inventory.txt>
```

Măsurarea completează controalele native pentru sintaxă invalidă, admitere, numele fișierelor, poziții și invocări noi. Nu înlocuiește acceptanța proiectului și nu afirmă o accelerare fixă pe alte calculatoare.

[Recipisa JSON originală](evidence/benchmark.json) păstrează măsurătorile, amprentele surselor și limitele calificării pentru publicarea g2 r2.
