# Personal Library Manager

**Name:** Jefferson Reynan Jayme  
**Section:** G7

A Java Swing desktop application for managing a personal collection of books and magazines. It supports searching, editing, borrowing and returning items, and saving or loading the library.

## Running the application

Open the project in IntelliJ IDEA with JDK 17 or newer, then run `com.library.Main`. The library window opens on the Swing event thread.

## Running the smoke tests

In IntelliJ IDEA, run `com.library.LibrarySmokeTest` from the `test` source folder. The checks cover input validation, search, borrow/return, type-safe updates, and persistence.

## Screenshot

![Personal Library Manager running](docs/screenshot.png)

## UML Class Diagram

![UML class diagram](docs/uml.png)

## Reflection

As a second-year IT student, building the Personal Library Manager helped me connect object-oriented programming concepts with a practical desktop application. The most challenging part was coordinating the Swing interface with the library data: after searching, sorting, or editing a row, I needed to make sure the selected table row still referred to the correct book or magazine. Using each item’s ID helped me keep those operations reliable.

I used **abstraction** in the `LibraryItem` class, which defines shared fields and requires subclasses to provide item details. **Inheritance** appears in `Book` and `Magazine`, which extend that class with their own information. **Encapsulation** keeps the data private and uses constructors and setters to validate values, such as requiring a non-empty title and a valid year. **Polymorphism** lets the interface display details through a `LibraryItem` reference without needing to know which subclass it holds. The `Borrowable` interface defines borrowing behavior, while the `Library` service manages the collection separately from the GUI.

I also learned that user input needs careful handling. Empty fields, invalid years, and missing selections should produce clear messages instead of crashing the program. Implementing search, borrow and return actions, and file saving and loading gave me practice tracing data through multiple parts of an application.

Overall, this project improved my confidence with Java, Swing event handling, and separating responsibilities between model, service, and user-interface classes. I learned that a meticulous approach to validation and testing makes an application easier to use and maintain. If I continue developing it, I would add more automated tests and improve how users manage different item types.
