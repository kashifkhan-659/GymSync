# Report material — GymSync

Everything a writer needs for the project report, collected from the real code, tests, database and git history of this repository (commit noted in `08-project-stats-and-history.md`). No code was changed to make it. Where something is missing, partly working or buggy, the files say so.

| File | Use it for |
|---|---|
| `01-overview.md` | Introduction: purpose, team, users and roles, tech stack with versions, technology choices, folder tree and packages, build/run/reset, demo accounts, seeded data |
| `02-use-cases.md` | Implementation chapter, one section per use case: screens and button names, controller calls in order, domain/registry methods, what is saved, extensions with triggers, user messages, status |
| `03-design-vs-code.md` | Design-consistency chapter: every class of the class diagram → file and status, every sequence diagram → controller method, associations with multiplicities and fields, the full list of `// addition:` code (generated) |
| `04-oop-and-patterns.md` | OOP and GRASP/GoF chapter, with real snippets and file paths, and the results of the code checks |
| `05-database.md` | Database chapter: why SQLite, schema, tables, load/save, real SQL, exception handling, validation, ER description |
| `06-architecture.md` | Architecture chapter: three layers, dependency rules vs. real imports, call flow, wiring, an end-to-end example (UC-09 cancel with refund), simulated external systems |
| `07-testing.md` | Testing chapter: real `mvn clean test` result, test classes, what is not covered, manual test table with actual results |
| `08-project-stats-and-history.md` | Lines of code, counts, git history, phase history, decision log, problems and fixes (generated) |
| `09-limitations-and-future-work.md` | Known bugs, missing "should" extensions, simplifications, future work |
| `10-screenshots-checklist.md` | The 55 screenshots to take, with steps, accounts and file names → put them in `screenshots/` |
| `diagrams/` | `class-diagram.png` and the 18 sequence diagrams `sd-uc-XX[-partN].png`, rendered from `deliverables/Deliverable 5/I250812_I250574_F.pdf` (page 6 and pages 21-38). The `.drawio` and `.puml` source files are **not** in the repository, so they could not be copied. |
| `screenshots/` | empty — for your screenshots |

How to use it:
1. Write each report chapter from the matching file; the tables can be pasted as they are.
2. Paths like `bl/controller/MembershipController.java` are relative to `src/main/java/com/gymsync/`.
3. Messages in quotes are exactly what the user sees in the app.
4. If the code changes, re-run `python tools/consistency.py . "deliverables/Deliverable 5/I250812_I250574_F.pdf" <folder with pypdf>` (updates `docs/consistency-report.md`); the numbers in `03` and `08` were produced by scripts from the same sources.
