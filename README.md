# CODCalc

Small-seller delivery & COD fee estimator (ICT602 Individual Assignment, Finance and Commerce).

## Student
- Name: Adam Harith Danish bin Zainal Izuddin
- Student ID: 2025417728
- Group: T5CS2703B2
- Programme code: CS270

## Problem
Home-based sellers handling Cash-on-Delivery orders often guess delivery fees, so they undercharge or overcharge. CODCalc gives a fair, consistent fee in seconds.

## Features
- Inputs: distance (km), order subtotal (RM), vehicle (Motorcycle / Car), peak hour and heavy rain options
- Calculates delivery fee, grand total, delivery zone and a seller recommendation
- Free delivery when subtotal is RM50 or more and distance is 10 km or less
- Saves the latest quote with SharedPreferences
- Shares a customer-ready quote through the Android share sheet
- Saved Quote screen and About screen

## Fee rules
| Vehicle | First 3 km | Each extra km |
| --- | --- | --- |
| Motorcycle | RM3.00 | RM0.80 |
| Car | RM5.00 | RM1.20 |

Peak hour adds RM2.00 and heavy rain adds RM2.00. Zones: Nearby (up to 5 km), Standard (up to 15 km), Extended (up to 30 km).

## Tests
Unit tests are in `FeeCalculatorTest` and cover the normal, boundary and invalid cases.

## Screenshots
![Calculator](screenshots/calculator.jpg)
![Result](screenshots/result.jpg)
![Error](screenshots/error.jpg)
![Saved quote](screenshots/saved-quote.jpg)
![About](screenshots/about.jpg)
![Tests passed](screenshots/tests-passed.png)

## Tech
Kotlin, XML layouts, Android Studio.