# 05 — Modalità di consegna

## Messaggio del senior

> «Ti assegno questo ticket come primo intervento autonomo. Non ti preparo controller, service, repository, entity, DTO o test: voglio vedere come strutturi tu il lavoro. Non cerco l'architettura più sofisticata, ma una soluzione piccola, leggibile e verificabile. Le funzionalità richieste sono quelle dei documenti; niente extra. A lavoro concluso faremo una code review ragionata.»

## Sequenza operativa richiesta

1. Crea il progetto Java/Spring Boot **da zero** nella repository contenente questi documenti.
2. Pianifica in autonomia classi, dipendenze, persistenza, sicurezza e gestione degli errori.
3. Implementa le funzionalità e le regole di business.
4. Verifica gli scenari del file `04-criteri-accettazione.md` e scrivi almeno due test automatici.
5. Completa il README con istruzioni per avvio e collaudo; non eliminare i riferimenti alla consegna.
6. Esegui commit con messaggi significativi. Quando è pronto, comunica la consegna.

## Cosa non è richiesto

Non servono UI, JWT, refresh token, invio email, Docker, pipeline CI/CD, logging avanzato, sistemi distribuiti o refactoring estetici. Non ampliare lo scope senza una necessità legata ai requisiti.

## Regola per la futura code review

La revisione avverrà **solo su richiesta dopo che avrai dichiarato il lavoro finito**. La revisione può valutare correttezza, sicurezza, naming, separazione responsabilità, uso di JPA, gestione delle transazioni e test. Il revisore **non deve modificare codice senza consenso**.

## Resoconto finale

AccessDesk, ticket IT-2026-014, è concluso come progetto di studio il 3 dicembre 2026. La [release ufficiale v0.1.0](https://github.com/fabiozagaria/accessdesk-api/releases/tag/v0.1.0) identifica il commit di consegna `d0a6d553c18ebf527bb30907e3313f2d39d131f1`.

Con JDK 21 e H2 sono passati i tre test API: lettura di una richiesta altrui (404), decisione vietata al dipendente (403) e approvazione del manager conservata dopo una seconda decisione (409). Maven ha contato 8 test, zero fallimenti, errori o salti. Due metodi JWT preesistenti sono esercizi vuoti.

Il collaudo finale copre decisioni sequenziali su H2. Restano fuori ambito PostgreSQL reale e decisioni concorrenti. Il totale dei 16 criteri originali superati non è stato accertato. Il dettaglio delle differenze rispetto al contratto originale (creazione 204, lettura altrui 404 e liste paginate) è nel [README](../../../README.md#endpoint-implementati).
