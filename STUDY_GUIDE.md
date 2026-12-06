# FindIt — Student Study Guide & Viva Defense Manual

This guide is written specifically for you to understand, explain, and defend the **FindIt** project in your college presentation and viva.

---

## 1. High-Level Summary: How FindIt Works

FindIt has three layers:
1. **Model Layer (`model`, `exception`):** Defines what an "Item" is, how lost and found items differ, and provides custom errors.
2. **Storage Layer (`storage`):** Reads and writes items to a plain text file (`data/items.txt`) line by line.
3. **Service & Presentation Layer (`service`, `Main`):** Holds the items in memory (`ArrayList<Item>`), handles searching, matching, user interaction, and input validation.

---

## 2. File-by-File Detailed Breakdown

### A. `model/Searchable.java`
* **Why it exists:** An **interface** that sets a rule: "Any object that can be searched must provide a `matchesSearch(String keyword)` method."
* **Code:**
  ```java
  public interface Searchable {
      boolean matchesSearch(String keyword);
  }
  ```
* **Viva Question:** *Why use an interface instead of putting this method straight into `Item`?*
  * **Answer:** It separates the idea of "being searchable" from the idea of "being an item". In the future, if we add users or campus locations, they can also implement `Searchable` without being an `Item`.

---

### B. `model/Item.java`
* **Why it exists:** An **abstract base class** containing fields common to all campus items.
* **Fields:**
  * `id`: Unique integer (101, 102...) identifying the report.
  * `name`: Name of item (e.g., "Blue Water Bottle").
  * `category`: Broad type (e.g., "Electronics", "Personal Accessories").
  * `description`: Detailed physical features (brand, scratch, color).
  * `location`: Where it was lost or found (e.g., "Library 2nd Floor").
  * `date`: When it occurred ("2026-11-01").
  * `status`: Current state (`"ACTIVE"` or `"RETURNED"`).
* **Why `private`?** **Encapsulation**. No external code can directly tamper with `item.status = "FAKE"`.
* **Abstract Methods:**
  * `public abstract String getItemType();` -> Returns `"LOST"` or `"FOUND"`.
  * `public abstract void displayDetails();` -> Custom print for each item type.
  * `public abstract String toFileString();` -> Custom format for saving to disk.
* **Why is `Item` abstract?** You cannot find or lose an "abstract item". It is always either a *Lost Item* or a *Found Item*. Making it abstract prevents someone from writing `new Item(...)`.

---

### C. `model/LostItem.java`
* **Extends `Item`:** Inherits all fields from `Item`.
* **Specialized Field:**
  * `private String contactInfo;` -> Phone or email of the person who lost it.
* **Constructor:**
  ```java
  public LostItem(int id, String name, ..., String contactInfo) {
      super(id, name, ...); // passes common fields to parent Item constructor
      this.contactInfo = contactInfo; // initializes its own field
  }
  ```
* **Overridden Methods:**
  * `getItemType()` returns `"LOST"`.
  * `displayDetails()` prints item information plus `"Owner Contact: ..."`.
  * `toFileString()` prints: `LOST|id|name|...|contactInfo`.

---

### D. `model/FoundItem.java`
* **Extends `Item`:** Inherits all fields from `Item`.
* **Specialized Field:**
  * `private String storageLocation;` -> Where the found item is held on campus (e.g., "Security Desk Room 101").
* **Constructor:** Uses `super(...)` and sets `this.storageLocation = storageLocation;`.
* **Overridden Methods:**
  * `getItemType()` returns `"FOUND"`.
  * `displayDetails()` prints item information plus `"Kept At: ..."`.
  * `toFileString()` prints: `FOUND|id|name|...|storageLocation`.

---

### E. `model/MatchResult.java`
* **Why it exists:** Holds a pair of items that might be the same physical object:
  * `private LostItem lostItem;`
  * `private FoundItem foundItem;`
  * `private String matchReason;` (e.g., "Same Category ('Personal Accessories') & Similar Name").
* **Method `displayMatch()`:** Neatly prints both items side-by-side so the student or staff member can inspect them.

---

### F. `exception/ItemNotFoundException.java`
* **Why it exists:** Custom checked exception.
* **When is it thrown?** When a user asks to view or mark an item with an ID that does not exist (e.g., ID 999).
* **Why not just return `null`?** Throwing a specific exception clearly signals to the caller that the requested ID does not exist, allowing `Main.java` to catch it and display a friendly error message without crashing.

---

### G. `storage/FileStorage.java`
* **Why it exists:** Handles reading from and writing to `data/items.txt`.
* **Key Methods:**
  * `saveAll(List<Item> items)`:
    * Uses `BufferedWriter` and `FileWriter`.
    * Uses **Try-With-Resources**: `try (BufferedWriter writer = ...)` automatically closes the file when done.
    * Calls `item.toFileString()` on each item and writes it as a single line.
  * `loadAll()`:
    * Reads lines using `BufferedReader.readLine()`.
    * Checks if the file exists; if not, returns an empty `ArrayList` (so first run never crashes).
    * Uses `line.split("\\|")` to extract fields.
    * If `parts[0]` is `"LOST"`, it creates `new LostItem(...)`.
    * If `parts[0]` is `"FOUND"`, it creates `new FoundItem(...)`.

---

### H. `service/LostFoundService.java`
* **Why it exists:** The brain of the system. Contains business logic, collections, and the matching algorithm.
* **Key Fields:**
  * `private List<Item> itemList`: In-memory `ArrayList` containing all items.
  * `private int nextId`: Auto-increment counter starting at 101 or `maxId + 1`.
* **How IDs are calculated on startup:**
  ```java
  int maxId = 100;
  for (Item item : itemList) {
      if (item.getId() > maxId) maxId = item.getId();
  }
  this.nextId = maxId + 1;
  ```
  This guarantees that even if the program restarts 100 times, new items will never overwrite or duplicate existing IDs!
* **How the Matching Algorithm Works (`findPossibleMatches`):**
  1. Filters all items to get only `ACTIVE` lost items and `ACTIVE` found items (resolved items are excluded).
  2. Compares each active lost item against each active found item.
  3. Checks:
     * Does the category match? (`lost.getCategory().equalsIgnoreCase(found.getCategory())`)
     * Do the names share any words? (e.g., "Milton" in "Blue Milton Bottle" and "Milton Water Bottle").
     * Does the location match? (e.g., "Computer Lab").
  4. If criteria match, it adds a `MatchResult` with an explainable reason.

---

### I. `Main.java`
* **Why it exists:** Console user interface.
* **What it does:**
  * Displays the menu (1 to 7).
  * Handles input validation using `readIntChoice()` (catches `NumberFormatException` so letters won't crash the program).
  * Calls methods on `LostFoundService`.
  * Formats output for the user.

---

## 3. The 4 Pillars of OOP in This Project

| Pillar | How and Where It Is Used in FindIt | What would happen if we DID NOT use it? |
| :--- | :--- | :--- |
| **Encapsulation** | In `Item.java`, variables like `id`, `name`, `status` are `private`. Access is through getters (`getId()`) and setters (`setStatus()`). | Any part of the program could accidentally change an item's ID or corrupt its status (e.g., `item.id = -99`). |
| **Inheritance** | `LostItem` and `FoundItem` extend `Item`. They inherit common fields (`id`, `name`, `location`) and add their own specific fields (`contactInfo`, `storageLocation`). | We would have to copy and paste the same 7 variables and 10 getter methods into two separate classes, creating code duplication. |
| **Polymorphism** | `displayDetails()` is overridden in `LostItem` and `FoundItem`. `LostFoundService` stores them together in `List<Item>`. When we call `item.displayDetails()`, Java executes the correct subclass version. | We would have to write messy `if (item is Lost) ... else if (item is Found) ...` checks everywhere in the code. |
| **Abstraction** | `Item` is an `abstract class` with abstract methods like `displayDetails()`. `Searchable` is an `interface`. | Someone could create an incomplete, generic `new Item()`, which makes no sense in a campus lost and found system. |

---

## 4. Complete Step-by-Step Program Flow

```text
1. User runs: java -cp bin Main
2. JVM calls Main.main(String[] args)
3. Main creates FileStorage("data/items.txt")
4. Main creates LostFoundService(storage)
   ├── LostFoundService calls storage.loadAll()
   │   └── Reads data/items.txt line by line, creates LostItem/FoundItem objects
   └── Calculates nextId = (highest existing ID) + 1
5. Main enters while(running) loop and displays menu:
   1. Report Lost Item
   2. Report Found Item
   ...
6. User enters '1' (Report Lost):
   ├── Main prompts for Name, Category, Description, Location, Contact
   ├── Main calls service.reportLostItem(...)
   │   ├── Service creates LostItem with status "ACTIVE" and unique ID
   │   ├── Service adds it to itemList (ArrayList)
   │   └── Service calls storage.saveAll(itemList) to write to data/items.txt
   └── Main prints: "[SUCCESS] Generated Report ID: #101"
7. User enters '7' (Exit):
   ├── Service saves data one final time
   ├── Scanner is closed
   └── Program exits cleanly with code 0
```
