# Content audit

## What changed

The starting 236-file V2 release had short design articles, topic pages repeating entire interview subsections, visible progress checkboxes and 12 complete pattern labs. The release preserves canonical routes and progress identifiers. Older Java and backend topic URLs now provide study guides and links to the corresponding anchors on the single subject page.

| Subject | Beginner | Experienced | Total | Focus |
|---|---:|---:|---:|---|
| Java | 80 | 120 | 200 | Collections, runtime behavior, memory visibility, streams, versions and debugging |
| Spring and microservices | 53 | 47 | 100 | Dependency injection through production failure analysis |
| Kafka | 10 | 20 | 30 | Partition ownership, replication, replay and transaction boundaries |
| Redis | 10 | 20 | 30 | Caching, expiry, persistence, clustering and coordination |
| DBMS | 20 | 30 | 50 | Access paths, normalization, isolation and operations |
| SQL | 20 | 30 | 50 | Fixtures, queries and results from an in-memory PostgreSQL engine |
| Operating systems | 20 | 30 | 50 | Scheduling, virtual memory, files and concurrency |
| Networking | 20 | 30 | 50 | Packet delivery, transport, HTTP, proxies and diagnosis |
| Behavioral | 15 | 35 | 50 | Fictional STAR examples, prompts and personal practice notes |

All 610 question headings are distinct within their subjects. The study catalog adds 25 high-level designs, 20 low-level designs and 23 patterns for 678 unique study keys. There is no public ranking.

## Design coverage

The 25 HLD chapters use hypothetical workloads. An independent sizing example can differ from the later workbook assumptions. Review the assumptions before combining rates. Each chapter includes five inline SVGs, a versioned API example, data and index decisions, evolution, read and write paths, a topic-specific exercise, incident response and a 45-minute presentation guide. Examples include a bank journal invariant, the distinction between compensation and rollback, and a computed playback buffer deficit.

Every LLD folder contains Main.java and Scenario.java. Run both in the same directory. Chapters include UML views of selected relationships, a sequence, an interaction trace, failure cases, test explanations and alternatives. Tests include synchronization races, state restoration after an illegal chess move, 2,000 deterministic LFU operations against a reference model and an exhaustive three-by-three game tree.

All 23 pattern folders include PatternDemo.java with matching code and expected output. Each includes Before.java and Practice.java, five SVG figures, 17 sections and six or eight expanded questions. The 162 pattern questions are separate from the nine interview books. Main content averages 1,497 words including navigation, headings and tables, excluding program listings, buttons and SVG text. Some individual articles are shorter than the suggested range. Original references on the 12 previously adapted examples credit the [Java-Interviews LLD notes](https://github.com/Anurag1615/Java-Interviews/tree/main/LLD). The recursive LLD listing at e8f23933547fc8a32be0dbe6148802b94f7470fe contained 12 Markdown files with embedded examples and diagrams. All 12 matched the reviewed copies by Git blob hash. No nested directories or separate Java files were present under LLD. The other 11 patterns use independent scenarios. The holder example shares a manager, the drawing registry selects creators with an overridable factory method, and the prototype isolates editable lists. Class diagrams show selected members. Sequence lanes explain one path and may omit intermediate calls.

## Editorial limits

The design articles are shorter than the suggested ranges. Main content averages about 2,016 words for HLD and 587 for LLD after excluding listings, SVG text and buttons. Counts include tables and headings. The additional Java programs carry much of the LLD instruction. Some high-level sections share a common capacity, pagination and recovery framework. These pages are interview exercises, not exhaustive production specifications.

The chess model supports ordinary movement, captures, promotion and king safety. Castling, en passant and game-end adjudication are outside that implementation. In-memory services do not claim durability across crashes. Diagrams show selected collaborations and omit some helper types. Consumer and database snippets assume their named technologies. They are study material and are never run by the site. A passing structural audit cannot establish that every explanation is exhaustive or independently peer-reviewed.
