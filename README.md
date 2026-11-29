# Campus Lost & Found Portal

A Java Swing desktop application for reporting campus lost and found items, reviewing possible matches, and handling ownership claims. Found items are kept at the Admin Office for collection.

## Run the application

From the project directory, use Java's standard compiler and runtime:

```text
mkdir build
javac -d build *.java
java -cp build lostfound
```

The project has no third-party dependencies. The login screen displays the main demo admin and student credentials. Other demo accounts and sample reports are created automatically on the first run.

The application saves accounts, reports, matches, and claims to `portal-data.ser` in the working directory. Keep this file to preserve changes; delete it while the app is closed to reset the data to the demo set. The optional images are loaded from the `images` folder.

## What the application does

- Students, faculty, and staff can register with a unique ID and sign in.
- Users can submit lost or found reports and view their own reports and claims.
- Students can browse available found items, submit proof of ownership, and optionally link a claim to one of their lost reports.
- From **My Reports & Claims**, a student can select a matched lost report, review the paired found item's details, and submit a claim.
- Admins can add reports, match or unmatch reports, edit or remove eligible records, review claims, and view statistics.
- Approved claims mark the found item as claimed and show that it is ready for collection at the Admin Office.

## Important Java concepts

- **Swing GUI:** `lostfound` builds the windows, forms, tables, buttons, and dashboard screens. Button listeners respond to user actions.
- **Encapsulation:** `User`, `Item`, and `Claim` keep their data in private fields and expose methods for reading or updating it.
- **Inheritance and polymorphism:** abstract `User` defines shared account information; `StudentUser`, `FacultyUser`, `StaffUser`, and `AdminUser` provide role-specific behavior. `UserFactory` creates the appropriate user type.
- **Interfaces:** `Validatable` gives account, item, and claim classes a common validation method. `PortalRepository` defines the persistence operations.
- **Enums:** `UserRole`, `ItemType`, `ItemStatus`, and `ClaimStatus` represent the application's fixed roles and states.
- **Exception handling:** `PortalValidationException` reports invalid user input and workflow actions; the repository reports file I/O and saved-data loading errors.
- **Collections and file handling:** `PortalData` stores users, items, and claims in Java collections. `FilePortalRepository` saves and loads them using Java object serialization.
- **Separation of responsibilities:** `PortalService` contains matching and claim workflow rules, while `lostfound` manages the Swing interface and `PortalData` manages stored records.

This is a local educational prototype. Its serialized data file and demo passwords are not intended for production use.
