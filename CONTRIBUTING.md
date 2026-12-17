# Contributing

Read [docs/PLAN.md](docs/PLAN.md) and [docs/DECISIONS.md](docs/DECISIONS.md)
first.

## The F-Droid rule, from the first commit

Stop Report will be published on F-Droid, which builds every app from source.

- **No proprietary dependency, ever.** No Google Play Services, Firebase,
  Crashlytics, Google Maps, or any analytics, advertising or tracking library.
  Every library comes from Google's Maven repository or Maven Central under a
  free licence, and is checked before it is added.
- **No network service the user didn't choose.** The app may fetch WBB's open
  data files (at most once a day) and, only when the user opts in, talk to
  openstreetmap.org. Nothing else.
- **Location from Android's own `LocationManager`**, not Play Services.
- **Reproducible builds.** No build timestamps or machine paths in the APK, and
  no dependency metadata blob (`dependenciesInfo` is off).
- **Every asset licensed**, with its licence recorded.

## Working

- One task, one branch, one pull request, with the task ID from the plan
  (`S2.4`) in the branch name and the title.
- Each new test is shown failing before it is trusted.
- Accessibility: TalkBack labels, text that scales, 48 dp targets, and nothing
  shown by colour alone.
