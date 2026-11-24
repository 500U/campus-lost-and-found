# Campus Lost & Found Portal

A small Java Swing project for reporting lost and found items, matching reports, and reviewing ownership claims.

## Run

Open a terminal in this folder and run:

```text
mkdir build
javac -d build *.java
java -cp build LostAndFoundPortal
```

The project uses only the Java standard library. Compiled `.class` files go in `build` instead of cluttering the source folder. The login screen shows the main demo admin and student accounts.

On first launch, the app creates demo data and saves it to `portal-data.ser` in the current folder. Later changes are saved there too. To reset the demo data, close the app and delete that file.

An optional banner image can be placed at `images/banner.jpg`.

## Main workflow

Students and other registered users can report lost or found items. Found items are collected at the Admin Office. An admin can match a lost report to a found item, review claims, and update reports. A student's own report is marked claimed only when that student successfully claims the matching found item.

## Java concepts demonstrated

- **Encapsulation and enums:** private model fields with getters/update methods, plus enums for roles, item types, and statuses.
- **Inheritance and polymorphism:** abstract `User` with student, faculty, staff, and admin subclasses.
- **Interface and custom exception:** `Validatable` and `PortalValidationException`.
- **Collections and file handling:** `PortalData` stores the records, and `PortalRepository` / `FilePortalRepository` load and save them using Java serialization.
- **Separation of responsibilities:** Swing screens are in `LostAndFoundPortal`; claim and matching rules are in `PortalService`.

The serialized file is intended for a local classroom prototype, not production use.
