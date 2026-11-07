# PrepAI Question Bank (240 Verified Questions)

Complete index of all seed questions across 8 categories, 3 difficulty tiers (10 Easy, 10 Medium, 10 Hard per subject).

## Java Core

### Java Core — Q1 [EASY]
**Question:** What is the default value of an uninitialized boolean instance variable in Java?

- **A)** false
- **B)** true
- **C)** null
- **D)** 0

**Correct Option:** `A`

**Explanation:** In Java, primitive boolean instance variables are automatically initialized to false by the runtime.

---

### Java Core — Q2 [EASY]
**Question:** Which access modifier in Java restricts member visibility strictly to within the declaring class?

- **A)** protected
- **B)** private
- **C)** package-private (default)
- **D)** public

**Correct Option:** `B`

**Explanation:** The private modifier limits visibility strictly to the enclosing class.

---

### Java Core — Q3 [EASY]
**Question:** Which interface in the Java Collections Framework represents an ordered collection that permits duplicate elements?

- **A)** Set
- **B)** Map
- **C)** List
- **D)** Queue

**Correct Option:** `C`

**Explanation:** java.util.List represents an ordered sequence that permits duplicate values and indexed access.

---

### Java Core — Q4 [EASY]
**Question:** What is the memory size allocated for a primitive float variable in Java?

- **A)** 16 bits (2 bytes)
- **B)** 64 bits (8 bytes)
- **C)** 128 bits (16 bytes)
- **D)** 32 bits (4 bytes)

**Correct Option:** `D`

**Explanation:** In Java, the primitive float is a single-precision 32-bit IEEE 754 floating-point type.

---

### Java Core — Q5 [EASY]
**Question:** Which keyword prevents a class method from being overridden by any subclass in Java?

- **A)** final
- **B)** static
- **C)** abstract
- **D)** const

**Correct Option:** `A`

**Explanation:** Declaring a method with the final keyword prevents subclasses from overriding it.

---

### Java Core — Q6 [EASY]
**Question:** Which package is automatically imported by the compiler into every Java source file without an explicit import statement?

- **A)** java.util
- **B)** java.lang
- **C)** java.io
- **D)** java.net

**Correct Option:** `B`

**Explanation:** The java.lang package contains fundamental classes like Object, String, and System and is imported implicitly.

---

### Java Core — Q7 [EASY]
**Question:** Which of the following exceptions is an unchecked exception (subclass of RuntimeException) in Java?

- **A)** IOException
- **B)** SQLException
- **C)** NullPointerException
- **D)** ClassNotFoundException

**Correct Option:** `C`

**Explanation:** NullPointerException extends RuntimeException, making it an unchecked exception that does not require mandatory try-catch or throws declaration.

---

### Java Core — Q8 [EASY]
**Question:** What does the acronym JVM stand for in the Java ecosystem?

- **A)** Java Variable Machine
- **B)** Java Visual Model
- **C)** Java Vendor Module
- **D)** Java Virtual Machine

**Correct Option:** `D`

**Explanation:** JVM stands for Java Virtual Machine, the execution engine that loads, verifies, and executes Java bytecode.

---

### Java Core — Q9 [EASY]
**Question:** Which abstract method must be implemented by any class implementing the java.lang.Runnable interface?

- **A)** public void run()
- **B)** public void start()
- **C)** public void execute()
- **D)** public void call()

**Correct Option:** `A`

**Explanation:** The Runnable interface defines a single abstract method: public void run().

---

### Java Core — Q10 [EASY]
**Question:** In Java, where are string literals stored inside heap memory to promote memory efficiency?

- **A)** Stack frame
- **B)** String Constant Pool
- **C)** PermGen space
- **D)** Metaspace direct buffer

**Correct Option:** `B`

**Explanation:** String literals are stored in the String Constant Pool within heap memory to facilitate string interning.

---

### Java Core — Q11 [MEDIUM]
**Question:** What is printed by the expression: System.out.println(10 + 20 + "PrepAI" + 10 + 20);?

- **A)** 1020PrepAI1020
- **B)** 30PrepAI30
- **C)** 30PrepAI1020
- **D)** Compile-time error

**Correct Option:** `C`

**Explanation:** Evaluation proceeds left to right: 10 + 20 yields 30, concatenated with "PrepAI" becomes "30PrepAI", and subsequent + operators perform string concatenation yielding "30PrepAI1020".

---

### Java Core — Q12 [MEDIUM]
**Question:** Introduced as a standard feature in Java 16, which language construct serves as a transparent, immutable data carrier with compiler-generated equals(), hashCode(), and toString()?

- **A)** interface
- **B)** abstract class
- **C)** sealed class
- **D)** record

**Correct Option:** `D`

**Explanation:** Records are immutable data carriers that automatically generate canonical constructors, accessors, equals(), hashCode(), and toString().

---

### Java Core — Q13 [MEDIUM]
**Question:** In a try-with-resources statement, when are the declared AutoCloseable resources closed?

- **A)** Immediately after the try block finishes, before any catch or finally blocks execute
- **B)** At the very end of the finally block
- **C)** Only when garbage collection reclaims the resource
- **D)** Only if an unhandled exception occurs inside the try block

**Correct Option:** `A`

**Explanation:** Resources managed by try-with-resources are closed in reverse order of declaration immediately when the try block terminates, prior to entering catch or finally clauses.

---

### Java Core — Q14 [MEDIUM]
**Question:** What is the primary function of the 'sealed' class modifier introduced in modern Java?

- **A)** It locks the class from garbage collection
- **B)** It restricts which specific subclasses or interfaces may extend or implement it
- **C)** It prevents instantiating instances via reflection
- **D)** It makes all instance fields implicitly final and volatile

**Correct Option:** `B`

**Explanation:** A sealed class or interface specifies via the permits clause exactly which classes are authorized to extend or implement it.

---

### Java Core — Q15 [MEDIUM]
**Question:** What will String s1 = new String("abc"); String s2 = new String("abc"); System.out.println(s1 == s2); print?

- **A)** true
- **B)** true if string deduplication is enabled
- **C)** false
- **D)** NullPointerException

**Correct Option:** `C`

**Explanation:** The == operator checks object reference identity. Since s1 and s2 are instantiated via the new operator, they reside at different heap addresses.

---

### Java Core — Q16 [MEDIUM]
**Question:** How does StringBuilder differ primarily from StringBuffer in Java?

- **A)** StringBuilder is thread-safe while StringBuffer is not
- **B)** StringBuilder uses UTF-16 while StringBuffer uses ASCII
- **C)** StringBuilder supports regular expressions while StringBuffer does not
- **D)** StringBuilder is unsynchronized and faster, whereas StringBuffer is thread-safe with synchronized methods

**Correct Option:** `D`

**Explanation:** StringBuilder provides an identical API to StringBuffer but lacks method synchronization, delivering higher performance in single-threaded scenarios.

---

### Java Core — Q17 [MEDIUM]
**Question:** What occurs at runtime if code attempts to add an element to a collection created by List.of("alpha", "beta")?

- **A)** UnsupportedOperationException is thrown
- **B)** The element is appended normally
- **C)** NullPointerException is thrown
- **D)** The list silently ignores the addition

**Correct Option:** `A`

**Explanation:** Collections produced by List.of() are unmodifiable; any modification attempt throws UnsupportedOperationException.

---

### Java Core — Q18 [MEDIUM]
**Question:** Which standard functional interface in java.util.function accepts a single argument of type T and produces a boolean result?

- **A)** Consumer<T>
- **B)** Predicate<T>
- **C)** Function<T, R>
- **D)** Supplier<T>

**Correct Option:** `B`

**Explanation:** Predicate<T> defines boolean test(T t) to evaluate an argument against a condition.

---

### Java Core — Q19 [MEDIUM]
**Question:** In CompletableFuture, which method transforms the resulting value asynchronously using a supplied Function on a separate executor?

- **A)** thenRunAsync
- **B)** thenAcceptAsync
- **C)** thenApplyAsync
- **D)** thenCombineAsync

**Correct Option:** `C`

**Explanation:** thenApplyAsync takes a Function<T, U> and returns a new CompletionStage executing asynchronously.

---

### Java Core — Q20 [MEDIUM]
**Question:** What is the average time complexity of get(key) in a standard java.util.HashMap assuming uniformly distributed hash codes?

- **A)** O(n)
- **B)** O(log n)
- **C)** O(n log n)
- **D)** O(1)

**Correct Option:** `D`

**Explanation:** Assuming uniform hash distribution with minimal collisions, hash table bucket lookup operates in constant O(1) average time.

---

### Java Core — Q21 [HARD]
**Question:** Consider: Integer a = 127, b = 127; Integer c = 128, d = 128; System.out.println((a == b) + " " + (c == d)); What is printed?

- **A)** true false
- **B)** true true
- **C)** false false
- **D)** false true

**Correct Option:** `A`

**Explanation:** IntegerCache caches autoboxed Integer objects in the range -128 to 127. Values outside this range instantiate distinct objects, making 128 == 128 false.

---

### Java Core — Q22 [HARD]
**Question:** What occurs when a thread executing a synchronized method invokes Thread.sleep(1000)?

- **A)** The thread releases the intrinsic monitor and sleeps
- **B)** The thread sleeps while continuing to hold the intrinsic monitor lock
- **C)** The thread drops monitor ownership until notified by notify()
- **D)** An IllegalMonitorStateException is thrown immediately

**Correct Option:** `B`

**Explanation:** Thread.sleep() pauses execution without yielding any acquired synchronization locks or monitors.

---

### Java Core — Q23 [HARD]
**Question:** In the Java Memory Model, what guarantee is established when Thread 1 writes to a volatile variable and Thread 2 subsequently reads it?

- **A)** Thread 2 acquires a reentrant lock automatically
- **B)** The variable is moved permanently to CPU L1 cache
- **C)** A happens-before relationship is established, guaranteeing visibility of prior writes
- **D)** The thread scheduler elevates Thread 2 priority to real-time

**Correct Option:** `C`

**Explanation:** A write to a volatile field happens-before every subsequent read of that same field, enforcing cache coherence and preventing compiler instruction reordering.

---

### Java Core — Q24 [HARD]
**Question:** What happens when invoking ConcurrentHashMap.put(key, value) with a null key or value?

- **A)** The null key is mapped to bucket 0
- **B)** The operation is ignored and returns null
- **C)** A special Sentinel object substitutes for null
- **D)** NullPointerException is thrown

**Correct Option:** `D`

**Explanation:** ConcurrentHashMap explicitly forbids null keys and null values to prevent ambiguity in multithreaded environments where null could signify missing key or null value.

---

### Java Core — Q25 [HARD]
**Question:** What is the return value of a method with: try { return 1; } finally { return 2; }?

- **A)** 2
- **B)** 1
- **C)** Compile-time error: unreachable statement
- **D)** IllegalStateException

**Correct Option:** `A`

**Explanation:** A return statement inside a finally block overrides any prior return statement or unhandled exception in the try block.

---

### Java Core — Q26 [HARD]
**Question:** Introduced in Java 21, what is the primary architecture of Virtual Threads (Project Loom)?

- **A)** Threads executed directly on GPU compute cores
- **B)** Lightweight user-mode threads scheduled by the JVM over a small pool of carrier OS threads
- **C)** Asynchronous reactive callbacks rewritten using compiler macros
- **D)** Kernel-space threads with expanded 8MB stack sizes

**Correct Option:** `B`

**Explanation:** Virtual threads are lightweight JVM-managed threads designed for high-throughput, blocking I/O workloads with low memory footprints per thread.

---

### Java Core — Q27 [HARD]
**Question:** Why must a class overriding equals(Object) in Java always override hashCode() as well?

- **A)** The compiler rejects compilation if only one is overridden
- **B)** To allow serialization across different JVM vendors
- **C)** To satisfy the contract that two objects deemed equal by equals() must produce identical hash codes
- **D)** To prevent memory leaks when stored in an ArrayList

**Correct Option:** `C`

**Explanation:** Hash-based collections like HashMap and HashSet rely on the invariant that equal objects must have identical hash codes to locate the correct bucket.

---

### Java Core — Q28 [HARD]
**Question:** What occurs if an uncaught exception is thrown within a static initializer block during class loading?

- **A)** The class loader retries three times before failing
- **B)** The exception is swallowed and the class remains uninitialized
- **C)** The JVM logs a warning and proceeds with default field values
- **D)** The JVM throws ExceptionInInitializerError, and subsequent load attempts throw NoClassDefFoundError

**Correct Option:** `D`

**Explanation:** An uncaught exception in a static initializer wraps into an ExceptionInInitializerError; subsequent references to the failed class throw NoClassDefFoundError.

---

### Java Core — Q29 [HARD]
**Question:** Which modern garbage collector in the OpenJDK aims for ultra-low pause times (typically sub-millisecond) across terabyte-scale heaps?

- **A)** ZGC (Z Garbage Collector)
- **B)** Serial GC
- **C)** Parallel GC
- **D)** CMS (Concurrent Mark Sweep)

**Correct Option:** `A`

**Explanation:** ZGC is a scalable, low-latency concurrent garbage collector designed to keep pause times well under one millisecond regardless of heap size.

---

### Java Core — Q30 [HARD]
**Question:** In Java's ForkJoinPool, what mechanism allows idle worker threads to take tasks from the deques of busy worker threads?

- **A)** Round-robin task stealing
- **B)** Work-stealing from the tail of another thread's deque
- **C)** Priority-inversion scheduling
- **D)** Semaphore rendezvous transfer

**Correct Option:** `B`

**Explanation:** The ForkJoinPool employs a work-stealing algorithm where idle workers steal tasks from the opposite end (tail) of busy workers' double-ended queues.

---

## Object-Oriented Programming

### Object-Oriented Programming — Q1 [EASY]
**Question:** Which core OOP concept bundles data attributes and the methods that manipulate them into a single coherent unit?

- **A)** Encapsulation
- **B)** Polymorphism
- **C)** Inheritance
- **D)** Compilation

**Correct Option:** `A`

**Explanation:** Encapsulation is the bundling of data and the operations acting on that data into a single class while restricting direct access to internal components.

---

### Object-Oriented Programming — Q2 [EASY]
**Question:** Which OOP principle allows entities to take on different forms, enabling a single interface to represent multiple underlying forms?

- **A)** Compilation
- **B)** Polymorphism
- **C)** Encapsulation
- **D)** Serialization

**Correct Option:** `B`

**Explanation:** Polymorphism (from Greek meaning many forms) enables objects of different types to respond to the same interface or method call appropriately.

---

### Object-Oriented Programming — Q3 [EASY]
**Question:** In object-oriented terminology, what is a specific concrete instance created from a class blueprint called?

- **A)** A variable
- **B)** A function
- **C)** An object
- **D)** An algorithm

**Correct Option:** `C`

**Explanation:** An object is a self-contained runtime entity that encapsulates state and behavior defined by its class blueprint.

---

### Object-Oriented Programming — Q4 [EASY]
**Question:** Which mechanism enables a new class to inherit fields and methods from an existing class, promoting code reuse?

- **A)** Encapsulation
- **B)** Overloading
- **C)** Aggregation
- **D)** Inheritance

**Correct Option:** `D`

**Explanation:** Inheritance allows a derived child class to acquire characteristics and behaviors from a base parent class.

---

### Object-Oriented Programming — Q5 [EASY]
**Question:** What type of method declares a signature but provides no implementation body in its declaring class?

- **A)** Abstract method
- **B)** Static method
- **C)** Final method
- **D)** Native method

**Correct Option:** `A`

**Explanation:** An abstract method declares a signature without an implementation, requiring concrete subclasses to provide the implementation.

---

### Object-Oriented Programming — Q6 [EASY]
**Question:** In OOP, what special class member is invoked automatically when an object instance is instantiated?

- **A)** Destructor
- **B)** Constructor
- **C)** Mutator
- **D)** Accessor

**Correct Option:** `B`

**Explanation:** A constructor is a special initialization subroutine executed whenever the new operator instantiates a class.

---

### Object-Oriented Programming — Q7 [EASY]
**Question:** Which concept focuses on exposing only essential interface details to callers while suppressing internal implementation complexities?

- **A)** Inheritance
- **B)** Polymorphism
- **C)** Abstraction
- **D)** Overloading

**Correct Option:** `C`

**Explanation:** Abstraction hides background details and implementation complexity, exposing only essential interactions to callers.

---

### Object-Oriented Programming — Q8 [EASY]
**Question:** What form of strong association exists between an Engine and a Car, where the Engine's lifecycle is strictly owned and destroyed with the Car?

- **A)** Association
- **B)** Aggregation
- **C)** Dependency
- **D)** Composition

**Correct Option:** `D`

**Explanation:** Composition is a strong form of 'has-a' association where the child part cannot exist independently of the parent composite entity.

---

### Object-Oriented Programming — Q9 [EASY]
**Question:** Method overloading (defining multiple methods with the same name but distinct parameter signatures) is an example of what type of polymorphism?

- **A)** Compile-time (static) polymorphism
- **B)** Run-time (dynamic) polymorphism
- **C)** Parametric polymorphism
- **D)** Coercion polymorphism

**Correct Option:** `A`

**Explanation:** Method overloading is resolved at compile time based on parameter types and counts, classifying it as static polymorphism.

---

### Object-Oriented Programming — Q10 [EASY]
**Question:** Which reference keyword is conventionally used in object-oriented languages to access members of the immediate parent superclass?

- **A)** this
- **B)** super
- **C)** base
- **D)** parent

**Correct Option:** `B`

**Explanation:** The super keyword references members of the immediate parent superclass from within a subclass.

---

### Object-Oriented Programming — Q11 [MEDIUM]
**Question:** In the SOLID design principles, what does the letter 'L' represent?

- **A)** Law of Demeter
- **B)** Late Binding Principle
- **C)** Liskov Substitution Principle
- **D)** Linear Inheritance Principle

**Correct Option:** `C`

**Explanation:** The L in SOLID stands for the Liskov Substitution Principle (LSP), formulated by Barbara Liskov in 1987.

---

### Object-Oriented Programming — Q12 [MEDIUM]
**Question:** Which statement accurately describes the distinction between method overloading and method overriding?

- **A)** Overloading requires inheritance; overriding happens in one class
- **B)** Both require identical parameter types and return types
- **C)** Overriding is resolved at compile time; overloading at runtime
- **D)** Overloading occurs within the same class using different parameters; overriding occurs across subclasses using identical signatures

**Correct Option:** `D`

**Explanation:** Overloading provides multiple methods with identical names but different parameter lists in the same class; overriding redefines an inherited parent method in a subclass with an identical signature.

---

### Object-Oriented Programming — Q13 [MEDIUM]
**Question:** According to the Single Responsibility Principle (SRP) in software engineering, a class should have how many reasons to change?

- **A)** Exactly one
- **B)** Up to three
- **C)** One reason per public method
- **D)** As many as necessary for high cohesion

**Correct Option:** `A`

**Explanation:** The Single Responsibility Principle asserts that a module or class should have one, and only one, reason to change (i.e., responsibility to a single actor).

---

### Object-Oriented Programming — Q14 [MEDIUM]
**Question:** What is the key lifecycle difference between Aggregation and Composition?

- **A)** Composition supports independent lifecycles; aggregation does not
- **B)** In aggregation, child objects can exist independently of the parent; in composition, child objects cannot exist without the parent
- **C)** Aggregation uses private inheritance; composition uses public inheritance
- **D)** There is no conceptual difference in modern software engineering

**Correct Option:** `B`

**Explanation:** Aggregation represents a weak 'has-a' relationship where components survive parent destruction; composition represents strong ownership where components cannot exist without the whole.

---

### Object-Oriented Programming — Q15 [MEDIUM]
**Question:** What architectural dilemma occurs in multiple inheritance when a class inherits from two classes that both inherit from the same base class?

- **A)** The Liskov Paradox
- **B)** The Fragile Base Problem
- **C)** The Diamond Problem
- **D)** The Cyclic Dependency Trap

**Correct Option:** `C`

**Explanation:** The Diamond Problem arises when a subclass inherits two copies of a base class's members along divergent inheritance paths, causing ambiguity over which implementation to execute.

---

### Object-Oriented Programming — Q16 [MEDIUM]
**Question:** Which widely accepted design guideline suggests assembling components at runtime rather than relying on deep inheritance hierarchies?

- **A)** Inheritance over Composition
- **B)** Open Closed Hierarchy
- **C)** Liskov Coupling Guideline
- **D)** Composition over Inheritance

**Correct Option:** `D`

**Explanation:** The 'favor composition over inheritance' guideline promotes code flexibility and looser coupling by combining objects with interfaces rather than subclassing.

---

### Object-Oriented Programming — Q17 [MEDIUM]
**Question:** What is the core directive of the Open/Closed Principle (OCP) in software architecture?

- **A)** Software entities should be open for extension, but closed for modification
- **B)** All classes must be open for inheritance, but closed to composition
- **C)** Source files must be open-source, but binary distributions closed
- **D)** Methods should be open to all threads, but closed to exceptions

**Correct Option:** `A`

**Explanation:** The Open/Closed Principle states that classes should be designable to allow new behaviors to be added (open for extension) without altering existing source code (closed for modification).

---

### Object-Oriented Programming — Q18 [MEDIUM]
**Question:** What does 'coupling' measure in object-oriented software design?

- **A)** The speed of network communication between nodes
- **B)** The degree of interdependence and knowledge between different modules or classes
- **C)** The percentage of code covered by automated tests
- **D)** The depth of the inheritance tree

**Correct Option:** `B`

**Explanation:** Coupling measures how closely connected two modules are. Loose coupling is preferred because changes in one module minimize impact on others.

---

### Object-Oriented Programming — Q19 [MEDIUM]
**Question:** What does 'cohesion' measure within a single software class or module?

- **A)** The time taken to serialize an object to JSON
- **B)** The number of public fields exposed
- **C)** How strongly focused and related the responsibilities inside the module are
- **D)** The memory consumption of static variables

**Correct Option:** `C`

**Explanation:** Cohesion measures how tightly focused and related the functions and responsibilities within a single unit are. High cohesion is desirable.

---

### Object-Oriented Programming — Q20 [MEDIUM]
**Question:** Which SOLID principle asserts that high-level modules should not depend on low-level modules, but rather both should depend on abstractions?

- **A)** Single Responsibility Principle
- **B)** Liskov Substitution Principle
- **C)** Interface Segregation Principle
- **D)** Dependency Inversion Principle

**Correct Option:** `D`

**Explanation:** The Dependency Inversion Principle (DIP) dictates that high-level policy code and low-level detail code must both depend on shared abstractions (interfaces).

---

### Object-Oriented Programming — Q21 [HARD]
**Question:** What is the 'Fragile Base Class' problem in object-oriented architectures?

- **A)** Modifying an internal implementation detail in a base class can silently break subclasses that rely on original behaviors
- **B)** Base classes exceeding 1000 lines crash the compiler
- **C)** Abstract base classes cannot be serialized to disk
- **D)** A base class with static members cannot be extended across packages

**Correct Option:** `A`

**Explanation:** The Fragile Base Class problem arises when seemingly safe modifications to a superclass inadvertently disrupt invariants or assumptions in derived subclasses.

---

### Object-Oriented Programming — Q22 [HARD]
**Question:** Which creational design pattern restricts class instantiation to a single unique instance and provides a globally accessible access point?

- **A)** Factory Method
- **B)** Singleton
- **C)** Builder
- **D)** Prototype

**Correct Option:** `B`

**Explanation:** The Singleton pattern guarantees that a class has only one instance across the application lifecycle while providing a synchronized global accessor.

---

### Object-Oriented Programming — Q23 [HARD]
**Question:** Under the Liskov Substitution Principle (LSP), what rule governs the preconditions of an overridden method in a derived subclass?

- **A)** Preconditions may be made stricter in the subclass
- **B)** Preconditions must be removed entirely
- **C)** Preconditions cannot be strengthened in the subclass; they may only be weakened or preserved
- **D)** Preconditions must throw exceptions on null arguments

**Correct Option:** `C`

**Explanation:** Subtypes cannot demand more strict requirements (stronger preconditions) than their supertypes, or callers using the supertype contract would fail.

---

### Object-Oriented Programming — Q24 [HARD]
**Question:** What design guideline is formalized by the Law of Demeter (Principle of Least Knowledge)?

- **A)** Classes should never exceed three levels of inheritance
- **B)** All private fields must provide public getters and setters
- **C)** Interfaces should not contain more than two methods
- **D)** A method should only invoke methods on its own fields, its arguments, and objects it instantiates directly, avoiding chained traversals

**Correct Option:** `D`

**Explanation:** The Law of Demeter advises against method-chaining deep across object graphs (a.getB().getC().doAction()), keeping each unit aware only of its immediate neighbors.

---

### Object-Oriented Programming — Q25 [HARD]
**Question:** How does the Strategy behavioral design pattern achieve interchangeable algorithm execution at runtime?

- **A)** By defining a family of algorithms, encapsulating each into a class implementing a common interface, and injecting them into the context
- **B)** By using dynamic bytecode manipulation and reflection
- **C)** By creating deep inheritance trees overriding a single template method
- **D)** By generating static nested classes for every variation

**Correct Option:** `A`

**Explanation:** The Strategy pattern encapsulates interchangeable algorithms behind a shared interface, allowing context objects to switch strategies dynamically.

---

### Object-Oriented Programming — Q26 [HARD]
**Question:** What is the primary difference between the Factory Method pattern and the Abstract Factory pattern?

- **A)** Factory Method is behavioral; Abstract Factory is structural
- **B)** Factory Method creates a single product via class inheritance; Abstract Factory creates families of related products via object composition
- **C)** Factory Method uses reflection; Abstract Factory uses static methods
- **D)** There is no functional distinction between the two patterns

**Correct Option:** `B`

**Explanation:** Factory Method delegates single-object creation to subclass overriding; Abstract Factory defines an interface with multiple methods to create entire families of related or dependent objects.

---

### Object-Oriented Programming — Q27 [HARD]
**Question:** Which structural design pattern dynamically attaches additional responsibilities to an object by wrapping it in an enclosing decorator object?

- **A)** Adapter
- **B)** Facade
- **C)** Decorator
- **D)** Bridge

**Correct Option:** `C`

**Explanation:** The Decorator pattern wraps an object with one or more decorator classes sharing the same interface, extending behavior dynamically without modifying the underlying class.

---

### Object-Oriented Programming — Q28 [HARD]
**Question:** In behavioral subtyping according to the Liskov Substitution Principle, what constraint applies to method postconditions in derived subclasses?

- **A)** Postconditions may be omitted completely
- **B)** Postconditions must be identical to parent postconditions without variation
- **C)** Postconditions can be weakened to allow broader outcomes
- **D)** Postconditions cannot be weakened in the subclass; they may only be strengthened or preserved

**Correct Option:** `D`

**Explanation:** A subclass must fulfill at least everything promised by the superclass (cannot weaken postconditions), though it is permitted to deliver more specific guarantees (stronger postconditions).

---

### Object-Oriented Programming — Q29 [HARD]
**Question:** Which behavioral pattern defines a one-to-many subscription model so that state changes in a subject automatically notify registered observers?

- **A)** Observer
- **B)** Mediator
- **C)** State
- **D)** Memento

**Correct Option:** `A`

**Explanation:** The Observer pattern maintains a list of dependents that are automatically notified of state changes via an update() callback method.

---

### Object-Oriented Programming — Q30 [HARD]
**Question:** Why does modeling a Square as a subclass of Rectangle often violate the Liskov Substitution Principle (LSP) in software?

- **A)** Because a Square has 4 equal sides while a Rectangle has 2 pairs
- **B)** Because calling setWidth() independently of setHeight() on a Square breaks the invariant that height and width are strictly equal
- **C)** Because modern compilers do not allow overriding geometric accessors
- **D)** Because Square requires floating point precision for diagonal calculation

**Correct Option:** `B`

**Explanation:** If Rectangle permits modifying width without affecting height, substituting a Square (where width must always equal height) violates client expectations and breaks LSP.

---

## Data Structures

### Data Structures — Q1 [EASY]
**Question:** Which linear data structure enforces a Last-In, First-Out (LIFO) access discipline?

- **A)** Stack
- **B)** Queue
- **C)** Array
- **D)** Linked List

**Correct Option:** `A`

**Explanation:** A Stack permits insertion and removal exclusively at one end (top), following the Last-In, First-Out (LIFO) principle.

---

### Data Structures — Q2 [EASY]
**Question:** Which linear data structure operates according to the First-In, First-Out (FIFO) principle?

- **A)** Stack
- **B)** Queue
- **C)** Binary Tree
- **D)** Priority Queue

**Correct Option:** `B`

**Explanation:** A Queue inserts elements at the rear and removes them from the front, observing First-In, First-Out (FIFO) ordering.

---

### Data Structures — Q3 [EASY]
**Question:** What is the time complexity to access an arbitrary element by its numerical index in a contiguous array?

- **A)** O(N)
- **B)** O(log N)
- **C)** O(1)
- **D)** O(N^2)

**Correct Option:** `C`

**Explanation:** Because array elements are stored in contiguous memory addresses, calculating target_address = base_address + index * element_size executes in O(1) constant time.

---

### Data Structures — Q4 [EASY]
**Question:** Which data structure organizes elements as independent nodes where each node stores a data value and a pointer reference to the subsequent node?

- **A)** Dynamic Array
- **B)** Hash Table
- **C)** B-Tree
- **D)** Singly Linked List

**Correct Option:** `D`

**Explanation:** A Singly Linked List consists of sequence nodes linked sequentially via next pointers.

---

### Data Structures — Q5 [EASY]
**Question:** What is the maximum tree height of a balanced binary search tree containing N nodes?

- **A)** O(log N)
- **B)** O(N)
- **C)** O(1)
- **D)** O(N log N)

**Correct Option:** `A`

**Explanation:** In a balanced binary tree, height is logarithmically bounded by O(log_2 N), guaranteeing efficient lookups.

---

### Data Structures — Q6 [EASY]
**Question:** Which depth-first tree traversal technique recursively visits the left subtree, followed by the current root node, and concludes with the right subtree?

- **A)** Preorder traversal
- **B)** Inorder traversal
- **C)** Postorder traversal
- **D)** Level-order traversal

**Correct Option:** `B`

**Explanation:** Inorder traversal processes nodes in Left -> Root -> Right sequence, producing sorted order in a Binary Search Tree.

---

### Data Structures — Q7 [EASY]
**Question:** In a standard max-heap data structure, where is the node with the maximum key value guaranteed to reside?

- **A)** At the deepest leaf node
- **B)** In the left child of the root
- **C)** At the root node
- **D)** In the middle level

**Correct Option:** `C`

**Explanation:** The max-heap property mandates that every parent node is greater than or equal to its children, placing the global maximum at the root.

---

### Data Structures — Q8 [EASY]
**Question:** Which double-ended data structure allows insertion and deletion of elements efficiently at both its head and tail?

- **A)** Stack
- **B)** Standard Queue
- **C)** Max-Heap
- **D)** Deque (Double-Ended Queue)

**Correct Option:** `D`

**Explanation:** A Deque (Double-Ended Queue) supports O(1) insertion and removal at both front and back ends.

---

### Data Structures — Q9 [EASY]
**Question:** What is the minimum number of standard single-ended FIFO queues required to implement a LIFO stack?

- **A)** 2
- **B)** 1
- **C)** 3
- **D)** 4

**Correct Option:** `A`

**Explanation:** Two queues are required to emulate a stack by shifting elements between them on either push or pop operations.

---

### Data Structures — Q10 [EASY]
**Question:** In a singly circular linked list, what address does the 'next' pointer of the final terminal node reference?

- **A)** null
- **B)** The head (first) node
- **C)** The penultimate node
- **D)** Itself

**Correct Option:** `B`

**Explanation:** In a circular linked list, the tail node's next reference loops back to point to the list's head node rather than null.

---

### Data Structures — Q11 [MEDIUM]
**Question:** What is the worst-case time complexity of searching for a target key in an unbalanced Binary Search Tree of N nodes that has degenerated into a linear chain?

- **A)** O(1)
- **B)** O(log N)
- **C)** O(N)
- **D)** O(N log N)

**Correct Option:** `C`

**Explanation:** When elements are inserted in sorted order into an unbalancing BST, the tree degenerates into a linear linked list of height N, causing worst-case search to degrade to O(N).

---

### Data Structures — Q12 [MEDIUM]
**Question:** In Floyd's Cycle-Finding Algorithm (Tortoise and Hare) for detecting a loop in a linked list, how do the two pointer pointers advance?

- **A)** Both advance 1 node per iteration
- **B)** Slow advances 2 nodes; fast advances 1 node
- **C)** Fast advances 3 nodes; slow advances 1 node
- **D)** Slow advances 1 node per step; fast advances 2 nodes per step

**Correct Option:** `D`

**Explanation:** Floyd's cycle detection advances the slow pointer by 1 node and the fast pointer by 2 nodes. If a cycle exists, the fast pointer will lap the slow pointer inside the loop.

---

### Data Structures — Q13 [MEDIUM]
**Question:** What defines an AVL tree in computer science data structures?

- **A)** A self-balancing BST where the height difference between left and right subtrees of any node is at most 1
- **B)** A complete binary tree with all leaves colored red
- **C)** A multiway search tree with at least 5 children per node
- **D)** A binary tree stored in an array with heap order

**Correct Option:** `A`

**Explanation:** An AVL tree is a self-balancing binary search tree where the balance factor (height(left) - height(right)) of every node is strictly within {-1, 0, 1}.

---

### Data Structures — Q14 [MEDIUM]
**Question:** In hash table collision resolution using open addressing with linear probing, what phenomenon describes consecutive occupied slots grouping together and increasing search times?

- **A)** Secondary hashing
- **B)** Primary clustering
- **C)** Direct chaining
- **D)** Rehashing explosion

**Correct Option:** `B`

**Explanation:** Primary clustering occurs when collisions cause long contiguous blocks of occupied buckets to form, worsening lookup performance.

---

### Data Structures — Q15 [MEDIUM]
**Question:** In a binary tree where the root node is considered level 0, what is the maximum possible number of nodes at level L?

- **A)** L^2
- **B)** 2 * L
- **C)** 2^L
- **D)** 2^(L+1) - 1

**Correct Option:** `C`

**Explanation:** At each level down a binary tree, the capacity doubles: level 0 has 2^0=1 node, level 1 has 2^1=2, and level L has up to 2^L nodes.

---

### Data Structures — Q16 [MEDIUM]
**Question:** Which data structure is fundamentally utilized to manage discovered vertices in Breadth-First Search (BFS) graph traversal?

- **A)** Stack
- **B)** Max-Heap
- **C)** Binary Search Tree
- **D)** Queue

**Correct Option:** `D`

**Explanation:** BFS visits vertices in level-by-level distance order, requiring a FIFO Queue to process vertices in the exact order discovered.

---

### Data Structures — Q17 [MEDIUM]
**Question:** What is the worst-case time complexity of inserting a single element into a binary heap containing N elements?

- **A)** O(log N)
- **B)** O(1)
- **C)** O(N)
- **D)** O(N log N)

**Correct Option:** `A`

**Explanation:** Inserting an element appends it at the bottom and bubbles it up along the height of the tree, which is bounded by O(log N).

---

### Data Structures — Q18 [MEDIUM]
**Question:** Which specialized tree data structure is optimal for autocomplete search, spell checking, and retrieving strings based on common prefixes?

- **A)** Segment Tree
- **B)** Trie (Prefix Tree)
- **C)** Splay Tree
- **D)** Interval Tree

**Correct Option:** `B`

**Explanation:** A Trie (or prefix tree) stores characters along edges, allowing all strings sharing a given prefix to be retrieved in O(L) time where L is the prefix length.

---

### Data Structures — Q19 [MEDIUM]
**Question:** In a balanced Red-Black Tree, what fundamental invariant applies to the root node of the tree?

- **A)** It must be Red
- **B)** It must alternate colors every insertion
- **C)** It must be Black
- **D)** It has no color assignment

**Correct Option:** `C`

**Explanation:** Property 2 of Red-Black trees mandates that the root node must always be colored Black.

---

### Data Structures — Q20 [MEDIUM]
**Question:** What is the auxiliary space complexity required to recursively invert a binary tree having a maximum depth of D?

- **A)** O(1)
- **B)** O(N log N)
- **C)** O(2^D)
- **D)** O(D)

**Correct Option:** `D`

**Explanation:** Recursive tree inversion requires call stack memory proportional to the maximum recursion depth, which equals the tree depth O(D).

---

### Data Structures — Q21 [HARD]
**Question:** In a Disjoint Set Union (DSU) data structure incorporating both Path Compression and Union by Rank heuristics, what is the amortized time complexity per find/union operation?

- **A)** O(alpha(N)), where alpha is the inverse Ackermann function
- **B)** O(log N)
- **C)** O(1) strictly deterministic
- **D)** O(sqrt(N))

**Correct Option:** `A`

**Explanation:** Combining path compression with union by rank produces an amortized time per operation bounded by O(alpha(N)), where alpha(N) is the exceedingly slow-growing inverse Ackermann function (effectively <= 4 for all practical universe sizes).

---

### Data Structures — Q22 [HARD]
**Question:** Which self-adjusting binary search tree restructures itself after every access by performing tree rotations to move the accessed node to the root?

- **A)** Red-Black Tree
- **B)** Splay Tree
- **C)** 2-3-4 Tree
- **D)** B+ Tree

**Correct Option:** `B`

**Explanation:** A Splay Tree performs splay operations (zig, zig-zig, zig-zag rotations) to bring recently accessed elements to the root, guaranteeing amortized O(log N) operations.

---

### Data Structures — Q23 [HARD]
**Question:** For an array of size N, what is the worst-case time complexity of a point update and a range sum query in a Segment Tree?

- **A)** O(1) update, O(N) query
- **B)** O(N) update, O(1) query
- **C)** O(log N) for both point update and range query
- **D)** O(sqrt(N)) for both operations

**Correct Option:** `C`

**Explanation:** A Segment Tree partitions the array into canonical segments of height log N, allowing both point updates and range queries to operate in O(log N) time.

---

### Data Structures — Q24 [HARD]
**Question:** What is the upper bound on the tree height of a balanced B-Tree of order M indexing N distinct keys?

- **A)** O(M log N)
- **B)** O(N / M)
- **C)** O(sqrt(N))
- **D)** O(log_M N)

**Correct Option:** `D`

**Explanation:** Because every internal node in a B-Tree of order M has up to M children, the height is bounded logarithmically by O(log_M N), minimizing disk block reads.

---

### Data Structures — Q25 [HARD]
**Question:** What algorithmic design enables a Skip List to provide average O(log N) search, insertion, and deletion without requiring complex tree rotations?

- **A)** Probabilistically assigned multi-level forward pointer express lanes
- **B)** Storing nodes in circular contiguous memory buffers
- **C)** Hashing keys into fixed prime-sized buckets
- **D)** Pre-sorting nodes during background idle cycles

**Correct Option:** `A`

**Explanation:** Skip lists construct layered linked lists where nodes are elevated to higher express levels with probability p, facilitating logarithmic search via forward skip pointers.

---

### Data Structures — Q26 [HARD]
**Question:** When designing a high-performance Least Recently Used (LRU) Cache supporting strictly O(1) get(key) and put(key, value) operations, which combination of data structures is optimal?

- **A)** Array and Binary Heap
- **B)** Hash Map combined with a Doubly Linked List
- **C)** Red-Black Tree and Circular Queue
- **D)** Splay Tree and Stack

**Correct Option:** `B`

**Explanation:** A Hash Map provides O(1) node lookup by key, while a Doubly Linked List allows O(1) removal and re-insertion of accessed nodes at the head of the cache.

---

### Data Structures — Q27 [HARD]
**Question:** In a Treap data structure, how are node values and node priorities maintained simultaneously?

- **A)** Max-heap on values, BST on priorities
- **B)** Strict AVL balance on both values and priorities
- **C)** Binary Search Tree order on keys, and Heap order on randomly assigned priorities
- **D)** B-Tree multiway order on keys, FIFO queue on priorities

**Correct Option:** `C`

**Explanation:** A Treap (Tree + Heap) maintains BST ordering on its keys while satisfying heap order on randomly generated priority values, guaranteeing average O(log N) height without complex rebalancing.

---

### Data Structures — Q28 [HARD]
**Question:** How many structurally distinct Binary Search Trees (BSTs) can be formed with N distinct, sorted keys?

- **A)** 2^N - N
- **B)** N! (N factorial)
- **C)** N^2
- **D)** The N-th Catalan number: C_N = (2N)! / ((N+1)! * N!)

**Correct Option:** `D`

**Explanation:** The number of unique BST structures that can be formed using N distinct keys is given by the N-th Catalan number, C_N = (2N)! / ((N+1)! * N!).

---

### Data Structures — Q29 [HARD]
**Question:** In a Fibonacci Heap, what is the amortized time complexity of the decrease-key operation?

- **A)** O(1)
- **B)** O(log N)
- **C)** O(N)
- **D)** O(log log N)

**Correct Option:** `A`

**Explanation:** Fibonacci heaps achieve amortized O(1) decrease-key by cutting the modified node from its parent and cascading cuts, making them optimal for Dijkstra's algorithm.

---

### Data Structures — Q30 [HARD]
**Question:** In a 1-indexed Fenwick Tree (Binary Indexed Tree), what bitwise arithmetic formula computes the parent/next index to update after updating index i?

- **A)** i - 1
- **B)** i + (i & -i)
- **C)** i * 2
- **D)** i | (i >> 1)

**Correct Option:** `B`

**Explanation:** A Fenwick Tree propagates updates to responsible ancestor intervals by repeatedly adding the lowest set bit (least significant 1-bit), computed as i + (i & -i).

---

## Algorithms

### Algorithms — Q1 [EASY]
**Question:** What is the worst-case time complexity of Binary Search on a sorted array of N elements?

- **A)** O(log N)
- **B)** O(N)
- **C)** O(1)
- **D)** O(N log N)

**Correct Option:** `A`

**Explanation:** Binary Search repeatedly halves the search interval at each step, yielding an O(log_2 N) worst-case time complexity.

---

### Algorithms — Q2 [EASY]
**Question:** Which comparison-based sorting algorithm has an average-case time complexity of O(N log N) but degrades to O(N^2) in the worst case when an unfavorable pivot is chosen?

- **A)** Merge Sort
- **B)** Quick Sort
- **C)** Heap Sort
- **D)** Counting Sort

**Correct Option:** `B`

**Explanation:** Quick Sort partitions around a pivot. With good pivots it achieves O(N log N) average performance, but poor pivot selection (such as extreme elements in sorted data) degrades to O(N^2).

---

### Algorithms — Q3 [EASY]
**Question:** Which algorithmic paradigm solves complex problems by breaking them down into overlapping subproblems, solving each subproblem once, and caching results in memory?

- **A)** Greedy Approach
- **B)** Backtracking
- **C)** Dynamic Programming
- **D)** Divide and Conquer

**Correct Option:** `C`

**Explanation:** Dynamic Programming utilizes optimal substructure and overlapping subproblems, memoizing or tabulating intermediate subproblem solutions to prevent redundant re-computation.

---

### Algorithms — Q4 [EASY]
**Question:** What is the worst-case time complexity of Bubble Sort when sorting an array of N elements in reverse order?

- **A)** O(N)
- **B)** O(log N)
- **C)** O(N log N)
- **D)** O(N^2)

**Correct Option:** `D`

**Explanation:** Bubble Sort performs N*(N-1)/2 adjacent comparisons and swaps in the worst-case reversed scenario, resulting in O(N^2) time complexity.

---

### Algorithms — Q5 [EASY]
**Question:** Which greedy graph algorithm constructs a Minimum Spanning Tree (MST) by growing a single connected tree from an arbitrary starting vertex, greedily adding the minimum-weight incident edge?

- **A)** Prim's Algorithm
- **B)** Kruskal's Algorithm
- **C)** Dijkstra's Algorithm
- **D)** Floyd-Warshall Algorithm

**Correct Option:** `A`

**Explanation:** Prim's algorithm grows a single MST component from an arbitrary start node by repeatedly attaching the cheapest edge that connects an unvisited vertex to the growing tree.

---

### Algorithms — Q6 [EASY]
**Question:** In an unweighted graph with V vertices and E edges, which search algorithm finds the shortest path (minimum edge count) from a source node to all other nodes in O(V + E) time?

- **A)** Depth-First Search
- **B)** Breadth-First Search
- **C)** Dijkstra's Algorithm
- **D)** A* Search

**Correct Option:** `B`

**Explanation:** Because all edges have uniform unit cost, BFS expands outward in concentric radial layers, ensuring the first time a vertex is visited corresponds to its shortest path.

---

### Algorithms — Q7 [EASY]
**Question:** Which basic search algorithm inspects each element of a collection sequentially from first to last until a match is found or the collection is exhausted?

- **A)** Binary Search
- **B)** Interpolation Search
- **C)** Linear Search
- **D)** Exponential Search

**Correct Option:** `C`

**Explanation:** Linear Search steps through an unsorted array sequentially, running in O(N) worst-case time.

---

### Algorithms — Q8 [EASY]
**Question:** Which divide-and-conquer sorting algorithm provides guaranteed O(N log N) worst-case performance and stability, at the expense of requiring O(N) auxiliary memory?

- **A)** Quick Sort
- **B)** Heap Sort
- **C)** Selection Sort
- **D)** Merge Sort

**Correct Option:** `D`

**Explanation:** Merge Sort recursively splits the array in half and merges sorted halves, ensuring deterministic O(N log N) time and stable element preservation with O(N) temporary buffer space.

---

### Algorithms — Q9 [EASY]
**Question:** What are the three canonical steps that characterize every Divide-and-Conquer algorithm?

- **A)** Divide, Conquer, Combine
- **B)** Guess, Check, Verify
- **C)** Sort, Partition, Prune
- **D)** Select, Pivot, Recurse

**Correct Option:** `A`

**Explanation:** Divide-and-conquer decomposes the problem into smaller subproblems (Divide), solves the subproblems recursively (Conquer), and merges their results into the final answer (Combine).

---

### Algorithms — Q10 [EASY]
**Question:** Which classic algorithm computes the shortest path from a single source vertex to all other vertices in a directed graph having strictly non-negative edge weights?

- **A)** Bellman-Ford Algorithm
- **B)** Dijkstra's Algorithm
- **C)** Floyd-Warshall Algorithm
- **D)** Kruskal's Algorithm

**Correct Option:** `B`

**Explanation:** Dijkstra's algorithm uses a priority queue to iteratively extract the closest unvisited vertex, correctly computing shortest paths provided all edge weights are non-negative.

---

### Algorithms — Q11 [MEDIUM]
**Question:** What is the time complexity of the standard 2D dynamic programming solution for the 0/1 Knapsack problem with N items and maximum weight capacity W?

- **A)** O(N + W)
- **B)** O(2^N)
- **C)** O(N * W)
- **D)** O(N log W)

**Correct Option:** `C`

**Explanation:** The 0/1 Knapsack DP table has dimensions (N+1) x (W+1). Computing each cell takes O(1) time, yielding pseudo-polynomial time complexity O(N * W).

---

### Algorithms — Q12 [MEDIUM]
**Question:** Which graph traversal technique detects cycles in a directed graph in O(V + E) time by tracking vertices across three states: Unvisited, Currently Visiting, and Fully Visited?

- **A)** Kruskal's spanning tree traversal
- **B)** Prim's priority traversal
- **C)** Bidirectional BFS traversal
- **D)** DFS with three-color vertex coloring (White, Gray, Black)

**Correct Option:** `D`

**Explanation:** During DFS on a directed graph, if an edge leads to a Gray vertex (currently in the active recursion call stack), a back-edge exists, confirming a cycle.

---

### Algorithms — Q13 [MEDIUM]
**Question:** Applying the Master Theorem to the recurrence relation T(N) = 2T(N/2) + O(N), what is the resulting asymptotic time complexity?

- **A)** O(N log N)
- **B)** O(N^2)
- **C)** O(N)
- **D)** O(log N)

**Correct Option:** `A`

**Explanation:** Here a=2, b=2, and f(N)=N. Since log_b(a) = log_2(2) = 1, we have f(N) = Theta(N^1). By Case 2 of the Master Theorem, T(N) = Theta(N log N).

---

### Algorithms — Q14 [MEDIUM]
**Question:** In Kruskal's Minimum Spanning Tree algorithm, which auxiliary data structure is fundamentally employed to detect and prevent cycles when considering candidate edges?

- **A)** Fibonacci Heap
- **B)** Disjoint Set Union (Union-Find / DSU)
- **C)** Binary Search Tree
- **D)** Segment Tree

**Correct Option:** `B`

**Explanation:** Kruskal's algorithm sorts edges by weight and uses a Disjoint Set Union (DSU) structure to check in near-constant time whether the endpoints of an edge already belong to the same connected component.

---

### Algorithms — Q15 [MEDIUM]
**Question:** What is the time complexity of Counting Sort on an array of N integers whose values fall in the non-negative integer range [0, K]?

- **A)** O(N * K)
- **B)** O(N log K)
- **C)** O(N + K)
- **D)** O(K log N)

**Correct Option:** `C`

**Explanation:** Counting Sort tallies frequencies in a histogram array of size K+1 and computes prefix sums, completing in linear O(N + K) time without comparison operations.

---

### Algorithms — Q16 [MEDIUM]
**Question:** Which dynamic programming algorithm computes all-pairs shortest paths in a weighted directed graph without negative cycles in O(V^3) time?

- **A)** Dijkstra with binary heap
- **B)** Bellman-Ford algorithm
- **C)** Johnson's algorithm
- **D)** Floyd-Warshall Algorithm

**Correct Option:** `D`

**Explanation:** The Floyd-Warshall algorithm computes shortest paths between all pairs of vertices via a triple-nested loop testing each vertex k as an intermediate waypoint, running in O(V^3) time.

---

### Algorithms — Q17 [MEDIUM]
**Question:** Which string searching algorithm precomputes a Longest Proper Prefix which is also a Suffix (LPS) array to achieve O(N + M) worst-case pattern matching without backtracking?

- **A)** Knuth-Morris-Pratt (KMP) Algorithm
- **B)** Boyer-Moore Algorithm
- **C)** Rabin-Karp Algorithm
- **D)** Aho-Corasick Algorithm

**Correct Option:** `A`

**Explanation:** The KMP algorithm constructs the pi (LPS) array in O(M) time, allowing the pattern pointer to shift forward without re-examining previously matched text characters, achieving linear O(N + M) matching.

---

### Algorithms — Q18 [MEDIUM]
**Question:** What is the time complexity of computing a Topological Sort of a Directed Acyclic Graph (DAG) with V vertices and E edges using Kahn's in-degree algorithm?

- **A)** O(V * E)
- **B)** O(V + E)
- **C)** O(V^2)
- **D)** O(E log V)

**Correct Option:** `B`

**Explanation:** Kahn's algorithm initializes in-degrees in O(V + E), enqueues zero in-degree vertices, and processes each vertex and incident edge once, running in O(V + E) time.

---

### Algorithms — Q19 [MEDIUM]
**Question:** Which single-source shortest path algorithm accommodates graphs with negative edge weights and successfully detects the presence of reachable negative-weight cycles?

- **A)** Dijkstra's Algorithm
- **B)** Prim's Algorithm
- **C)** Bellman-Ford Algorithm
- **D)** Kruskal's Algorithm

**Correct Option:** `C`

**Explanation:** Bellman-Ford relaxes all edges |V|-1 times in O(V * E) time; a further relaxation step that reduces any distance confirms a negative-weight cycle.

---

### Algorithms — Q20 [MEDIUM]
**Question:** What problem is efficiently solved by Kadane's Algorithm in linear O(N) time with O(1) space?

- **A)** Finding the longest palindromic substring
- **B)** Finding the median of two sorted arrays
- **C)** Finding the longest increasing subsequence
- **D)** Finding the contiguous subarray within a one-dimensional numerical array that has the maximum sum

**Correct Option:** `D`

**Explanation:** Kadane's algorithm tracks max_ending_here = max(arr[i], max_ending_here + arr[i]) to compute the maximum subarray sum in a single O(N) linear scan.

---

### Algorithms — Q21 [HARD]
**Question:** In the A* heuristic search algorithm, what formal property must the heuristic function h(n) satisfy to guarantee that the search will always return an optimal shortest path?

- **A)** Admissibility (h(n) must never overestimate the true minimum cost to reach the goal)
- **B)** Monotonicity with negative weights
- **C)** Strict equality to zero for all nodes
- **D)** Linear proportionality to remaining edge count

**Correct Option:** `A`

**Explanation:** An admissible heuristic never overestimates the actual cost from node n to the goal. For tree search, admissibility guarantees optimality; for graph search, consistency (monotonicity) guarantees optimality without reopening closed nodes.

---

### Algorithms — Q22 [HARD]
**Question:** Which network flow algorithm computes maximum flow in O(V * E^2) time by choosing the shortest augmenting path using Breadth-First Search (BFS)?

- **A)** Ford-Fulkerson with DFS
- **B)** Edmonds-Karp Algorithm
- **C)** Dinic's Algorithm
- **D)** Push-Relabel Algorithm

**Correct Option:** `B`

**Explanation:** The Edmonds-Karp algorithm is an implementation of Ford-Fulkerson that uses BFS to find augmenting paths with the fewest edges, terminating in O(V * E^2) time.

---

### Algorithms — Q23 [HARD]
**Question:** What are the average-case and worst-case time complexities of the Quickselect algorithm for finding the k-th smallest element in an unsorted array of N elements?

- **A)** O(log N) average, O(N) worst-case
- **B)** O(N log N) average, O(N^2) worst-case
- **C)** O(N) average, O(N^2) worst-case
- **D)** O(N) in both average and worst case

**Correct Option:** `C`

**Explanation:** Quickselect recurses into only one partition half around the pivot, yielding O(N + N/2 + N/4 ...) = O(N) average time, but degrades to O(N^2) if the pivot repeatedly fails to partition effectively.

---

### Algorithms — Q24 [HARD]
**Question:** What is the asymptotic time complexity of Strassen's matrix multiplication algorithm for multiplying two N x N matrices?

- **A)** O(N^3)
- **B)** O(N^2 log N)
- **C)** O(N^2.5)
- **D)** O(N^(log_2 7)) which is approximately O(N^2.807)

**Correct Option:** `D`

**Explanation:** Strassen's method computes matrix products using 7 recursive multiplications instead of 8, achieving recurrence T(N) = 7T(N/2) + O(N^2), yielding O(N^(log_2 7)) approx O(N^2.807).

---

### Algorithms — Q25 [HARD]
**Question:** Which algorithm identifies all Strongly Connected Components (SCCs) in a directed graph in a single DFS pass using low-link values and a vertex stack in O(V + E) time?

- **A)** Tarjan's SCC Algorithm
- **B)** Kosaraju's SCC Algorithm
- **C)** Dijkstra's Algorithm
- **D)** Fleury's Algorithm

**Correct Option:** `A`

**Explanation:** Tarjan's algorithm performs a single DFS traversal, using discovery times and low-link values with a stack to identify root vertices of strongly connected components in O(V + E) time.

---

### Algorithms — Q26 [HARD]
**Question:** In the Rabin-Karp string search algorithm, what mathematical technique allows sliding-window hash computations of length M to execute in O(1) average time per character shift?

- **A)** Universal hashing on static blocks
- **B)** Rolling hash function using polynomial arithmetic modulo a large prime
- **C)** MD5 hashing on string slices
- **D)** MurmurHash on character arrays

**Correct Option:** `B`

**Explanation:** A rolling hash subtracts the contribution of the outgoing character, multiplies by base b, and adds the incoming character modulo prime p in O(1) time.

---

### Algorithms — Q27 [HARD]
**Question:** What is the asymptotic time complexity of the Hopcroft-Karp algorithm for finding maximum cardinality matchings in an unweighted bipartite graph?

- **A)** O(V * E)
- **B)** O(V^2)
- **C)** O(E * sqrt(V))
- **D)** O(E log V)

**Correct Option:** `C`

**Explanation:** Hopcroft-Karp combines BFS to find multiple vertex-disjoint shortest augmenting paths simultaneously in phases followed by DFS, achieving O(E * sqrt(V)) time complexity.

---

### Algorithms — Q28 [HARD]
**Question:** Which dynamic programming optimization reduces the time complexity of transitions of the form dp[i] = min_{j < i} (dp[j] + m_j * x_i) from O(N^2) to O(N log N) or O(N)?

- **A)** Divide and Conquer DP
- **B)** Knuth Optimization
- **C)** Aliens Trick (Lagrangian Duality)
- **D)** Convex Hull Trick

**Correct Option:** `D`

**Explanation:** The Convex Hull Trick maintains the lower envelope of a set of linear functions y = m*x + c, allowing the minimum linear value at x=x_i to be queried via binary search or monotonic pointers in O(log N) or O(1) amortized time.

---

### Algorithms — Q29 [HARD]
**Question:** How is the Maximum Bipartite Matching problem solved via network flow reduction?

- **A)** By constructing a flow network with a super source connected to set U, directed edges from U to V with unit capacity, and set V connected to a super sink with unit capacity
- **B)** By converting the bipartite graph into a complete undirected graph and applying Kruskal's MST algorithm
- **C)** By computing the minimum cut of the original graph directly using Bellman-Ford
- **D)** By finding the Eulerian tour of the bipartite graph

**Correct Option:** `A`

**Explanation:** Connecting super source s to left vertices with capacity 1, existing bipartite edges with capacity 1, and right vertices to super sink t with capacity 1 makes maximum flow equal to maximum matching.

---

### Algorithms — Q30 [HARD]
**Question:** In Johnson's Algorithm for all-pairs shortest paths on sparse graphs, which algorithm is executed in the preprocessing phase to reweight edges to non-negative values?

- **A)** Dijkstra's Algorithm
- **B)** Bellman-Ford Algorithm from an added universal source vertex
- **C)** Floyd-Warshall Algorithm
- **D)** Prim's Algorithm

**Correct Option:** `B`

**Explanation:** Johnson's algorithm adds a synthetic source connected to all vertices with weight 0, runs Bellman-Ford to find vertex potentials h(v), and reweights edges as w'(u,v) = w(u,v) + h(u) - h(v) >= 0, enabling N fast Dijkstra runs.

---

## DBMS & SQL

### DBMS & SQL — Q1 [EASY]
**Question:** What does the standard database acronym SQL stand for?

- **A)** Structured Query Language
- **B)** Standard Query Logic
- **C)** Sequential Query List
- **D)** Simple Question Language

**Correct Option:** `A`

**Explanation:** SQL stands for Structured Query Language, the standardized language used to manage relational databases.

---

### DBMS & SQL — Q2 [EASY]
**Question:** Which SQL DDL command deletes all rows from a table rapidly by deallocating data pages without logging individual row deletions, resetting identity counters?

- **A)** DELETE
- **B)** TRUNCATE
- **C)** DROP
- **D)** ALTER

**Correct Option:** `B`

**Explanation:** TRUNCATE removes all tuples from a table with minimal logging and resets auto-increment sequences, unlike DELETE which logs each row.

---

### DBMS & SQL — Q3 [EASY]
**Question:** In the formal relational database model proposed by E.F. Codd, what is an individual row in a relation called?

- **A)** An attribute
- **B)** A schema
- **C)** A tuple
- **D)** A domain

**Correct Option:** `C`

**Explanation:** In relational algebra and database theory, a table is a relation, a column is an attribute, and an individual row is a tuple.

---

### DBMS & SQL — Q4 [EASY]
**Question:** Which ACID transaction property guarantees that either all operations of a transaction succeed and are committed, or all are rolled back with no partial effects?

- **A)** Consistency
- **B)** Isolation
- **C)** Durability
- **D)** Atomicity

**Correct Option:** `D`

**Explanation:** Atomicity enforces the 'all-or-nothing' execution guarantee across all statements within a single transaction boundary.

---

### DBMS & SQL — Q5 [EASY]
**Question:** Which SQL clause is specifically used to filter aggregate groups after a GROUP BY operation has aggregated the rows?

- **A)** HAVING
- **B)** WHERE
- **C)** ORDER BY
- **D)** LIMIT

**Correct Option:** `A`

**Explanation:** HAVING filters aggregated groups based on aggregate function evaluations (such as COUNT() > 5), whereas WHERE filters individual input rows before grouping.

---

### DBMS & SQL — Q6 [EASY]
**Question:** What database table constraint guarantees that values in a column uniquely identify each row and strictly prohibits NULL values?

- **A)** FOREIGN KEY
- **B)** PRIMARY KEY
- **C)** CHECK
- **D)** DEFAULT

**Correct Option:** `B`

**Explanation:** A PRIMARY KEY uniquely identifies every record in a table and implicitly enforces NOT NULL and UNIQUE integrity constraints.

---

### DBMS & SQL — Q7 [EASY]
**Question:** Which fundamental relational algebra operation extracts a subset of designated vertical columns from an input relation?

- **A)** Selection (sigma)
- **B)** Join (bowtie)
- **C)** Projection (pi)
- **D)** Cartesian product (x)

**Correct Option:** `C`

**Explanation:** Projection (symbolized by Greek letter pi) selects specified attributes (columns) and discards unselected columns.

---

### DBMS & SQL — Q8 [EASY]
**Question:** In an SQL query, which clause keyword sorts the output rows in descending order based on a specified column?

- **A)** DOWN
- **B)** SORT
- **C)** REVERSE
- **D)** DESC

**Correct Option:** `D`

**Explanation:** The DESC keyword is appended to ORDER BY column specifications to order results from highest to lowest.

---

### DBMS & SQL — Q9 [EASY]
**Question:** Which normal form mandates that a relation is in First Normal Form (1NF) and contains no partial functional dependencies on any composite primary key?

- **A)** Second Normal Form (2NF)
- **B)** Third Normal Form (3NF)
- **C)** Boyce-Codd Normal Form (BCNF)
- **D)** Fourth Normal Form (4NF)

**Correct Option:** `A`

**Explanation:** 2NF eliminates partial dependencies, requiring every non-prime attribute to be fully functionally dependent on the entirety of every candidate key.

---

### DBMS & SQL — Q10 [EASY]
**Question:** In SQL language classification, which command category includes CREATE, ALTER, DROP, and TRUNCATE statements?

- **A)** Data Manipulation Language (DML)
- **B)** Data Definition Language (DDL)
- **C)** Data Control Language (DCL)
- **D)** Transaction Control Language (TCL)

**Correct Option:** `B`

**Explanation:** DDL (Data Definition Language) commands define, modify, and drop database schemas, structures, and metadata.

---

### DBMS & SQL — Q11 [MEDIUM]
**Question:** What is the fundamental architectural difference between SQL WHERE and HAVING clauses during query execution?

- **A)** WHERE is used with views; HAVING is used with physical tables
- **B)** HAVING can only compare integers; WHERE compares strings
- **C)** WHERE filters individual source rows before aggregation; HAVING filters grouped sets after aggregation
- **D)** There is no difference; they are interchangeable aliases

**Correct Option:** `C`

**Explanation:** The query engine evaluates WHERE to eliminate qualifying rows before performing GROUP BY aggregations, while HAVING evaluates post-aggregation groups.

---

### DBMS & SQL — Q12 [MEDIUM]
**Question:** Which SQL JOIN returns all rows from the left table along with matched rows from the right table, substituting NULLs when no right-side match exists?

- **A)** INNER JOIN
- **B)** CROSS JOIN
- **C)** RIGHT OUTER JOIN
- **D)** LEFT OUTER JOIN

**Correct Option:** `D`

**Explanation:** A LEFT OUTER JOIN preserves every record from the left relation, pairing with matching right attributes or filling with NULL when the join condition fails.

---

### DBMS & SQL — Q13 [MEDIUM]
**Question:** In the ACID framework, which property ensures that committed transactions survive power failures, crashes, and OS reboots permanently?

- **A)** Durability
- **B)** Atomicity
- **C)** Consistency
- **D)** Isolation

**Correct Option:** `A`

**Explanation:** Durability guarantees that once a transaction successfully commits, its state modifications are permanently committed to non-volatile storage and will survive crashes.

---

### DBMS & SQL — Q14 [MEDIUM]
**Question:** What functional dependency pattern characterizes a Third Normal Form (3NF) violation in a relation that is already in 2NF?

- **A)** A non-prime attribute depending partially on a composite key
- **B)** A transitive functional dependency where a non-prime attribute depends on another non-prime attribute
- **C)** A candidate key depending on a non-prime attribute
- **D)** A multivalued dependency between independent attributes

**Correct Option:** `B`

**Explanation:** 3NF requires that every non-prime attribute is non-transitively dependent on primary keys (eliminating X -> Y -> Z transitive chains).

---

### DBMS & SQL — Q15 [MEDIUM]
**Question:** What is the primary architectural difference between a Clustered Index and a Non-Clustered Index in relational databases?

- **A)** Clustered indexes are stored in RAM; non-clustered indexes on disk
- **B)** Clustered indexes support only numbers; non-clustered support text
- **C)** A clustered index determines the physical order of data rows on disk (limit 1 per table); a non-clustered index stores a separate lookup tree pointing to rows
- **D)** Clustered indexes cannot be queried using equality operators

**Correct Option:** `C`

**Explanation:** A table can have only one clustered index because leaf nodes are the actual physical table data pages; non-clustered indexes are secondary B-trees containing row pointers.

---

### DBMS & SQL — Q16 [MEDIUM]
**Question:** Which SQL transaction isolation level provides complete protection against Dirty Reads, Non-Repeatable Reads, and Phantom Reads?

- **A)** READ UNCOMMITTED
- **B)** READ COMMITTED
- **C)** REPEATABLE READ
- **D)** SERIALIZABLE

**Correct Option:** `D`

**Explanation:** SERIALIZABLE enforces strict transactional isolation equivalent to serial execution, completely preventing all concurrency anomalies.

---

### DBMS & SQL — Q17 [MEDIUM]
**Question:** In concurrent database transactions, what anomaly is termed a 'Phantom Read'?

- **A)** A transaction reads an uncommitted value that is subsequently rolled back
- **B)** A transaction reads different data values for the same row in two consecutive reads
- **C)** A transaction re-executes a range query and discovers newly inserted rows committed by another concurrent transaction
- **D)** A deadlock occurs between two transactions waiting on identical locks

**Correct Option:** `C`

**Explanation:** A phantom read occurs when Transaction A executes a range query (e.g., WHERE score > 70), Transaction B inserts a new row matching that filter and commits, and Transaction A repeats the query seeing the new 'phantom' row.

---

### DBMS & SQL — Q18 [MEDIUM]
**Question:** What strict requirement does Boyce-Codd Normal Form (BCNF) enforce on every non-trivial functional dependency X -> Y in a relation?

- **A)** Y must be a prime attribute
- **B)** X must be a superkey
- **C)** Y must be numeric
- **D)** X must contain fewer than three attributes

**Correct Option:** `B`

**Explanation:** BCNF is a stricter variant of 3NF requiring that for every functional dependency X -> Y, determinant X must be a superkey.

---

### DBMS & SQL — Q19 [MEDIUM]
**Question:** In the Two-Phase Locking (2PL) protocol, what invariant governs the 'shrinking phase' of a transaction?

- **A)** The transaction may acquire new read locks but not write locks
- **B)** The transaction converts all shared locks to exclusive locks
- **C)** The transaction releases locks and is strictly forbidden from acquiring any new locks
- **D)** The transaction rolls back all changes to save space

**Correct Option:** `C`

**Explanation:** In 2PL, the growing phase permits acquiring locks but no releasing; once the first lock is released (shrinking phase), no new locks of any kind may be acquired.

---

### DBMS & SQL — Q20 [MEDIUM]
**Question:** In relational database Write-Ahead Logging (WAL) architectures, what sequence must be strictly maintained prior to flushing dirty data pages to disk?

- **A)** The dirty data pages must be written before log entries
- **B)** The database must checkpoint all indexes to disk
- **C)** All active connections must be closed
- **D)** The log records describing modifications must be written and synchronized to disk before the corresponding dirty data pages are flushed

**Correct Option:** `D`

**Explanation:** The fundamental WAL protocol rule dictates that log records describing a change must be securely written to stable non-volatile storage before the modified dirty data block can be written to disk.

---

### DBMS & SQL — Q21 [HARD]
**Question:** In a database B+ Tree index, why are all leaf nodes linked together sequentially using bidirectional sibling pointers?

- **A)** To enable fast sequential range scans and order-by traversal without having to traverse up and down internal index nodes
- **B)** To eliminate the need for an index root node
- **C)** To store variable-length BLOB data directly inside the tree
- **D)** To permit lock-free insertions from concurrent threads

**Correct Option:** `A`

**Explanation:** Connecting B+ tree leaf nodes into a linked list allows range queries (e.g. BETWEEN 10 AND 50) to seek to the start key once and scan horizontally without navigating internal nodes.

---

### DBMS & SQL — Q22 [HARD]
**Question:** Which concurrency anomaly can occur under the READ COMMITTED isolation level that is strictly prevented under REPEATABLE READ?

- **A)** Dirty read
- **B)** Non-repeatable (fuzzy) read
- **C)** Lost rollback
- **D)** Physical page corruption

**Correct Option:** `B`

**Explanation:** Under READ COMMITTED, a transaction reading row R twice may see different values if another transaction updates R and commits in between; REPEATABLE READ guarantees row-level read stability.

---

### DBMS & SQL — Q23 [HARD]
**Question:** In the ARIES (Algorithms for Recovery and Isolation Exploiting Semantics) crash-recovery algorithm, what are the three canonical phases performed upon database restart?

- **A)** Verification, Compilation, Execution
- **B)** Check, Clean, Lock
- **C)** Analysis (scan forward), Redo (repeat history), Undo (rollback uncommitted losers)
- **D)** Snapshot, Diff, Commit

**Correct Option:** `C`

**Explanation:** ARIES performs: 1) Analysis pass from checkpoint to identify active transactions and dirty pages, 2) Redo pass repeating history forward to reconstruct state, and 3) Undo pass rolling back uncommitted active transactions.

---

### DBMS & SQL — Q24 [HARD]
**Question:** What is the 'Lost Update' anomaly in concurrent database processing?

- **A)** A dropped database table losing its primary key metadata
- **B)** A failed network socket terminating a long-running transaction
- **C)** A corrupted disk page causing unreadable checksums
- **D)** Two concurrent transactions reading the same row and writing updates back sequentially, where the second transaction overwrites the first without incorporating its change

**Correct Option:** `D`

**Explanation:** A lost update occurs when transactions T1 and T2 read value X=100 concurrently, T1 writes X=110, and T2 writes X=120, unknowingly clobbering T1's update.

---

### DBMS & SQL — Q25 [HARD]
**Question:** How does Multi-Version Concurrency Control (MVCC) ensure that read operations never block or wait for concurrent write operations?

- **A)** By escalating all read locks to exclusive locks
- **B)** By terminating any query that takes more than 50 milliseconds
- **C)** By providing readers with an immutable snapshot of older committed row versions while concurrent writers generate new versions with newer timestamps
- **D)** By converting all writes into asynchronous background jobs

**Correct Option:** `C`

**Explanation:** MVCC keeps multiple timestamped versions of data rows so that read transactions view a consistent past snapshot without taking shared locks, ensuring readers never block writers and writers never block readers.

---

### DBMS & SQL — Q26 [HARD]
**Question:** In SQL query execution, why does the index on a column fail to be utilized for seek operations when written as WHERE LOWER(username) = 'admin'?

- **A)** SQLite disables indexes on strings longer than 5 characters
- **B)** Applying a scalar function directly to the indexed column prevents standard B-tree range seek navigation unless an explicit functional expression index exists
- **C)** LOWER() forces table conversion into temporary memory tables
- **D)** Primary keys do not support lowercase characters

**Correct Option:** `B`

**Explanation:** When a column is wrapped inside a function call, the database optimizer cannot perform a direct B-tree binary seek on the column values unless a functional index on LOWER(username) has been pre-computed.

---

### DBMS & SQL — Q27 [HARD]
**Question:** What distinguishes a Dense Index from a Sparse Index in file and database storage systems?

- **A)** A dense index stores data in RAM; a sparse index on NVMe SSDs
- **B)** A dense index uses compression; a sparse index does not
- **C)** A dense index contains a search-key record for every record in the table; a sparse index contains index records for only some search-key values
- **D)** A dense index requires hashing; a sparse index uses binary trees

**Correct Option:** `C`

**Explanation:** In a dense index, every search-key value has an index entry; a sparse index stores entries only for selected anchor blocks (such as the first record of each data page), requiring less index space.

---

### DBMS & SQL — Q28 [HARD]
**Question:** What rule distinguishes the Strict Two-Phase Locking (Strict 2PL) protocol from standard Two-Phase Locking?

- **A)** Shared locks cannot be used at all
- **B)** Locks are only acquired during transaction commit
- **C)** Transactions must declare all locks in advance before executing any query
- **D)** All exclusive (X) write locks acquired by a transaction must be held until the transaction explicitly commits or aborts

**Correct Option:** `D`

**Explanation:** Strict 2PL requires all exclusive locks to be retained until transaction completion (commit/abort), guaranteeing serializability and preventing cascading rollbacks.

---

### DBMS & SQL — Q29 [HARD]
**Question:** In distributed database query processing, what is the purpose of a Semi-Join operation?

- **A)** To combine databases with different collation encodings
- **B)** To join tables without requiring matching data types
- **C)** To perform full Cartesian products across wide-area networks
- **D)** To transmit only the unique join keys across the network to filter the remote relation, reducing expensive network data transmission volume

**Correct Option:** `D`

**Explanation:** A semi-join projects the join attributes of relation R, sends only those distinct keys across the network to relation S, filters matching S rows, and returns them, minimizing network bandwidth.

---

### DBMS & SQL — Q30 [HARD]
**Question:** Why is SQLite's Write-Ahead Logging (WAL) journaling mode widely preferred over traditional rollback journals in concurrent desktop applications?

- **A)** WAL disables foreign key checks for higher throughput
- **B)** WAL allows concurrent readers to continue querying from the database file while a writer appends to the WAL log, eliminating reader-writer blocking
- **C)** WAL compresses all table records using zlib on disk
- **D)** WAL requires no filesystem sync (fsync) calls

**Correct Option:** `B`

**Explanation:** Under WAL mode, readers query the unchanged main database file while writers append changes to the separate WAL log, allowing simultaneous concurrent reads and writes without contention.

---

## Operating Systems

### Operating Systems — Q1 [EASY]
**Question:** What is the core component of an Operating System that resides permanently in memory, managing CPU scheduling, memory, and direct hardware communication?

- **A)** The Kernel
- **B)** The Shell
- **C)** The Compiler
- **D)** The Bootloader

**Correct Option:** `A`

**Explanation:** The kernel is the foundational core of an operating system with complete control over system hardware resources and execution.

---

### Operating Systems — Q2 [EASY]
**Question:** In operating system concepts, what is a program currently loaded into memory and being executed by the CPU called?

- **A)** A thread
- **B)** A process
- **C)** An instruction
- **D)** A semaphore

**Correct Option:** `B`

**Explanation:** A process is an active program in execution, encapsulating code, data, open file descriptors, and its own address space.

---

### Operating Systems — Q3 [EASY]
**Question:** Which non-preemptive CPU scheduling algorithm dispatches processes strictly in chronological order of their submission to the ready queue?

- **A)** Shortest Job First
- **B)** Round Robin
- **C)** First-Come, First-Served (FCFS)
- **D)** Priority Scheduling

**Correct Option:** `C`

**Explanation:** First-Come, First-Served (FCFS) allocates CPU time to processes based strictly on arrival time in a simple FIFO queue without preemption.

---

### Operating Systems — Q4 [EASY]
**Question:** What state of system paralysis occurs when two or more concurrent processes are indefinitely blocked because each holds a resource the other requires?

- **A)** Thrashing
- **B)** Starvation
- **C)** Paging
- **D)** Deadlock

**Correct Option:** `D`

**Explanation:** Deadlock is a standstill where a set of processes are blocked because every process holds resources and waits for resources held by another process in the set.

---

### Operating Systems — Q5 [EASY]
**Question:** What is the fundamental lightweight unit of CPU execution comprising a program counter, register set, and private stack, while sharing heap memory with peers in the same process?

- **A)** A Thread
- **B)** A Microkernel
- **C)** A Virtual Page
- **D)** A Coroutine

**Correct Option:** `A`

**Explanation:** A thread is the smallest schedulable execution unit within a process, sharing code, data, and OS resources with other threads of the process.

---

### Operating Systems — Q6 [EASY]
**Question:** In paged virtual memory management, what is a fixed-size contiguous block of physical RAM called?

- **A)** A segment
- **B)** A page frame
- **C)** A virtual page
- **D)** A swap block

**Correct Option:** `B`

**Explanation:** Physical memory is partitioned into fixed-size units called page frames, matching the size of virtual memory pages (typically 4 KB).

---

### Operating Systems — Q7 [EASY]
**Question:** Which POSIX system call creates a new duplicate child process by cloning the calling process's address space and registers?

- **A)** exec()
- **B)** wait()
- **C)** fork()
- **D)** kill()

**Correct Option:** `C`

**Explanation:** The fork() system call creates an exact duplicate child process, returning 0 to the child and the child's PID to the parent.

---

### Operating Systems — Q8 [EASY]
**Question:** What is the operational sequence where the OS saves the CPU execution state of a running process and restores the state of another process to resume execution?

- **A)** Spooling
- **B)** Memory compaction
- **C)** Interrupt vectoring
- **D)** Context Switch

**Correct Option:** `D`

**Explanation:** A context switch stores the CPU register context and program counter of the preempted process and loads the saved context of the next scheduled process.

---

### Operating Systems — Q9 [EASY]
**Question:** What memory management defect occurs when total aggregate free memory is sufficient to allocate a requested block, but the available memory is fragmented into non-contiguous slices?

- **A)** External Fragmentation
- **B)** Internal Fragmentation
- **C)** Page Thrashing
- **D)** Segment Collision

**Correct Option:** `A`

**Explanation:** External fragmentation occurs when dynamic memory allocation leaves free memory scattered in disjoint fragments too small to satisfy contiguous requests.

---

### Operating Systems — Q10 [EASY]
**Question:** What hardware mechanism enables peripheral devices to signal the CPU that an asynchronous event has occurred requiring immediate processor servicing?

- **A)** A system call
- **B)** An Interrupt
- **C)** A mutex lock
- **D)** A pipeline stall

**Correct Option:** `B`

**Explanation:** An interrupt is an electrical signal sent by hardware to the CPU causing it to suspend current execution and branch to an Interrupt Service Routine (ISR).

---

### Operating Systems — Q11 [MEDIUM]
**Question:** Which four conditions are collectively necessary and sufficient for a deadlock to arise in an operating system (Coffman conditions)?

- **A)** Mutual Exclusion, Preemption, Starvation, Paging
- **B)** Hold and Wait, Preemption, Inversion, Paging
- **C)** Mutual Exclusion, Hold and Wait, No Preemption, Circular Wait
- **D)** Circular Wait, Resource Sharing, Segmentation, Semaphore

**Correct Option:** `C`

**Explanation:** The four Coffman conditions (Mutual Exclusion, Hold and Wait, No Preemption, Circular Wait) must hold simultaneously for a system deadlock to occur.

---

### Operating Systems — Q12 [MEDIUM]
**Question:** Which preemptive scheduling algorithm allocates a fixed slice of CPU execution time (time quantum) to each process in cyclic order?

- **A)** First-Come, First-Served
- **B)** Shortest Remaining Time First
- **C)** Multilevel Feedback Queue
- **D)** Round Robin (RR)

**Correct Option:** `D`

**Explanation:** Round Robin allocates a fixed time quantum per process, preempting the active process and moving it to the back of the ready queue if it does not finish within the slice.

---

### Operating Systems — Q13 [MEDIUM]
**Question:** In virtual memory systems, what is a 'Page Fault'?

- **A)** A hardware trap triggered when an instruction references a virtual page that is not currently loaded into physical RAM
- **B)** A parity error in a physical RAM chip
- **C)** A compiler error when allocating an array larger than 4GB
- **D)** A deadlock caused by two processes attempting to lock the same page

**Correct Option:** `A`

**Explanation:** When the MMU detects that a referenced page has its valid bit set to 0, it triggers a page fault interrupt, prompting the OS to retrieve the page from swap storage into a free frame.

---

### Operating Systems — Q14 [MEDIUM]
**Question:** What counter-intuitive anomaly occurs in the First-In, First-Out (FIFO) page replacement algorithm where increasing the number of physical page frames actually increases total page faults?

- **A)** Amdahl's Anomaly
- **B)** Belady's Anomaly
- **C)** Peterson's Anomaly
- **D)** Turing's Anomaly

**Correct Option:** `B`

**Explanation:** Belady's anomaly demonstrates that under FIFO page replacement, certain memory reference patterns experience more page faults when allocated more physical frames.

---

### Operating Systems — Q15 [MEDIUM]
**Question:** What synchronization primitive is composed of an integer counter accessible solely through atomic, indivisible wait() (P) and signal() (V) operations?

- **A)** Condition Variable
- **B)** Spinlock
- **C)** Counting Semaphore
- **D)** Reentrant Monitor

**Correct Option:** `C`

**Explanation:** A semaphore maintains an integer count manipulated exclusively via atomic wait() (which decrements) and signal() (which increments) operations.

---

### Operating Systems — Q16 [MEDIUM]
**Question:** What critical performance degradation occurs when an operating system experiences 'Thrashing'?

- **A)** The CPU overheats and throttles its clock frequency
- **B)** Disk sectors become permanently unreadable
- **C)** The kernel runs out of thread IDs
- **D)** The system spends virtually all its time swapping virtual pages in and out of backing store rather than executing application code

**Correct Option:** `D`

**Explanation:** Thrashing occurs when total working set sizes exceed physical memory, forcing continuous page faults and disk I/O, reducing CPU throughput to near zero.

---

### Operating Systems — Q17 [MEDIUM]
**Question:** What is the primary architectural purpose of the Translation Lookaside Buffer (TLB) located inside the Memory Management Unit (MMU)?

- **A)** A high-speed hardware cache that stores recent virtual-to-physical address translations to accelerate memory lookups
- **B)** An auxiliary buffer that holds dirty page table pages during disk swap writes
- **C)** A dedicated registers bank for floating-point calculations
- **D)** A ring buffer for kernel network packet transmission

**Correct Option:** `A`

**Explanation:** The TLB is an associative hardware cache in the MMU that caches recent page table translations, avoiding two physical memory accesses for every virtual memory read.

---

### Operating Systems — Q18 [MEDIUM]
**Question:** What fundamental resource distinction exists between an Operating System Process and a Thread?

- **A)** Processes run in user space; threads run in kernel space
- **B)** Processes possess distinct, isolated address spaces; threads within the same process share common address space, code, and heap memory
- **C)** Threads cannot perform I/O; processes can
- **D)** Processes are scheduled by hardware; threads by software

**Correct Option:** `B`

**Explanation:** Processes have isolated address spaces for fault tolerance; threads share their enclosing process's virtual address space, heap, and open handles.

---

### Operating Systems — Q19 [MEDIUM]
**Question:** Which disk scheduling algorithm advances the read/write head across the disk cylinders in one direction servicing requests until reaching the edge, then reverses direction?

- **A)** First-Come, First-Served
- **B)** Shortest Seek Time First (SSTF)
- **C)** SCAN (Elevator Algorithm)
- **D)** C-LOOK

**Correct Option:** `C`

**Explanation:** The SCAN algorithm sweeps the disk head back and forth across tracks like an elevator, servicing requests in the direction of movement to prevent starvation.

---

### Operating Systems — Q20 [MEDIUM]
**Question:** In Unix-like systems, what is a 'Zombie Process'?

- **A)** A process running infinite loops in user space
- **B)** A process blocked waiting on network socket timeouts
- **C)** A process that has been suspended with SIGSTOP
- **D)** A completed process that has terminated, but whose process table entry remains until its parent reads its exit status via wait()

**Correct Option:** `D`

**Explanation:** A zombie process has exited and released its memory, but retains its PID and exit status code in the process table so its parent can inspect it using the wait() system call.

---

### Operating Systems — Q21 [HARD]
**Question:** In Dijkstra's Banker's Algorithm for dynamic deadlock avoidance, how is a 'Safe State' defined?

- **A)** A state from which there exists at least one safe execution sequence of all processes such that each can satisfy maximum resource demands and terminate without deadlock
- **B)** A state where zero resources are currently allocated
- **C)** A state where all processes hold exclusive mutex locks
- **D)** A state where the CPU operates exclusively in kernel mode

**Correct Option:** `A`

**Explanation:** A state is safe if there exists a process sequence <P1, P2, ... Pn> such that for each Pi, its remaining needs can be met by current available resources plus resources freed by preceding processes.

---

### Operating Systems — Q22 [HARD]
**Question:** Which low-level hardware atomic instruction is fundamentally utilized to build software spinlocks and mutual exclusion primitives without race conditions?

- **A)** Branch If Equal
- **B)** Test-and-Set (or Compare-and-Swap / CAS)
- **C)** Move String Word
- **D)** Load Effective Address

**Correct Option:** `B`

**Explanation:** Atomic operations like Test-and-Set or Compare-and-Swap (CAS) atomically inspect and update a memory location in a single bus transaction, enabling lock acquisition verification without preemption.

---

### Operating Systems — Q23 [HARD]
**Question:** In Peterson's Algorithm for two-process mutual exclusion, what two shared data structures are used to coordinate critical section entry?

- **A)** A counting semaphore and a mutex
- **B)** Two binary semaphores
- **C)** A boolean flag array flag[2] indicating entry intent, and an integer turn variable indicating priority
- **D)** A synchronized priority queue and a spin counter

**Correct Option:** `C`

**Explanation:** Peterson's algorithm combines a boolean array flag[2] where each process signals intent, and an integer turn variable yielding priority to the competing process, guaranteeing mutual exclusion and progress.

---

### Operating Systems — Q24 [HARD]
**Question:** Why do 64-bit operating systems utilizing an Inverted Page Table require a separate Hash Anchor Table for address translation?

- **A)** Because 64-bit registers cannot perform bitwise AND operations directly
- **B)** Because inverted page tables store pages in sorted lexicographical order
- **C)** Because inverted page tables map physical frames back to virtual pages, making a direct lookup across millions of frames prohibitively slow without hashing
- **D)** Because secondary storage requires 128-byte block alignment

**Correct Option:** `D`

**Explanation:** An inverted page table has one entry per physical frame instead of per virtual page; without a hash table on (PID, page_number), finding a translation would require scanning the entire table.

---

### Operating Systems — Q25 [HARD]
**Question:** What is the 'Priority Inversion' phenomenon in real-time operating systems, and what standard protocol mitigates it?

- **A)** A high-priority task is indirectly blocked by a low-priority task holding a shared lock because an intermediate medium-priority task preempts the low-priority task; solved via Priority Inheritance
- **B)** A low-priority task consuming all CPU cycles during boot; solved by nice()
- **C)** A thread reversing its execution stack; solved by hardware guard pages
- **D)** Interrupt priorities inverted by the BIOS; solved by APIC re-routing

**Correct Option:** `A`

**Explanation:** Priority inversion occurs when a medium-priority task preempts a low-priority task holding a mutex needed by a high-priority task. Priority Inheritance elevates the lock-holding task's priority to match the blocked high-priority task until the lock is released.

---

### Operating Systems — Q26 [HARD]
**Question:** In Symmetric Multiprocessing (SMP) systems, what event is termed a 'TLB Shootdown'?

- **A)** A physical CPU core overheating due to memory bus saturation
- **B)** An action where one CPU core modifies a page table entry and must broadcast Inter-Processor Interrupts (IPIs) to force all other cores to invalidate their local TLBs
- **C)** A hardware watchdog timer resetting frozen kernel threads
- **D)** A direct memory access controller seizing control of the L3 cache

**Correct Option:** `B`

**Explanation:** When a kernel thread modifies a shared page table mapping on CPU A, it must issue inter-processor interrupts (TLB shootdown) to other cores caching that translation, ensuring memory consistency.

---

### Operating Systems — Q27 [HARD]
**Question:** What memory management optimization is implemented during the fork() system call via Copy-On-Write (COW)?

- **A)** Child processes run on virtual machines with emulated memory
- **B)** All memory is duplicated to secondary swap disk immediately
- **C)** Parent and child share the same physical pages read-only; a private physical copy of a page is allocated only when either process attempts to write to it
- **D)** Memory is compressed using gzip in kernel buffers

**Correct Option:** `C`

**Explanation:** Copy-On-Write marks pages shared and read-only upon fork(); a page fault occurs only if a process attempts to write to a page, at which point the OS duplicates solely that modified page.

---

### Operating Systems — Q28 [HARD]
**Question:** What three fundamental requirements must any valid solution to the Critical Section problem strictly satisfy?

- **A)** Speed, Size, Portability
- **B)** Atomicity, Isolation, Durability
- **C)** FIFO ordering, Priority, Low Overhead
- **D)** Mutual Exclusion, Progress, and Bounded Waiting

**Correct Option:** `D`

**Explanation:** A correct critical section protocol must ensure: 1) Mutual Exclusion (only one process in the critical section), 2) Progress (selection of next entrant cannot be postponed indefinitely), and 3) Bounded Waiting (a limit on attempts before granting entry).

---

### Operating Systems — Q29 [HARD]
**Question:** In modern Linux memory management, what is the Slab Allocator specifically engineered to eliminate?

- **A)** External fragmentation and object construction overhead for frequently allocated kernel data structures (e.g., inodes, task structs)
- **B)** Disk head thrashing during paging
- **C)** Memory bus locking during atomic operations
- **D)** Context switch latencies during thread synchronization

**Correct Option:** `A`

**Explanation:** The Slab Allocator caches pre-initialized kernel objects (such as task_struct and file handles) in contiguous memory slabs, avoiding internal/external fragmentation and continuous initialization costs.

---

### Operating Systems — Q30 [HARD]
**Question:** In a Multi-Level Feedback Queue (MLFQ) CPU scheduler, by what mechanism does an active CPU-intensive process get demoted to a lower-priority queue?

- **A)** By making frequent blocking I/O system calls
- **B)** By consuming its entire allocated time slice continuously on the CPU without relinquishing control
- **C)** By attempting to allocate more than 64 MB of heap space
- **D)** By being interrupted by hardware timer ticks more than 5 times

**Correct Option:** `B`

**Explanation:** MLFQ penalizes CPU-bound jobs that monopolize the processor by demoting them to lower-priority queues when they exhaust their time quantum, keeping interactive I/O-bound jobs at top priority.

---

## Computer Networks

### Computer Networks — Q1 [EASY]
**Question:** How many architectural layers are defined in the standard ISO/OSI Reference Model for network telecommunications?

- **A)** 7
- **B)** 4
- **C)** 5
- **D)** 8

**Correct Option:** `A`

**Explanation:** The OSI (Open Systems Interconnection) reference model defines 7 layers: Physical, Data Link, Network, Transport, Session, Presentation, Application.

---

### Computer Networks — Q2 [EASY]
**Question:** Which application-layer protocol translates human-readable domain names (e.g. google.com) into numerical machine-routable IP addresses?

- **A)** HTTP
- **B)** DNS (Domain Name System)
- **C)** FTP
- **D)** SNMP

**Correct Option:** `B`

**Explanation:** DNS (Domain Name System) functions as the phonebook of the Internet, mapping hostnames to IP addresses.

---

### Computer Networks — Q3 [EASY]
**Question:** At which layer of the 7-layer OSI model does an IP router primarily perform packet inspection and routing decisions?

- **A)** Data Link Layer (Layer 2)
- **B)** Transport Layer (Layer 4)
- **C)** Network Layer (Layer 3)
- **D)** Session Layer (Layer 5)

**Correct Option:** `C`

**Explanation:** Routers operate primarily at Layer 3 (Network Layer), analyzing logical IP packet headers to forward data across interconnected networks.

---

### Computer Networks — Q4 [EASY]
**Question:** What is the standard total bit length of an IPv4 address?

- **A)** 16 bits
- **B)** 64 bits
- **C)** 128 bits
- **D)** 32 bits

**Correct Option:** `D`

**Explanation:** An IPv4 address consists of 32 bits, divided into four 8-bit octets represented in dotted-decimal format (e.g., 192.168.1.1).

---

### Computer Networks — Q5 [EASY]
**Question:** Which transport layer protocol provides connection-oriented, reliable, acknowledged, and ordered delivery of data streams?

- **A)** TCP (Transmission Control Protocol)
- **B)** UDP (User Datagram Protocol)
- **C)** IP (Internet Protocol)
- **D)** ICMP

**Correct Option:** `A`

**Explanation:** TCP establishes connections via a 3-way handshake and guarantees reliable, ordered packet delivery with retransmission and flow control.

---

### Computer Networks — Q6 [EASY]
**Question:** Which protocol dynamically assigns IP addresses, subnet masks, default gateways, and DNS servers to client devices on a local area network?

- **A)** DNS
- **B)** DHCP (Dynamic Host Configuration Protocol)
- **C)** ARP
- **D)** BGP

**Correct Option:** `B`

**Explanation:** DHCP dynamically leases network configuration parameters to client hosts upon network attachment, avoiding manual static IP assignment.

---

### Computer Networks — Q7 [EASY]
**Question:** What is the standard length of a physical Ethernet Media Access Control (MAC) address in bits?

- **A)** 32 bits (4 bytes)
- **B)** 128 bits (16 bytes)
- **C)** 48 bits (6 bytes)
- **D)** 64 bits (8 bytes)

**Correct Option:** `C`

**Explanation:** An Ethernet MAC address is a 48-bit (6-byte) hardware identifier, typically displayed in hexadecimal format (e.g. 00:1A:2B:3C:4D:5E).

---

### Computer Networks — Q8 [EASY]
**Question:** Which transport-layer protocol operates without establishing a prior connection, offering low-latency, lightweight transmission without guarantees of delivery, ordering, or duplicate protection?

- **A)** TCP
- **B)** SCTP
- **C)** HTTP
- **D)** UDP (User Datagram Protocol)

**Correct Option:** `D`

**Explanation:** UDP is a connectionless, minimal message-oriented protocol that trades reliability for speed, making it suitable for video streaming, gaming, and DNS lookups.

---

### Computer Networks — Q9 [EASY]
**Question:** Which protocol maps a known logical IPv4 address to its corresponding physical MAC hardware address on a local Ethernet broadcast domain?

- **A)** ARP (Address Resolution Protocol)
- **B)** RARP
- **C)** DHCP
- **D)** NAT

**Correct Option:** `A`

**Explanation:** ARP broadcasts an inquiry on the local network link asking who owns a given IP address, receiving a unicast reply with the associated MAC address.

---

### Computer Networks — Q10 [EASY]
**Question:** What standard destination port number is conventionally used by web servers for unencrypted HTTP communication?

- **A)** 443
- **B)** 80
- **C)** 21
- **D)** 22

**Correct Option:** `B`

**Explanation:** Port 80 is the standardized IANA default port for unencrypted HTTP traffic; encrypted HTTPS uses port 443.

---

### Computer Networks — Q11 [MEDIUM]
**Question:** What is the canonical sequence of packet flags exchanged during the standard TCP Three-Way Handshake to establish a connection?

- **A)** ACK -> SYN -> ACK
- **B)** FIN -> ACK -> FIN-ACK
- **C)** SYN -> SYN-ACK -> ACK
- **D)** SYN -> ACK -> DATA

**Correct Option:** `C`

**Explanation:** TCP connection establishment follows: Client sends SYN -> Server responds with SYN-ACK -> Client concludes with ACK.

---

### Computer Networks — Q12 [MEDIUM]
**Question:** In standard IPv4 Classless Inter-Domain Routing (CIDR), how many usable host addresses exist within a /26 subnet?

- **A)** 64
- **B)** 30
- **C)** 126
- **D)** 62

**Correct Option:** `D`

**Explanation:** A /26 subnet leaves 32 - 26 = 6 host bits. Total addresses = 2^6 = 64. Subtracting 2 (one for network address and one for broadcast) yields 62 usable host addresses.

---

### Computer Networks — Q13 [MEDIUM]
**Question:** What is the primary function of the Time to Live (TTL) field in the IPv4 packet header?

- **A)** To prevent packets from circulating indefinitely in network routing loops by decrementing at each hop
- **B)** To measure the download latency of the client connection
- **C)** To timestamp packet creation for cryptographic signing
- **D)** To negotiate the maximum segment size between end systems

**Correct Option:** `A`

**Explanation:** Every router that forwards an IP packet decrements its TTL by at least 1. If TTL drops to 0, the packet is discarded and an ICMP Time Exceeded message is sent back.

---

### Computer Networks — Q14 [MEDIUM]
**Question:** In modern Transport Layer Security version 1.3 (TLS 1.3), how many round trips (RTT) are required to complete a cryptographic handshake for a full new session?

- **A)** 2-RTT
- **B)** 1-RTT
- **C)** 3-RTT
- **D)** 0-RTT only

**Correct Option:** `B`

**Explanation:** TLS 1.3 streamlined the cryptographic handshake from TLS 1.2's 2-RTT down to a single round trip (1-RTT), dramatically reducing connection latency.

---

### Computer Networks — Q15 [MEDIUM]
**Question:** In the TCP Reno congestion control algorithm, which operational phase is entered when the congestion window (cwnd) size reaches the slow-start threshold (ssthresh)?

- **A)** Slow Start
- **B)** Fast Retransmit
- **C)** Congestion Avoidance
- **D)** Connection Teardown

**Correct Option:** `C`

**Explanation:** When cwnd >= ssthresh, TCP switches from exponential growth (Slow Start) to linear growth (Congestion Avoidance), incrementing cwnd by roughly 1 MSS per RTT.

---

### Computer Networks — Q16 [MEDIUM]
**Question:** Which network layer protocol transmits network diagnostics and operational messages, such as Destination Unreachable, Time Exceeded, and Echo Request/Reply used by ping?

- **A)** ARP
- **B)** IGMP
- **C)** BGP
- **D)** ICMP (Internet Control Message Protocol)

**Correct Option:** `D`

**Explanation:** ICMP is used by network devices to send error messages and operational information indicating whether a requested service is reachable or an intermediate router failed.

---

### Computer Networks — Q17 [MEDIUM]
**Question:** What is the primary objective of the Sliding Window mechanism implemented in the TCP transport protocol?

- **A)** Flow control to ensure a fast sender does not overwhelm a slow receiver's buffer capacity
- **B)** Encrypting sensitive payloads against eavesdropping
- **C)** Compressing packet headers across low-bandwidth satellite links
- **D)** Dynamically discovering the path MTU

**Correct Option:** `A`

**Explanation:** TCP sliding window enables flow control by allowing the receiver to advertise its available buffer capacity (Receive Window, rwnd), dictating how many unacknowledged bytes the sender may transmit.

---

### Computer Networks — Q18 [MEDIUM]
**Question:** What defines the fundamental difference between Symmetric and Asymmetric Cryptography in secure communication?

- **A)** Symmetric uses hardware acceleration; asymmetric uses software
- **B)** Symmetric uses a single shared secret key for both encryption and decryption; asymmetric uses mathematically linked public/private key pairs
- **C)** Symmetric cannot be decrypted; asymmetric can
- **D)** Symmetric is used only for email; asymmetric for web browsing

**Correct Option:** `B`

**Explanation:** Symmetric algorithms (e.g. AES) use identical keys for encryption and decryption; asymmetric algorithms (e.g. RSA, ECC) use public keys for encryption and private keys for decryption.

---

### Computer Networks — Q19 [MEDIUM]
**Question:** Which graph theory algorithm does the Open Shortest Path First (OSPF) routing protocol execute to calculate the shortest path tree from the root router to all destination networks?

- **A)** Bellman-Ford Algorithm
- **B)** Floyd-Warshall Algorithm
- **C)** Dijkstra's Shortest Path Algorithm
- **D)** Prim's Minimum Spanning Tree Algorithm

**Correct Option:** `C`

**Explanation:** OSPF is a link-state routing protocol where each router floods link states across the area and runs Dijkstra's Shortest Path First (SPF) algorithm to construct the routing table.

---

### Computer Networks — Q20 [MEDIUM]
**Question:** Which protocol is the standard Exterior Gateway Protocol (EGP) used to exchange routing and reachability information among disparate Autonomous Systems (AS) across the global Internet?

- **A)** RIP
- **B)** OSPF
- **C)** IS-IS
- **D)** BGP (Border Gateway Protocol)

**Correct Option:** `D`

**Explanation:** BGP (Border Gateway Protocol) is the de facto path-vector protocol that routes traffic between autonomous administrative domains on the Internet.

---

### Computer Networks — Q21 [HARD]
**Question:** During the active termination of a TCP connection, why does the endpoint initiating the close remain in the TIME_WAIT state for an interval of 2*MSL (Maximum Segment Lifetime)?

- **A)** To ensure that lingering delayed duplicate packets expire in the network and to reliably retransmit the final ACK if the peer's FIN is resent
- **B)** To flush the operating system DNS cache
- **C)** To permit the remote server to update its routing tables
- **D)** To negotiate TLS certificate renegotiation

**Correct Option:** `A`

**Explanation:** TIME_WAIT lasts for 2*MSL (typically 60-120 seconds) to ensure old duplicate segments from the connection dissipate and to guarantee the final ACK is delivered to prevent half-closed connections.

---

### Computer Networks — Q22 [HARD]
**Question:** In TCP congestion control, what exact trigger causes the sender to initiate Fast Retransmit without waiting for the retransmission timeout (RTO) timer to expire?

- **A)** Receiving an explicit ICMP source quench message
- **B)** Receiving 3 duplicate ACKs (4 identical ACKs total) for the same sequence number
- **C)** The congestion window dropping to zero
- **D)** The physical link carrier signal dropping

**Correct Option:** `B`

**Explanation:** When a packet is lost while subsequent packets arrive, the receiver sends duplicate ACKs. Receiving 3 duplicate ACKs indicates packet loss, prompting immediate retransmission without waiting for RTO timer expiry.

---

### Computer Networks — Q23 [HARD]
**Question:** How does Port Address Translation (PAT / NAT Overload) allow hundreds of local private IP hosts to access the public Internet simultaneously using a single public IP address?

- **A)** By assigning each internal host a unique VLAN tag across the router
- **B)** By compressing IP packets into UDP tunnels
- **C)** By translating and mapping internal (private IP, source port) tuples to unique ephemeral source port numbers on the shared public IP address
- **D)** By cycling the public IP address in round-robin fashion every 5 milliseconds

**Correct Option:** `C`

**Explanation:** PAT tracks state in a NAT translation table, replacing each private IP:port with the public IP:unique_port, demultiplexing incoming return packets back to the original internal host.

---

### Computer Networks — Q24 [HARD]
**Question:** What is the fundamental architectural difference between Distance Vector routing protocols (e.g. RIP) and Link State routing protocols (e.g. OSPF)?

- **A)** Distance Vector uses fiber optics; Link State uses copper cables
- **B)** Distance Vector requires central controllers; Link State is peer-to-peer
- **C)** Distance Vector sends packets encrypted; Link State unencrypted
- **D)** Distance Vector routers share their entire routing table periodically only with direct neighbors (routing by rumor); Link State routers flood local link status globally so all routers build identical full topology maps

**Correct Option:** `D`

**Explanation:** Distance Vector algorithms pass vector tables with hop counts to direct neighbors without global visibility; Link State protocols flood link-state advertisements (LSAs) so every node calculates shortest paths independently on a shared map.

---

### Computer Networks — Q25 [HARD]
**Question:** What routing anomaly is exemplified by the 'Count-to-Infinity' problem in distance-vector routing, and how does the Split Horizon rule help prevent it?

- **A)** A two-node routing loop caused by slow convergence when a link breaks; Split Horizon prevents advertising a route back out the same interface through which it was learned
- **B)** Routers running out of memory when storing 1000 routes
- **C)** An arithmetic overflow in TTL integer counters
- **D)** A buffer overflow caused by jumbo Ethernet frames

**Correct Option:** `A`

**Explanation:** Count-to-infinity occurs when two routers continually bounce an unreachable destination back and forth, slowly incrementing metric to infinity. Split horizon avoids this by forbidding a router from advertising a route back to the neighbor that supplied it.

---

### Computer Networks — Q26 [HARD]
**Question:** In the Border Gateway Protocol (BGP), what routing attribute effectively detects and prevents loop formation across Autonomous Systems (AS)?

- **A)** LOCAL_PREF
- **B)** AS_PATH
- **C)** MULTI_EXIT_DISC (MED)
- **D)** NEXT_HOP

**Correct Option:** `B`

**Explanation:** BGP prepends each autonomous system number to the AS_PATH attribute as routes traverse domains; if a router sees its own AS number listed in an incoming AS_PATH, it drops the route to prevent loops.

---

### Computer Networks — Q27 [HARD]
**Question:** What is the architectural purpose of the SYN Cookies technique in operating systems network stacks?

- **A)** To defend against TCP SYN Flood denial-of-service attacks by encoding connection state in the initial sequence number (ISN), avoiding half-open state allocation on the server until the final ACK arrives
- **B)** To cache HTTP cookies in the kernel for faster web browsing
- **C)** To speed up TLS session resumption across load balancers
- **D)** To route packets through hardware cryptographic accelerators

**Correct Option:** `A`

**Explanation:** Under SYN floods, server memory tables overflow with half-open connections. SYN Cookies encode client IP, port, and secret key into the initial sequence number, allocating server connection memory only after receiving a valid ACK.

---

### Computer Networks — Q28 [HARD]
**Question:** In IPv6 network architecture, what design decision was made regarding Broadcast addressing?

- **A)** Broadcast addresses were expanded from 32 bits to 128 bits
- **B)** Broadcast addresses require dedicated token-ring networks
- **C)** Broadcast addressing was completely eliminated and replaced by targeted Multicast and Anycast addressing
- **D)** Broadcast was restricted to the 10.0.0.0/8 private address space

**Correct Option:** `C`

**Explanation:** IPv6 eliminated broadcast entirely to prevent network-wide packet flooding and host interrupt overhead, delegating all group-based communication to efficient multicast and anycast mechanisms.

---

### Computer Networks — Q29 [HARD]
**Question:** What is the 'Silly Window Syndrome' in TCP communications, and how does Nagle's Algorithm resolve it on the sender side?

- **A)** A condition where small data payloads generate excessive header overhead; Nagle's algorithm buffers outgoing small application writes until previously sent data is acknowledged or a full MSS of data is assembled
- **B)** A browser window displaying incorrect font sizes during rendering
- **C)** A buffer overflow when window size exceeds 64 KB
- **D)** A TCP sequence number wrapping around in gigabit networks

**Correct Option:** `A`

**Explanation:** Silly window syndrome occurs when data is transmitted in tiny 1-byte packets with 40 bytes of header overhead. Nagle's algorithm stops the sender from transmitting tiny fragments while unacknowledged packets remain in transit, coalescing data into full MSS segments.

---

### Computer Networks — Q30 [HARD]
**Question:** In DNS resolution, what is the operational distinction between an Iterative DNS Query and a Recursive DNS Query?

- **A)** Iterative queries use TCP; recursive queries use UDP
- **B)** In a recursive query, the contacted server assumes responsibility to resolve the address completely and return the answer; in an iterative query, the contacted server returns the best referral to another authoritative nameserver for the client to query next
- **C)** Iterative queries are used for root servers; recursive for local hosts only
- **D)** Recursive queries cannot be cached in memory

**Correct Option:** `B`

**Explanation:** In recursive resolution, the resolver does all subsequent querying on the client's behalf until an IP or failure is found; in iterative resolution, the nameserver simply returns referrals (hints to next-level servers), requiring the client to query down the hierarchy.

---

## Quantitative & Logical Aptitude

### Quantitative & Logical Aptitude — Q1 [EASY]
**Question:** If a student scores 45 marks out of a total possible 60 marks on an aptitude test, what is the student's percentage score?

- **A)** 75%
- **B)** 70%
- **C)** 80%
- **D)** 65%

**Correct Option:** `A`

**Explanation:** Percentage = (Obtained Marks / Total Marks) * 100 = (45 / 60) * 100 = (3/4) * 100 = 75%.

---

### Quantitative & Logical Aptitude — Q2 [EASY]
**Question:** Two positive numbers are in the ratio 3 : 5. If their sum is 64, what is the value of the larger number?

- **A)** 24
- **B)** 40
- **C)** 35
- **D)** 45

**Correct Option:** `B`

**Explanation:** Let the numbers be 3x and 5x. Their sum is 3x + 5x = 8x = 64, which gives x = 8. The larger number is 5x = 5 * 8 = 40.

---

### Quantitative & Logical Aptitude — Q3 [EASY]
**Question:** A delivery van travels a distance of 180 kilometers in exactly 3 hours. What is its speed expressed in meters per second (m/s)?

- **A)** 15 m/s
- **B)** 20 m/s
- **C)** 16.67 m/s
- **D)** 25 m/s

**Correct Option:** `C`

**Explanation:** Speed in km/h = Distance / Time = 180 / 3 = 60 km/h. To convert km/h to m/s, multiply by 5/18: 60 * (5/18) = 300 / 18 = 16.67 m/s.

---

### Quantitative & Logical Aptitude — Q4 [EASY]
**Question:** An item purchased for $200 is subsequently sold for $250. What is the percentage profit earned on the transaction?

- **A)** 20%
- **B)** 15%
- **C)** 30%
- **D)** 25%

**Correct Option:** `D`

**Explanation:** Cost Price (CP) = $200, Selling Price (SP) = $250. Profit = SP - CP = $50. Profit % = (Profit / CP) * 100 = (50 / 200) * 100 = 25%.

---

### Quantitative & Logical Aptitude — Q5 [EASY]
**Question:** What is the next number in the quadratic sequence: 4, 9, 16, 25, 36, ...?

- **A)** 49
- **B)** 45
- **C)** 50
- **D)** 64

**Correct Option:** `A`

**Explanation:** The terms represent squares of consecutive integers starting from 2: 2^2=4, 3^2=9, 4^2=16, 5^2=25, 6^2=36. The next term is 7^2 = 49.

---

### Quantitative & Logical Aptitude — Q6 [EASY]
**Question:** In a simple substitution code where letters are replaced by their 1-based alphabetical positions (A=1, B=2, ...), the word CAT is coded as 3120. How is the word DOG coded?

- **A)** 4147
- **B)** 4157
- **C)** 4167
- **D)** 3157

**Correct Option:** `B`

**Explanation:** Replacing each letter with its numerical alphabetical index: D=4, O=15, G=7. Concatenating these digits produces 4157.

---

### Quantitative & Logical Aptitude — Q7 [EASY]
**Question:** A standard fair six-sided die is rolled once. What is the probability of rolling an even number?

- **A)** 1/3
- **B)** 1/6
- **C)** 1/2
- **D)** 2/3

**Correct Option:** `C`

**Explanation:** The sample space has 6 outcomes: {1, 2, 3, 4, 5, 6}. The favorable even outcomes are {2, 4, 6} (3 outcomes). P(even) = 3 / 6 = 1/2.

---

### Quantitative & Logical Aptitude — Q8 [EASY]
**Question:** The arithmetic average of five numbers is 20. If four of the numbers are 12, 18, 25, and 21, what is the value of the fifth number?

- **A)** 22
- **B)** 20
- **C)** 26
- **D)** 24

**Correct Option:** `D`

**Explanation:** Sum of all 5 numbers = 5 * 20 = 100. Sum of the four known numbers = 12 + 18 + 25 + 21 = 76. The fifth number = 100 - 76 = 24.

---

### Quantitative & Logical Aptitude — Q9 [EASY]
**Question:** Worker A can complete a software module alone in 6 days, while Worker B can complete the same module alone in 12 days. Working together simultaneously, in how many days will they finish the module?

- **A)** 4 days
- **B)** 3 days
- **C)** 5 days
- **D)** 4.5 days

**Correct Option:** `A`

**Explanation:** A's 1-day work = 1/6; B's 1-day work = 1/12. Combined 1-day work = 1/6 + 1/12 = 2/12 + 1/12 = 3/12 = 1/4. Days needed to finish = 1 / (1/4) = 4 days.

---

### Quantitative & Logical Aptitude — Q10 [EASY]
**Question:** Given the statements: 'All roses are flowers' and 'Some flowers fade quickly', which deduction necessarily follows?

- **A)** All roses fade quickly
- **B)** Some flowers that fade quickly may be roses
- **C)** No roses fade quickly
- **D)** All flowers are roses

**Correct Option:** `B`

**Explanation:** Roses are a subset of flowers, and some flowers fade quickly. While not all roses necessarily fade quickly, it is logically possible that some quickly fading flowers are roses.

---

### Quantitative & Logical Aptitude — Q11 [MEDIUM]
**Question:** Pipe A can fill a water reservoir in 10 hours and Pipe B can fill the same reservoir in 15 hours. If both pipes are opened concurrently, how many hours will it take to fill the reservoir?

- **A)** 5 hours
- **B)** 7.5 hours
- **C)** 6 hours
- **D)** 8 hours

**Correct Option:** `C`

**Explanation:** Rate of Pipe A = 1/10 per hour; rate of Pipe B = 1/15 per hour. Combined rate = 1/10 + 1/15 = (3+2)/30 = 5/30 = 1/6 per hour. Total time = 1 / (1/6) = 6 hours.

---

### Quantitative & Logical Aptitude — Q12 [MEDIUM]
**Question:** A passenger train 150 meters in length is traveling at a constant speed of 54 km/h. How many seconds will it take to completely pass a stationary telegraph post?

- **A)** 8 seconds
- **B)** 12 seconds
- **C)** 15 seconds
- **D)** 10 seconds

**Correct Option:** `D`

**Explanation:** Convert speed to m/s: 54 * (5/18) = 15 m/s. The distance required to cross a point post equals the length of the train (150 m). Time = Distance / Speed = 150 / 15 = 10 seconds.

---

### Quantitative & Logical Aptitude — Q13 [MEDIUM]
**Question:** A retailer marks up an article by 40% above its cost price and subsequently offers a discount of 20% on the marked price. What is the retailer's net percentage profit?

- **A)** 12%
- **B)** 15%
- **C)** 8%
- **D)** 10%

**Correct Option:** `A`

**Explanation:** Assume Cost Price CP = 100. Marked Price MP = 100 + 40 = 140. Discount = 20% of 140 = 28. Selling Price SP = 140 - 28 = 112. Net profit = (112 - 100) / 100 * 100 = 12%.

---

### Quantitative & Logical Aptitude — Q14 [MEDIUM]
**Question:** A 60-liter container contains a mixture of milk and water in the volume ratio 2 : 1. How many liters of water must be added to this mixture so that the resulting ratio of milk to water becomes 1 : 2?

- **A)** 40 liters
- **B)** 60 liters
- **C)** 30 liters
- **D)** 50 liters

**Correct Option:** `B`

**Explanation:** Initial mixture: Milk = (2/3) * 60 = 40 liters; Water = (1/3) * 60 = 20 liters. Let added water be x liters. We require 40 / (20 + x) = 1/2 => 20 + x = 80 => x = 60 liters.

---

### Quantitative & Logical Aptitude — Q15 [MEDIUM]
**Question:** What is the total compound interest earned on a principal investment of $8,000 for 2 years at an interest rate of 5% per annum, compounded annually?

- **A)** $800
- **B)** $840
- **C)** $820
- **D)** $850

**Correct Option:** `C`

**Explanation:** Amount A = P * (1 + r/100)^n = 8000 * (1 + 0.05)^2 = 8000 * 1.1025 = $8,820. Compound Interest CI = Amount - Principal = 8820 - 8000 = $820.

---

### Quantitative & Logical Aptitude — Q16 [MEDIUM]
**Question:** How many distinct permutations can be formed using all the letters in the word LEADER?

- **A)** 720
- **B)** 120
- **C)** 180
- **D)** 360

**Correct Option:** `D`

**Explanation:** The word LEADER contains 6 total letters with the letter 'E' appearing twice (repetition count 2). Permutations = 6! / 2! = 720 / 2 = 360.

---

### Quantitative & Logical Aptitude — Q17 [MEDIUM]
**Question:** From a well-shuffled standard deck of 52 cards, two cards are drawn consecutively without replacement. What is the probability that both cards drawn are Aces?

- **A)** 1/221
- **B)** 1/169
- **C)** 1/26
- **D)** 1/13

**Correct Option:** `A`

**Explanation:** P(first card is Ace) = 4/52 = 1/13. Remaining cards = 51 with 3 Aces left. P(second card is Ace) = 3/51 = 1/17. P(both Aces) = (1/13) * (1/17) = 1/221.

---

### Quantitative & Logical Aptitude — Q18 [MEDIUM]
**Question:** Identify the missing number in the sequence: 2, 6, 12, 20, 30, 42, ...?

- **A)** 52
- **B)** 56
- **C)** 60
- **D)** 48

**Correct Option:** `B`

**Explanation:** The series follows the formula n * (n + 1): 1*2=2, 2*3=6, 3*4=12, 4*5=20, 5*6=30, 6*7=42. The next term for n=7 is 7 * 8 = 56 (equivalently, the successive differences increase by 2: +4, +6, +8, +10, +12, +14).

---

### Quantitative & Logical Aptitude — Q19 [MEDIUM]
**Question:** If in a cipher language EARTH is encoded as GCTVJ by shifting each letter forward by 2 positions, how is the word MARS encoded in the same cipher?

- **A)** NBSU
- **B)** PDTU
- **C)** OCTU
- **D)** OBST

**Correct Option:** `C`

**Explanation:** Each letter is shifted forward by 2: M (+2) = O, A (+2) = C, R (+2) = T, S (+2) = U. The encoded word is OCTU.

---

### Quantitative & Logical Aptitude — Q20 [MEDIUM]
**Question:** What is the angle formed between the hour hand and the minute hand of an analog clock at 3:30?

- **A)** 90 degrees
- **B)** 80 degrees
- **C)** 85 degrees
- **D)** 75 degrees

**Correct Option:** `D`

**Explanation:** Angle = |30 * H - (11/2) * M| = |30 * 3 - (11/2) * 30| = |90 - 165| = |-75| = 75 degrees.

---

### Quantitative & Logical Aptitude — Q21 [HARD]
**Question:** A motorboat travels 24 km upstream against a river current in 6 hours, and travels 36 km downstream with the current in 4 hours. What is the speed of the river current?

- **A)** 2.5 km/h
- **B)** 3.0 km/h
- **C)** 1.5 km/h
- **D)** 2.0 km/h

**Correct Option:** `A`

**Explanation:** Upstream speed U = 24 / 6 = 4 km/h. Downstream speed D = 36 / 4 = 9 km/h. Speed of current = (D - U) / 2 = (9 - 4) / 2 = 5 / 2 = 2.5 km/h.

---

### Quantitative & Logical Aptitude — Q22 [HARD]
**Question:** Worker A is twice as efficient as Worker B. Working together, they can complete a construction project in 14 days. In how many days can Worker A complete the project working entirely alone?

- **A)** 28 days
- **B)** 21 days
- **C)** 18 days
- **D)** 24 days

**Correct Option:** `B`

**Explanation:** Let B's daily efficiency be 1 unit/day. A's daily efficiency is 2 units/day. Combined output = 3 units/day. Total project workload = 14 days * 3 units/day = 42 units. Days required for A alone = 42 units / 2 units/day = 21 days.

---

### Quantitative & Logical Aptitude — Q23 [HARD]
**Question:** A bag contains 4 red marbles and 6 blue marbles. If 3 marbles are drawn at random without replacement, what is the probability that exactly 2 are red and 1 is blue?

- **A)** 1/5
- **B)** 1/3
- **C)** 3/10
- **D)** 2/5

**Correct Option:** `C`

**Explanation:** Total ways to choose 3 marbles from 10 = 10C3 = (10*9*8)/(3*2*1) = 120. Favorable ways to choose 2 red from 4 and 1 blue from 6 = (4C2) * (6C1) = 6 * 6 = 36. Probability = 36 / 120 = 3/10.

---

### Quantitative & Logical Aptitude — Q24 [HARD]
**Question:** A merchant professes to sell sugar at cost price, but fraudulently uses a false weight that measures 900 grams instead of 1 kilogram (1000 grams). What is the merchant's exact profit percentage?

- **A)** 10.00%
- **B)** 9.09%
- **C)** 12.50%
- **D)** 11.11% (11 1/9%)

**Correct Option:** `D`

**Explanation:** Profit % = [Error / (True Weight - Error)] * 100 = [100 / (1000 - 100)] * 100 = (100 / 900) * 100 = 100/9 = 11.11%.

---

### Quantitative & Logical Aptitude — Q25 [HARD]
**Question:** An inlet tap can fill an empty cistern in 8 hours. Due to a leak developing at the bottom of the cistern, it now takes 10 hours to fill completely. If the cistern is full and the inlet is closed, in how many hours will the leak empty the cistern?

- **A)** 40 hours
- **B)** 36 hours
- **C)** 48 hours
- **D)** 32 hours

**Correct Option:** `A`

**Explanation:** Inlet rate = 1/8 cistern/hour. Net filling rate with leak = 1/10 cistern/hour. Leak rate = 1/8 - 1/10 = (5 - 4) / 40 = 1/40 cistern/hour. Time to empty = 1 / (1/40) = 40 hours.

---

### Quantitative & Logical Aptitude — Q26 [HARD]
**Question:** Five years ago, the ratio of the age of a father to his son was 3 : 1. Five years from the present date, the ratio of their ages will become 2 : 1. What is the current age of the father?

- **A)** 40 years
- **B)** 35 years
- **C)** 45 years
- **D)** 30 years

**Correct Option:** `B`

**Explanation:** Let their ages 5 years ago be 3x and x. Present ages are 3x + 5 and x + 5. Five years hence: (3x + 10) / (x + 10) = 2/1 => 3x + 10 = 2x + 20 => x = 10. Father's current age = 3x + 5 = 3(10) + 5 = 35 years.

---

### Quantitative & Logical Aptitude — Q27 [HARD]
**Question:** Consider the premises: 'Some engineers are managers' and 'All managers are leaders'. Which of the conclusions logically and definitively follows?

- **A)** All leaders are engineers
- **B)** No engineers are leaders
- **C)** Only conclusion: Some leaders are engineers
- **D)** All engineers are leaders

**Correct Option:** `C`

**Explanation:** Since all managers are leaders and some engineers are managers, the engineers who are managers are necessarily leaders. Therefore, 'Some leaders are engineers' is logically valid and unavoidable.

---

### Quantitative & Logical Aptitude — Q28 [HARD]
**Question:** The difference between the Compound Interest (compounded annually) and Simple Interest on a principal sum invested for 2 years at an annual interest rate of 10% is $65. What is the value of the principal sum?

- **A)** $6,000
- **B)** $7,000
- **C)** $5,500
- **D)** $6,500

**Correct Option:** `D`

**Explanation:** For 2 years, the difference D between CI and SI is given by D = P * (r / 100)^2. Here, 65 = P * (10 / 100)^2 = P * (1/100) => P = 65 * 100 = $6,500.

---

### Quantitative & Logical Aptitude — Q29 [HARD]
**Question:** Six people (A, B, C, D, E, F) sit in a straight line facing North. A is at the extreme left end. B sits between A and C. E is to the immediate right of C. D sits between E and F. Who is sitting at the extreme right end of the line?

- **A)** F
- **B)** D
- **C)** E
- **D)** C

**Correct Option:** `A`

**Explanation:** Tracing positions 1 to 6 from left to right: Position 1 = A (extreme left). Since B is between A and C, Position 2 = B and Position 3 = C. E is immediately right of C, so Position 4 = E. D is between E and F, making Position 5 = D and Position 6 = F (extreme right end).

---

### Quantitative & Logical Aptitude — Q30 [HARD]
**Question:** Two railway stations A and B are located 300 kilometers apart. Two trains depart simultaneously at the same hour, one from A heading toward B at 60 km/h, and the second from B heading toward A at 90 km/h. At what distance from station A will the two trains cross paths?

- **A)** 150 km
- **B)** 120 km
- **C)** 180 km
- **D)** 100 km

**Correct Option:** `B`

**Explanation:** Relative speed of approach = 60 + 90 = 150 km/h. Time elapsed before meeting = 300 km / 150 km/h = 2 hours. Distance traveled by the train departing from station A = Speed * Time = 60 km/h * 2 h = 120 km.

---
