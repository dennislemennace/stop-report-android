# Releasing

**Not yet.** This records what the first release needs, so nothing is
discovered late.

## GitHub releases (S5.1, target 30 April 2027)
- `release.yml` builds a signed APK on a version tag and attaches it with its
  SHA-256 checksum and the changelog. Obtainium can follow the releases.
- **OWNER:**
  - create the release signing keystore;
  - keep two offline backups;
  - store it as an encrypted GitHub Actions secret.

  Losing it means every user must uninstall to update.

## F-Droid (S5.2)
- **The clock.** F-Droid's Inclusion Policy (Quality Control, item 6): an app
  "should have been actively developed for at least 6 months in public", unless
  it has proven users, its author already maintains apps on F-Droid, or it is
  for an event.
  - This repository went public on **17 December 2026**, so a submission is
    possible from about **17 June 2027**.
  - The GitHub release on 30 April 2027 comes first. Record here whether we wait
    or ask F-Droid for an exception.
- **The rest:**
  - `fastlane/metadata/android/en-GB/` (title, descriptions, screenshots,
    changelogs);
  - reproducible builds, so F-Droid can publish our signed APK;
  - a merge request to `fdroiddata`;
  - declare any Anti-Features: the app contacts WBB's open data files and,
    when chosen, openstreetmap.org.

## Android developer verification (S5.3)
- Google's verification began on 30 September 2026 in four countries and
  reaches all countries "2027 and beyond", for apps on certified devices,
  including apps installed outside Google Play.
- *Limited distribution accounts* (up to 50 devices, no government ID, no fee)
  suit testers.
- For release, choose between a full account (the owner's identity tied to the
  package) and the route for registering an app on an open-source registry.
  Read Google's guide to that route in S0. **OWNER** decides.
- Check the current timeline at each release.
