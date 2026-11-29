# Campus Lost & Found Portal

A small Java Swing project for reporting lost and found items, matching reports, and reviewing ownership claims.

## Run

Open a terminal in this folder and run:

```text
mkdir build
javac -d build *.java
java -cp build lostfound
```

The project uses only the Java standard library. Compiled `.class` files go in `build` instead of cluttering the source folder. The login screen shows the main demo admin and student accounts.

On first launch, the app creates demo data and saves it to `portal-data.ser` in the current folder. Later changes are saved there too. To reset the demo data, close the app and delete that file.

An optional banner image can be placed at `images/banner.jpg`.

## Main workflow

Students and other registered users can report lost or found items. Found items are collected at the Admin Office. Users can claim found items directly or select a Matched lost report in My Reports to view its paired found report and submit proof. An admin can review claims and update reports; approving a claim marks the linked lost report as claimed and shows the Admin Office collection note.

## Java concepts demonstrated

- **Encapsulation and enums:** private model fields with getters/update methods, plus enums for roles, item types, and statuses.
- **Inheritance and polymorphism:** abstract `User` with student, faculty, staff, and admin subclasses.
- **Interface and custom exception:** `Validatable` and `PortalValidationException`.
- **Collections and file handling:** `PortalData` stores the records, and `PortalRepository` / `FilePortalRepository` load and save them using Java serialization.
- **Separation of responsibilities:** Swing screens are in `lostfound`; claim and matching rules are in `PortalService`.

The serialized file is intended for a local classroom prototype, not production use.
