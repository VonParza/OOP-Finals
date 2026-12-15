# University Enrollment & Billing System: OOP Refactor

ITMC212 Final Project. This project refactors a single-file legacy Java program (`legacy/UniversityLegacySystem.java`) into a multi-package, object-oriented console application using the four pillars of OOP: **Abstraction, Encapsulation, Inheritance, and Polymorphism**.

The system manages five kinds of university records: Regular Undergraduates, Graduate Students, International Exchange Students, Teaching Assistants, and External Auditors. It handles registration, course enrollment and dropping, tuition assessment, discounts and grants, payments, records, and clearance.

---

## Requirements

- **Java JDK 16 or newer** (the code uses `instanceof` pattern matching). Tested on JDK 25.
- Standard JDK only. No external libraries.
- Runs in any terminal (console application).

---

## How to Run

### Option 1: VS Code
1. Open the project folder in VS Code with the **Extension Pack for Java** installed.
2. Open `src/Main.java`.
3. Click **Run** above the `main` method.

### Option 2: Command Line
From the project's root folder:

```bash
javac -d bin -sourcepath src src/Main.java
java -cp bin Main
```

`-sourcepath src` lets `javac` find and compile every package automatically. Compiled files go to `bin/`, which Git ignores.

### Option 3: OnlineGDB (no installation)
The `onlinegdb/` folder has single-file versions of both programs, for running in a browser.

1. Go to [onlinegdb.com](https://www.onlinegdb.com) and set the language to **Java**.
2. Replace everything in `main.java` with the contents of `onlinegdb/Legacy-Main.java` or `onlinegdb/Refactored-Main.java`.
3. Click **Run**.

`Refactored-Main.java` is the same code as `src/`, merged into one file. Java 16 or newer is required.

---

## Folder Structure

```
OOP-Finals/
├── src/
│   ├── Main.java                         Entry point: starts the controller
│   ├── controller/
│   │   └── UniversityController.java     Menu, user input, input validation
│   ├── models/
│   │   ├── UniversityEntity.java         Abstract parent of every record
│   │   ├── EnrolledLearner.java          Abstract parent of credit-earning students
│   │   ├── RegularUndergrad.java
│   │   ├── GraduateStudent.java
│   │   ├── InternationalExchangeStudent.java
│   │   ├── TeachingAssistant.java
│   │   └── ExternalAuditor.java
│   └── interfaces/
│       ├── CreditEnrollable.java         Can enroll in courses for credit (units)
│       ├── Auditable.java                Can audit courses (no units)
│       ├── Discountable.java             Can receive a percentage discount
│       ├── ResearchGrantable.java        Can receive a flat research grant
│       └── StipendEarner.java            Earns a monthly stipend
├── legacy/
│   └── UniversityLegacySystem.java       Original code, kept for comparison
├── onlinegdb/
│   ├── Legacy-Main.java                  Legacy code as one file, for OnlineGDB
│   └── Refactored-Main.java              Refactored code as one file, for OnlineGDB
├── docs/
│   └── diagrams/
│       ├── class-diagram.png             UML class diagram
│       └── use-case-diagram.png          Use case diagram
└── README.md
```

---

## Class Design

The design separates what a record **is** (inheritance, `extends`) from what it **can do** (interfaces, `implements`).

```
UniversityEntity (abstract)
├── EnrolledLearner (abstract) implements CreditEnrollable
│   ├── RegularUndergrad              implements Discountable       max 24 units
│   ├── GraduateStudent               implements ResearchGrantable  max 12 units
│   ├── InternationalExchangeStudent  implements Discountable       requires ACTIVE visa
│   └── TeachingAssistant             implements StipendEarner
└── ExternalAuditor                   implements Auditable, Discountable
```

| Pillar | Where it is applied |
|---|---|
| **Abstraction** | `UniversityEntity` and `EnrolledLearner` are abstract. They define what every record must do (`calculateTuition()`, `getSummary()`, `issueTranscriptOrRecord()`) without fixing how. |
| **Encapsulation** | All fields are `private`. Values change only through methods that validate them first (units > 0, discount 0–1, non-negative grants, visa ACTIVE/EXPIRED). The balance has no setter; it is calculated from tuition minus payments. |
| **Inheritance** | Shared data and behavior (ID, name, courses, payments, dropping, clearance) are written once in `UniversityEntity`. Enrollment for credit is written once in `EnrolledLearner`. Subclasses use constructor chaining with `super(...)`. |
| **Polymorphism** | One `ArrayList<UniversityEntity>` stores every record type. Calls like `calculateTuition()` and `getSummary()` run each class's own version. Subclasses override small hook methods (`getMaxUnits()`, `canEnroll()`, `meetsExtraClearanceRules()`). |

**Why interfaces for some features and not others:** behavior that *every* record shares (billing, clearance, records) lives in the abstract parent. Abilities that only *some* records have (discounts, research grants, stipends, auditing) are separate, small interfaces. No class is forced to implement a method it cannot use, which fixes the legacy "fat interface."

---

## Menu Options

| Option | Function |
|---|---|
| 1 | List all registered records with their balances |
| 2 | Register a new person (any of the 5 types) |
| 3 | Enroll in a course (units for students; audit only for auditors) |
| 4 | Assess tuition and apply the matching discount, grant, or stipend raise |
| 5 | Process a payment |
| 6 | View the official record and check clearance |
| 7 | Special update: thesis topic (Grad), visa status (Exchange), stipend (TA) |
| 8 | Drop a course |
| 0 | Exit |

The system starts with five sample records, one of each type, so every feature can be tried immediately.

---

## Summary of Fixes from the Legacy Code

**Structure**
- Split the single file into `models`, `interfaces`, and `controller` packages.
- Replaced the fat `UniversityEntityOperations` interface with five capability interfaces.
- Removed duplicated code across the five classes through an abstract class hierarchy.
- Replaced `public` fields with `private` fields and validated methods.
- Replaced long `instanceof` chains and unsafe casts with polymorphism and safe, capability-based type checks.

**Billing**
- Re-assessing tuition no longer erases payments (the balance is derived, not stored).
- Overpayment, zero and negative payments are rejected.
- Discounts must be between 0 and 1; grants and stipends cannot be negative.
- Exchange and Auditor discounts are kept after re-assessment.
- A Teaching Assistant with no courses no longer shows a negative balance.
- Paying and then dropping a course shows a refund due instead of a negative balance.

**Enrollment**
- Each course stores its own units, so dropping removes the correct amount (no hardcoded 3 units).
- Dropping matches the exact course code (no prefix matching).
- Duplicate enrollments, empty course codes, and zero or negative units are rejected.
- Added the missing "Drop Course" menu option.

**Input**
- Typing letters where a number is expected no longer crashes the program.
- Duplicate IDs and empty fields are rejected at registration.
- Visa status accepts only ACTIVE or EXPIRED.

---

## Group Members

- Juan Rico Martin A. Cabaña
- Lorenzo Yani R. Medrano
- Von Sebastian Craig A. Parza
- Paul Edward N. Viola
