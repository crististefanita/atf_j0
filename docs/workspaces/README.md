<a id="atf-java--executive-overview"></a>
<a id="atf-java--prezentare-executivă"></a>
# ATF Java — indexul workspace-urilor

## Pe scurt

J0 întreține cele șapte biblioteci enumerate mai jos. Fiecare proiect documentează domeniul aplicației și dovezile sale de acceptanță.

| Workspace | Domeniu | Punct de intrare |
|---|---|---|
| J0 | 13 module sursă pentru Core, Reporting, Console, Mock, Test Kit, Debug UI și Governance Kit | [Atlasul sursei](../architecture/ATF_Context_Atlas.md) |
| J1 | 5 module locale pentru Shop/AutoEx, cu șapte perechi de biblioteci | [Documentația proiectului](https://github.com/crististefanita/atf_j1/blob/main_RO/docs/README.md) |
| J2 · WIP | 5 module; cozi și mesaje Kafka/Eventuate, fără UI/Debug UI | [Documentația proiectului](https://github.com/crististefanita/atf_j2/blob/HEAD/docs/ATF_Context_Atlas.md) |
| J3 | 4 module; transcriere audio în engleză | [Documentația proiectului](https://github.com/crististefanita/atf_j3/blob/main/docs/architecture/ATF_Speech_Architecture.md) |
| J4 | 4 module Maven în configurația implicită pentru Whist Lab și testarea Android | [Documentația proiectului](https://github.com/crististefanita/whist/blob/main_RO/docs/README.md) |
| J5 | 2 module; Rentz Lab și teste offline | [Documentația proiectului](https://github.com/crististefanita/rentz/blob/main/README.md) |
| J6 | 5 module; Hold’em Lab | [Documentația proiectului](https://github.com/crististefanita/atf_j6/blob/main/README.md) |
| J7 | 1 modul Maven; Chess Lab și consumul bibliotecilor ATF | [Documentația proiectului](https://github.com/crististefanita/chess/blob/main_RO/README.md) |
| J8 | 10 module pentru adaptoare UI JUnit care folosesc Core, Reporting și Governance Kit | [Documentația proiectului](https://github.com/crististefanita/atf_j8/blob/HEAD/README.md) |

## Ownership și limite

- Implementările bibliotecilor și testele native rămân în J0; fiecare consumer își deține adaptoarele, configurația și așteptările aplicației.
- Numărul modulelor descrie structura reactorului, nu acoperirea testelor sau acceptanța. Un rezultat de build sau mock nu certifică un serviciu extern, broker, dispozitiv sau model speech.
- Consultă documentația curentă a proiectului pentru domeniul său; aici nu se colectează istorice de livrare sau dovezi ale rulărilor.

## Contracte conexe

- [Mentenanța bibliotecilor și feedback](../../lib/README.md)
- [Procedura de sincronizare a workspace-urilor](../execution/ATF_Workspace_Synchronization.md)
- [Prezentarea proiectului J0](../../README.md)
