# Video Compressor: Database schema

**Status:** approved on 2026-12-26.

References: [prototype](prototype/video-compressor.html) (Jobs screen), [roadmap.md](roadmap.md)

## 1. Scope

**In**

- The Room database that stores jobs and groups
- Values worked out from the stored data
- The reads and writes the Jobs screen needs
- Fake data for debug builds, saved in the real database

**Out**

- The Jobs screen itself (its own spec)
- Compression and the queue runner
- Progress, estimated size, target size and job type, which are not stored
- Input and output file references
- Trim, compression presets and quality settings. Every job is just a job, with no type
- Deleting jobs or groups

The database holds job history. The compression engine will use these same tables later.

## 2. Words

| On screen | In the database |
|---|---|
| A single video on Jobs | A row in `jobs` with no `group_id` |
| "Group 3" card | A row in `groups` |
| A video inside a group | A row in `jobs` with that `group_id` |

One row in `jobs` is always one video.

## 3. Tables

Database version 1. Sizes are in bytes, times are epoch milliseconds, enums are stored as their name.

### `jobs`

| Column | Type | Null | Meaning |
|---|---|---|---|
| `id` | Long | No | Primary key, generated |
| `group_id` | Long | Yes | `groups.id`. Null for a single video. Indexed |
| `title` | String | No | File name shown on screen |
| `status` | JobStatus | No | See section 4 |
| `initial_size_bytes` | Long | No | Input file size |
| `final_size_bytes` | Long | Yes | Real output size. Set only when finished |
| `failure_reason` | FailureReason | Yes | Set only when failed |
| `thumbnail_image_name` | String | Yes | File name only, no path |
| `created_at` | Long | No | When the job was created |
| `finished_at` | Long | Yes | When it finished, failed or was cancelled. Null until then |

### `groups`

| Column | Type | Null | Meaning |
|---|---|---|---|
| `id` | Long | No | Primary key, generated |
| `name` | String | No | "Group 1", "Group 2" and so on, set when created |
| `created_at` | Long | No | When the group was created |

`GROUPS` is also an SQL keyword, so write the table name in backticks in queries.

## 4. Enums

| Enum | Values |
|---|---|
| `JobStatus` | `QUEUED`, `ONGOING`, `FINISHED`, `CANCELLED`, `FAILED` |
| `FailureReason` | `TARGET_SIZE_MISSED`, `NOT_ENOUGH_SPACE`, `STOPPED` |

- `FINISHED`, `CANCELLED` and `FAILED` are final. All three set `finished_at`.
- If one video in a group fails, the videos still waiting in that group run as normal.

| Status | Text on screen |
|---|---|
| `QUEUED` | Waiting |
| `ONGOING` | Ongoing |
| `FINISHED` | Finished |
| `CANCELLED` | Cancelled |
| `FAILED` | Failed |

| Failure reason | Text on screen |
|---|---|
| `TARGET_SIZE_MISSED` | "Couldn't fit the target size" |
| `NOT_ENOUGH_SPACE` | "Not enough space" |
| `STOPPED` | "Stopped halfway" |

## 5. Derived values

These are worked out when read and never stored.

### Group status

The first rule that matches wins.

| Rule | Group status |
|---|---|
| Any member is `ONGOING` | `ONGOING` |
| Any member is `QUEUED` | `QUEUED` |
| Any member is `FAILED` | `FAILED` |
| Any member is `CANCELLED` | `CANCELLED` |
| Otherwise (all finished) | `FINISHED` |

There is no partial status.

### Other values

| Value | How |
|---|---|
| Saved bytes (job) | `initial_size_bytes - final_size_bytes`, finished jobs only |
| Saved percent (job) | saved bytes / `initial_size_bytes` x 100 |
| Member count | Number of jobs in the group |
| Finished count | Members that are `FINISHED` |
| Group "from" size | Sum of `initial_size_bytes` over **finished** members |
| Group "to" size | Sum of `final_size_bytes` over **finished** members |
| Total saved | Sum of saved bytes over all finished jobs, counting a larger output as 0 |

Both group sizes use finished members only, so a running group never appears to have saved more than it has.

## 6. Reads and writes

| Operation | Behaviour |
|---|---|
| Observe the Jobs list | A `Flow` of single jobs and groups (with their members), mixed, newest `created_at` first. Updates when the data changes |
| Order inside a group | By `id` |
| Start a job | Set `status` to `ONGOING` |
| End a job | One update: `status` and `finished_at`, plus `final_size_bytes` if finished or `failure_reason` if failed |
| Cancel a job | Only if `QUEUED` or `ONGOING`: set `CANCELLED` and `finished_at` |
| Cancel a group | The same for every member that is `QUEUED` or `ONGOING`. Ended members do not change |
| Insert a group | The group and its members in one transaction |

After a row is created, only `status` changes, plus the values first known when the job ends. Nothing is written while it runs.

Cancelling does not start the next waiting job. That belongs to the queue runner.

## 7. Fake data

- Debug builds only. The seeding code lives in the `debug` source set, so release builds do not contain it.
- Runs only when both tables are empty. To seed again, clear the app's data.
- Copies the 15 sample jobs in the prototype: 6 single videos and 9 groups, 33 rows in `jobs`.
- 1 MB = 1,000,000 bytes, the same as the Videos screen.
- `created_at` counts back from the time of seeding, so "Today" and "Yesterday" stay correct.
- `finished_at` is one minute after `created_at` for ended jobs.
- `final_size_bytes` is the "Output" column, set on finished rows only.
- `thumbnail_image_name` is null, so the screen needs a placeholder thumbnail.

### Videos

| Key | Title | Input MB | Output MB |
|---|---|---|---|
| wed | Wedding_Dance.mp4 | 1420 | 388 |
| hike | Hike_Summit.mp4 | 2140 | 610 |
| cls | Class_Notes_Rec.mp4 | 540 | 96 |
| fire | Fireworks.mov | 2048 | 132 |
| gard | Garden_Timelapse.mp4 | 320 | 79 |
| bday | Birthday_Party.mp4 | 860 | 231 |
| city | City_Night_Walk.mov | 478 | 120 |
| pasta | Pasta_Recipe.mp4 | 402 | 98 |
| skate | Skate_Clip.mp4 | 214 | 61 |
| dash | Road_Trip_Dashcam.mp4 | 1320 | 340 |
| pup | Puppy_Zoomies.mp4 | 164 | 48 |
| beach | Beach_Sunset.mp4 | 1840 | 520 |
| lect | Lecture_Week_4.mp4 | 2140 | 300 |
| rec | Screen_Recording_1108.mp4 | 612 | 90 |

### Jobs

Listed as they appear on screen, newest first.

| # | Days ago | Minutes earlier | Group | Members |
|---|---|---|---|---|
| 1 | 0 | 1 | none | skate finished |
| 2 | 0 | 2 | Group 9 | wed finished, hike ongoing, cls waiting, gard waiting |
| 3 | 0 | 3 | none | rec cancelled |
| 4 | 0 | 4 | none | beach ongoing |
| 5 | 0 | 5 | Group 8 | bday finished, city finished, pasta failed (target size) |
| 6 | 0 | 6 | none | pup waiting |
| 7 | 1 | 1 | Group 7 | fire finished, gard finished |
| 8 | 1 | 2 | none | dash failed (stopped) |
| 9 | 1 | 3 | Group 6 | dash waiting, pasta waiting, rec waiting |
| 10 | 10 | 1 | none | lect finished |
| 11 | 10 | 2 | Group 5 | lect finished, fire cancelled, gard finished |
| 12 | 11 | 1 | Group 4 | bday finished, city finished, pasta finished |
| 13 | 12 | 1 | Group 3 | beach cancelled, skate cancelled, pup cancelled |
| 14 | 13 | 1 | Group 2 | wed finished, hike failed (not enough space), cls finished |
| 15 | 14 | 1 | Group 1 | cls finished, dash cancelled, wed cancelled |

Members of a group share its `created_at`.

The data has two ongoing jobs, as the prototype does, to show both kinds of running card. The real queue runs one video at a time.

## 8. Technical plan

- Add Room and KSP to the version catalog, with a KSP version that matches the project's Kotlin version.
- Export the schema JSON and commit it, so later versions can be migrated.
- Code goes in `feature/jobs`:

| Folder | Holds |
|---|---|
| `domain` | `Job`, `JobGroup`, the enums, derived values, `JobLocalDataSource` |
| `data` | `JobEntity`, `GroupEntity`, DAO, database, mappers, `RoomJobDataSource` |

- Domain code is plain Kotlin. Entities are mapped to domain models.
- Register the database, DAO and data source with Koin.

## 9. Done when

- A fresh debug install has 9 rows in `groups` and 33 in `jobs`.
- Restarting the app adds no more rows.
- A release build inserts nothing.
- Unit tests cover every group status rule and each derived value, including a group with unfinished members.
- DAO tests cover sort order, and cancel on a job and on a group.

## 10. Decisions

| Question | Decision |
|---|---|
| `PENDING` and `QUEUED` | One status, `QUEUED` |
| A group with both failed and cancelled members | `FAILED` |
| Trim, mute and compress | Not recorded. Every job is just a job |
| Input and output files | Not stored |
| Deleting a job or group | Not possible for now |
| `updated_at` on groups | Dropped. The list sorts by `created_at` |
| Columns added for the screen | `failure_reason` only |
| Progress, estimated size, target size, job type | Not stored |
| A video in a group fails | The videos waiting after it still run. There is no "Not started" status |
