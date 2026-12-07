# Bookkeeping App

A personal bookkeeping desktop app for CSC207 (Fall 2026, University of Toronto). Java, Swing, Clean Architecture, and the Plaid API.

## Contents

1. [About the app](#about-the-app)
2. [Team](#team)
3. [User stories](#user-stories)
4. [Use cases (MVP)](#use-cases-mvp)
5. [Entities](#entities)
6. [Architecture](#architecture)
7. [External API: Plaid](#external-api-plaid)
8. [Data persistence](#data-persistence)
9. [Getting started](#getting-started)
10. [Project structure](#project-structure)
11. [How we work](#how-we-work)
12. [Timeline](#timeline)
13. [Decisions log](#decisions-log)

---

## About the app

Our app is a personal bookkeeping tool. It imports the purchases you make with your bank cards automatically, so your spending history builds itself with very little typing.

For any purchase you can go one level deeper and record what you actually bought. For example, a $120 trip to Superstore can be broken down into items such as $11 for two cartons of milk. You can add a description and several tags (such as "Groceries" or "Weekly run") to any purchase, and generate a daily, weekly, or monthly spending report grouped by tag or store.

**Stretch goals:** record cash purchases by hand, search your history, tag individual items and count them in the report, set a monthly budget per tag, and photograph a receipt to fill in the items automatically.

---

## Team

| Member | Name | GitHub | Leads use case | Also owns |
| --- | --- | --- | --- | --- |
| Member 1 | Jerry | [@RandomPerJerry](https://github.com/RandomPerJerry) | Import bank transactions | Plaid account and Sandbox keys, Plaid category to tag map |
| Member 2 | Patrick | [@patrick-pan0911](https://github.com/patrick-pan0911) | Tag and describe a transaction | `Money` and `Transaction` entities, main window, moving between screens, app wiring |
| Member 3 | Song | [@songranshyu](https://github.com/songranshyu) | Itemize a transaction | Saving and loading the JSON file, sample data |
| Member 4 | Andy | [@Andy-hub-lee](https://github.com/Andy-hub-lee) | Generate spending report | Repo and build setup, Checkstyle, test coverage report |

**Meetings:** weekly, in the lab session.
**Communication:** a team group chat.

---

## User stories

Each member leads one user story. Each story becomes one use case in the program.

| # | User story | Lead |
| --- | --- | --- |
| 1 | As a user, I want my bank card purchases imported automatically so that I don't have to type in every transaction. | Member 1 |
| 2 | As a user, I want to add a description and tags to a purchase so that I can group and remember my spending. | Member 2 |
| 3 | As a user, I want to break a purchase into the items I bought so that I know what my money actually went to. | Member 3 |
| 4 | As a user, I want to see my spending by tag for a selected day, week, or month so that I can see where my money goes. | Member 4 |

---

## Use cases (MVP)

Each use case is written from the user's point of view. Each one says what the program does, not how it does it.

### Use case 1: Import bank transactions (lead: Member 1)

**Primary actor:** User

**Preconditions:** The user has a bank account the app can connect to. During the course, this is a Plaid test bank.

**Trigger:** The user asks the app to sync with their bank.

**Success outcome:** Every settled transaction since the last sync is in the user's history, with no duplicates, and the user sees what changed.

**Main success scenario:**

1. The user asks to sync.
2. If no bank is connected yet, the system connects the user's bank.
3. The system retrieves every settled transaction that was added, changed or removed since the last sync.
4. The system adds the new transactions, giving each a starting tag based on the bank's spending category.
5. The system updates changed transactions, keeping the user's tags, description and items, and deletes transactions the bank removed.
6. The system remembers where this sync finished.
7. The system shows how many transactions were added, changed and removed.

**Extensions:**

- **3a.** The bank can't be reached.
    1. The system explains the problem.
    2. No transactions change, and the next sync starts from the same point.
- **3b.** There is nothing new. The system says there are no new transactions.
- **3c.** The bank is still preparing a newly connected account's transactions. The system waits briefly. If they still aren't ready, it asks the user to try again in a minute.

### Use case 2: Tag and describe a transaction (lead: Member 2)

**Primary actor:** User

**Preconditions:** The user is viewing their transaction history, which has at least one transaction.

**Trigger:** The user chooses a transaction and asks to edit its tags and description.

**Success outcome:** The transaction's tags and description are saved, and the history shows them.

**Main success scenario:**

1. The system shows the transaction's current tags and description.
2. The user adds or removes tags. As they type, the system suggests matching tags they have used before.
3. The user edits the description.
4. The user asks to save.
5. The system checks the tags and the description.
6. The system saves them and shows the updated transaction in the history.

**Extensions:**

- **2a.** The user adds a tag that matches an existing tag apart from capital letters or extra spaces. The system uses the existing tag.
- **2b.** The user leaves a blank tag, for example a trailing comma. The system ignores it.
- **5a.** The description is longer than 200 characters.
    1. The system explains the problem.
    2. Nothing is saved, and the user can correct it.

### Use case 3: Itemize a transaction (lead: Member 3)

**Primary actor:** User

**Preconditions:** The user has at least one recorded transaction and is viewing it.

**Trigger:** The user asks to break the transaction into items.

**Success outcome:** The items are saved with the transaction, and the user sees each item and the amount not yet itemized.

**Main success scenario:**

1. The user enters one or more items, each with a name and a price.
2. The system checks that the items do not add up to more than the transaction total.
3. The system saves the items with the transaction.
4. The system shows the items and the remaining amount not yet itemized.

**Extensions:**

- **1a.** The user edits or removes an existing item. The use case continues from step 2.
- **2a.** The items add up to more than the transaction total.
    1. The system explains the problem and by how much.
    2. Nothing is saved, and the user can correct the items.
- **3a.** The system cannot save the items. The system says the items were not saved and that the user may try again.

### Use case 4: Generate spending report (lead: Member 4)

**Primary actor:** User

**Preconditions:** None.

**Trigger:** The user asks for a spending report for a particular time frame.

**Success outcome:** The user sees how much they spent under each tag during the selected period and how much they spent overall.

**Main success scenario:**

1. The user chooses a day, week, or month to report on.
2. The system gathers that period's spending. Money coming in, such as refunds and deposits, is left out.
3. The system totals the spending for each tag. A purchase counts in full under every one of its tags.
4. The system shows the total per tag, the untagged amount and total spending for the selected period, with a note that tag totals can add up to more than the total.

**Extensions:**

- **2a.** There is no spending during the selected period. The system says so.
- **4a.** The user asks to see totals by store instead of by tag. The system shows them the same way.

**Example:** a $120.00 Superstore trip tagged _Shopping_ and _Weekly run_ gives:

| Tag | Total |
| --- | --- |
| Shopping | $120.00 |
| Weekly run | $120.00 |
| **Total spending** | **$120.00** |

The purchase counts in full under both tags but only once in the total, which is why tag totals can add up to more than total spending.

---

## Entities

All entities live in the `entity` package and are plain Java.

| Entity | What it holds | Rule it enforces | Owner |
| --- | --- | --- | --- |
| `Money` | An amount in cents (`long`) and a currency code (e.g. CAD) | Never stored as a `double`; only adds amounts in the same currency | Member 2 |
| `Transaction` | Id, source (bank or manual), Plaid transaction id, date, store, total, description, any number of tags, line items | A manual total must be positive; the date can't be in the future; the description is at most 200 characters | Member 2 (line-item methods: Member 3) |
| `Tag` | A normalized name | "Groceries" and "groceries " are the same tag | Member 2 |
| `LineItem` | Name, quantity, price, and room for one tag (not set by the app yet) | Needs a name and a price; quantity is at least 1 | Member 3 |
| `Report` | Totals by tag, the untagged amount and total spending | The counting rule in use case 4 | Member 4 |
| `BankConnection` | Plaid access token, sync position (cursor) | The sync position only moves forward after a complete sync | Member 1 |

---

## Architecture

We follow **Clean Architecture**. Source-code dependencies only point inward: Frameworks & Drivers → Interface Adapters → Use Cases → Entities.

The code is one Maven project, laid out like the course's `ca-login` example. Each layer is a set of top-level packages:

| Layer | Packages | What's in them |
| --- | --- | --- |
| Entities | `entity` | `Money`, `Transaction`, `Tag`, `LineItem`, `Report`, `BankConnection` |
| Use Cases | `use_case` | One sub-package per use case: input and output data, boundaries, data access interface, interactor |
| Interface Adapters | `interface_adapter` | One sub-package per use case: controller, presenter, view model, state |
| Frameworks & Drivers | `view`, `data_access`, `app` | Swing views, the JSON file repository, the Plaid gateway, and `Main` + `AppBuilder` |

`entity` and `use_case` are plain Java: no Swing, JSON, file or Plaid imports, and no imports from the outer packages. Reviewers check this on every pull request.

### Who builds what

Each colour is one member. Every arrow points inward, toward the entities.

![Who builds what, layer by layer](docs/diagrams/who-builds-what.png)

### How every use case is built

Every use case uses the same set of classes. The diagram shows them for Itemize; the other three use cases follow the same pattern with their own names. (Sync has no input data, because pressing Sync needs no input.)

![Itemize Transaction class diagram](docs/diagrams/itemize-class-diagram.png)

The flow for one user action:

1. The **View** calls the **Controller**.
2. The **Controller** packs the input into **Input Data** and calls the **Input Boundary**, which the **Interactor** implements.
3. The **Interactor** loads and saves data through its **Data Access Interface**, which the JSON repository implements.
4. The **Interactor** uses the **Entities** to apply the rules.
5. The **Interactor** sends **Output Data** through the **Output Boundary**, which the **Presenter** implements.
6. The **Presenter** updates the **View Model**, and the **View** redraws itself (Observer pattern).

### Design patterns

| Pattern | Where |
| --- | --- |
| Observer | Views listen to their view models (`PropertyChangeSupport`) |
| Adapter | `PlaidBankGateway` adapts Plaid's API to our `BankGateway` interface |
| Strategy | `ReportGrouping`: `GroupByTag` and `GroupByStore` are separate classes, and the report interactor uses whichever one the user picks |

---

## External API: Plaid

We use [Plaid](https://plaid.com/docs/) through the official [`plaid-java`](https://github.com/plaid/plaid-java) library to import bank transactions. During the course, everything runs in Plaid's **Sandbox**, which serves test banks and test transactions.

| Step | Plaid endpoint | What it does |
| --- | --- | --- |
| Connect a test bank | `/sandbox/public_token/create` | Creates a test bank connection without Plaid's web sign-in screen (Sandbox only) |
| Get an access token | `/item/public_token/exchange` | Exchanges the public token for an access token we store |
| Sync | `/transactions/sync` | Returns transactions added, changed and removed since our saved cursor |

What we take from each transaction: id, date, amount, store name, currency, pending flag, and the main spending category. Notes:

- Plaid amounts are **positive when money leaves the account**. `PlaidBankGateway` converts them in one place.
- **Pending transactions are skipped.** We only import settled ones.
- Plaid's category codes (e.g. `FOOD_AND_DRINK`) are mapped to readable starting tags (e.g. "Food and drink"). We fix Plaid's category list at version 2, so the map always gets the codes it expects; any code missing from the map is auto-formatted.
- **A newly connected bank's history arrives in two stages:** the last 30 days first, then the older transactions a moment later. On the first sync, the app keeps asking until everything has arrived (for up to 30 seconds), so one press of Sync imports the whole history.
- **Currency:** each amount keeps the currency Plaid gives it, and nothing is converted. Plaid's Sandbox test data is in US dollars; a Canadian bank would return CAD.

**Today:** pressing **Sync** in the app does all of this. The first Sync connects the Sandbox test bank and imports its 49 transactions, and pressing it again says "No new transactions".

**API test output (Milestone 2).** Before the app had a Sync button, we checked the API with a small local test program (not in the repo) that calls `PlaidBankGateway` to connect Plaid's Sandbox test bank, fetch its transactions and print them. Run on Nov 23:

```
1. Connecting to Plaid's test bank...
   Connected. Access token looks right: true
2. Fetching transactions (Plaid may need a few seconds)...
   Added: 17, modified: 0, removed: 0
   First 10 added:
   2026-11-23  Uber                              6.33 USD  TRANSPORTATION       posted
   2026-11-10  Uber                              5.40 USD  TRANSPORTATION       posted
   2026-11-08  United Airlines                -500.00 USD  TRAVEL               posted
   2026-11-07  McDonald's                       12.00 USD  FOOD_AND_DRINK       posted
   2026-11-07  Starbucks                         4.33 USD  FOOD_AND_DRINK       posted
   2026-11-06  FUN                              89.40 USD  GENERAL_MERCHANDISE  posted
   2026-10-24  Uber                              6.33 USD  TRANSPORTATION       posted
   2026-11-10  CREDIT CARD 3333 PAYMENT *//     25.00 USD  LOAN_PAYMENTS        posted
   2026-11-05  INTRST PYMNT                     -4.22 USD  TRANSFER_IN          posted
   2026-11-09  CD DEPOSIT .INITIAL.           1000.00 USD  TRANSFER_OUT         posted
3. Got a cursor to save for the next sync: true
```

This uses Plaid's default test user, so amounts are in USD. Negative amounts are money coming in (a refund, interest). Only 17 transactions came back here because the program didn't yet wait for the older history (see the two stages above).

---

## Data persistence

Data is saved as JSON in a `bookkeeping` folder in your home directory (`~/bookkeeping/`), by `JsonTransactionRepository` using the Gson library:

| File | What it holds |
| --- | --- |
| `data.json` | Every transaction, with its tags, description and line items |
| `bank_connection.json` | The bank connection: Plaid access token and sync position (cursor) |

- The app loads both files at startup and saves after every change.
- **First start:** if there is no data yet, the app adds two sample transactions (Superstore and Coffee Shop) so the list isn't empty.
- **Damaged file:** if `data.json` can't be read, the app renames it to `data.json.damaged` (so nothing is overwritten), starts empty and tells the user. It never crashes.
- **Starting over** (e.g. before a demo): close the app, then delete both files. The next Sync connects a fresh test bank and imports its full history. Deleting only `data.json` isn't enough: the saved cursor tells Plaid everything was already imported.
- The tests use their own sample file, `src/test/resources/data.json`, in a temporary folder; they never touch your real data.

---

## Getting started

**You need:** Java 17 or newer, Maven, and the team's Plaid Sandbox keys (ask Member 1; never commit them).

1. Clone the repo and open it in IntelliJ as a Maven project.
2. Add your Plaid keys. The easiest way is a local keys file:
   ```bash
   cp plaid.properties.example plaid.properties
   ```
   Then open `plaid.properties` and fill in `PLAID_CLIENT_ID` and `PLAID_SECRET`. Git ignores this file, so your keys are never committed. Keep it in the project folder, **not** in `src/main/resources/` (anything there is packaged into the app).

   You can use environment variables with the same names instead (in IntelliJ's run configuration or your shell). If both are set, the environment variable wins.
3. Build and run all checks:
   ```bash
   mvn verify
   ```
   This runs the tests, Checkstyle and the JaCoCo coverage report. The coverage report (entities and use cases only) is written to `target/site/jacoco/index.html`.
4. Run the app: open `src/main/java/app/Main.java` and run `Main`.

---

## Project structure

```
.
├── pom.xml                                # build: dependencies, Checkstyle, JaCoCo
├── checkstyle.xml                         # team style rules
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   ├── entity/                    # Entities: Money, Transaction, Tag, LineItem, ...
│   │   │   ├── use_case/                  # Use Cases (plain Java, like entity/)
│   │   │   │   ├── sync_transactions/     # Member 1
│   │   │   │   ├── tag_transaction/       # Member 2
│   │   │   │   ├── itemize_transaction/   # Member 3
│   │   │   │   └── generate_report/       # Member 4
│   │   │   ├── interface_adapter/<use case>/  # Interface Adapters: controller, presenter, view model, state
│   │   │   ├── view/                      # Frameworks & Drivers: Swing views and the main window
│   │   │   ├── data_access/               # Frameworks & Drivers: JsonTransactionRepository, PlaidBankGateway
│   │   │   └── app/                       # Frameworks & Drivers: Main, AppBuilder and ItemizeFeature (wiring), SampleData
│   └── test/
│       ├── java/                          # tests, in the same packages as the code they test
│       └── resources/data.json            # sample data for the repository tests
└── docs/diagrams/                         # PlantUML sources (.puml) and images (.png)
```

Each use case package in `use_case` holds: input data, output data, input boundary, output boundary, data access interface and interactor. Sync has no input data, and also holds the `BankGateway` interface; the report package also holds the `grouping` strategies.

---

## How we work

- **Branches:** one per feature, named `<name>/<feature>` (e.g. `alex/itemize-view`).
- **Pull requests:** every change to `master` goes through a pull request, and is merged only after a teammate approves it. Nobody pushes straight to `master`.
- **Ownership:** each member writes the code for their own use case; ask before changing someone else's.
- **Style:** fix new Checkstyle warnings before asking for a review.
- **Tests:** at least one test per interactor by Nov 27, and a target of 100% line coverage of entities and use cases by Dec 4 (we reached 98.7%). Interactor tests use an in-memory repository and a fake presenter: no files, network or Swing.
- **Secrets:** Plaid keys only in your own `plaid.properties` (ignored by git) or environment variables, never in code, commits or `plaid.properties.example`.
- **Diagrams:** to change a diagram, edit its `.puml` file in `docs/diagrams/`, paste it into [plantuml.com/plantuml](https://www.plantuml.com/plantuml), and replace the `.png`.

---

## Timeline

Our plan from the start of the project; course milestones are in bold. Some pieces landed later than planned (for example, saving to the JSON file was merged on Dec 6).

| Date | Milestone |
| --- | --- |
| Tue Nov 17 | Repo, Maven build and this README in place (Member 4) |
| Wed Nov 18 | `Money` and `Transaction` merged (Member 2); sample data and loader (Member 3) |
| Fri Nov 20 | **Milestone 2:** one PR and one review each; runnable code for each use case; Plaid calls work |
| Fri Nov 27 | **Milestone 3:** all four use cases in one app (MVP); at least one test per interactor |
| Fri Dec 4 | **Milestone 4:** 100% line coverage of entities and use cases; bugs fixed; presentation practised |
| Dec 7 / Dec 8 | Final presentation |

![Schedule by member](docs/diagrams/schedule.png)

---

## Decisions log

| Date | Topic | Decision |
| --- | --- | --- |
| Nov 16 | Architecture | Local desktop app (Swing + JSON file + Plaid Sandbox); no server |
| Nov 16 | Tags | A transaction can have several tags; a line item has at most one |
| Nov 16 | Spending report | A purchase counts in full under every one of its tags, and an item also under its own tag; within one tag a dollar never counts twice. (Tagging items isn't built yet, so the report counts purchase tags only; see the stretch goals.) |
| Nov 16 | Money coming in | Refunds and deposits are stored but left out of the report |
| Nov 16 | Bank data | Only settled transactions are imported; Plaid's category becomes a readable starting tag |
| Nov 16 | Changes from Plaid | Changed: update amount, date and store, keep the user's tags, description and items. Removed: delete |
| Nov 16 | Currency | CAD; each amount stores its currency, nothing is converted. (Plaid's Sandbox test data is in USD.) |
| Nov 16 | Limits | Descriptions up to 200 characters |
| Nov 16 | Build | Maven, Java 17+ |
| Nov 19 | Project layout | One Maven module laid out like the course's `ca-login` example (`entity`, `use_case`, `interface_adapter`, `view`, `data_access`, `app`), replacing the `core` and `app` modules |
| Nov 19 | Plaid keys | Read from environment variables `PLAID_CLIENT_ID` / `PLAID_SECRET`, or else from a local `plaid.properties` in the project folder (ignored by git; template: `plaid.properties.example`) |
| Nov 29 | Bank connections | The MVP connects **one** bank (one Plaid connection with one access token and one sync position). Several banks is a possible extension |
| Nov 29 | JSON library | Gson |
| Nov 29 | Data file | JSON files in `~/bookkeeping/`: `data.json` for transactions and `bank_connection.json` for the bank connection |
| Dec 6 | First sync | Waits until the bank's whole history has arrived (up to 30 seconds), so one Sync imports everything |
