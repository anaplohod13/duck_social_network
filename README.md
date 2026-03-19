# Retea sociala - MAP

Acesta este un proiect realizat pentru laboratorul de Metode Avansate de Programare.

Aplicatia reprezinta o retea sociala in care utilizatorii (persoane si rate) pot interactiona intre ei.

---

## Functionalitati

- adaugare si stergere utilizatori
- prietenii intre utilizatori
- chat intre utilizatori
- cereri de prietenie (accept / respingere)
- carduri cu rate
- evenimente (curse)

---

## Evenimente si concurenta

Evenimentele (curse) ruleaza asincron folosind:
- ExecutorService
- CompletableFuture

Astfel aplicatia nu se blocheaza atunci cand ruleaza un eveniment.

---

## Tehnologii folosite

- Java
- JavaFX
- PostgreSQL
- JDBC

---

## Structura proiect

- domain - entitati
- repo - acces la baza de date
- service - logica aplicatie
- gui - interfata

---

## Rulare

1. se creeaza baza de date in PostgreSQL
2. se modifica datele de conectare din cod
3. se ruleaza clasa MainFx

---

## Observatii

Proiect realizat pentru laborator. Unele date (ex: parola DB) sunt puse direct in cod.