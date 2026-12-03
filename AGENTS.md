# AGENTS.md

## Scopo
API REST AccessDesk (richieste di accesso software, autenticazione JWT, PostgreSQL; demo su H2 in memoria o su Neon col profilo `demo,neon`).

Progetto di studio concluso il 3 dicembre 2026. Il resoconto finale è in `src/main/docs/05-consegna.md`.

## Fonti di verità
Il codice e la configurazione del repository sono la verità tecnica. `README.md` presenta lo stato pubblico e lo stato delle verifiche; non dichiarare verificato ciò che non lo è.

## Regole operative
- **Documentazione sempre allineata.** Ogni modifica (codice, struttura, stato, decisione, versione) aggiorna nella stessa PR tutti i documenti che la riguardano: `README.md`, questo file e la scheda Notion del progetto. Se cambiano versione, stato, descrizione o schema del progetto, controllare anche la sua scheda nel portfolio (`fabio-zagaria-portfolio`: dati in `portfolio-angular/src/app/data`, `README.md` e `docs/CONTEXT.md`). Prima di dichiarare finito un lavoro, passare in rassegna l'elenco e dire per ciascun documento se è stato aggiornato o perché non serve. Una modifica senza documenti allineati non è Done.
- Niente commit, push, merge o deploy senza autorizzazione esplicita del proprietario.
- Nessun segreto, password o token nel repository.
