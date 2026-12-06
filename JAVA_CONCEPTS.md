# Java Concepts in the FindIt Project (Mapped to College Syllabus)

This document maps the **FindIt Lost and Found Management System** directly to the **College Java Syllabus**. Every concept is explained with simple definitions, exact code snippets from your project, and explanations you can give during your viva.

---

## 1. OOP Concepts (The Four Pillars)

### A. Encapsulation
* **Simple Definition:** Wrapping data (variables) and the methods that operate on them into a single unit (class), while hiding direct access to the variables using `private`.
* **Where it appears:** [`src/model/Item.java`](file:///d:/java%20project/src/model/Item.java#L16-L22)
* **Code Excerpt:**
  ```java
  public abstract class Item implements Searchable {
      private int id;
      private String name;
      private String status; // "ACTIVE" or "RETURNED"

      public String getStatus() {
          return status;
      }

      public void setStatus(String status) {
          this.status = status;
      }
  }
  ```
* **Step-by-step Explanation:**
  1. Variables like `id`, `name`, and `status` are marked `private`.
  2. Outside classes (like `Main` or `LostFoundService`) cannot directly write `item.status = "FAKE_STATUS"`.
  3. Controlled access is provided through public getter (`getStatus()`) and setter (`setStatus()`).
* **Why it is useful in FindIt:** Prevents accidental modification of sensitive fields like Report ID or status from outside classes.
* **Viva Example:** *"If `id` was public, any line of code could accidentally change an item's ID from 101 to -50. With encapsulation, the ID is protected."*

---

### B. Inheritance
* **Simple Definition:** A mechanism where a new class (subclass / child class) acquires the properties and methods of an existing class (superclass / parent class) using the `extends` keyword.
* **Where it appears:** [`src/model/LostItem.java`](file:///d:/java%20project/src/model/LostItem.java#L12) and [`src/model/FoundItem.java`](file:///d:/java%20project/src/model/FoundItem.java#L12)
* **Code Excerpt:**
  ```java
  public class LostItem extends Item {
      private String contactInfo; // child-specific field

      public LostItem(int id, String name, String category, String description,
                      String location, String date, String status, String contactInfo) {
          super(id, name, category, description, location, date, status);
          this.contactInfo = contactInfo;
      }
  }
  ```
* **Step-by-step Explanation:**
  1. `LostItem` extends `Item`.
  2. It automatically inherits all 7 fields (`id`, `name`, `category`, etc.) from `Item`.
  3. It only needs to define its own specialized field (`contactInfo`).
  4. The constructor uses `super(...)` to pass common data up to the parent `Item` constructor.
* **Why it is useful in FindIt:** Eliminates duplicate code. We do not need to rewrite the common fields and getters twice.
* **Viva Example:** *"A Lost Item IS-AN Item, but it has extra information: the owner's contact number. Inheritance lets us model this hierarchy cleanly."*

---

### C. Polymorphism (Runtime Polymorphism / Method Overriding)
* **Simple Definition:** The ability of different objects to respond to the same method call in their own specific way at runtime.
* **Where it appears:** [`src/model/LostItem.java`](file:///d:/java%20project/src/model/LostItem.java#L34-L41) and [`src/model/FoundItem.java`](file:///d:/java%20project/src/model/FoundItem.java#L34-L41)
* **Code Excerpt:**
  ```java
  // In LostItem.java:
  @Override
  public void displayDetails() {
      System.out.println("----------------------------------------");
      System.out.println("Type        : [LOST ITEM REPORT]");
      System.out.println("Report ID   : #" + getId());
      System.out.println("Item Name   : " + getName());
      System.out.println("Category    : " + getCategory());
      System.out.println("Description : " + getDescription());
      System.out.println("Lost At     : " + getLocation());
      System.out.println("Date Lost   : " + getDate());
      System.out.println("Status      : " + getStatus());
      System.out.println("Owner Contact: " + contactInfo);
      System.out.println("----------------------------------------");
  }

  // In FoundItem.java:
  @Override
  public void displayDetails() {
      System.out.println("----------------------------------------");
      System.out.println("Type        : [FOUND ITEM REPORT]");
      System.out.println("Report ID   : #" + getId());
      System.out.println("Item Name   : " + getName());
      System.out.println("Category    : " + getCategory());
      System.out.println("Description : " + getDescription());
      System.out.println("Found At    : " + getLocation());
      System.out.println("Date Found  : " + getDate());
      System.out.println("Status      : " + getStatus());
      System.out.println("Kept At     : " + storageLocation);
      System.out.println("----------------------------------------");
  }
  ```
* **Step-by-step Explanation:**
  1. The parent class `Item` declares the abstract method `public abstract void displayDetails();`.
  2. Both `LostItem` and `FoundItem` override this method with their own custom output.
  3. In `Main.java`, we loop through a list of parent references:
     ```java
     for (Item item : items) {
         item.displayDetails(); // Dynamic Method Dispatch
     }
     ```
  4. At runtime, the Java Virtual Machine (JVM) checks the actual object type in memory and executes the appropriate child method.
* **Why it is useful in FindIt:** We can store all lost and found items in one `List<Item>` and print them with a single line of code without checking their individual types with messy `if-else` statements.

---

### D. Abstraction
* **Simple Definition:** Hiding internal implementation details and showing only the essential features of an object to the outside world.
* **Where it appears:** [`src/model/Item.java`](file:///d:/java%20project/src/model/Item.java#L14) and [`src/model/Searchable.java`](file:///d:/java%20project/src/model/Searchable.java)
* **Code Excerpt:**
  ```java
  public abstract class Item implements Searchable {
      public abstract String getItemType();
      public abstract void displayDetails();
      public abstract String toFileString();
  }
  ```
* **Step-by-step Explanation:**
  1. `Item` is declared with the `abstract` keyword.
  2. It contains abstract methods that have no body (no `{}`).
  3. Subclasses are forced by the Java compiler to implement all three abstract methods.
  4. You cannot write `new Item(...)` directly; you must instantiate `LostItem` or `FoundItem`.
* **Why it is useful in FindIt:** In a campus system, an item cannot just be "an item" — it must be either lost or found. Abstraction enforces this rule at compile-time.

---

## 2. Introduction to Java

* **Characteristics of Java demonstrated:**
  * **Platform Independent:** Our source files (`.java`) compile into platform-neutral bytecode (`.class`) that can run on Windows, Mac, or Linux without changing code.
  * **Object-Oriented:** Everything in FindIt revolves around classes (`Item`, `LostItem`, `FileStorage`, `LostFoundService`).
  * **Robust:** Uses strong type checking and exception handling (`try-catch`, `ItemNotFoundException`) to avoid abrupt crashes.
* **Java Environment:**
  * **JDK (Java Development Kit):** Tools to develop and compile (`javac`).
  * **JRE (Java Runtime Environment):** Environment to run the program.
  * **JVM (Java Virtual Machine):** Executes the compiled bytecode (`java Main`).
* **Source File Structure & Compilation:**
  * Source code is saved as `.java` files inside package folders (`package model;`).
  * Compilation command: `javac -d bin src/model/*.java ...` converts `.java` into `.class` bytecode in the `bin/` folder.
  * Execution command: `java -cp bin Main` instructs the JVM to load `Main.class` and execute `main()`.

---

## 3. Fundamental Programming Constructs

### Data Types & Variables
* **`int` (Primitive integer):** Used for report IDs and menu choices (`int id`, `int choice`).
* **`boolean` (Primitive true/false):** Used for match flags and search results (`boolean categoryMatch`, `boolean running = true`).
* **`String` (Reference type):** Used for text fields (`name`, `description`, `location`, `contactInfo`).

### Operators
* **Arithmetic & Increment:**
  * `int id = nextId++;` — Uses the **post-increment operator (`++`)** to assign the current ID and then increase the counter by 1.
* **Relational:**
  * `item.getId() == id` — Compares numeric IDs for equality.
  * `parts.length < 9` — Less-than comparison for file parsing validation.
* **Logical:**
  * `&&` (Logical AND): `if (categoryMatch && nameMatch)` — Both must be true.
  * `||` (Logical OR): Used in keyword search across multiple fields.
  * `!` (Logical NOT): `if (!file.exists())` — Negates boolean condition.

---

## 4. Control Flow Statements

### Conditional Statements
1. **`if - else if - else`:**
   * Used in `FileStorage.java` to determine record type:
     ```java
     if ("LOST".equalsIgnoreCase(type)) {
         items.add(new LostItem(...));
     } else if ("FOUND".equalsIgnoreCase(type)) {
         items.add(new FoundItem(...));
     }
     ```
2. **`switch - case`:**
   * Used in `Main.java` to handle the user's menu choice cleanly:
     ```java
     switch (choice) {
         case 1: handleReportLost(); break;
         case 2: handleReportFound(); break;
         case 3: handleViewAll(); break;
         case 4: handleSearch(); break;
         case 5: handleFindMatches(); break;
         case 6: handleMarkReturned(); break;
         case 7: running = false; break;
         default: System.out.println("Invalid choice.");
     }
     ```

### Looping Statements
1. **`while` loop:**
   * Keeps the console application running until option 7 is selected:
     ```java
     boolean running = true;
     while (running) {
         displayMenu();
         // ...
     }
     ```
2. **Enhanced `for` loop (for-each):**
   * Iterates through the list of items without managing index counters:
     ```java
     for (Item item : itemList) {
         if (item.matchesSearch(keyword)) {
             results.add(item);
         }
     }
     ```
3. **Standard indexed `for` loop:**
   * Used in `Main.java` when numbering display matches:
     ```java
     for (int i = 0; i < matches.size(); i++) {
         System.out.println("Match #" + (i + 1) + ":");
         matches.get(i).displayMatch();
     }
     ```

---

## 5. Arrays and Strings

### Arrays
* **Where it appears:** [`src/storage/FileStorage.java`](file:///d:/java%20project/src/storage/FileStorage.java#L78) and [`src/service/LostFoundService.java`](file:///d:/java%20project/src/service/LostFoundService.java#L261)
* **Code Excerpt:**
  ```java
  String[] parts = line.split("\\|");
  ```
* **Explanation:** `split("\\|")` breaks a line of text separated by `|` into a 1-dimensional array of Strings (`String[]`). `parts[0]` is the type, `parts[1]` is the ID, and so forth.

### String Methods
* **`equals()` / `equalsIgnoreCase()`:** Compares string content ignoring letter casing (`lost.getCategory().equalsIgnoreCase(found.getCategory())`).
* **`toLowerCase()`:** Converts string to lowercase for case-insensitive search (`name.toLowerCase().contains(term)`).
* **`contains()`:** Checks if a substring exists inside a string (`location.toLowerCase().contains(loc)`).
* **`trim()`:** Removes leading and trailing whitespace from user input (`scanner.nextLine().trim()`).
* **`replace()`:** Replaces dangerous pipe symbols with forward slashes so the file delimiter is not broken: `text.replace("|", "/")`.

---

## 6. Classes, Objects, and Access Specifiers

* **Class Definition:** A user-defined blueprint (e.g., `class LostItem`, `class MatchResult`).
* **Object Instantiation:** Creating an instance using the `new` operator:
  ```java
  LostItem lostItem = new LostItem(id, name, category, ...);
  ```
* **Constructors:** Special methods with the same name as the class and no return type, used to initialize new objects.
* **Access Specifiers:**
  * **`private`:** Accessible **only** within the declaring class (`private int id;`).
  * **`public`:** Accessible from **any** class in any package (`public void displayDetails()`).
  * **`protected`:** Accessible within the **same package and by subclasses** (`protected void printCommonDetails()`).
  * **Default (Package-private):** When no keyword is specified, accessible only within the same package.

---

## 7. Static Members, Protected Members, Final Members & Comments

### Static Members
* **Where it appears:** [`src/Main.java`](file:///d:/java%20project/src/Main.java#L27-L30)
* **Code Excerpt:**
  ```java
  private static final String DATA_FILE = "data/items.txt";
  private static LostFoundService service;
  private static Scanner scanner;
  ```
* **Explanation:** `static` means these variables belong to the class `Main` itself, not to an object instance. The JVM can access `Main.main()` directly without creating `new Main()`.

### Access Specifiers (Private, Protected, Public, Default)
* **`private`:** Used on all instance variables in `Item.java` (`id`, `name`, `status`, etc.). Accessible only within `Item`.
* **`protected`:** In Java, protected members are accessible within the same package and by subclasses. We keep fields `private` to follow strict encapsulation, and provide `public` methods so subclasses and services can access them cleanly.
* **`public`:** Used for methods like `getId()`, `displayDetails()`, and `toFileString()` that need to be called across packages.
* **Default (Package-private):** When no keyword is used, accessible only within the same package.

### Final Keyword
* **`final` variable (Constant):** `private static final String DATA_FILE = "data/items.txt";` — The value cannot be reassigned.
* **`final` method:** In `Item.java`:
  ```java
  public final int getId() {
      return id;
  }
  ```
  Prevents any subclass from overriding or altering how an item ID is retrieved.

### Comments
* **Single-line comment:** `// Single-line explanation`
* **Multi-line comment:** `/* Multi-line explanation */`
* **Javadoc comment:** `/** Javadoc documentation describing classes and methods */`

---

## 8. Inheritance & Subclass Constructors

* **Superclass:** `Item` (General parent class).
* **Subclasses:** `LostItem`, `FoundItem` (Specialized child classes).
* **Constructor Chaining with `super`:**
  ```java
  public LostItem(int id, String name, ..., String contactInfo) {
      super(id, name, category, description, location, date, status); // MUST be first statement
      this.contactInfo = contactInfo;
  }
  ```
  `super(...)` explicitly calls the parent class constructor to initialize the inherited private fields before the child initializes its own `contactInfo`.

---

## 9. The `Object` Class

* **Concept:** In Java, every class implicitly inherits from `java.lang.Object`.
* **Where it appears:** [`src/model/Item.java`](file:///d:/java%20project/src/model/Item.java#L83), [`LostItem.java`](file:///d:/java%20project/src/model/LostItem.java#L47), [`FoundItem.java`](file:///d:/java%20project/src/model/FoundItem.java#L47)
* **Code Excerpt:**
  ```java
  @Override
  public String toString() {
      return "[" + getItemType() + " #" + id + "] " + name + " (" + category + ") - Status: " + status;
  }
  ```
* **Explanation:** By default, `Object.toString()` returns a memory hash like `model.LostItem@1a2b3c`. We **override** `toString()` to return a human-readable summary of the item.

---

## 10. Abstract Classes & Abstract Methods

* **Where it appears:** [`src/model/Item.java`](file:///d:/java%20project/src/model/Item.java#L14)
* **Code Excerpt:**
  ```java
  public abstract class Item implements Searchable {
      public abstract String getItemType();
      public abstract void displayDetails();
      public abstract String toFileString();
  }
  ```
* **Explanation:**
  * An abstract class is declared with `abstract`.
  * It can have constructors, concrete methods (`matchesSearch()`), and abstract methods (`displayDetails()`).
  * Abstract methods have **no body** (terminated by a semicolon `;`). Subclasses must supply the body.

---

## 11. Interfaces

* **Where it appears:** [`src/model/Searchable.java`](file:///d:/java%20project/src/model/Searchable.java) and implemented in [`src/model/Item.java`](file:///d:/java%20project/src/model/Item.java#L14)
* **Code Excerpt:**
  ```java
  // In Searchable.java:
  public interface Searchable {
      boolean matchesSearch(String keyword);
  }

  // In Item.java:
  public abstract class Item implements Searchable { ... }
  ```
* **Differences between Class and Interface (Common Viva Question):**

| Feature | Abstract Class (`Item`) | Interface (`Searchable`) |
| :--- | :--- | :--- |
| **Keyword** | `abstract class` | `interface` |
| **Inheritance** | Extended using `extends` | Implemented using `implements` |
| **Multiple Inheritance** | A class can extend only **one** class | A class can implement **multiple** interfaces |
| **Variables** | Can have instance variables (`id`, `name`) | Only `public static final` constants |
| **Constructor** | Has constructors | Cannot have constructors |

---

## 12. Exception Handling

* **Exception Hierarchy:**
  `java.lang.Throwable`
  └── `java.lang.Exception`
      ├── `java.io.IOException` (Checked)
      ├── `exception.ItemNotFoundException` (Custom Checked Exception)
      └── `java.lang.RuntimeException`
          └── `java.lang.NumberFormatException` (Unchecked)
* **Try - Catch:**
  In `Main.java`, prevents crashes when non-numeric menu input is entered:
  ```java
  try {
      return Integer.parseInt(line);
  } catch (NumberFormatException e) {
      System.out.println("[!] Invalid input. Please enter a valid whole number.");
  }
  ```
* **Throw & Throws:**
  * In `LostFoundService.java`, declares and throws `ItemNotFoundException`:
    ```java
    public Item findItemById(int id) throws ItemNotFoundException {
        for (Item item : itemList) {
            if (item.getId() == id) return item;
        }
        throw new ItemNotFoundException("Item with Report ID #" + id + " was not found.");
    }
    ```
* **Custom Exception Class:**
  ```java
  package exception;
  public class ItemNotFoundException extends Exception {
      public ItemNotFoundException(String message) {
          super(message);
      }
  }
  ```
* **Try-With-Resources (Automatic Resource Closing):**
  In `FileStorage.java`, ensures the file writer is safely closed:
  ```java
  try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
      for (Item item : items) {
          writer.write(item.toFileString());
          writer.newLine();
      }
  }
  ```
