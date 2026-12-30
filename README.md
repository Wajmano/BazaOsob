# Baza osób

Aplikacja na Androida do przechowywania danych osobowych.
Testowanie Oprogramowania, ćwiczenia 4 i 5.

## Funkcje

- dodawanie osoby: imię, nazwisko, data urodzenia, telefon, e-mail, adres
- lista osób posortowana po nazwisku, z wyszukiwarką
- usuwanie osoby z potwierdzeniem
- te same trzy opcje na ekranie głównym i w dolnym pasku, strzałka „wstecz” na pozostałych ekranach

Dane są tylko w lokalnej bazie SQLite. Aplikacja nie ma dostępu do internetu.

## Technologie

Kotlin 2.0.21, Jetpack Compose (Material 3), Navigation Compose, SQLite (`SQLiteOpenHelper`), JUnit 4.
Minimalna wersja: Android 8.0 (API 26).

## Budowanie i instalacja

```bash
./gradlew test
./gradlew assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

## Struktura

- `domain`: model, walidacja, sortowanie i szukanie, bez zależności od Androida
- `data`: baza SQLite
- `ui`: ekrany w Compose
- `app/src/test`: testy jednostkowe
