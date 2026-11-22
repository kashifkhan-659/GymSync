# GymSync — Project Memory (for Claude Code)

> Claude Code loads `CLAUDE.md` from the repo root automatically. Keep this file at `docs/memory.md` and put one line in `CLAUDE.md`: `@docs/memory.md`. Update the **Progress log** and **Decision log** at the end of every phase.

## What this is
GymSync: a Java Swing desktop app for a gym (members, trainers, admin). It is a university SDA project: the code must **match our deliverables exactly** — 12 use cases (D3), domain model + SSDs (D4), class diagram + sequence diagrams with GRASP (D5) — and show encapsulation, abstraction, inheritance and polymorphism.

## Where the truth is
| Need | File |
|---|---|
| What to build, rules, acceptance | `docs/prd.md` (use cases §4, business rules §5) |
| How it is built, packages, DB, allowed additions | `docs/architecture.md` |
| Every class / field / operation (checklist) | `docs/architecture.md` Appendix A (generated from the .drawio) |
| Message order inside each controller method | `docs/design/sequence/ucXX*.puml` — **read the matching file before coding a use case** |
| Original diagram | `docs/design/GymSync_Class_Diagram.drawio` |
| Phases and prompts | `docs/plan.md` |
| Original PDFs | `docs/deliverables/` |

## Stack and commands
Java 17 · Swing + FlatLaf · SQLite via `sqlite-jdbc` · Maven · JUnit 5. No other libraries.
```
mvn compile | mvn test | mvn exec:java | mvn package  (java -jar target/gymsync.jar)
```
DB file: `data/gymsync.db` (git-ignored). Delete it to reset demo data. Exports go to `exports/`.

## Golden rules
1. **Design fidelity.** Class names, field names, operation names, parameter lists and return types come from Appendix A. Do not rename, merge, split or drop any. Role names on associations are field names. Implement every operation, even ones no screen calls yet (e.g. `Feedback.addReply`, `Timetable.removeEntry`) — keep those simple.
2. **Controllers = SSDs.** Each of the 12 controllers has exactly its SSD events as public methods. Inside, follow the `.puml` message order and comment the step (`// SD UC-04 step 10`). A `break` frame = `throw new GymSyncException(msg)`.
3. **Additions only from the list** in `architecture.md` §11. If something else is truly needed, add it to that list and to the Decision log below, mark it in code with `// addition: <reason>`, and keep it tiny.
4. **OOP is graded.**
   - All fields `private` (`protected` only where the diagram shows `#`). No public setters except operations in the diagram. Return lists as read-only copies.
   - `User` and `Report` are `abstract`; `getRole()`, `canCheckIn()`, `collectData()` are abstract and overridden.
   - **Never** use `instanceof`, casts to subclasses, or `if`/`switch` on class type or role to choose behaviour. Use overriding, or a `Map<String, Supplier/Function>` at a boundary (Report.create, role → home screen).
5. **Layers.** UI → controllers only. Controllers → domain, registries, service **interfaces**. Domain imports nothing from ui/controller/persistence/service. SQL lives only in `persistence`. `AppContext` is the only place adapters are constructed.
6. **Persistence.** Registries load everything at start-up and save with a snapshot `save()` (one transaction). Controllers call `save()` at the end of the confirming event (table in architecture §9). IDs from `Ids.next(table)`.
7. **Business numbers** (prices, refund %, limits, formulas) come from `prd.md` §5. Do not invent new ones.
8. **Keep it simple.** No new dependencies, frameworks, threads, generics gymnastics or design patterns that are not in the diagram. Small classes, plain Swing layouts.
9. **Tests before "done".** `mvn test` must pass. Each domain expert method has a unit test; each use case has one flow test that calls the controller events in SSD order (main scenario + drawn extensions).
10. **Don't touch the docs' design** (Appendix A, `.puml`, `.drawio`) unless the user asks.

## Conventions
- Base package `com.gymsync`. Screens are `XxxScreen` in `ui/member|trainer|admin`. One controller instance per screen opening.
- Status values are `String` constants in their class (`Membership.ACTIVE = "ACTIVE"`). Types like goal/plan/report types are also String constants (as in the diagram).
- Money: `double` PKR, shown with `Format.money(x)` → `Rs 4,000`. Dates: `LocalDate`, shown `yyyy-MM-dd`.
- Each class starts with a short Javadoc: its role (e.g. *Information Expert for refunds*), the use cases it serves.
- User-facing messages are plain English and say what to do next.
- Commit after each phase: `git commit -m "Phase N: <summary>"`.

## Progress log
- [x] Phase 0 — Project setup (sqlite-jdbc 3.54.1.0, flatlaf 3.8, junit-jupiter 6.1.3)
- [ ] Phase 1 — Domain model + unit tests
- [ ] Phase 2 — Registries, SQLite, seed data
- [ ] Phase 3 — Services, session, app shell (login, homes, inbox, demo menu)
- [ ] Phase 4 — Member use cases UC-01…UC-05
- [ ] Phase 5 — Trainer use cases UC-06, UC-07, UC-05 (1a)
- [ ] Phase 6 — Admin use cases UC-08…UC-12
- [ ] Phase 7 — Consistency check, polish, README, demo script

## Decision log
| Date | Decision | Why |
|---|---|---|
| start | Swing (not JavaFX) | Ships with the JDK; no extra SDK setup. |
| start | SQLite instead of Oracle | No server/install; still JDBC + SQL; D5 hides the DB behind registries, so the design is unchanged. |
| start | Load all data at start-up, snapshot `save()` per registry | Domain methods stay plain Java exactly as in the SDs; tiny data. |
| start | One table per user subclass | Loading needs no type switch. |
| start | External systems simulated, notifications shown in an in-app inbox, Demo menu toggles outages | Supporting actors must be demonstrable without real services. |
| start | Must = main flow + extensions drawn in the D5 SDs; other extensions are "should" | Matches what the diagrams promise. |

## Known gaps / notes
- (add here anything deferred, with the use case and extension number)
