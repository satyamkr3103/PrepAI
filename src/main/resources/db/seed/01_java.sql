INSERT INTO questions (category_id, difficulty, question_text, option_a, option_b, option_c, option_d, correct_option, explanation) VALUES
(1, 'EASY', 'What is the default value of an uninitialized boolean instance variable in Java?', 'false', 'true', 'null', '0', 'A', 'In Java, primitive boolean instance variables are automatically initialized to false by the runtime.'),
(1, 'EASY', 'Which access modifier in Java restricts member visibility strictly to within the declaring class?', 'protected', 'private', 'package-private (default)', 'public', 'B', 'The private modifier limits visibility strictly to the enclosing class.'),
(1, 'EASY', 'Which interface in the Java Collections Framework represents an ordered collection that permits duplicate elements?', 'Set', 'Map', 'List', 'Queue', 'C', 'java.util.List represents an ordered sequence that permits duplicate values and indexed access.'),
(1, 'EASY', 'What is the memory size allocated for a primitive float variable in Java?', '16 bits (2 bytes)', '64 bits (8 bytes)', '128 bits (16 bytes)', '32 bits (4 bytes)', 'D', 'In Java, the primitive float is a single-precision 32-bit IEEE 754 floating-point type.'),
(1, 'EASY', 'Which keyword prevents a class method from being overridden by any subclass in Java?', 'final', 'static', 'abstract', 'const', 'A', 'Declaring a method with the final keyword prevents subclasses from overriding it.'),
(1, 'EASY', 'Which package is automatically imported by the compiler into every Java source file without an explicit import statement?', 'java.util', 'java.lang', 'java.io', 'java.net', 'B', 'The java.lang package contains fundamental classes like Object, String, and System and is imported implicitly.'),
(1, 'EASY', 'Which of the following exceptions is an unchecked exception (subclass of RuntimeException) in Java?', 'IOException', 'SQLException', 'NullPointerException', 'ClassNotFoundException', 'C', 'NullPointerException extends RuntimeException, making it an unchecked exception that does not require mandatory try-catch or throws declaration.'),
(1, 'EASY', 'What does the acronym JVM stand for in the Java ecosystem?', 'Java Variable Machine', 'Java Visual Model', 'Java Vendor Module', 'Java Virtual Machine', 'D', 'JVM stands for Java Virtual Machine, the execution engine that loads, verifies, and executes Java bytecode.'),
(1, 'EASY', 'Which abstract method must be implemented by any class implementing the java.lang.Runnable interface?', 'public void run()', 'public void start()', 'public void execute()', 'public void call()', 'A', 'The Runnable interface defines a single abstract method: public void run().'),
(1, 'EASY', 'In Java, where are string literals stored inside heap memory to promote memory efficiency?', 'Stack frame', 'String Constant Pool', 'PermGen space', 'Metaspace direct buffer', 'B', 'String literals are stored in the String Constant Pool within heap memory to facilitate string interning.'),

(1, 'MEDIUM', 'What is printed by the following expression?

```java
System.out.println(10 + 20 + "PrepAI" + 10 + 20);
```', '1020PrepAI1020', '30PrepAI30', '30PrepAI1020', 'Compile-time error', 'C', 'Evaluation proceeds left to right: 10 + 20 yields 30, concatenated with "PrepAI" becomes "30PrepAI", and subsequent + operators perform string concatenation yielding "30PrepAI1020".'),
(1, 'MEDIUM', 'Introduced as a standard feature in Java 16, which language construct serves as a transparent, immutable data carrier with compiler-generated equals(), hashCode(), and toString()?', 'interface', 'abstract class', 'sealed class', 'record', 'D', 'Records are immutable data carriers that automatically generate canonical constructors, accessors, equals(), hashCode(), and toString().'),
(1, 'MEDIUM', 'In a try-with-resources statement, when are the declared AutoCloseable resources closed?', 'Immediately after the try block finishes, before any catch or finally blocks execute', 'At the very end of the finally block', 'Only when garbage collection reclaims the resource', 'Only if an unhandled exception occurs inside the try block', 'A', 'Resources managed by try-with-resources are closed in reverse order of declaration immediately when the try block terminates, prior to entering catch or finally clauses.'),
(1, 'MEDIUM', 'What is the primary function of the ''sealed'' class modifier introduced in modern Java?', 'It locks the class from garbage collection', 'It restricts which specific subclasses or interfaces may extend or implement it', 'It prevents instantiating instances via reflection', 'It makes all instance fields implicitly final and volatile', 'B', 'A sealed class or interface specifies via the permits clause exactly which classes are authorized to extend or implement it.'),
(1, 'MEDIUM', 'What is printed by the following statements?

```java
String s1 = new String("abc");
String s2 = new String("abc");
System.out.println(s1 == s2);
```', 'true', 'true if string deduplication is enabled', 'false', 'NullPointerException', 'C', 'The == operator checks object reference identity. Since s1 and s2 are instantiated via the new operator, they reside at different heap addresses.'),
(1, 'MEDIUM', 'How does StringBuilder differ primarily from StringBuffer in Java?', 'StringBuilder is thread-safe while StringBuffer is not', 'StringBuilder uses UTF-16 while StringBuffer uses ASCII', 'StringBuilder supports regular expressions while StringBuffer does not', 'StringBuilder is unsynchronized and faster, whereas StringBuffer is thread-safe with synchronized methods', 'D', 'StringBuilder provides an identical API to StringBuffer but lacks method synchronization, delivering higher performance in single-threaded scenarios.'),
(1, 'MEDIUM', 'What occurs at runtime if code attempts to add an element to a collection created by `List.of("alpha", "beta")`?', 'UnsupportedOperationException is thrown', 'The element is appended normally', 'NullPointerException is thrown', 'The list silently ignores the addition', 'A', 'Collections produced by List.of() are unmodifiable; any modification attempt throws UnsupportedOperationException.'),
(1, 'MEDIUM', 'Which standard functional interface in java.util.function accepts a single argument of type T and produces a boolean result?', 'Consumer<T>', 'Predicate<T>', 'Function<T, R>', 'Supplier<T>', 'B', 'Predicate<T> defines boolean test(T t) to evaluate an argument against a condition.'),
(1, 'MEDIUM', 'In CompletableFuture, which method transforms the resulting value asynchronously using a supplied Function on a separate executor?', 'thenRunAsync', 'thenAcceptAsync', 'thenApplyAsync', 'thenCombineAsync', 'C', 'thenApplyAsync takes a Function<T, U> and returns a new CompletionStage executing asynchronously.'),
(1, 'MEDIUM', 'What is the average time complexity of get(key) in a standard java.util.HashMap assuming uniformly distributed hash codes?', 'O(n)', 'O(log n)', 'O(n log n)', 'O(1)', 'D', 'Assuming uniform hash distribution with minimal collisions, hash table bucket lookup operates in constant O(1) average time.'),

(1, 'HARD', 'Consider the following statements:

```java
Integer a = 127, b = 127;
Integer c = 128, d = 128;
System.out.println((a == b) + " " + (c == d));
```

What is printed to standard output?', 'true false', 'true true', 'false false', 'false true', 'A', 'IntegerCache caches autoboxed Integer objects in the range -128 to 127. Values outside this range instantiate distinct objects, making 128 == 128 false.'),
(1, 'HARD', 'What occurs when a thread executing a synchronized method invokes Thread.sleep(1000)?', 'The thread releases the intrinsic monitor and sleeps', 'The thread sleeps while continuing to hold the intrinsic monitor lock', 'The thread drops monitor ownership until notified by notify()', 'An IllegalMonitorStateException is thrown immediately', 'B', 'Thread.sleep() pauses execution without yielding any acquired synchronization locks or monitors.'),
(1, 'HARD', 'In the Java Memory Model, what guarantee is established when Thread 1 writes to a volatile variable and Thread 2 subsequently reads it?', 'Thread 2 acquires a reentrant lock automatically', 'The variable is moved permanently to CPU L1 cache', 'A happens-before relationship is established, guaranteeing visibility of prior writes', 'The thread scheduler elevates Thread 2 priority to real-time', 'C', 'A write to a volatile field happens-before every subsequent read of that same field, enforcing cache coherence and preventing compiler instruction reordering.'),
(1, 'HARD', 'What happens when invoking ConcurrentHashMap.put(key, value) with a null key or value?', 'The null key is mapped to bucket 0', 'The operation is ignored and returns null', 'A special Sentinel object substitutes for null', 'NullPointerException is thrown', 'D', 'ConcurrentHashMap explicitly forbids null keys and null values to prevent ambiguity in multithreaded environments where null could signify missing key or null value.'),
(1, 'HARD', 'What is the return value of a method containing the following block?

```java
try {
    return 1;
} finally {
    return 2;
}
```', '2', '1', 'Compile-time error: unreachable statement', 'IllegalStateException', 'A', 'A return statement inside a finally block overrides any prior return statement or unhandled exception in the try block.'),
(1, 'HARD', 'Introduced in Java 21, what is the primary architecture of Virtual Threads (Project Loom)?', 'Threads executed directly on GPU compute cores', 'Lightweight user-mode threads scheduled by the JVM over a small pool of carrier OS threads', 'Asynchronous reactive callbacks rewritten using compiler macros', 'Kernel-space threads with expanded 8MB stack sizes', 'B', 'Virtual threads are lightweight JVM-managed threads designed for high-throughput, blocking I/O workloads with low memory footprints per thread.'),
(1, 'HARD', 'Why must a class overriding equals(Object) in Java always override hashCode() as well?', 'The compiler rejects compilation if only one is overridden', 'To allow serialization across different JVM vendors', 'To satisfy the contract that two objects deemed equal by equals() must produce identical hash codes', 'To prevent memory leaks when stored in an ArrayList', 'C', 'Hash-based collections like HashMap and HashSet rely on the invariant that equal objects must have identical hash codes to locate the correct bucket.'),
(1, 'HARD', 'What occurs if an uncaught exception is thrown within a static initializer block during class loading?', 'The class loader retries three times before failing', 'The exception is swallowed and the class remains uninitialized', 'The JVM logs a warning and proceeds with default field values', 'The JVM throws ExceptionInInitializerError, and subsequent load attempts throw NoClassDefFoundError', 'D', 'An uncaught exception in a static initializer wraps into an ExceptionInInitializerError; subsequent references to the failed class throw NoClassDefFoundError.'),
(1, 'HARD', 'Which modern garbage collector in the OpenJDK aims for ultra-low pause times (typically sub-millisecond) across terabyte-scale heaps?', 'ZGC (Z Garbage Collector)', 'Serial GC', 'Parallel GC', 'CMS (Concurrent Mark Sweep)', 'A', 'ZGC is a scalable, low-latency concurrent garbage collector designed to keep pause times well under one millisecond regardless of heap size.'),
(1, 'HARD', 'In Java''s ForkJoinPool, what mechanism allows idle worker threads to take tasks from the deques of busy worker threads?', 'Round-robin task stealing', 'Work-stealing from the tail of another thread''s deque', 'Priority-inversion scheduling', 'Semaphore rendezvous transfer', 'B', 'The ForkJoinPool employs a work-stealing algorithm where idle workers steal tasks from the opposite end (tail) of busy workers'' double-ended queues.')
;

