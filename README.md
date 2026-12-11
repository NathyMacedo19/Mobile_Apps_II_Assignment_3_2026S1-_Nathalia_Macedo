# Customers Database & Sensors

Mobile Apps II, Assignment 3 (2026 S1)
Nathalia Macedo, student 77742, Dorset College Dublin

An Android app in Kotlin and Jetpack Compose that stores customers in **Room** and **Firebase Realtime Database**, validates the customer balance, calculates the total balance and reads real-time values from the device's light sensor.

## Features

### Section 1: Databases & JUnit

| Requirement | How it is met |
| --- | --- |
| Set up the database and populate the four customers | `Customers` table in Room and `customers` node in Firebase. The four records are inserted automatically when the database is empty, and a button resets them |
| Data entry page | **Add Customer** tab with name, location and balance fields |
| Balance must be positive and numeric | `CustomerValidator` rejects zero, negative values, text, `NaN` and `Infinity`, and shows the error under the field |
| Total balance on a button | **Total Balance** tab, "Calculate Total Balance" button, using `CustomerCalculator` |
| JUnit test for the validation | `CustomerValidatorTest` |

Starting data:

| ID | Name | Location | Balance |
| --- | --- | --- | --- |
| 1 | ABC | Dublin | 100.00 |
| 2 | XYZ | Dublin | 200.00 |
| 3 | DEF | Cork | 50.00 |
| 4 | HIJ | Limerick | 500.00 |

The total for these four customers is **850.00**.

A selector at the top of the screen switches the whole app between Room (stored on the device) and Firebase (stored in the cloud). Each database keeps its own data.

### Section 2: APIs & Sensors

| Requirement | How it is met |
| --- | --- |
| Read real-time values from a sensor | **Sensor** tab shows the light sensor value in lux, updated live. If the device has no light sensor, the app uses the accelerometer |
| Button that captures the value into a collection and shows the average | "Capture value" adds the current reading to a list; the average of all captured values is shown below it. "Clear" empties the list |

## Screenshots

| Customers | Add Customer (validation error) | Total Balance | Sensor |
| --- | --- | --- | --- |
| <img src="Screenshots/customers.png" width="200"> | <img src="Screenshots/addcustomerswith%20erro.png" width="200"> | <img src="Screenshots/totalbalance.png" width="200"> | <img src="Screenshots/sensor.png" width="200"> |

Customers saved in Firebase Realtime Database:

<img src="Screenshots/firebaseconsole.png" width="700">

## Tech stack

- Kotlin, Jetpack Compose, Material 3
- MVVM: `CustomerViewModel`, `SensorViewModel`, `CustomerRepository`
- Room 2.7.2 with KSP
- Firebase Realtime Database (region europe-west1)
- Android `SensorManager`
- JUnit 4
- Android Gradle Plugin 9.4.1, Kotlin 2.2.10, minimum SDK 28

## Project structure

```
app/src/main/java/com/example/customersdatabasejunit/
├── MainActivity.kt
├── model/Customer.kt
├── data/
│   ├── room/          CustomerEntity, CustomerDao, CustomerDatabase
│   └── firebase/      FirebaseCustomerRepository
├── repository/        CustomerRepository (switches between Room and Firebase)
├── validation/        CustomerValidator
├── calculator/        CustomerCalculator, AverageCalculator
├── sensor/            SensorReader
└── ui/                CustomerScreen, CustomerViewModel, SensorViewModel, theme

app/src/test/java/com/example/customersdatabasejunit/
├── CustomerValidatorTest.kt
├── CustomerCalculatorTest.kt
├── AverageCalculatorTest.kt
└── RoomDatabaseTest.kt
```

## How to run

1. Clone the repository and open it in Android Studio.
2. Wait for the Gradle sync to finish.
3. Run the `app` configuration on an emulator or a device with internet access.

`app/google-services.json` is included, so Firebase works without extra set-up.

### Testing the light sensor on the emulator

Open the emulator's **Extended controls** (the "..." button), go to **Virtual sensors > Additional sensors** and move the **Light** slider. The value on the Sensor tab changes straight away. Capture a few values and check the average.

## Tests

Right-click the `app/src/test` folder and choose **Run 'Tests in ...'**, or run:

```
./gradlew testDebugUnitTest
```

All 15 unit tests pass (including the default `ExampleUnitTest`). The exported report is in `Test Results - CustomersDatabaseJUnit.html` at the root of the repository.

<img src="Screenshots/tests.png" width="700">

| Test class | What it checks |
| --- | --- |
| `CustomerValidatorTest` | Positive numbers pass; zero, negative values, text, `NaN` and `Infinity` fail with the right message |
| `CustomerCalculatorTest` | Total is 850.00 for the four starting customers, 0 for an empty list, and updates when a customer is added |
| `AverageCalculatorTest` | Average of several values, of one value, and of an empty list |
| `RoomDatabaseTest` | `CustomerEntity` converts to and from `Customer` correctly |

## Presentation

The slides for the 5-minute presentation are in `Customers Database Presentation.pptx`. Speaker notes are included on each slide.

## Use of AI

I used Claude (Anthropic) as an AI assistant for debugging the build configuration, connecting the app to Firebase, parts of the code (layout, Sensor tab, average calculation and its tests) and this README. I set the requirements, configured Firebase, ran all builds and tests, and checked the results. The full AI use statement is submitted with the assignment.
