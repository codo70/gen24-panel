# Gen24 Panel

Kleine Android-App für Wandpanels (gebaut für das SONOFF NSPanel Pro 120). Zeigt PV, Verbrauch, Akku und Netz eines Fronius Gen24 direkt über dessen lokale Solar API, ohne Home Assistant und ohne Cloud. Die App liest nur.

**Stand 1.3:** Läuft auf dem NSPanel Pro 120. Die Aufzeichnung im Hintergrund über längere Zeit ist dort noch nicht geprüft.

## Voraussetzungen
- Solar API am Gen24 eingeschaltet, Smart Meter am Netzanschluss
- Gerät im selben Netz, Android 8.0 oder neuer

## Einrichten
App starten und die IP-Adresse des Gen24 eintragen oder mit „Wechselrichter suchen“ im selben Netz (/24) finden. Später: lange auf den Bildschirm drücken. Nach links wischen öffnet den Verlauf. Dort lässt sich auch „Nach Neustart automatisch öffnen“ einschalten (etwa 25 Sekunden Verzögerung, bis Android 9).

## Hinweise
- „Nachts dunkel“ mit einstellbarer Zeit: Antippen und, wenn eingeschaltet, Annäherung machen 30 Sekunden hell. Gegen Einbrennen verschiebt sich das Bild alle 3 Minuten leicht.
- Verlauf (Tag, Woche, Monat, Jahr) zeichnet die App selbst im Hintergrund auf: Kurven 400 Tage, höchstens 20 MB, pausiert unter 100 MB freiem Speicher.
- Lastmanagement: zeigt, ob die Regeln des Gen24 aktiv sind (interne Schnittstelle, kann sich mit der Firmware ändern).
- Mehrere Wechselrichter: Alle Geräte eintragen (oben eines, die anderen unter „Weitere Wechselrichter“). Netz, Akku und Lastmanagement kommen vom Gerät mit Smart Meter, egal in welchem Feld es steht. Ihre PV wird addiert, Haus und Autarkie werden neu gerechnet.
- Quadratische und quer liegende Displays (z. B. NSPanel Pro 86) bekommen eine gedrungene Anzeige; der Verlauf bleibt im Hochformat.

Inoffiziell, keine Verbindung zu Fronius oder SONOFF.

## Installieren über F-Droid
Paketquelle hinzufügen: `https://codo70.github.io/gen24-panel/fdroid/repo`

Fingerabdruck (SHA-256): `09DEB6AE13131D3EF08F3269A7891C4E256DD949978E4D350A75E081B2CE0080`
