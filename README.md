# Poppy

Diario di pappe, nanna e tiralatte — app Android basata su una web app impacchettata con Capacitor.
Storage **locale** sul telefono (nessun server). Notifiche native per il promemoria tiralatte (ogni 4 ore).

## Build
L'APK viene costruito da GitHub Actions (workflow "Build Android APK"): a ogni push su `main`/`capacitor`
o lanciandolo a mano da **Actions → Run workflow**. L'APK è scaricabile come artifact `poppy-debug-apk`.

## Sviluppo locale
```
npm install
npx cap sync android
cd android && ./gradlew assembleDebug
```

## Dati
- Nessun dato personale è incluso nel repo.
- Importa/esporta i dati dal telefono (pulsanti "Importa dati" / "Esporta CSV" in fondo alla schermata).
