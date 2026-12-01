# Fitness Tracker App

A desktop fitness tracker made with Java Swing for our midterm project. You can log workouts and meals, set daily and weekly goals, and check your progress over time.

## Features

- Login and register
- Main dashboard with a sidebar
- Workouts: add and delete workouts (name, duration, calories burned)
- Meals: add meals (name, calories, nutritional info), search, and sort
- Goals: daily calorie intake, daily calorie burn, weekly workout minutes
- Progress report: pick a time range (1 week, 1 month, 3 months, 1 year) to see total workouts, total calories, weekly average, and workout history
- Settings: change name, username, and password, or log out

## Data Structures and Algorithms

- Workouts and meals are stored in arrays
- Meals can be sorted by calories, name, or nutritional info (selection sort)
- Meals can be searched by name using binary search
- Workouts can be searched by ID using binary search

## Built With

- Java (JDK 24) and Swing (null layout)
- Maven and NetBeans
- MySQL through WampServer
- mysql-connector-j 9.7.0 (the only external library)

## Project Structure

Package: `com.mycompany.fitnesstrackerapp`

| Package | Contents |
| --- | --- |
| `db` | DatabaseConnection |
| `model` | Workout, Meal, User |
| `auth` | AuthService |
| `profile` | UserProfile (profile and goals) |
| `workout` | WorkoutManager |
| `meal` | MealManager |
| `report` | ReportGenerator (builds the progress summary) |
| `ui` | All screens |

## How to Run

1. Install WampServer and start all services.
2. Open phpMyAdmin and import `fitness_tracker.sql` (it's in the `FITNESSTRACKERAPP` folder).
3. Open the `FITNESSTRACKERAPP` folder in NetBeans (JDK 24 or higher).
4. Clean and Build, then run `FITNESSTRACKERAPP.java`.

The app connects to MySQL on `localhost:3306` as `root` with no password. Database name: `fitness_tracker`.

The database only has the admin user at the start. Everything else (workouts, meals, goals, other users) is added through the app.

## Group Members

| Member | Part |
| --- | --- |
| Noel Dickenson | GUI and Main Dashboard |
| Alexa Olaes | Workout Management |
| Sharmaine Legasto | Meals and Nutrition |
| King Aruta | User Profile and Fitness Goals |
| Marvs Marfil | Reports, Integration, Database |
