# Milestone 2 video: script and checklist (about 7 minutes; the limit is 5 to 8)

Record the phone or emulator screen plus Android Studio. Say it in your own words; the lines
below are talking points, not something to read out. Total time is the sum of the "Time" column.

## Before you press record (3 minutes)

* Uninstall the app (or clear its storage) so you start from an empty database.
* Open the project in Android Studio with these files ready in tabs, in this order:
  `RegisterActivity`, `PasswordUtil`, `BatchDao` (the `SUMMARY` query), `DailyLogActivity`, `DailyLog`.
* Keep the wireframe and schema canvas open in a browser tab for the first minute:
  https://claude.ai/artifact/Bw1dRWNGLFNBhqPRbvY1kT
* Sample data to type: phone `9876543210`, password `farm123`, farm "Green Valley Poultry Farm",
  3 sheds, batch `B-1`, Cobb 500, 1,500 chicks at ৳41 each.

## The video

| Time | Part | What to show | What to say |
|------|------|--------------|-------------|
| 0:00 | Intro (30s) | Title slide or the canvas | Name, ID, section. "PoultryKhata is an Android app in Java with Room that replaces a poultry farmer's Excel sheets. Milestone 2 has registration and login, plus batch management and the daily log." |
| 0:30 | Plan and schema (40s) | Schema page of the canvas | "17 tables are planned in total. This milestone uses five: farm_profile, app_user, shed, batch and daily_log. The live bird count is not stored. It is calculated from the logs, so it cannot go out of date." |
| 1:10 | Registration (60s) | Create farm account screen | Submit it empty to show the errors. Try 2 different passwords. Then fill it in properly. "The phone number is the login. Farm, owner and sheds are saved in one transaction, so you never get half an account." Land on Home. |
| 2:10 | Login and session (45s) | Sign out, then sign in | Type a wrong password: "Wrong phone number or password". Sign in correctly. Close the app, reopen it: "It remembers the session and goes straight to Home." |
| 2:55 | New batch (60s) | New batch screen | "B-1 is suggested automatically. Only sheds with no active batch are listed. The chick cost updates as I type." Save it. Open New batch again to show Shed 1 is gone from the list. |
| 3:55 | Daily log (75s) | Batch detail, then Add today's log | Enter dead 3, culled 1, feed 150. Point at the live preview: 1,500 to 1,496. Type dead 2000: refused. Save. Open the same day again and change it: "One log per batch per day, so it edits instead of duplicating." Show Home: live birds and today's mortality. |
| 5:10 | Code (90s) | Android Studio | See "Code points" below. |
| 6:40 | Next plan (40s) | Slide or the plan list | See "Next plan" below. |
| 7:20 | Close | | "Thank you." Stop. Total about 7:20, inside the limit. Trim the code part if you want it shorter. |

## Code points (pick 4 or 5 of these)

1. **RegisterActivity**: `db.runInTransaction(...)` inserts farm, user and sheds together. Phone already
   used? The transaction returns early and shows an error.
2. **PasswordUtil**: random salt plus PBKDF2 with SHA-256, 120,000 rounds. "We never store the password."
   `verify` uses a constant-time compare.
3. **BatchDao.SUMMARY**: one SQL query returns a batch with dead, culled, feed and latest weight.
   `BatchSummary.live()` is just `chickCount − dead − culled`.
4. **DailyLogActivity.save**: the live count is checked again inside the transaction. Then insert or update.
   The unique index on (batch_id, log_date) is what enforces one log per day.
5. **AppExecutors / BaseActivity.ui**: database work is off the main thread, and results come back
   on the screen thread only if the screen still exists.

## Next plan (Milestone 3 and after)

1. Feed inventory: receive feed, stock in store, low-stock warning (the daily log feed will then reduce it).
2. Customers and sales: sale updates live birds and the customer's due.
3. FCR and the batch report with profit and loss and a chart.
4. Vaccination schedule with reminder notifications.
5. Staff attendance and advances, expenses, then the full dashboard and polish.

## Mistakes to avoid on camera

* Do not leave the emulator keyboard covering the screen while you talk.
* Do not say "I think it works". Show it working.
* If the live preview is red, say why: it means more birds than are alive.
