# Stop Report

Report a problem at a bus stop to whoever is actually responsible for it, with
photos stamped with place and time. Free and open source (MIT), for Android,
with a web version on [worthingbrightonbus.co.uk](https://worthingbrightonbus.co.uk).

**Status: not ready to use.** This is the start of the project (December 2026):
an empty app that builds. The plan is in [docs/PLAN.md](docs/PLAN.md) and the
decisions in [docs/DECISIONS.md](docs/DECISIONS.md).

## Why

Bus stops are owned in pieces:
- the county council looks after the pole and the ground;
- a district, borough or parish council owns the shelter;
- the bus company owns the sign and the timetable.

People report a fault to the wrong body, get told it isn't theirs, and give up.
Stop Report works out who is responsible for each part of the problem and
prepares one email to each, in your own email app, for you to send.

## What it will and won't do

- **Finds the stop** from your location or a search.
- **Asks what's wrong** with a short list of plain choices, and takes photos
  stamped with time and place.
- **Prepares one email per responsible body.** You send each one yourself. The
  app has no server and no accounts, and keeps nothing off your phone.
- **Optionally**, after the report, asks a few quick questions about the stop
  and adds the answers to OpenStreetMap under your own OpenStreetMap account.
- **No analytics, no tracking, no proprietary libraries.** It will be offered
  on F-Droid and as signed releases here.

It covers Sussex first (West Sussex, East Sussex, and Brighton & Hove).

## Building

JDK 17 or newer and the Android SDK (platform 36):

    ./gradlew lint testDebugUnitTest assembleDebug

## Data

Who is responsible for what, and their contact details, is curated in the
[Worthing Brighton Bus repository](https://github.com/dennislemennace/adur-worthing-bus)
(`data/stop_report/`), with the page and date each address was checked, and
bundled into each release.

## Licence

MIT. See [LICENSE](LICENSE).
