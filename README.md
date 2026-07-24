# BankVault

BankVault is a terminal-based Java banking management system focused on object-oriented design, collections, exception handling, and local JSON file storage.

## Features

- Register, log in, log out, and validate passwords
- Create checking and savings accounts
- Deposit, withdraw, transfer money to another user
- View balances and transaction history
- Timestamp every transaction
- Search transactions
- Export account statements as text files
- Apply monthly savings interest and project future savings balances
- Admin mode for customer search, customer deletion, total customers, and total bank assets
- Local JSON storage in `data/users.json`, `data/accounts.json`, and `data/transactions.json`

## Project Structure

```text
src/
  model/
  services/
  storage/
  ui/
  exceptions/
  utils/
data/
tests/
```

## Run

Install a JDK, then compile and run from the project root:

```bash
javac -d out $(find src -name "*.java")
java -cp out ui.BankVaultApp
```

On first run, BankVault creates the JSON files in `data/` and seeds an admin account:

```text
username: admin
password: Admin123
```

## Notes

This version intentionally avoids external dependencies so it can be compiled with plain `javac`. Maven and JUnit can be added later when you are ready to formalize builds and tests.
