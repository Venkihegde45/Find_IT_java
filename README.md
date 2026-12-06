# FindIt — A Smart Lost and Found Management System Using Core Java

A beginner-friendly, console-based Lost and Found Management System designed for college campuses, implemented entirely in **Core Java**.

---

## 1. Project Overview

On any college campus, students and staff frequently misplace personal belongings such as ID cards, notebooks, water bottles, keys, earphones, and wallets. Simultaneously, honest peers or staff members find these items and hand them in to desks or offices. Without a centralized tracking system, returning these items to their rightful owners is difficult and chaotic.

**FindIt** bridges this gap. It provides a simple, structured console application where users can report lost items, report found items, search existing listings, automatically identify potential matches using an explainable rule-based algorithm, and mark items as returned once claimed.

---

## 2. Key Objectives

1. **Demonstrate Core Java & OOP Principles**: Implement the 4 pillars of Object-Oriented Programming (Encapsulation, Inheritance, Polymorphism, Abstraction) alongside Collections, Interfaces, Exception Handling, and File I/O.
2. **Explainable and Transparent**: Avoid complex black-box libraries or machine learning; keep logic simple, readable, and defensible during a college viva.
3. **Data Persistence**: Store and reload records between sessions without needing external database drivers.
4. **Robust User Experience**: Protect against invalid input, malformed data, and abrupt crashes.

---

## 3. Implemented Features

| Feature | Description |
| :--- | :--- |
| **1. Report a Lost Item** | Accepts item details (name, category, description, location, date, owner contact), generates an auto-increment Report ID, and marks status as `ACTIVE`. |
| **2. Report a Found Item** | Records found items with current campus custody location (e.g., Security Desk, Lab 2). |
| **3. View All Reports** | Polymorphically displays all recorded reports with clear formatting distinguishing Lost vs. Found items. |
| **4. Flexible Search** | Supports general keyword search across item name, category, location, and description, as well as dedicated category and location searches (case-insensitive). |
| **5. Find Possible Matches** | Compares active Lost items with active Found items based on category, name word overlap, and campus location proximity. Resolved (`RETURNED`) items are automatically excluded. |
| **6. Mark Item as Returned** | Allows updating single reports or resolving matched lost/found pairs simultaneously to `RETURNED`. |
| **7. Persistent Storage & Campus Report** | Automatically saves all records in `data/items.txt` (reloaded on startup) and generates a human-readable summary in `data/campus_report.txt` (also available via Menu Option 7). |
| **8. Menu & Input Validation** | Validates numeric inputs, empty strings, and handles invalid menu entries without crashing (Options 1–8). |

---

## 4. Java Concepts Demonstrated

### A. Four Pillars of OOP
1. **Encapsulation**:
   - Private fields (`id`, `name`, `status`, etc.) in `Item`, `LostItem`, and `FoundItem`.
   - Public getters and controlled setters ensure state integrity and prevent invalid external modifications.
2. **Inheritance**:
   - Common parent class `Item` contains shared properties.
   - Child classes `LostItem` (adds `contactInfo`) and `FoundItem` (adds `storageLocation`) extend `Item` via the `extends` keyword.
   - Constructor chaining is performed using `super(...)`.
3. **Polymorphism**:
   - Runtime polymorphism via method overriding: `displayDetails()`, `getItemType()`, and `toFileString()`.
   - Polymorphic collections: `List<Item>` stores both `LostItem` and `FoundItem` instances and calls overridden methods uniformly at runtime.
4. **Abstraction**:
   - `Item` is defined as an `abstract class`. It defines the template and behavior contract but cannot be directly instantiated.
   - Declares abstract methods `public abstract void displayDetails()` and `public abstract String getItemType()`.

### B. Core Java Fundamentals & Libraries
- **Interfaces**: `Searchable` interface defining `boolean matchesSearch(String keyword)`.
- **Collections Framework**: `ArrayList<Item>` for dynamic record storage and straightforward for-each iteration.
- **Exception Handling**:
  - Custom checked exception `ItemNotFoundException` when referencing non-existent IDs.
  - Built-in exception handling for `NumberFormatException` and `IOException`.
- **File I/O & Streams**:
  - `BufferedReader` and `BufferedWriter` with `FileReader` / `FileWriter`.
  - Automatic resource management using **Try-With-Resources**.
- **String Manipulation**: `contains()`, `toLowerCase()`, `split()`, and `trim()`.
- **Console Input**: `Scanner` class with custom wrappers to avoid newline scanning bugs.

---

## 5. Project Folder Structure

```
d:\java project/
│
├── bin/                          # Compiled .class bytecode
│   ├── exception/
│   ├── model/
│   ├── service/
│   ├── storage/
│   └── Main.class
│
├── src/                          # Java source files
│   ├── exception/
│   │   └── ItemNotFoundException.java   # Custom checked exception
│   ├── model/
│   │   ├── Searchable.java              # Interface for search contract
│   │   ├── Item.java                    # Abstract base entity
│   │   ├── LostItem.java                # Specialized Lost item class
│   │   ├── FoundItem.java               # Specialized Found item class
│   │   └── MatchResult.java             # Holds matched pair & reasons
│   ├── service/
│   │   └── LostFoundService.java        # Core business & matching logic
│   ├── storage/
│   │   └── FileStorage.java             # File persistence handling
│   └── Main.java                        # Menu-driven console interface
│
├── test/
│   └── SystemTest.java                  # Automated verification test suite
│
├── data/
│   ├── items.txt                        # Pipe-delimited flat-file storage
│   └── campus_report.txt                # Readable report of missing, found, matches & returned
│
├── PROJECT_DOCUMENTATION.md             # Full team & beginner documentation
├── JAVA_CONCEPTS.md                     # College syllabus mapping
├── STUDY_GUIDE.md                       # Viva preparation guide
└── README.md                            # Project overview & quick start
```

---

## 6. How Data is Stored

The application saves records in `data/items.txt` using a simple pipe-delimited format, and also generates a human-readable summary in `data/campus_report.txt` (automatically on changes and via Menu Option 7):

* **Lost Item Format**:
  `LOST|id|name|category|description|location|date|status|contactInfo`
* **Found Item Format**:
  `FOUND|id|name|category|description|location|date|status|storageLocation`

Example:
```text
LOST|101|Blue Milton Bottle|Personal Accessories|Blue stainless steel bottle|Computer Lab 2|2026-11-01|RETURNED|alice@college.edu
FOUND|102|Milton Water Bottle|Personal Accessories|Blue metallic bottle found on desk|Computer Lab 2|2026-11-01|ACTIVE|Admin Office Desk
```

---

## 7. How to Compile and Run

### Prerequisites
- Java Development Kit (JDK 8 or higher; tested on JDK 21+).

### Step 1: Open Terminal / PowerShell
Navigate to the project root directory:
```bash
cd "d:\java project"
```

### Step 2: Compile the Source Code
```bash
javac -d bin src/model/*.java src/exception/*.java src/storage/*.java src/service/*.java src/Main.java
```

### Step 3: Run the Application
```bash
java -cp bin Main
```

### Step 4 (Optional): Run the Automated Test Suite
```bash
javac -d bin -cp bin test/SystemTest.java
java -cp bin test.SystemTest
```

---

## 8. Sample Usage Walkthrough

```text
========================================
             FINDIT SYSTEM              
       LOST AND FOUND MANAGEMENT        
========================================
 1. Report a Lost Item
 2. Report a Found Item
 3. View All Reports
 4. Search for an Item
 5. Find Possible Matches
 6. Mark Item as Returned
 7. Save Report to File
 8. Exit
========================================
Enter your choice (1-8): 1

--- [REPORT A LOST ITEM] ---
Enter item name (e.g., 'Blue Water Bottle'): Blue Milton Bottle
Select Category:
 1. Electronics (Phones, Chargers, Laptops, Earphones)
 2. ID Cards & Documents (College ID, Wallets, Cards)
 3. Books & Stationery (Notebooks, Textbooks, Pouches)
 4. Personal Accessories (Bottles, Keys, Umbrellas, Bags)
 5. Other
Enter category choice (1-5): 4
Enter detailed description (color, brand, marks): Blue stainless steel bottle
Enter location where lost (e.g., 'Computer Lab 2'): Computer Lab 2
Enter date lost (YYYY-MM-DD or press Enter for today): 
Enter your contact information (phone/email): alice@college.edu

[SUCCESS] Lost item reported successfully!
Generated Report ID: #101
```

---

## 9. Known Limitations & Future Scope

- **Console Only**: Currently runs in the terminal. A JavaFX or Swing graphical desktop interface can be added later.
- **Flat-File Storage**: Uses local text files, suitable for small to mid-sized campus deployments. In future versions, a relational database (SQLite/MySQL) using JDBC can be introduced.
- **Rule-Based Matching**: Matches on exact category and keyword containment. Phonetic matching (Soundex) or fuzzy string distance (Levenshtein distance) can further enhance match accuracy.
