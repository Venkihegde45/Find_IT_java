# FindIt — Complete Project Documentation & Teammate Learning Guide

> **Who is this guide for?**  
> This document is written for **you and your teammates**. Even if a teammate has never seen the code before, reading this guide from top to bottom will teach them **what the project does, how every single file works, how to run it, and how to explain it in a presentation or viva**.

---

## Table of Contents
1. [Project Overview (In Simple Words)](#1-project-overview-in-simple-words)
2. [Folder Structure & File Map](#2-folder-structure--file-map)
3. [How to Compile, Run, and Test](#3-how-to-compile-run-and-test)
4. [All 8 Menu Features Explained](#4-all-8-menu-features-explained)
5. [How the Two Data Files Work](#5-how-the-two-data-files-work)
6. [Complete File-by-File Code Walkthrough](#6-complete-file-by-file-code-walkthrough)
7. [How the Matching Algorithm Works](#7-how-the-matching-algorithm-works)
8. [Core Java & OOP Concepts Used (With Exact Locations)](#8-core-java--oop-concepts-used-with-exact-locations)
9. [Step-by-Step Program Flow (Start to Exit)](#9-step-by-step-program-flow-start-to-exit)
10. [How Your Team Can Present & Defend This Project](#10-how-your-team-can-present--defend-this-project)

---

## 1. Project Overview (In Simple Words)

- **Project Title:** FindIt — A Smart Lost and Found Management System Using Core Java
- **Technology Used:** Pure Core Java (JDK), console menu UI, `ArrayList`, and text-file storage (no external frameworks, no database server required).
- **The Problem:** On a college campus, students lose items like ID cards, water bottles, wallets, pens, earphones, and textbooks. Other students or staff find them and leave them at security desks or labs. Without a central system, owners cannot easily find out if their item was turned in.
- **Our Solution:** **FindIt** is a menu-driven Java console program where users can:
  1. Report a **Lost** item (with owner contact details).
  2. Report a **Found** item (with where the item is currently kept).
  3. **View** all reports clearly.
  4. **Search** by keyword, category, or location.
  5. **Find Possible Matches** automatically between active lost items and active found items.
  6. **Mark Items as Returned** once the owner gets their item back.
  7. **Save a Clean Readable Report File** (`data/campus_report.txt`) containing all missing items, found items, matches, and returned items.
  8. **Persist Everything** in `data/items.txt` so nothing is lost when the program closes.

---

## 2. Folder Structure & File Map

```text
d:\java project/
│
├── src/                                  <-- All Java source code (.java)
│   ├── Main.java                         <-- Program entry point & console menu (UI layer)
│   ├── model/                            <-- Data blueprints (what an Item/Match looks like)
│   │   ├── Searchable.java               <-- Interface for keyword searching
│   │   ├── Item.java                     <-- Abstract parent class for all items
│   │   ├── LostItem.java                 <-- Child class for lost items (+ contactInfo)
│   │   ├── FoundItem.java                <-- Child class for found items (+ storageLocation)
│   │   └── MatchResult.java              <-- Holds a matched LostItem + FoundItem + reason
│   ├── service/                          <-- Business logic & rules
│   │   └── LostFoundService.java         <-- Manages ArrayList, IDs, search, matching, updates
│   ├── storage/                          <-- File reading & writing
│   │   └── FileStorage.java              <-- Saves/loads items.txt and writes campus_report.txt
│   └── exception/                        <-- Custom error handling
│       └── ItemNotFoundException.java    <-- Thrown when a Report ID does not exist
│
├── test/
│   └── SystemTest.java                   <-- 12 automated tests verifying every feature
│
├── bin/                                  <-- Compiled Java bytecode (.class files)
│
├── data/                                 <-- Saved text files
│   ├── items.txt                         <-- Machine-readable database (reloaded on startup)
│   └── campus_report.txt                 <-- Human-readable summary of missing & all items
│
├── README.md                             <-- Quick project overview & run instructions
├── JAVA_CONCEPTS.md                      <-- College Java syllabus mapping
├── STUDY_GUIDE.md                        <-- Viva Q&A and walkthrough
└── PROJECT_DOCUMENTATION.md              <-- This complete team documentation
```

### How the Layers Talk to Each Other
```text
User (Keyboard/Screen)
       │
       ▼
   Main.java                 <-- Reads input, validates numbers/text, shows menu
       │
       ▼
LostFoundService.java        <-- Holds ArrayList<Item>, runs search & matching rules
       │
       ├──► model/*          <-- Item, LostItem, FoundItem, MatchResult, Searchable
       └──► FileStorage.java <-- Reads/writes data/items.txt & data/campus_report.txt
```

---

## 3. How to Compile, Run, and Test

### Prerequisites
- Java Development Kit (**JDK 8 or higher**) installed on your computer.

### Step 1: Open Terminal / PowerShell in the project folder
```bash
cd "d:\java project"
```

### Step 2: Compile the main application
```bash
javac -d bin src/model/*.java src/exception/*.java src/storage/*.java src/service/*.java src/Main.java
```
- `javac` is the Java compiler.
- `-d bin` puts all compiled `.class` files neatly inside the `bin` folder.

### Step 3: Run the application
```bash
java -cp bin Main
```
- `-cp bin` tells Java where to look for compiled `.class` files (`Main.class` and packages).

### Step 4: Compile & Run the Automated Tests
```bash
javac -d bin -cp bin test/SystemTest.java
java -cp bin test.SystemTest
```
You should see **`TEST SUMMARY: 12 / 12 TESTS PASSED`**.

---

## 4. All 8 Menu Features Explained

When the program starts, it displays:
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
```

| Menu Option | What It Does | Behind the Scenes |
| :--- | :--- | :--- |
| **1. Report a Lost Item** | Asks for name, category (1–5), description, location, date (blank = today), and owner contact. | Creates a `LostItem` with status `ACTIVE` and a new auto-increment ID (e.g. `#107`), adds it to `itemList`, and saves files. |
| **2. Report a Found Item** | Asks for name, category, description, location, date, and where it is currently kept (e.g. `Security Desk`). | Creates a `FoundItem` with status `ACTIVE` and a new ID, adds it to `itemList`, and saves files. |
| **3. View All Reports** | Prints every lost and found report stored in the system (or says none exist if empty). | Loops through `itemList` and calls `item.displayDetails()` (Runtime Polymorphism). |
| **4. Search for an Item** | Offers 3 search modes: (1) Keyword anywhere, (2) By Category, (3) By Location. | Case-insensitive check (`toLowerCase().contains(...)`). Returns **all** matching records, not just the first one. |
| **5. Find Possible Matches** | Compares active lost items with active found items and shows pairs that might be the same object, with reasons. Also offers to mark a matched pair as returned right away. | Filters `ACTIVE` items only, runs 3 matching rules, and creates `MatchResult` objects. |
| **6. Mark Item as Returned** | Asks for a Report ID, displays that item, asks `y/n` confirmation, and updates status to `RETURNED`. | Calls `findItemById(id)` (throws `ItemNotFoundException` if invalid), sets status to `"RETURNED"`, and saves files. |
| **7. Save Report to File** | Saves all missing items, active found items, possible matches, and returned items into `data/campus_report.txt`. | Calls `service.saveCampusReport()`, prints total saved count and `data/campus_report.txt`. |
| **8. Exit** | Performs one final save and closes the `Scanner` cleanly. | Calls `service.saveData()`, sets `running = false`, and exits the `while` loop. |

---

## 5. How the Two Data Files Work

The system uses **two text files** inside the `data/` folder. Each has a clear purpose:

### File 1: `data/items.txt` (Program Storage for Reloading)
Used by the program to **save and reload Java objects** whenever you close and reopen the application.
- Format uses `|` (pipe) as the column separator:
  - Lost item: `LOST|id|name|category|description|location|date|status|contactInfo`
  - Found item: `FOUND|id|name|category|description|location|date|status|storageLocation`
- Example line:
  ```text
  LOST|106|green pen|Books & Stationery|green , rorito|near parking|2026-11-1|ACTIVE|8971352525
  ```
- **Why sanitize `|`?** In `LostFoundService.sanitize()`, any `|` typed by a user is replaced with `/` so the file columns never break.

### File 2: `data/campus_report.txt` (Human-Readable Campus Report)
Created automatically on startup, updated automatically whenever records change, and can also be triggered anytime via **Menu Option 7**. You can open it directly in Notepad to inspect:
1. **Missing Items (Active Lost Reports)**
2. **Found Items (Active Found Reports)**
3. **Possible Matches**
4. **Returned / Resolved Items**

---

## 6. Complete File-by-File Code Walkthrough

### 1. `src/model/Searchable.java` *(Interface)*
- **Purpose:** Defines a rule/contract that any searchable object must follow.
- **Method:** `boolean matchesSearch(String keyword);`
- **Why it exists:** Separates the capability of "being searchable" from `Item`. `Item` implements this interface.

---

### 2. `src/model/Item.java` *(Abstract Superclass)*
- **Purpose:** Holds all data and behaviors common to every item on campus so we do not duplicate them in `LostItem` and `FoundItem`.
- **Why `abstract`?** You never lose or find a generic "item"—a report is always either a `LostItem` or a `FoundItem`. Making `Item` abstract stops anyone from writing `new Item(...)` directly.
- **Fields (all `private` for Encapsulation):**
  - `id` (`int`): Unique Report ID (101, 102, ...).
  - `name` (`String`): Item name.
  - `category` (`String`): Category such as `Electronics` or `Personal Accessories`.
  - `description` (`String`): Color, brand, distinguishing marks.
  - `location` (`String`): Where the item was lost or found.
  - `date` (`String`): Date in `yyyy-MM-dd` format.
  - `status` (`String`): `"ACTIVE"` or `"RETURNED"`.
- **Constructor:** Uses `this.field = field;` to initialize all 7 private fields.
- **Key Methods:**
  - `public final int getId()`: Declared `final` so subclasses cannot change how an item's ID is read.
  - `getName()`, `getCategory()`, `getDescription()`, `getLocation()`, `getDate()`, `getStatus()`: Read-only getters.
  - `setStatus(String status)`: Controlled setter used when marking an item `"RETURNED"`.
  - `toString()`: Overrides `java.lang.Object.toString()` to return `[LOST #101] Blue Milton Bottle ...` instead of a memory address.
  - **Abstract methods** (subclasses *must* implement these):
    - `public abstract String getItemType();`
    - `public abstract void displayDetails();`
    - `public abstract String toFileString();`
  - `matchesSearch(String keyword)`: Implements `Searchable`. Converts keyword and fields to lowercase and checks if `keyword` appears in `name`, `category`, `location`, or `description`.

---

### 3. `src/model/LostItem.java` *(Subclass)*
- **Purpose:** Represents a lost item reported by an owner.
- **Inherits:** All 7 fields and methods from `Item` using `extends Item`.
- **Extra Field:** `private String contactInfo;` (owner's phone/email).
- **Constructor:** Calls `super(id, name, category, description, location, date, status);` first to initialize parent fields, then sets `this.contactInfo = contactInfo;`.
- **Overridden Methods:**
  - `getItemType()` → returns `"LOST"`.
  - `displayDetails()` → prints `[LOST ITEM REPORT]`, `Report ID`, `Item Name`, `Category`, `Description`, `Lost At`, `Date Lost`, `Status`, and `Owner Contact`.
  - `toString()` → calls `super.toString() + " | Contact: " + contactInfo`.
  - `toFileString()` → returns `"LOST|" + getId() + ... + "|" + contactInfo`.

---

### 4. `src/model/FoundItem.java` *(Subclass)*
- **Purpose:** Represents an item found on campus.
- **Inherits:** All 7 fields and methods from `Item` using `extends Item`.
- **Extra Field:** `private String storageLocation;` (where the item is kept safe, e.g., `Security Desk`).
- **Constructor:** Calls `super(...)`, then sets `this.storageLocation = storageLocation;`.
- **Overridden Methods:**
  - `getItemType()` → returns `"FOUND"`.
  - `displayDetails()` → prints `[FOUND ITEM REPORT]`, `Report ID`, `Item Name`, `Category`, `Description`, `Found At`, `Date Found`, `Status`, and `Kept At`.
  - `toString()` → calls `super.toString() + " | Kept At: " + storageLocation`.
  - `toFileString()` → returns `"FOUND|" + getId() + ... + "|" + storageLocation`.

---

### 5. `src/model/MatchResult.java`
- **Purpose:** Packages one `LostItem`, one `FoundItem`, and a `String matchReason` explaining *why* they matched.
- **Method `displayMatch()`:** Prints the lost item and the found item side-by-side so the user can verify whether they are the same physical item.

---

### 6. `src/exception/ItemNotFoundException.java` *(Custom Checked Exception)*
- **Purpose:** Represents the error when a user looks up a Report ID that does not exist.
- **Code:** Extends `Exception` and passes the error message to `super(message)`.
- **Why use it?** Instead of returning `null` or crashing with `NullPointerException`, the service explicitly throws `ItemNotFoundException`, and `Main.java` catches it and prints a friendly `[ERROR]` message.

---

### 7. `src/storage/FileStorage.java` *(Persistence Layer)*
- **Purpose:** Handles all file reading and writing.
- **Fields:**
  - `filePath` (`"data/items.txt"`)
  - `reportFilePath` (`"data/campus_report.txt"`)
- **Constructors:**
  - `FileStorage(String filePath)` — sets `reportFilePath` to `null` (useful when only raw storage is needed).
  - `FileStorage(String filePath, String reportFilePath)` — enables both `items.txt` and `campus_report.txt`.
- **Key Methods:**
  - `ensureParentFolder(File file)`: Creates the `data/` directory if missing.
  - `saveAll(List<Item> items)`: Opens `filePath` with `BufferedWriter` inside a `try-with-resources` block and writes each `item.toFileString()` on its own line.
  - `saveCampusReport(List<Item> items, List<MatchResult> matches)`: Splits `items` into `missingItems`, `activeFoundItems`, and `returnedItems`, and writes all 4 sections neatly into `reportFilePath`.
  - `loadAll()`:
    1. If `items.txt` does not exist yet (first run), returns an empty `ArrayList` instead of crashing.
    2. Reads line by line with `BufferedReader.readLine()`.
    3. Splits each line with `line.split("\\|")`.
    4. Skips malformed lines or bad ID numbers (`NumberFormatException`) with a warning.
    5. Recreates `LostItem` (if `parts[0]` is `"LOST"`) or `FoundItem` (if `"FOUND"`) and adds it to the list.

---

### 8. `src/service/LostFoundService.java` *(Business Logic Layer)*
- **Purpose:** The "brain" of the application. Keeps all records in memory and performs operations on them.
- **Fields:**
  - `itemList` (`List<Item>` initialized as `ArrayList`): Stores all `LostItem` and `FoundItem` objects together.
  - `fileStorage` (`FileStorage`): Saves/loads files.
  - `nextId` (`int`): Tracks the next available Report ID.
- **Constructor `LostFoundService(FileStorage fileStorage)`:**
  1. Calls `fileStorage.loadAll()` to load existing items.
  2. Loops through `itemList` to find the highest ID (`maxId`, starting from baseline `100`), and sets `nextId = maxId + 1` so IDs never collide after a restart.
  3. Calls `saveCampusReport()` so `data/campus_report.txt` is ready right away.
- **Important Methods:**
  - `sanitize(String text)`: Replaces `|` with `/` and trims spaces.
  - `reportLostItem(...)` / `reportFoundItem(...)`: Creates the object with status `"ACTIVE"` and `id = nextId++`, adds it to `itemList`, and calls `saveData()`.
  - `getAllReports()`: Returns a copy of `itemList` (`new ArrayList<>(itemList)`) so outside classes cannot accidentally clear the internal list.
  - `searchItems(String keyword)`: Loops through `itemList` and calls `item.matchesSearch(keyword)`.
  - `searchByCategory(String category)` & `searchByLocation(String location)`: Targeted searches.
  - `findItemById(int id)`: Loops to find matching ID, or throws `ItemNotFoundException`.
  - `findPossibleMatches()`: Runs the rule-based matching logic (explained in Section 7).
  - `markItemAsReturned(int id)` & `markItemPairAsReturned(int lostId, int foundId)`: Sets status to `"RETURNED"` and calls `saveData()`.
  - `saveData()`: Calls `fileStorage.saveAll(itemList)` and `fileStorage.saveCampusReport(...)` inside a `try-catch (IOException)`.
  - `saveCampusReport()`: Writes only `data/campus_report.txt` and returns `true`/`false`.

---

### 9. `src/Main.java` *(Console UI Layer)*
- **Purpose:** Displays the menu, collects user input safely, and calls `LostFoundService` methods.
- **Constants & Fields:**
  - `DATA_FILE = "data/items.txt"`
  - `REPORT_FILE = "data/campus_report.txt"`
  - `service` (`LostFoundService`)
  - `scanner` (`Scanner`)
- **Input Validation Helpers (Why the app doesn't crash on bad input):**
  - `readIntChoice(String prompt)`: Uses `scanner.nextLine().trim()` + `Integer.parseInt(line)` inside `try-catch (NumberFormatException)`. If you type `"abc"`, it politely asks again instead of crashing.
  - `readRequiredString(String prompt)`: Keeps asking in a `while (true)` loop until non-empty text is entered.
  - `readCategory()`: Displays 5 category choices (1–4 preset, 5 custom).
  - `readDateInput(String prompt)`: Uses today's date (`LocalDate.now()`) automatically if the user presses Enter.

---

### 10. `test/SystemTest.java` *(Automated Verification)*
- Runs **12 automated tests** using temporary files (`data/test_items.txt` and `data/test_campus_report.txt`) so your real `data/` files stay untouched.
- Tests adding lost/found items, ID auto-increment, viewing all, keyword search, category search, match detection, marking pairs returned, excluding returned items from matches, `ItemNotFoundException`, restart persistence, and `campus_report.txt` generation.

---

## 7. How the Matching Algorithm Works

In [`LostFoundService.findPossibleMatches()`](file:///d:/java%20project/src/service/LostFoundService.java#L198-L243):

1. **Step 1 — Filter Active Items Only:**
   - Loops through `itemList`.
   - Ignores any item whose status is `"RETURNED"`.
   - Puts `ACTIVE` `LostItem`s into `activeLost` and `ACTIVE` `FoundItem`s into `activeFound`.
   - *(This guarantees we NEVER compare Lost vs. Lost, Found vs. Found, or already-returned items.)*
2. **Step 2 — Compare Every Active Lost Item with Every Active Found Item:**
   - Checks 4 boolean flags:
     - `categoryMatch`: `lost.getCategory().equalsIgnoreCase(found.getCategory())`
     - `nameMatch`: `checkTextOverlap(lost.getName(), found.getName())`
     - `locationMatch`: `checkLocationOverlap(lost.getLocation(), found.getLocation())`
     - `descMatch`: `checkTextOverlap(lost.getDescription(), found.getDescription())`
3. **Step 3 — Apply 3 Explainable Rules:**
   - **Rule 1:** Same Category **AND** Similar Name *(also notes if Location matches)*.
   - **Rule 2:** Similar Name **AND** Similar Location.
   - **Rule 3:** Same Category **AND** Similar Description words.
4. **How `checkTextOverlap` Works:**
   - Checks if one text contains the other (`"bottle"` inside `"blue water bottle"`).
   - Otherwise splits both texts by spaces (`split(" ")`) and looks for any common meaningful word longer than 2 characters (ignoring common filler words like `"the"`, `"and"`, `"for"`, `"with"`, `"near"`, `"lost"`, `"found"`).
5. **Important Note:** Results are always labeled **"possible matches"**—a human checks them before marking items as returned.

---

## 8. Core Java & OOP Concepts Used (With Exact Locations)

| Concept | Simple Meaning | Where in FindIt? |
| :--- | :--- | :--- |
| **Encapsulation** | Keeping fields `private` and controlling access via getters/setters. | `Item.java` (`private int id`, `private String status`, `getId()`, `setStatus()`). |
| **Inheritance** | Child class reuses fields/methods of parent class using `extends` and `super(...)`. | `LostItem extends Item`, `FoundItem extends Item`. |
| **Polymorphism** | Calling one method (`item.displayDetails()`) on a parent `Item` reference, and Java runs the child's version at runtime. | `displayDetails()`, `getItemType()`, `toFileString()` overridden with `@Override` in `LostItem` and `FoundItem`; called in `Main.handleViewAll()`. |
| **Abstraction** | Hiding implementation details and forcing subclasses to fill in abstract methods. | `public abstract class Item` and `public interface Searchable`. |
| **The `Object` Class** | Every class in Java extends `Object`; overriding `toString()` gives readable text. | `@Override public String toString()` in `Item`, `LostItem`, `FoundItem`. |
| **`final` & `static`** | `final` prevents changes/overriding; `static` belongs to the class itself. | `public final int getId()` in `Item.java`; `private static final String DATA_FILE` in `Main.java`. |
| **Collections (`ArrayList`)** | Dynamic list that grows as new items are added. | `List<Item> itemList = new ArrayList<>()` inside `LostFoundService`. |
| **Exception Handling** | Catching errors safely without crashing, plus custom exceptions. | `ItemNotFoundException`, `try-catch (NumberFormatException)`, `try-catch (IOException)`. |
| **File Handling & Try-With-Resources** | Reading/writing text files and auto-closing streams. | `BufferedReader`/`BufferedWriter` in `FileStorage.java`. |

---

## 9. Step-by-Step Program Flow (Start to Exit)

1. You run `java -cp bin Main`.
2. `Main.main()` creates `new FileStorage("data/items.txt", "data/campus_report.txt")`.
3. `Main.main()` creates `new LostFoundService(storage)`:
   - `FileStorage.loadAll()` reads `data/items.txt` and builds `LostItem` and `FoundItem` objects into `itemList`.
   - `LostFoundService` finds the highest ID (e.g., `106`) and sets `nextId = 107`.
   - `LostFoundService` writes the initial `data/campus_report.txt`.
4. `Main` enters `while (running)` and prints the 8-option menu.
5. `readIntChoice()` reads your menu number safely.
6. `switch (choice)` runs the matching handler method (for example, `handleReportLost()` or `handleSaveReportToFile()`).
7. When you add or update an item, `LostFoundService.saveData()` immediately saves **both** `data/items.txt` and `data/campus_report.txt`.
8. When you select **`8. Exit`**, `service.saveData()` runs once more, `scanner.close()` runs, and the program ends cleanly.

---

## 10. How Your Team Can Present & Defend This Project

If you are presenting as a **team of 3 or 4**, you can divide the explanation cleanly like this:

- **Member 1 — Problem, Demo & UI (`Main.java`):**
  - Explains the campus lost-and-found problem, runs `java -cp bin Main`, demonstrates options 1–8, and explains input validation (`readIntChoice`, `readRequiredString`).
- **Member 2 — OOP Design (`Searchable`, `Item`, `LostItem`, `FoundItem`):**
  - Explains the 4 OOP pillars using the actual model classes: `private` fields (Encapsulation), `extends Item` + `super(...)` (Inheritance), `@Override displayDetails()` (Polymorphism), and `abstract class Item` + `Searchable` (Abstraction).
- **Member 3 — Core Logic & Matching (`LostFoundService.java`, `MatchResult.java`, `ItemNotFoundException.java`):**
  - Explains `ArrayList<Item>`, ID generation (`nextId = maxId + 1`), case-insensitive search, the 3 matching rules, and `ItemNotFoundException`.
- **Member 4 — File Storage & Testing (`FileStorage.java`, `data/items.txt`, `data/campus_report.txt`, `SystemTest.java`):**
  - Explains how `BufferedReader`/`BufferedWriter` with `try-with-resources` save/reload `data/items.txt` and generate `data/campus_report.txt`, and demonstrates running `java -cp bin test.SystemTest` (12/12 passing).

### Quick Viva Questions Every Teammate Should Know
1. **Why are there two files in `data/`?**  
   *`data/items.txt` uses `|` separators so Java can reload objects cleanly on startup. `data/campus_report.txt` is formatted for humans to read missing, found, matched, and returned items in one place.*
2. **Why use `ArrayList` instead of a fixed array `Item[]`?**  
   *Because we do not know in advance how many lost and found items will be reported; `ArrayList` grows dynamically.*
3. **Why is `Item` abstract?**  
   *Because every real report must be specifically a `LostItem` or a `FoundItem`—never a generic `Item`.*
4. **What happens if a user types letters instead of a menu number?**  
   *`readIntChoice()` catches `NumberFormatException` and asks the user again without crashing.*
5. **What are the project's known limitations?**  
   *It uses a console UI (no GUI) and local text files instead of a multi-user SQL database.*
