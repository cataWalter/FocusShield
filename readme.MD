***

# 🛡️ FocusShield - FOSS Dopamine Detox & App Blocker

![Android](https://img.shields.io/badge/Platform-Android-3DDC84?style=flat-square&logo=android)
![Kotlin](https://img.shields.io/badge/Language-Kotlin-7F52FF?style=flat-square&logo=kotlin)
![License](https://img.shields.io/badge/License-GPL%20v3-blue.svg?style=flat-square)
![Open Source](https://img.shields.io/badge/100%25-Open_Source-green?style=flat-square)

**FocusShield** è un'applicazione Android nativa e 100% Open Source progettata per aiutarti a riprendere il controllo del tuo tempo. È l'alternativa gratuita, senza pubblicità e attenta alla privacy ad app costose come *Opal*, *AppBlock* o *Freedom*.

## 🤔 Il Problema
Le attuali app di "Dopamine Detox" sul Play Store spesso:
1. Richiedono abbonamenti annuali costosi (50-100€/anno) per funzioni basilari.
2. Vendono o tracciano i tuoi dati di utilizzo delle app.
3. Sono troppo facili da disattivare quando hai un calo di motivazione.

## 💡 La Soluzione
FocusShield gira **interamente offline**. Nessun dato lascia mai il tuo dispositivo. Utilizza le API di sistema più profonde di Android (Kotlin nativo) per garantire che i blocchi che imposti non possano essere aggirati facilmente.

---

## ✨ Funzionalità Principali (Come funziona)

### 1. 🕒 Sessioni di Blocco Programmato
* Crea routine personalizzate (es. "Lavoro", "Studio", "Pre-Sonno").
* Seleziona quali app o categorie bloccare durante queste finestre temporali.
* Quando provi ad aprire un'app bloccata, FocusShield la chiude istantaneamente e mostra una schermata di sovrapposizione (Overlay) che ti ricorda il tuo obiettivo.

### 2. 🔒 Modalità Severa (Strict Mode)
Il cuore dell'app. Una volta avviata una sessione in Modalità Severa:
* È **impossibile** annullare il blocco prima dello scadere del timer.
* FocusShield impedisce l'accesso alle Impostazioni di Sistema per forzare la chiusura dell'app.
* *(In sviluppo)* Prevenzione della disinstallazione dell'app durante una sessione attiva.

### 3. 🎯 Blocco "Chirurgico" (Addio Infinite Scroll)
Non vuoi bloccare l'intera app, ma solo le distrazioni? Grazie ai Servizi di Accessibilità, FocusShield può rilevare l'interfaccia dell'app in uso:
* **Esempio:** Puoi aprire *Instagram* per rispondere ai Direct Messages, ma se clicchi sulla tab dei *Reels*, FocusShield blocca lo schermo.
* **Esempio:** Puoi usare *YouTube* per cercare un tutorial, ma la tab *Shorts* è bloccata.

### 4. 📊 Statistiche Private e Locali
* Visualizza il tempo speso sulle app tramite grafici intuitivi.
* Monitora i tuoi "tentativi di sgarro" (quante volte hai provato ad aprire TikTok durante il blocco).
* Tutto elaborato localmente tramite database SQLite integrato.

---

## 🛠️ Sotto il cofano (Architettura Tecnica)

FocusShield è sviluppata interamente in **Kotlin**. Si è scelto lo sviluppo nativo rispetto a framework cross-platform (come Flutter o React Native) perché un App Blocker efficace richiede un'integrazione profonda con il sistema operativo Android.

**API Android Utilizzate:**
*   `AccessibilityService`: Essenziale per il "Blocco Chirurgico". Permette a FocusShield di leggere gli elementi UI sullo schermo (es. il bottone "Reels" di Instagram) e simulare azioni o bloccare specifiche sezioni di un'app.
*   `SYSTEM_ALERT_WINDOW` (Draw over other apps): Utilizzata per disegnare la schermata di blocco a tutto schermo sopra le app distruttive, impedendone l'uso.
*   `UsageStatsManager`: Per raccogliere le statistiche sul tempo di utilizzo delle app per i grafici interni, senza richiedere permessi root.
*   `Foreground Services`: Un servizio in background persistente, legato a una notifica silenziosa, per evitare che il sistema operativo (es. le ottimizzazioni batteria di MIUI o OneUI) uccida FocusShield mentre un blocco è attivo.

**Tech Stack UI & Dati:**
*   **UI:** Jetpack Compose (Material Design 3).
*   **Database:** Room (SQLite) per salvare routine, log e statistiche.
*   **Architettura:** MVVM (Model-View-ViewModel) con Coroutines & Flows per operazioni asincrone.

---

## 🚀 Come installare e testare localmente

### Prerequisiti
*   Android Studio (Iguana o superiore).
*   Dispositivo fisico o Emulatore con Android 8.0 (API 26) o superiore.

### Setup
1. Clona il repository:
   ```bash
   git clone https://github.com/tuo-username/FocusShield.git
   ```
2. Apri il progetto in Android Studio.
3. Attendi la sincronizzazione di Gradle.
4. Clicca su **Run** (Shift + F10).

> **Nota per i tester:** Al primo avvio, l'app richiederà diversi permessi sensibili (Accessibilità, Sovrapposizione schermo, Accesso ai dati di utilizzo). È il comportamento normale per far funzionare il motore di blocco.

---

## 🗺️ Roadmap (Prossimi sviluppi)
- [ ] Rilascio v1.0 stabile (Gestione Sessioni e Overlay base).
- [ ] Implementazione del Device Admin Permission per impedire la disinstallazione.
- [ ] Implementazione filtri "Chirurgici" (Reels, Shorts, TikTok feed).
- [ ] Modalità "Pomodoro" integrata con blocco app.
- [ ] Widget per la Home Screen (Quick block start).
- [ ] Esportazione dei dati in CSV.

---

## 🤝 Contribuire
Questo progetto è Open Source e vive grazie alla community! 
Cerchiamo aiuto in particolare per:
*   Migliorare la UI/UX tramite Jetpack Compose.
*   Testare la sopravvivenza in background su dispositivi aggressivi (Xiaomi, Oppo, Huawei).
*   Tradurre l'app in altre lingue.

Leggi le nostre [Linee guida per la contribuzione](CONTRIBUTING.md) prima di aprire una Pull Request.

## 📄 Licenza
Distribuito sotto licenza **GPL-3.0**. Nessuna pubblicità, nessun tracciamento cloud, codice libero per sempre. Vedi il file `LICENSE` per maggiori informazioni.