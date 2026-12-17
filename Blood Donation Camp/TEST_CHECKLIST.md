# Manual test checklist (with expected results)

Start the server first (`javac -encoding UTF-8 -d out src\*.java` then `java -cp out Main`) and open http://localhost:8080.

| # | Action | Expected result |
|---|--------|-----------------|
| 1 | Open the home page | Home page loads with counts: 4 donors, 3 available, 2 camps, 1 donation (sample data). Menu links are visible. |
| 2 | Open Register donor, fill name "Meera Rao", phone "9000000010", blood group "O+", availability "Available", submit | Green success message: "Donor registered: Donor: Meera Rao (Phone: 9000000010) [Blood group: O+, Available, Donations: 0]". |
| 3 | Open Donors page | The new donor "Meera Rao" appears in the table with the sample donors. |
| 4 | On Donors, select blood group "O+" and press Search | Table title changes to "Available donors with blood group O+". Only available O+ donors appear (Aarav Sharma and the new donor, not unavailable ones). |
| 5 | On Donors, select blood group "AB-" and press Search | Sara Khan appears (available AB- donor). |
| 6 | Register again with the same phone "9000000010" | Red error message: "A donor with phone 9000000010 is already registered." No duplicate row is added. |
| 7 | Register with name "A" (too short) | Red error: "Donor name must be at least 2 characters long." |
| 8 | Register with phone "abcd" | Red error: "Phone number must contain 7 to 15 digits only." |
| 9 | Register leaving blood group on "-- choose --" | Red error: "'null' is not a valid blood group." or "Please choose a blood group." (depends on browser; both are friendly errors). |
| 10 | Open Record donation, choose donor "Meera Rao" and camp "School Annual Camp", submit | Green message: "Donation recorded: #2 by Meera Rao at School Annual Camp on <today's date>." |
| 11 | Open Camps & donations page | The new donation appears in the Donation records table, and Meera Rao's donation count on the Donors page is now 1. |
| 12 | On Camps, add name "Winter Health Camp", location "Community Centre", date "2026-12-30", submit | Green message: "Camp added: Winter Health Camp at Community Centre on 2026-12-30." The camp appears in the Camp records table. |
| 13 | Add a camp with date "30-12-2026" | Red error: "Camp date must look like YYYY-MM-DD, for example 2026-12-25." |
| 14 | Add a camp with an empty name | Red error: "Camp name is required." |
| 15 | On Donors, click "Change availability" for Aarav Sharma | Green success message and the availability column switches to "Not available". Search for his blood group now excludes him. |
| 16 | Visit http://localhost:8080/missing | Message page appears: "Page not found. Use the menu to navigate." |
| 17 | Resize the browser window or open the site on a phone width | Navigation stacks vertically, tables scroll horizontally, forms fill the width (responsive layout). |
| 18 | Stop the server (Ctrl + C) and start it again | All added records are gone; only the original sample data is shown. This proves data is in memory only. |
