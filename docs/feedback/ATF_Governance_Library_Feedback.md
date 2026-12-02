# Governance Kit — feedback activ

## Pe scurt

Algoritmii portabili și distribuirea lor sunt întreținuți la producător. [Contractul bibliotecii](../ATF_Governance_Library.md) păstrează regulile livrate, iar [baseline-ul verificat](../ATF_Test_Changes_Baseline.md) închide controlul adoptării fără a duplica cerințele rezolvate.

## GOV-006 — analiza surselor în loturi

Verificarea absenței surselor comune paralele creează câte un context javac pentru fiecare fișier. Execuțiile complete au măsurat 55–96 de secunde pentru acest control, în condiții de sarcină concurentă.

| Prioritate / 100 | Maturitate / 100 | Criteriu de închidere |
|---:|---:|---|
| 74 | 84 | Reutilizarea API-ului comun de parsare în loturi, cu aceleași fișiere admise, poziții și verdicte |

- Comparați separat timpul și memoria, pe același inventar și aceeași selecție nativă.
- Păstrați refuzul inventarului gol, raportarea fișierului invalid și fixture-urile negative/reparate.
- Nu reduceți inventarul obligatoriu pentru a obține un timp mai mic; nu este necesară extinderea scenariilor aplicației.
