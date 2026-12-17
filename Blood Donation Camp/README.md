# Blood Donation Camp Management System

A simple, responsive website built for a school Java project. It uses **Core Java and OOP only**:

- Plain Java classes (no Spring Boot, no Servlets/JSP, no external frameworks).
- Java's built-in web server: `com.sun.net.httpserver.HttpServer`.
- No database. All records are kept **in memory for the current server run** and are **reset when the server stops**.
- All data is **fake sample data**. No real donor information is collected or stored.
- HTML templates, CSS and Java code live in separate files, and everything uses UTF-8.

---

## 1. Project structure

```
Blood Donation Camp/
├── src/                     Java source files (default package)
│   ├── Main.java             program entry point
│   ├── Person.java           abstract parent class (encapsulation)
│   ├── Donor.java            extends Person, overrides methods
│   ├── Donation.java         one blood donation record
│   ├── Camp.java             one camp record
│   ├── DataManager.java      in-memory ArrayList store + validation
│   ├── WebServer.java        built-in HttpServer routing and pages
│   ├── HttpUtils.java        form parsing, URL decoding, HTML encoding
│   ├── TemplateEngine.java   loads HTML templates and fills placeholders
│   ├── BloodGroup.java       enum of allowed blood groups
│   ├── AvailabilityStatus.java enum of allowed availability values
│   └── ValidationException.java custom exception for form errors
├── web/
│   ├── pages/                HTML template files (UTF-8)
│   │   ├── index.html        home page with counts
│   │   ├── register.html     donor registration form
│   │   ├── donors.html       donor list + blood group search
│   │   ├── donate.html       record-a-donation form
│   │   ├── camps.html        add camp form + camp/donation tables
│   │   └── message.html      generic message page (404, errors)
│   └── css/
│       └── style.css         one stylesheet for every page
├── README.md                 this file
└── TEST_CHECKLIST.md         manual test checklist with expected results
```

## 2. Class relationship outline (text diagram)

```
                 Person (abstract)
                 - private name, phone
                 - getters/setters
                 - abstract getRole()
                 - getSummary()
                        ^
                        | extends (inheritance)
                        |
                      Donor
                      - private BloodGroup bloodGroup
                      - private AvailabilityStatus availability
                      - private int donationCount
                      - overrides getRole(), getSummary()

enums:  BloodGroup (A+, A-, B+, B-, AB+, AB-, O+, O-)
        AvailabilityStatus (AVAILABLE, UNAVAILABLE)

records: Donation (donor name, phone, blood group, camp name, date)
         Camp     (id, name, location, date)

DataManager
  - ArrayList<Donor> donors
  - ArrayList<Donation> donations
  - ArrayList<Camp> camps
  - registerDonor(), searchAvailableDonors(), recordDonation(),
    addCamp(), toggleAvailability()   (all validate input and throw
    ValidationException for bad values)

WebServer
  - uses DataManager and TemplateEngine
  - serves HTML pages from web/pages/ and style.css from web/css/
  - HttpUtils parses forms and escapes all user text before display

Main -> creates DataManager, loads sample data, starts WebServer
```

## 3. Requirements

- Java Development Kit (JDK) 11 or newer (tested style: JDK 17). Check with:

```
java -version
javac -version
```

## 4. How to compile and run (VS Code terminal)

Open the terminal in VS Code (Terminal > New Terminal). PowerShell commands:

1. Move to the project folder (adjust if your path differs):

```
cd "c:\Users\preet\OneDrive\Desktop\Blood Donation Camp"
```

2. Compile every Java file with UTF-8 encoding into a folder named `out`:

```
javac -encoding UTF-8 -d out src\*.java
```

3. Run the server (stay in the project folder so the `web` folder is found):

```
java -cp out Main
```

4. Open http://localhost:8080 in your browser.

5. To stop the server, press **Ctrl + C** in the terminal. All data resets to the sample data on the next start.

## 5. Features (all working in the browser)

1. **Register a donor** with name, phone number, blood group and availability.
2. **Store and display donor records** for the current server run.
3. **Search available donors by blood group** on the Donors page.
4. **Record a donation** for a registered donor at an existing camp.
5. **Add donation camps** and view camp records and donation records.
6. Bonus: **change a donor's availability** with one click on the Donors page.
7. Every action shows a **green success or red error message**.

## 6. Notes for the teacher / demo script

See `TEST_CHECKLIST.md` for a step-by-step manual test with expected results.

Reminders:

- Data is in memory only and resets when the server stops (say this out loud in the demo).
- All donors and camps are fake sample data created in `DataManager.loadSampleData()`.
- User-provided text is HTML-escaped with `HttpUtils.htmlEncode()` before display.
- Blood groups and availability values come from enums, so invalid text values are rejected with a friendly error.
