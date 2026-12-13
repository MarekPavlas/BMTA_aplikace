# Workout Tracker – deník sportovních aktivit

Semestrální práce z předmětu **BMTA** – mobilní aplikace pro Android v Kotlinu.

**Autor:** Marek Pavlas

> **Stav:** rozpracováno – hotové tréninky (seznam, filtry, formulář, detail), statistiky s týdenním cílem, nastavení s tmavým režimem a rozložení pro otočení displeje. Zbývá správa sportů.

## Anotace

Workout Tracker je mobilní aplikace pro Android, která slouží k zaznamenávání a sledování sportovních aktivit. Uživatel bude moci přidávat, upravovat a mazat tréninky a přiřazovat je k druhu sportu (běh, kolo, posilovna, plavání…). Aplikace bude zobrazovat historii tréninků, umožní jejich vyhledávání a filtrování podle sportu a časového období a nabídne přehled celkového času, vzdálenosti a počtu tréninků za týden a měsíc. Uživatel si bude moci nastavit týdenní cíl a sledovat jeho plnění. Data budou ukládána lokálně do databáze.

## Plánované funkce

- [x] přidání, úprava a smazání tréninku (druh sportu, datum, délka, vzdálenost, kalorie, poznámka)
- [ ] správa druhů sportu
- [x] seznam tréninků s vyhledáváním a filtrováním podle sportu a období
- [x] detail tréninku
- [x] statistiky – celkový čas, vzdálenost a počet tréninků za týden / měsíc, rozpis podle sportů, osobní rekordy
- [x] týdenní cíl s ukazatelem plnění
- [x] nastavení – tmavý režim, výše týdenního cíle

## Zadání semestrální práce

Semestrální práce bude ve formě aplikace naprogramované v Kotlinu pro Android. Aplikace bude obsahovat veškeré náležitosti, které byly odpřednášeny. Aplikace může být jednoduchá hra, popř. jednoduchý systém pro správu obsahu (typu chatovací aplikace, ukládání údajů zadaných uživatelem atp.).

### Zápočet

- vypracovat zadané codelaby (není nutné odevzdávat)
- prezentace projektu pro zkoušku na cvičení

### Zkouška

Odevzdat funkční vlastní projekt vytvořený samostatně nebo ve dvojicích:

- aktivní účast všech členů týmu – v logu gitu bude vidět, jaké části student odevzdal
- použití architektury MVVM
- grafická část aktivity bude počítat s otočením a přepnutím do nočního režimu
- použití recycler view / lazy view
- načítání a ukládání dat do databáze nebo JSON souboru
- v zápočtovém týdnu tým prezentuje aplikaci v aktuálním stavu rozpracovanosti
- aplikaci lze odevzdat k datu zkoušky

## Jak bude aplikace splňovat požadavky

| Požadavek | Plánované řešení |
|---|---|
| MVVM | UI (Compose) → ViewModel → Repository → Room |
| Otočení displeje | stav ve ViewModelu, na šířku jiné rozložení (seznam a detail vedle sebe) |
| Noční režim | světlé i tmavé téma Material 3, přepínač v nastavení |
| Recycler / lazy view | `LazyColumn` pro seznam tréninků a sportů |
| Databáze | Room (SQLite) – tabulky tréninků a sportů ve vazbě 1:N |

## Technologie

- Kotlin, Android Studio
- Jetpack Compose, Material 3, Navigation Compose
- MVVM – ViewModel, StateFlow, Kotlin Coroutines
- Room (SQLite), DataStore
- Git, GitHub

## Spuštění

1. Naklonovat repozitář a otevřít složku v Android Studiu.
2. Počkat na Gradle Sync.
3. Spustit na emulátoru nebo telefonu (Run ▶).
