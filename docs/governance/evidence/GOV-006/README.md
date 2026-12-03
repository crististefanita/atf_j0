# Dovezi pentru analiza surselor GOV-006

## Pe scurt

[Receiptul complet](benchmark.json) compară analiza per fișier și în lot pe cinci inventare Java native capturate. Consemnează stabilitatea surselor, digest-urile faptelor și constatărilor, task-urile parserului, timpul și metricile observate de heap. Acceptanța locală a proiectelor rămâne separată.

| Înregistrare | Domeniu |
|---|---|
| [benchmark.json](benchmark.json) | Măsurătorile complete pe publicația g2 r2 calificată |
| Arhiva brută externă | Octeții surselor capturate, manifestele intrărilor și ieșirile originale ale proceselor |

## Interpretarea observațiilor

- Fiecare cohortă păstrează sursa capturată și digest-uri identice ale faptelor/constatărilor; task-urile parserului scad de la numărul fișierelor la unu.
- J8 nu arată îmbunătățirea timpului: 6.360 la 6.432 secunde. Celelalte câștiguri observate nu sunt praguri fixe sau promisiuni pentru altă gazdă.
- Cohortele mari folosesc aproximativ dublul sumei vârfurilor pool-urilor heap. Metrica `heapPoolPeakSumBytes` nu este RSS sau heap simultan activ.
- Profilul este neutru. Politicile proiectelor și protocoalele originale native/source-proof păstrează autoritatea acceptanței.

## Dovezi păstrate

Intrările brute și fișierele adiacente ale proceselor rămân în arhiva externă de revizie a apelantului; nu sunt copiate în acest depozit. Păstrează arhiva cu manifestul surselor și identitatea receiptului de mai jos. [Contractul bibliotecii](../../../ATF_Governance_Library.md) explică limita execuției.

<details>
<summary>Identitate — receipt și sursele brute externe</summary>

```text
Receipt SHA-256: 222f20f65a39a2a6b1eeeb98169f18d4599b59e8e1ea8e793dfead764b9c10ca
Raw-source archive manifest SHA-256: ebaedba44872f3ba19f65acc06664f13aa0bfbadf871dfa6d2cd14ff85384905
Raw-source files: 4406
```

Digest-ul surselor brute acoperă un manifest UTF-8 ordonat: cale relativă, NUL, SHA-256 de fișier cu litere mici și LF pentru fiecare fișier capturat. Identifică octeții surselor, nu execuția testelor native.

</details>
