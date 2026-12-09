# Sree Anbu Jewellers & Finance – Desktop Billing Software

Production-quality Windows desktop billing software for **Sree Anbu Jewellers & Finance** (ஸ்ரீ அன்பு ஜூவல்லர்ஸ் & பைனான்ஸ்).

---

## 1. System Architecture

```
billingSoftware/
├── backend/                   # Spring Boot 3 + Java 21 REST API & SQLite Engine
│   ├── src/main/java/com/saj/billing/
│   │   ├── config/            # DatabaseConfig (WAL & Foreign keys), SecurityConfig, StorageProperties
│   │   ├── controller/        # BillController, CustomerController, StorageController, BackupController
│   │   ├── dto/               # Request/Response data transfer objects
│   │   ├── exception/         # DailyBillLimitExceeded, DuplicateIdentifier, BackupException
│   │   ├── model/             # BillDailySequence, PawnSequence, Customer, PawnBill, PawnItem, AuditLog
│   │   ├── repository/        # Spring Data JPA repositories
│   │   └── service/           # SequenceGeneratorService, PawnBillService, StorageService, BackupService
│   ├── src/main/resources/
│   │   ├── application.yml    # SQLite / PostgreSQL configuration
│   │   └── db/migration/      # Versioned migrations (V1__init_schema.sql, V2__update_sequences_saj.sql)
│   └── src/test/java/com/saj/billing/ # Automated Test Suite (14 unit & integration tests)
├── frontend/                  # Tauri 2 + React + TypeScript + Tailwind CSS
│   ├── src/
│   │   ├── components/        # Navbar, BillForm, BillList, BillDetailModal, StorageDashboard, WebcamCapture
│   │   ├── services/          # api.ts (backend communication client)
│   │   └── types/             # TypeScript data contracts
│   └── src-tauri/             # Tauri 2 native desktop container configuration
└── data/                      # Persistent local storage directory
    ├── db/                    # saj_billing.db (SQLite database in WAL mode)
    ├── photos/                # Customer photographs (compressed JPEG 300-500 KB)
    ├── bills/                 # Generated PDF/HTML pawn bills
    └── backups/               # Local and external USB snapshots with SHA-256 validation
```

---

## 2. Bill Numbering & Sequence Engine

### A. Bill ID Format: `SAJ-YYYY-DDMMNN`
- **Format:** `SAJ` - `YYYY` (Year) - `DD` (Day) `MM` (Month) `NN` (Daily serial 01 to 99)
- **Example:** `SAJ-2026-061101`
- **Rules:**
  - Daily serial starts at `01` and resets daily at midnight on the computer's local business date.
  - Strict daily limit: exactly max 99 issued bills per calendar date.
  - Attempting to issue the 100th bill raises `DailyBillLimitExceededException`.
  - Issued and voided IDs are never reused.
  - Format regex validated: `^SAJ-\d{4}-\d{2}\d{2}(0[1-9]|[1-8][0-9]|9[0-9])$`.

### B. Continuous Pawn Number Format: `A-000001`
- **Format:** Alphabetic Prefix (`A`, `B`, ... `Z`, `AA`, `AB`...) + 6-digit continuous sequence (`000001` to `999999`).
- **Excel-Style Base-26 Generator:**
  - Prefix progression: `A` -> `B` ... `Z` -> `AA` -> `AB` ... `AZ` -> `BA` ... `ZZ` -> `AAA`.
  - When `last_number` reaches `999999`, automatically increments prefix and rolls counter to `000001`.
  - Never resets annually; continuous sequence.
  - Format regex validated: `^[A-Z]+-\d{6}$`.

### C. Atomic Transaction Guarantee
- `bill_daily_sequences` and `pawn_sequences` are locked and incremented inside the **SAME atomic transaction** that creates the customer and pawn bill.
- If any validation or disk write fails, the entire transaction rolls back; no sequence counter is committed.

---

## 3. Storage & Backup System

- **Database:** Local SQLite database with Write-Ahead Logging (`WAL`), `synchronous = NORMAL`, and enforced foreign keys.
- **Customer Photos:** Captured via live webcam or file upload, resized and JPEG-compressed targeting 300–500 KB while preserving print quality.
- **Two Backup Destinations:**
  1. **Local Computer:** `data/backups/local/saj_backup_YYYYMMDD_HHmmss.db`
  2. **External USB Drive:** Auto-detected removable drives or user-configured folder.
- **Integrity Validation:** Every backup generates a `.sha256` checksum file and runs SQLite `PRAGMA integrity_check;`.
- **Status Reporting:** Distinctly signals `LOCAL_BACKUP_SUCCESSFUL`, `USB_BACKUP_SUCCESSFUL`, `USB_UNAVAILABLE`, or `BACKUP_FAILED`.
- **Monthly Retention:** Maintains 12 rolling monthly archive copies.

---

## 4. Strict Exclusions (Compliance)

- **Zero Signature Fields:** Customer signature, shopkeeper signature, and representative signature fields are strictly omitted from database schema, API, UI, and bill printing.
- **Zero Fingerprint Fields:** Fingerprint fields are strictly excluded.
- **Zero Cloud Sync:** Operates entirely locally with local filesystem storage and offline SQLite database.

---

## 5. Startup Commands

### Running Backend (Spring Boot 3)
```powershell
cd backend
& "C:\Users\lokic\.m2\wrapper\dists\apache-maven-3.9.10\a38810a491b03367137adfdfbe7d14c4\bin\mvn.cmd" spring-boot:run
```
Or run the packaged JAR:
```powershell
java -jar backend/target/billing-backend-1.0.0-SNAPSHOT.jar
```
Backend will start on `http://localhost:8080`.

### Running Frontend (Desktop UI)
```powershell
cd frontend
npm run dev
# or for production preview:
npm run preview
```
Frontend will be accessible at `http://localhost:3000`.

### Running Automated Test Suite
```powershell
cd backend
& "C:\Users\lokic\.m2\wrapper\dists\apache-maven-3.9.10\a38810a491b03367137adfdfbe7d14c4\bin\mvn.cmd" test
```

---

## 6. Test Suite Results

All 14 unit and integration tests execute and pass:
1. `SequenceGeneratorServiceTest`:
   - Daily bill numbering format `SAJ-YYYY-DDMMNN`
   - Daily counter reset on next calendar date
   - 99-bill daily limit enforcement
   - Continuous pawn numbering rollover (`A-000001` to `A-999999`)
   - Alphabetic rollover from `Z-999999` to `AA-000001`
   - Excel-style base-26 prefix bidirectional generator (`1->A`, `26->Z`, `27->AA`, `52->AZ`, `53->BA`)
2. `PawnBillServiceTransactionTest`:
   - Duplicate Bill ID prevention (throws `DuplicateIdentifierException`)
   - Duplicate Pawn Number prevention (throws `DuplicateIdentifierException`)
   - Atomic transaction rollback on storage write failure
   - Complete bill creation with weights, valuation, and audit logging
3. `BackupServiceTest`:
   - SQLite online snapshot creation
   - SHA-256 checksum generation and `.sha256` verification
   - SQLite `PRAGMA integrity_check` validation
   - Full backup workflow with simulated USB drive
   - USB unavailable status detection
4. `TamilNumberToWordsConverterTest`:
   - Number to Tamil words conversion for currency amounts (e.g. `ரூபாய் மட்டும்`)




   
java -jar target\billing-backend-1.0.1-SNAPSHOT.jar