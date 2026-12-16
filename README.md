# Workout Tracker – deník sportovních aktivit

Semestrální práce z předmětu **BMTA** – mobilní aplikace pro Android v Kotlinu.

**Autor:** Marek Pavlas

> **Stav:** hotovo – aplikace splňuje všechny body zadání.

## Anotace

Workout Tracker je mobilní aplikace pro Android, která slouží k zaznamenávání a sledování sportovních aktivit. Uživatel může přidávat, upravovat a mazat tréninky a přiřazovat je k druhu sportu (běh, kolo, posilovna, plavání…). Aplikace zobrazuje historii tréninků, umožňuje jejich vyhledávání a filtrování podle sportu a časového období a nabízí přehled celkového času, vzdálenosti a počtu tréninků za týden, měsíc a rok. Uživatel si může nastavit týdenní cíl a sledovat jeho plnění. Data se ukládají lokálně do databáze.

## Funkce

- [x] přidání, úprava a smazání tréninku (druh sportu, datum, délka, vzdálenost, kalorie, poznámka)
- [x] správa druhů sportu (vlastní název, ikona, jestli sport měří vzdálenost)
- [x] seznam tréninků s vyhledáváním a filtrováním podle sportu a období
- [x] detail tréninku (tempo, průměrná rychlost)
- [x] statistiky – celkový čas, vzdálenost a počet tréninků za týden / měsíc / rok, rozpis podle sportů, osobní rekordy
- [x] týdenní cíl (počet tréninků, minuty nebo kilometry) s ukazatelem plnění
- [x] nastavení – vzhled (podle systému / světlý / tmavý), výše týdenního cíle, ukázková data

## Zadání semestrální práce

Semestrální práce bude ve formě aplikace naprogramované v Kotlinu pro Android. Aplikace bude obsahovat veškeré náležitosti, které byly odpřednášeny. Aplikace může být jednoduchá hra, popř. jednoduchý systém pro správu obsahu (typu chatovací aplikace, ukládání údajů zadaných uživatelem atp.).

### Zápočet

- vypracovat zadané codelaby (není nutné odevzdávat)
- prezentace projektu při zkoušce

### Zkouška

Odevzdat funkční vlastní projekt vytvořený samostatně nebo ve dvojicích:

- aktivní účast všech členů týmu – v logu gitu bude vidět, jaké části student odevzdal
- použití architektury MVVM
- grafická část aktivity bude počítat s otočením a přepnutím do nočního režimu
- použití recycler view / lazy view
- načítání a ukládání dat do databáze nebo JSON souboru
- v zápočtovém týdnu tým prezentuje aplikaci v aktuálním stavu rozpracovanosti
- aplikaci lze odevzdat k datu zkoušky

## Jak aplikace splňuje požadavky

| Požadavek | Řešení |
|---|---|
| Git | vývoj po částech v samostatných commitech (databáze → seznam a formulář → statistiky a nastavení → správa sportů) |
| MVVM | každá obrazovka má vlastní ViewModel (`StateFlow` / Compose state), data jdou přes Repository do Room DAO |
| Otočení displeje | stav drží ViewModel, takže přežije otočení; na šířku je místo spodní lišty boční (`NavigationRail`), seznam a detail tréninku jsou vedle sebe a statistiky ve dvou sloupcích |
| Noční režim | světlé i tmavé barevné schéma Material 3, přepínač v Nastavení (podle systému / světlý / tmavý) |
| Recycler / lazy view | `LazyColumn` – seznam tréninků a sportů, `LazyRow` – filtry a výběr sportu |
| Databáze | Room (SQLite) – tabulky `sports` a `workouts` ve vazbě 1:N; nastavení v DataStore |

## Architektura

```
UI (Compose Screen) → ViewModel → Repository → Room DAO / DataStore
```

```
com.example.app
├── data
│   ├── local        Room: entity, DAO, AppDatabase
│   ├── repository   WorkoutRepository, SportRepository
│   ├── settings     SettingsRepository (DataStore)
│   └── AppContainer ruční dependency injection
├── ui
│   ├── workouts     seznam tréninků + filtry (na šířku i s detailem)
│   ├── detail       detail tréninku
│   ├── edit         formulář přidání/úpravy + validace
│   ├── stats        statistiky a týdenní cíl
│   ├── sports       správa sportů
│   ├── settings     nastavení
│   ├── navigation   NavHost a routes
│   ├── common       formátování, společné komponenty
│   └── theme        Material 3 téma (světlé + tmavé)
└── MainActivity, WorkoutApplication
```

## Databáze

- `sports(id, name, emoji, tracksDistance)`
- `workouts(id, sportId → sports.id, date, durationMinutes, distanceKm, calories, note)`

Při prvním spuštění se vloží 6 výchozích sportů. Ukázkové tréninky jdou přidat v Nastavení → Data.

## Technologie

- Kotlin, Android Studio
- Jetpack Compose, Material 3, Navigation Compose
- MVVM – ViewModel, StateFlow, Kotlin Coroutines
- Room (SQLite), DataStore
- Git, GitHub

## Testy

Unit testy (`app/src/test`) – formátování hodnot, časová období a validace formuláře.

## Spuštění

1. Naklonovat repozitář a otevřít složku v Android Studiu.
2. Počkat na Gradle Sync.
3. Spustit na emulátoru nebo telefonu (Run ▶), minimálně Android 8.0 (API 26).
