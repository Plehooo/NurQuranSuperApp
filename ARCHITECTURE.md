# Architecture notes

```text
Compose Screens
   │ user events / StateFlow
   ▼
HomeViewModel (MVVM)
   ├── ContentRepository ── Room DAO / FTS4
   │                    └── Retrofit → app-owned backend
   ├── PrayerRepository ── Adhan offline calculation (fallback)
   │                    └── Retrofit → authorized Kemenag proxy (optional)
   └── UserPreferences ── DataStore

PrayerAlarmScheduler → AlarmManager exact alarm → PrayerAlarmReceiver
                                            └── Media3 foreground playback service
BootReceiver ────────────────────────────────┘ reschedules after reboot/time changes
FusedLocationProviderClient → saved coordinates
SensorManager → Qibla bearing indicator
```

## Boundaries

- `domain/`: use-case models and repository contracts.
- `data/local/`: Room entities/DAO/database, JSON seed importer and preferences.
- `data/remote/`: Retrofit contract for an app-owned backend; no secrets in the client.
- `data/repository/`: online-first-with-offline-fallback implementation.
- `service/`: alarm delivery, exact alarm scheduling, boot/time-change restoration and audio FGS.
- `presentation/`: Android ViewModel and Compose screens.

## Alarm lifecycle

The scheduler queues only the next prayer event. When its explicit broadcast receiver fires, it starts the media playback service and queues the next event. On reboot, timezone/date change, and exact-alarm permission grant, the boot receiver restores the next event from saved coordinates. Android may still delay delivery on some OEM builds; the app must expose the permission and battery-optimization state to the user in a release-ready version.
