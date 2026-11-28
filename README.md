# Gen24 Panel

Kleine Android-App für Wandpanels (gebaut für das SONOFF NSPanel Pro 120). Zeigt PV, Verbrauch, Akku und Netz eines Fronius Gen24 direkt über dessen lokale Solar API, ohne Home Assistant und ohne Cloud. Die App liest nur.

**Stand 0.2:** Läuft auf dem NSPanel Pro 120. Der Knopf „Einstellungen“ ist dort noch nicht getestet.

## Voraussetzungen
- Solar API am Gen24 eingeschaltet, Smart Meter am Netzanschluss
- Gerät im selben Netz, Android 8.0 oder neuer

## Einrichten
App starten und die IP-Adresse des Gen24 eintragen. Später: Knopf „Einstellungen“ oder lange auf den Bildschirm drücken.

## Hinweise
- „PV heute“ zählt nur, solange die App im Vordergrund läuft. „Bezug heute“ kommt vom Zähler, ab dem ersten Ablesen des Tages.
- Nur ein Wechselrichter wird gelesen.

Inoffiziell, keine Verbindung zu Fronius oder SONOFF.
