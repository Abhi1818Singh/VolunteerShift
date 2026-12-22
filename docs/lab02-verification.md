# Lab 02 verification and equivalent request checklist

Use the README's curl commands, or import them individually into Postman. `PROFILE_ID` and `SHIFT_ID` refer to IDs returned by successful POST requests. Use an unused positive integer for `MISSING_ID`.

| Check | Request/action | Expected result |
| --- | --- | --- |
| Empty directory | GET `/api/profiles` and `/api/listings` on fresh database | 200, `[]` |
| Create organizer | POST `/api/profiles` with the sample body | 201, generated ID and profile DTO |
| Create listing | POST `/api/listings` with sample body and existing owner | 201, generated ID and `ownerId`; no nested entity |
| List both modules | GET `/api/profiles`, GET `/api/listings` | 200, arrays of DTOs |
| Retrieve both modules | GET `/api/profiles/{PROFILE_ID}`, GET `/api/listings/{SHIFT_ID}` | 200, matching records |
| Full replacement | PUT each record with all editable fields changed | 200, new state, original ID |
| Incomplete replacement | PUT either record with just one field | 400 |
| Partial profile update | PATCH profile with `{"mission":"Updated mission"}` | 200; only mission changes |
| Partial listing update | PATCH listing with `{"title":"Updated title"}` | 200; only title changes |
| Explicit null | PATCH profile with `{"email":null}`; listing with `{"description":null,"ownerId":null}` | 200; stored fields unchanged |
| Empty patch | PATCH either record with `{}` | 200, unchanged DTO |
| Mixed-case search | GET `/api/profiles/search?tag=EnViRoNmEnT`; `/api/listings/search?tag=ClEaNuP` | 200, sample record once |
| Whole-tag matching | Search `env` or `clean` | 200, `[]`; no substring match |
| Duplicate tags | Create with `["cleanup","CLEANUP"]` and search | One normalized tag and one record |
| No matches | Search `unknown` | 200, `[]` |
| Existing owner | GET `/api/listings/by-owner/{PROFILE_ID}` | 200, owned listings |
| Owner with no listings | Create second profile; list its listings | 200, `[]` |
| Multiple listings | Create another listing under first profile | Both returned by owner lookup |
| Change owner | PUT/PATCH listing to second profile | Listing moves between owner lookup results |
| Missing records | GET/PUT/PATCH either module with `MISSING_ID` | 404 |
| Missing owner | POST/PUT/PATCH listing with missing owner; GET by missing owner | 404 |
| Duplicate email | POST/PUT/PATCH using another profile's email in different case | 409; original data unchanged |
| Same owner's email | PATCH profile with its own existing email | 200 |
| Invalid input | Blank text, malformed email, null/empty tags, overlength strings | 400 |
| Invalid route/search | Non-numeric/zero ID, blank or missing `tag` | 400 |
| Malformed JSON | POST either module with `{` or JSON `null` | 400 |
| Failed update is atomic | PATCH valid title/name together with invalid tag/owner | Error; no earlier field change persisted |
| Persistence | Stop and restart app from same directory; GET records and owner lookup | Original IDs, text, tags, and relationship preserved |

## Automated evidence

- `src/test/java/edu/sst/volunteershifthub/Lab02ApiTests.java`: Spring Boot / MockMvc integration tests backed by real JPA repositories and an isolated H2 database.
- `scripts/verify_restart.py`: real HTTP requests against two separate JVM processes using the default file database in a temporary working directory.

## Recorded results - 22 December 2026

Environment: Java 26.0.1 (source/target Java 17), Spring Boot 4.2.1, H2 2.5.252, Maven wrapper.

| Command/check | Result |
| --- | --- |
| `./mvnw clean verify` | PASS - executable jar built; 8 tests, 0 failures, 0 errors, 0 skipped |
| `python3 scripts/verify_restart.py` | PASS - profile, shift, tags, IDs, and owner relationship survive a full JVM restart |
| `git diff --check` | PASS - no whitespace errors |
| GitHub repository access | Public repository `Abhi1818Singh/VolunteerShift`; instructor can read without an invitation |

The Maven report is generated at `target/surefire-reports/edu.sst.volunteershifthub.Lab02ApiTests.txt` (build artifacts are not committed). The restart script reports its result on stdout and removes its isolated temporary database after completion.

