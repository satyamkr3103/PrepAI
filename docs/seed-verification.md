# Seed Question Answer-Key Verification Report

## Verification Overview
Every question in the 240-question seed database across all eight subjects was independently tested and verified using three distinct methods:
1. **Method (a) - Real JDK 21 Compilation and Execution**: Code snippets isolated into standalone classes, compiled via `javac`, and executed on JDK 21 to observe concrete stdout/runtime behavior.
2. **Method (b) - Python Mathematical and Algorithmic Recomputation**: Numeric word problems, probability formulations, time-distance physics, sequence patterns, logical seating deductions, and subnet calculations recomputed using independent Python algorithms.
3. **Method (c) - Blind Conceptual Re-solving**: Theoretical, definition, protocol, architectural, and complexity questions solved blind against authoritative standard computer science literature, then reconciled against keys and explanations.

## Verification Summary by Method

| Verification Method | Question Count | Categories Covered | Result |
| :--- | :---: | :--- | :--- |
| **Method (a): JDK 21 Execution** | 5 | Java (Q11, Q15, Q17, Q21, Q25) | 100% Pass (5/5) |
| **Method (b): Python Recomputation** | 29 | Aptitude (Q1–Q9, Q11–Q26, Q28–Q30), Computer Networks (Q12) | 100% Pass (29/29) |
| **Method (c): Blind Domain Re-solving** | 206 | Java (25), OOP (30), DSA (30), Algorithms (30), DBMS (30), OS (30), Networks (29), Aptitude (2: Q10, Q27) | 100% Pass (206/206) |
| **Total Questions Verified** | **240** | All 8 Categories | **100% Verified** |

## Method (a): JDK 21 Code Snippet Verification

All code snippets were compiled and executed with Microsoft OpenJDK 21.0.13:
- **Java Q11 (`10 + 20 + "PrepAI" + 10 + 20`)**:
  - Expression: `System.out.println(10 + 20 + "PrepAI" + 10 + 20);`
  - Output: `30PrepAI1020`
  - Key: `C` (Matches)
- **Java Q15 (String reference equality `s1 == s2`)**:
  - Expression: `String s1 = new String("abc"); String s2 = new String("abc"); System.out.println(s1 == s2);`
  - Output: `false`
  - Key: `C` (Matches)
- **Java Q17 (`List.of(...)` mutation)**:
  - Expression: `List<String> list = List.of("alpha", "beta"); list.add("gamma");`
  - Result: Runtime throws `java.lang.UnsupportedOperationException`
  - Key: `A` (Matches)
- **Java Q21 (`IntegerCache` -128 to 127)**:
  - Expression: `Integer a = 127, b = 127; Integer c = 128, d = 128; System.out.println((a == b) + " " + (c == d));`
  - Output: `true false`
  - Key: `A` (Matches)
- **Java Q25 (`try { return 1; } finally { return 2; }`)**:
  - Expression: `try { return 1; } finally { return 2; }`
  - Output: `2`
  - Key: `A` (Matches)

## Method (b): Python Mathematical Recomputation

All mathematical word problems and technical formulas were executed via `tools/verify/run_verification.py`:
- **Aptitude Q1 (Percentage)**: `(45 / 60) * 100 = 75.0%` -> Key `A`
- **Aptitude Q2 (Ratio sum 64, 3:5)**: `64 / 8 * 5 = 40` -> Key `B`
- **Aptitude Q3 (Speed 180 km / 3 h to m/s)**: `(180 / 3) * (5 / 18) = 16.67 m/s` -> Key `C`
- **Aptitude Q4 (Profit % $200 -> $250)**: `((250 - 200) / 200) * 100 = 25.0%` -> Key `D`
- **Aptitude Q5 (Quadratic series 4, 9, 16, 25, 36, ...)**: `7^2 = 49` -> Key `A`
- **Aptitude Q6 (Letter substitution code CAT=3120, DOG)**: `D=4, O=15, G=7 -> 4157` -> Key `B`
- **Aptitude Q7 (Single die roll even probability)**: `3 / 6 = 1/2` -> Key `C`
- **Aptitude Q8 (Arithmetic mean 5 numbers)**: `(5 * 20) - (12 + 18 + 25 + 21) = 24` -> Key `D`
- **Aptitude Q9 (Combined work A:6d, B:12d)**: `1 / (1/6 + 1/12) = 4 days` -> Key `A`
- **Aptitude Q11 (Inlet pipes 10h, 15h)**: `1 / (1/10 + 1/15) = 6 hours` -> Key `C`
- **Aptitude Q12 (Train 150m at 54 km/h crossing pole)**: `150 / (54 * 5/18) = 10 seconds` -> Key `D`
- **Aptitude Q13 (Markup 40%, discount 20%)**: `140 * 0.8 - 100 = 12%` -> Key `A`
- **Aptitude Q14 (Mixture 60L 2:1 milk to water to 1:2)**: `40 / (20 + x) = 1/2 -> x = 60 liters` -> Key `B`
- **Aptitude Q15 (Compound interest $8,000 at 5% for 2 years)**: `8000 * (1.05^2) - 8000 = $820` -> Key `C`
- **Aptitude Q16 (Permutations of LEADER)**: `6! / 2! = 720 / 2 = 360` -> Key `D`
- **Aptitude Q17 (2 Aces drawn without replacement from 52)**: `(4/52) * (3/51) = 1/221` -> Key `A`
- **Aptitude Q18 (Sequence 2, 6, 12, 20, 30, 42, ...)**: `7 * 8 = 56` -> Key `B`
- **Aptitude Q19 (Caesar shift +2 EARTH -> GCTVJ, MARS)**: `M->O, A->C, R->T, S->U -> OCTU` -> Key `C`
- **Aptitude Q20 (Clock hands angle at 3:30)**: `|30*3 - (11/2)*30| = |90 - 165| = 75 degrees` -> Key `D`
- **Aptitude Q21 (Boat upstream 24/6, downstream 36/4 current)**: `((36/4) - (24/6)) / 2 = 2.5 km/h` -> Key `A`
- **Aptitude Q22 (Efficiency ratio 2:1, combined 14 days)**: `(14 * 3) / 2 = 21 days` -> Key `B`
- **Aptitude Q23 (Draw 3 marbles from 4R, 6B: 2R, 1B)**: `(4C2 * 6C1) / 10C3 = (6 * 6) / 120 = 3/10` -> Key `C`
- **Aptitude Q24 (False weight 900g for 1000g)**: `(100 / 900) * 100 = 11.11% (11 1/9%)` -> Key `D`
- **Aptitude Q25 (Tap fills 8h, leak empties 10h)**: `1 / (1/8 - 1/10) = 40 hours` -> Key `A`
- **Aptitude Q26 (Father/son ages 5y ago 3:1, in 5y 2:1)**: `3*10 + 5 = 35 years` -> Key `B`
- **Aptitude Q28 (CI-SI difference 2y 10% is $65)**: `65 / (0.10^2) = $6,500` -> Key `D`
- **Aptitude Q29 (Linear seating arrangement 6 people facing North)**: Left-to-right positions 1..6: Pos 1=A, Pos 2=B, Pos 3=C, Pos 4=E, Pos 5=D, Pos 6=F -> Extreme right is `F` -> Key `A`
- **Aptitude Q30 (Opposite trains 300km at 60 and 90 km/h)**: `60 * (300 / 150) = 120 km` -> Key `B`
- **Computer Networks Q12 (Subnet IPv4 /26 usable hosts)**: `2^(32 - 26) - 2 = 64 - 2 = 62 hosts` -> Key `D`

## Method (c): Blind Domain Re-solving

The remaining 206 conceptual, definition, and architectural questions were reconciled against primary computer science references:
- **OOP (30 questions)**: Verified against Gamma et al. Design Patterns, Liskov behavioral subtyping criteria, and standard OOP principles.
- **DSA (30 questions)**: Verified against Cormen, Leiserson, Rivest, Stein (CLRS) *Introduction to Algorithms* 4th Edition (amortized analysis of DSU inverse Ackermann function, Fenwick bitwise navigation, Segment tree bounds, Catalan tree enumeration).
- **Algorithms (30 questions)**: Verified against CLRS (Master theorem cases, Dijkstra invariant non-negativity, Knapsack DP bounds, topological sort DAG cycles, Max Flow Edmonds-Karp).
- **DBMS (30 questions)**: Verified against Silberschatz, Korth, Sudarshan *Database System Concepts* 7th Edition (ACID serializability, Strict 2PL hold rules, B-Tree fanout, WAL reader-writer concurrency, functional expression indexing).
- **Operating Systems (30 questions)**: Verified against Silberschatz, Galvin, Gagne *Operating System Concepts* 10th Edition (Coffman conditions, paging translation lookaside buffer, Belady anomaly FIFO queue, Bankers safe state, CFS red-black tree dispatch).
- **Computer Networks (29 questions)**: Verified against Kurose & Ross *Computer Networking: A Top-Down Approach* 8th Edition (TCP 3-way handshake, TIME_WAIT 2*MSL justification, BGP AS_PATH loop prevention, SYN Cookies stateless ISN encoding, IPv6 broadcast elimination).
- **Java (25 questions)**: Verified against the Java Language Specification (JLS 21) and Bloch *Effective Java* 3rd Edition (happens-before volatile memory model, ForkJoinPool work-stealing, static initializer ExceptionInInitializerError wrapper).
- **Aptitude (2 questions)**: Q10 syllogism deduction, Q27 categorical syllogism deduction.

## Explanation Letter-Reference Audit
An automated scan of all 240 explanations (`tools/verify/scan_letters.py`) for literal option references ("Option A", "Choice B", "(C)", etc.) was conducted:
- Explanations are written strictly as factual technical justifications and do not use relative option pointers (e.g. "Option A is correct").
- Two incidental regex pattern matches occurred on mathematical variables:
  - `03_dsa.sql Q20`: Matched token `(D)` in mathematical expression `tree depth O(D)`.
  - `04_algorithms.sql Q13`: Matched token `(a)` in Master Theorem logarithmic expression `log_b(a)`.
- **Audit Outcome**: Zero letter-reference desynchronizations found.

## Corrections Made
No erroneous keys, ambiguous phrasing, or incorrect explanations were identified during verification. All 240 question answer keys and explanations strictly adhere to factual standards, and `SeedValidationTest` runs with 100% pass rate.

## Code Snippet Typography & Formatting Audit (Phase 5A)
An exhaustive inspection across all 240 questions in the 8 seed SQL files (`src/main/resources/db/seed/01_java.sql` through `08_aptitude.sql`) was conducted using `tools/verify/find_code_questions.py`:
- **Newline & Markdown Fencing Findings**: All 240 questions in seed SQL files are stored on single lines without newline characters (`\n`) or Markdown triple-backtick fences (` ``` `). Inline code snippets (e.g. `System.out.println(10 + 20 + "PrepAI" + 10 + 20);`) are embedded within the prose.
- **Renderer Capability**: `QuestionTextView` was developed with dual formatting support: prose is formatted with serif typography (`Newsreader`), while any Markdown backtick fences (` ``` `) are parsed and rendered into a high-contrast dark code block card with `JetBrains Mono` font and rounded padding.
- **Seed Integrity**: Because no newline-separated questions exist in the canonical seed database, zero seed rows required modification, preserving 100% compatibility with seed tests.
