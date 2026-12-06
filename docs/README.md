# PoultryKhata — Project Milestone 2

Native Android app (Java, Room/SQLite) that replaces a small poultry farmer's Excel sheets.
This milestone adds **Registration & Login** plus two features from the project plan:

| # | Feature | Plan item |
|---|---------|-----------|
| 1 | Registration & Login (farm account, sheds, hashed password, remembered session) | 1 |
| 2 | Batch Management (start a batch, active / closed lists, batch detail, close batch) | 2 |
| 3 | Daily Log (mortality, culling, feed, water, weight) with the **live bird count** worked out automatically | 3 |

A small Home screen shows live birds, active batches and today's mortality.

## Run it

1. Android Studio (Koala or newer). **File > Open** the `PoultryKhata` folder.
2. Let Gradle sync (needs internet the first time). Use the bundled JDK 17+.
3. Run on an emulator or phone with Android 8.0 (API 26) or newer.

## Try it (2-minute walkthrough)

1. **Create farm account**: farm name, owner, phone `9876543210`, 3 sheds, password `farm123`.
2. **Start a new batch**: `B-1`, Shed 1, 1,500 chicks at ৳41, breed Cobb 500. Note the AUTO chick cost line.
3. Open the batch, **Add today's log**: dead 3, culled 1, feed 150 kg. Watch the live preview (1,500 → 1,496).
4. Try dead 2000: it is refused ("More birds than are alive").
5. Save the same day again: it edits the day instead of adding a second one.
6. **Sign out**, then **Sign in**. Close and reopen the app: it opens straight to Home.

## Code map

```
app/src/main/java/com/poultrykhata/app/
  data/   Room entities (FarmProfile, AppUser, Shed, Batch, DailyLog), DAOs, AppDatabase,
          BatchSummary (a batch + totals worked out from its logs)
  util/   PasswordUtil (PBKDF2 + salt), SessionManager, Dates, Fmt, AppExecutors
  ui/     LoginActivity, RegisterActivity, MainActivity, BatchListActivity (+BatchAdapter),
          NewBatchActivity, BatchDetailActivity, DailyLogActivity, BaseActivity
```

## Database (matches the schema diagram)

`farm_profile` 1—* `app_user`, `shed` · `shed` 1—* `batch` · `batch` 1—* `daily_log`.
All foreign keys are indexed with `ON DELETE RESTRICT`. `daily_log` has a unique index on
(`batch_id`, `log_date`): one log per batch per day. `batch_code` and `app_user.phone` are unique.
All amounts are in Bangladeshi taka (৳), shown with lakh/crore grouping (৳3,21,540.00).
Money is stored as whole poisha (1/100 of a taka, INTEGER), dates as epoch days.

## Design decisions worth explaining

* **Totals are calculated, not stored.** `live = chick_count − Σ mortality − Σ culling`
  comes from one SQL query (`BatchDao.SUMMARY`), so it can never fall out of step with the logs.
* **Passwords are never stored.** Each account has a random salt and a PBKDF2-HMAC-SHA256 hash
  (120,000 iterations). Login says "Wrong phone number or password" for both cases.
* **Saves are transactions.** Registration saves farm + owner + sheds together or not at all.
  A daily log re-checks the live count inside the transaction before saving.
* **Database work runs off the main thread** (`AppExecutors`).
* A shed can only hold one active batch, so New Batch lists only free sheds.

## Not in this milestone (planned next)

Feed inventory, customers and sales (sold birds will then be subtracted from live birds),
FCR, vaccination reminders, staff attendance and advances, expenses, batch report and the
full dashboard. Until Sales exists, a batch can be closed with live birds left (with a warning).
