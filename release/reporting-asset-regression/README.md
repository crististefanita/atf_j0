# Contractele de regresie pentru resursele Reporting

## Pe scurt

Inventarul a rulat pe arhivele calificate j33 și j34 și pe clasele reactorului curent. Arhiva j34 și reactorul au produs aceleași măsurători.

Fiecare celulă arată octeții din sursa nativă și din copia publicată. Resursa pentru layoutul tabelelor explică diferența din inventarul total între j33 și j34.

| Buget | j33 | j34 | Plafoane |
|---|---:|---:|---:|
| JavaScript | 142,256 / 118,603 | 142,625 / 118,866 | 144,000 / 120,000 |
| CSS | 138,332 / 117,083 | 138,332 / 117,083 | 140,000 / 120,000 |
| Total | 280,588 / 235,686 | 280,957 / 235,949 | 282,000 / 237,000 |
| `extent-evidence-table-layout` | 12,872 / 10,814 | 13,241 / 11,077 | 13,241 / 11,077 |
| `duration-aggregation` | 5,689 / 4,935 | 5,689 / 4,935 | 5,689 / 4,935 |
| `duration-projection-views` | 6,318 / 5,204 | 6,318 / 5,204 | 6,318 / 5,204 |
| `fallback-navigation` | 3,715 / 3,353 | 3,715 / 3,353 | — / 3,353 |

Limitele păstrează o marjă mică pe format și pe total. Resursele afectate folosesc plafoanele măsurate în j34. Mutațiile pentru navigarea fallback și tabelul de dovezi adaugă câte un octet publicat și cer exact abaterea resursei mutate.

- [Rezultatele native și identitatea pachetelor](verification.json)
- [Contractul de buget și interacțiune](../../atf-reporting-tests/README.md#budget-of-published-assets)
