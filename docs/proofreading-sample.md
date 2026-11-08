# PrepAI Question Proofreading Sample

This sample contains 24 randomly selected questions (3 per category, exactly 1 per difficulty: EASY, MEDIUM, HARD), chosen deterministically using `new java.util.Random(2026)` across the 240 verified questions in PrepAI.

In accordance with review guidelines:
- **Section 1** presents the questions with options only (no answer keys and no explanations) for blind, unbiased review.
- **Section 2** (at the bottom) presents the corresponding verified answer keys and detailed explanations.

## Section 1: Questions and Options (Blind Review)

### Question 1 (Database ID: 10)
**Category:** Java | **Difficulty:** EASY

In Java, where are string literals stored inside heap memory to promote memory efficiency?

- **A.** Stack frame
- **B.** String Constant Pool
- **C.** PermGen space
- **D.** Metaspace direct buffer

### Question 2 (Database ID: 11)
**Category:** Java | **Difficulty:** MEDIUM

What is printed by the following expression?

```java
System.out.println(10 + 20 + "PrepAI" + 10 + 20);
```

- **A.** 1020PrepAI1020
- **B.** 30PrepAI30
- **C.** 30PrepAI1020
- **D.** Compile-time error

### Question 3 (Database ID: 28)
**Category:** Java | **Difficulty:** HARD

What occurs if an uncaught exception is thrown within a static initializer block during class loading?

- **A.** The class loader retries three times before failing
- **B.** The exception is swallowed and the class remains uninitialized
- **C.** The JVM logs a warning and proceeds with default field values
- **D.** The JVM throws ExceptionInInitializerError, and subsequent load attempts throw NoClassDefFoundError

### Question 4 (Database ID: 31)
**Category:** OOP | **Difficulty:** EASY

Which core OOP concept bundles data attributes and the methods that manipulate them into a single coherent unit?

- **A.** Encapsulation
- **B.** Polymorphism
- **C.** Inheritance
- **D.** Compilation

### Question 5 (Database ID: 50)
**Category:** OOP | **Difficulty:** MEDIUM

Which SOLID principle asserts that high-level modules should not depend on low-level modules, but rather both should depend on abstractions?

- **A.** Single Responsibility Principle
- **B.** Liskov Substitution Principle
- **C.** Interface Segregation Principle
- **D.** Dependency Inversion Principle

### Question 6 (Database ID: 59)
**Category:** OOP | **Difficulty:** HARD

Which behavioral pattern defines a one-to-many subscription model so that state changes in a subject automatically notify registered observers?

- **A.** Observer
- **B.** Mediator
- **C.** State
- **D.** Memento

### Question 7 (Database ID: 64)
**Category:** DSA | **Difficulty:** EASY

Which data structure organizes elements as independent nodes where each node stores a data value and a pointer reference to the subsequent node?

- **A.** Dynamic Array
- **B.** Hash Table
- **C.** B-Tree
- **D.** Singly Linked List

### Question 8 (Database ID: 77)
**Category:** DSA | **Difficulty:** MEDIUM

What is the worst-case time complexity of inserting a single element into a binary heap containing N elements?

- **A.** O(log N)
- **B.** O(1)
- **C.** O(N)
- **D.** O(N log N)

### Question 9 (Database ID: 85)
**Category:** DSA | **Difficulty:** HARD

What algorithmic design enables a Skip List to provide average O(log N) search, insertion, and deletion without requiring complex tree rotations?

- **A.** Probabilistically assigned multi-level forward pointer express lanes
- **B.** Storing nodes in circular contiguous memory buffers
- **C.** Hashing keys into fixed prime-sized buckets
- **D.** Pre-sorting nodes during background idle cycles

### Question 10 (Database ID: 99)
**Category:** Algorithms | **Difficulty:** EASY

What are the three canonical steps that characterize every Divide-and-Conquer algorithm?

- **A.** Divide, Conquer, Combine
- **B.** Guess, Check, Verify
- **C.** Sort, Partition, Prune
- **D.** Select, Pivot, Recurse

### Question 11 (Database ID: 110)
**Category:** Algorithms | **Difficulty:** MEDIUM

What problem is efficiently solved by Kadane's Algorithm in linear O(N) time with O(1) space?

- **A.** Finding the longest palindromic substring
- **B.** Finding the median of two sorted arrays
- **C.** Finding the longest increasing subsequence
- **D.** Finding the contiguous subarray within a one-dimensional numerical array that has the maximum sum

### Question 12 (Database ID: 120)
**Category:** Algorithms | **Difficulty:** HARD

In Johnson's Algorithm for all-pairs shortest paths on sparse graphs, which algorithm is executed in the preprocessing phase to reweight edges to non-negative values?

- **A.** Dijkstra's Algorithm
- **B.** Bellman-Ford Algorithm from an added universal source vertex
- **C.** Floyd-Warshall Algorithm
- **D.** Prim's Algorithm

### Question 13 (Database ID: 122)
**Category:** DBMS | **Difficulty:** EASY

Which SQL DDL command deletes all rows from a table rapidly by deallocating data pages without logging individual row deletions, resetting identity counters?

- **A.** DELETE
- **B.** TRUNCATE
- **C.** DROP
- **D.** ALTER

### Question 14 (Database ID: 131)
**Category:** DBMS | **Difficulty:** MEDIUM

What is the fundamental architectural difference between SQL WHERE and HAVING clauses during query execution?

- **A.** WHERE is used with views; HAVING is used with physical tables
- **B.** HAVING can only compare integers; WHERE compares strings
- **C.** WHERE filters individual source rows before aggregation; HAVING filters grouped sets after aggregation
- **D.** There is no difference; they are interchangeable aliases

### Question 15 (Database ID: 145)
**Category:** DBMS | **Difficulty:** HARD

How does Multi-Version Concurrency Control (MVCC) ensure that read operations never block or wait for concurrent write operations?

- **A.** By escalating all read locks to exclusive locks
- **B.** By terminating any query that takes more than 50 milliseconds
- **C.** By providing readers with an immutable snapshot of older committed row versions while concurrent writers generate new versions with newer timestamps
- **D.** By converting all writes into asynchronous background jobs

### Question 16 (Database ID: 155)
**Category:** Operating Systems | **Difficulty:** EASY

What is the fundamental lightweight unit of CPU execution comprising a program counter, register set, and private stack, while sharing heap memory with peers in the same process?

- **A.** A Thread
- **B.** A Microkernel
- **C.** A Virtual Page
- **D.** A Coroutine

### Question 17 (Database ID: 161)
**Category:** Operating Systems | **Difficulty:** MEDIUM

Which four conditions are collectively necessary and sufficient for a deadlock to arise in an operating system (Coffman conditions)?

- **A.** Mutual Exclusion, Preemption, Starvation, Paging
- **B.** Hold and Wait, Preemption, Inversion, Paging
- **C.** Mutual Exclusion, Hold and Wait, No Preemption, Circular Wait
- **D.** Circular Wait, Resource Sharing, Segmentation, Semaphore

### Question 18 (Database ID: 173)
**Category:** Operating Systems | **Difficulty:** HARD

In Peterson's Algorithm for two-process mutual exclusion, what two shared data structures are used to coordinate critical section entry?

- **A.** A counting semaphore and a mutex
- **B.** Two binary semaphores
- **C.** A boolean flag array flag[2] indicating entry intent, and an integer turn variable indicating priority
- **D.** A synchronized priority queue and a spin counter

### Question 19 (Database ID: 184)
**Category:** Computer Networks | **Difficulty:** EASY

What is the standard total bit length of an IPv4 address?

- **A.** 16 bits
- **B.** 64 bits
- **C.** 128 bits
- **D.** 32 bits

### Question 20 (Database ID: 198)
**Category:** Computer Networks | **Difficulty:** MEDIUM

What defines the fundamental difference between Symmetric and Asymmetric Cryptography in secure communication?

- **A.** Symmetric uses hardware acceleration; asymmetric uses software
- **B.** Symmetric uses a single shared secret key for both encryption and decryption; asymmetric uses mathematically linked public/private key pairs
- **C.** Symmetric cannot be decrypted; asymmetric can
- **D.** Symmetric is used only for email; asymmetric for web browsing

### Question 21 (Database ID: 202)
**Category:** Computer Networks | **Difficulty:** HARD

In TCP congestion control, what exact trigger causes the sender to initiate Fast Retransmit without waiting for the retransmission timeout (RTO) timer to expire?

- **A.** Receiving an explicit ICMP source quench message
- **B.** Receiving 3 duplicate ACKs (4 identical ACKs total) for the same sequence number
- **C.** The congestion window dropping to zero
- **D.** The physical link carrier signal dropping

### Question 22 (Database ID: 217)
**Category:** Aptitude | **Difficulty:** EASY

A standard fair six-sided die is rolled once. What is the probability of rolling an even number?

- **A.** 1/3
- **B.** 1/6
- **C.** 1/2
- **D.** 2/3

### Question 23 (Database ID: 229)
**Category:** Aptitude | **Difficulty:** MEDIUM

If in a cipher language EARTH is encoded as GCTVJ by shifting each letter forward by 2 positions, how is the word MARS encoded in the same cipher?

- **A.** NBSU
- **B.** PDTU
- **C.** OCTU
- **D.** OBST

### Question 24 (Database ID: 234)
**Category:** Aptitude | **Difficulty:** HARD

A merchant professes to sell sugar at cost price, but fraudulently uses a false weight that measures 900 grams instead of 1 kilogram (1000 grams). What is the merchant's exact profit percentage?

- **A.** 10.00%
- **B.** 9.09%
- **C.** 12.50%
- **D.** 11.11% (11 1/9%)

---

## Section 2: Answer Keys and Explanations (Independent Verification)

### Answer for Question 1 (Database ID: 10)
- **Category:** Java
- **Difficulty:** EASY
- **Correct Option:** **B**
- **Explanation:** String literals are stored in the String Constant Pool within heap memory to facilitate string interning.

### Answer for Question 2 (Database ID: 11)
- **Category:** Java
- **Difficulty:** MEDIUM
- **Correct Option:** **C**
- **Explanation:** Evaluation proceeds left to right: 10 + 20 yields 30, concatenated with "PrepAI" becomes "30PrepAI", and subsequent + operators perform string concatenation yielding "30PrepAI1020".

### Answer for Question 3 (Database ID: 28)
- **Category:** Java
- **Difficulty:** HARD
- **Correct Option:** **D**
- **Explanation:** An uncaught exception in a static initializer wraps into an ExceptionInInitializerError; subsequent references to the failed class throw NoClassDefFoundError.

### Answer for Question 4 (Database ID: 31)
- **Category:** OOP
- **Difficulty:** EASY
- **Correct Option:** **A**
- **Explanation:** Encapsulation is the bundling of data and the operations acting on that data into a single class while restricting direct access to internal components.

### Answer for Question 5 (Database ID: 50)
- **Category:** OOP
- **Difficulty:** MEDIUM
- **Correct Option:** **D**
- **Explanation:** The Dependency Inversion Principle (DIP) dictates that high-level policy code and low-level detail code must both depend on shared abstractions (interfaces).

### Answer for Question 6 (Database ID: 59)
- **Category:** OOP
- **Difficulty:** HARD
- **Correct Option:** **A**
- **Explanation:** The Observer pattern maintains a list of dependents that are automatically notified of state changes via an update() callback method.

### Answer for Question 7 (Database ID: 64)
- **Category:** DSA
- **Difficulty:** EASY
- **Correct Option:** **D**
- **Explanation:** A Singly Linked List consists of sequence nodes linked sequentially via next pointers.

### Answer for Question 8 (Database ID: 77)
- **Category:** DSA
- **Difficulty:** MEDIUM
- **Correct Option:** **A**
- **Explanation:** Inserting an element appends it at the bottom and bubbles it up along the height of the tree, which is bounded by O(log N).

### Answer for Question 9 (Database ID: 85)
- **Category:** DSA
- **Difficulty:** HARD
- **Correct Option:** **A**
- **Explanation:** Skip lists construct layered linked lists where nodes are elevated to higher express levels with probability p, facilitating logarithmic search via forward skip pointers.

### Answer for Question 10 (Database ID: 99)
- **Category:** Algorithms
- **Difficulty:** EASY
- **Correct Option:** **A**
- **Explanation:** Divide-and-conquer decomposes the problem into smaller subproblems (Divide), solves the subproblems recursively (Conquer), and merges their results into the final answer (Combine).

### Answer for Question 11 (Database ID: 110)
- **Category:** Algorithms
- **Difficulty:** MEDIUM
- **Correct Option:** **D**
- **Explanation:** Kadane's algorithm tracks max_ending_here = max(arr[i], max_ending_here + arr[i]) to compute the maximum subarray sum in a single O(N) linear scan.

### Answer for Question 12 (Database ID: 120)
- **Category:** Algorithms
- **Difficulty:** HARD
- **Correct Option:** **B**
- **Explanation:** Johnson's algorithm adds a synthetic source connected to all vertices with weight 0, runs Bellman-Ford to find vertex potentials h(v), and reweights edges as w'(u,v) = w(u,v) + h(u) - h(v) >= 0, enabling N fast Dijkstra runs.

### Answer for Question 13 (Database ID: 122)
- **Category:** DBMS
- **Difficulty:** EASY
- **Correct Option:** **B**
- **Explanation:** TRUNCATE removes all tuples from a table with minimal logging and resets auto-increment sequences, unlike DELETE which logs each row.

### Answer for Question 14 (Database ID: 131)
- **Category:** DBMS
- **Difficulty:** MEDIUM
- **Correct Option:** **C**
- **Explanation:** The query engine evaluates WHERE to eliminate qualifying rows before performing GROUP BY aggregations, while HAVING evaluates post-aggregation groups.

### Answer for Question 15 (Database ID: 145)
- **Category:** DBMS
- **Difficulty:** HARD
- **Correct Option:** **C**
- **Explanation:** MVCC keeps multiple timestamped versions of data rows so that read transactions view a consistent past snapshot without taking shared locks, ensuring readers never block writers and writers never block readers.

### Answer for Question 16 (Database ID: 155)
- **Category:** Operating Systems
- **Difficulty:** EASY
- **Correct Option:** **A**
- **Explanation:** A thread is the smallest schedulable execution unit within a process, sharing code, data, and OS resources with other threads of the process.

### Answer for Question 17 (Database ID: 161)
- **Category:** Operating Systems
- **Difficulty:** MEDIUM
- **Correct Option:** **C**
- **Explanation:** The four Coffman conditions (Mutual Exclusion, Hold and Wait, No Preemption, Circular Wait) must hold simultaneously for a system deadlock to occur.

### Answer for Question 18 (Database ID: 173)
- **Category:** Operating Systems
- **Difficulty:** HARD
- **Correct Option:** **C**
- **Explanation:** Peterson's algorithm combines a boolean array flag[2] where each process signals intent, and an integer turn variable yielding priority to the competing process, guaranteeing mutual exclusion and progress.

### Answer for Question 19 (Database ID: 184)
- **Category:** Computer Networks
- **Difficulty:** EASY
- **Correct Option:** **D**
- **Explanation:** An IPv4 address consists of 32 bits, divided into four 8-bit octets represented in dotted-decimal format (e.g., 192.168.1.1).

### Answer for Question 20 (Database ID: 198)
- **Category:** Computer Networks
- **Difficulty:** MEDIUM
- **Correct Option:** **B**
- **Explanation:** Symmetric algorithms (e.g. AES) use identical keys for encryption and decryption; asymmetric algorithms (e.g. RSA, ECC) use public keys for encryption and private keys for decryption.

### Answer for Question 21 (Database ID: 202)
- **Category:** Computer Networks
- **Difficulty:** HARD
- **Correct Option:** **B**
- **Explanation:** When a packet is lost while subsequent packets arrive, the receiver sends duplicate ACKs. Receiving 3 duplicate ACKs indicates packet loss, prompting immediate retransmission without waiting for RTO timer expiry.

### Answer for Question 22 (Database ID: 217)
- **Category:** Aptitude
- **Difficulty:** EASY
- **Correct Option:** **C**
- **Explanation:** The sample space has 6 outcomes: {1, 2, 3, 4, 5, 6}. The favorable even outcomes are {2, 4, 6} (3 outcomes). P(even) = 3 / 6 = 1/2.

### Answer for Question 23 (Database ID: 229)
- **Category:** Aptitude
- **Difficulty:** MEDIUM
- **Correct Option:** **C**
- **Explanation:** Each letter is shifted forward by 2: M (+2) = O, A (+2) = C, R (+2) = T, S (+2) = U. The encoded word is OCTU.

### Answer for Question 24 (Database ID: 234)
- **Category:** Aptitude
- **Difficulty:** HARD
- **Correct Option:** **D**
- **Explanation:** Profit % = [Error / (True Weight - Error)] * 100 = [100 / (1000 - 100)] * 100 = (100 / 900) * 100 = 100/9 = 11.11%.

