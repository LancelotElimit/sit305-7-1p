# Lost and Found App

## Assignment
SIT305 Pass Task 7.1 - Lost and Found App

## Description
This Android Studio project is a simple Lost and Found app built with Java, XML layouts, and SQLite. Users can create a lost or found advert, attach an image, save the advert locally, browse all adverts, filter by category, view full details, and remove a post when the owner has been found.

## Features
- Main screen with navigation to create adverts and view all items
- Create Advert screen with:
  - Lost or Found post type
  - Item name
  - Phone number
  - Description
  - Category spinner
  - Automatic date and time stamp
  - Location
  - Required image selection with preview
- Local SQLite database using `SQLiteOpenHelper`
- Item list screen showing:
  - Item name
  - Lost/Found type
  - Category
  - Date/time stamp
  - Location
  - Small image preview
- Category filter with an `All` option
- Detail screen with full item information
- Remove button to delete an advert from SQLite

## Technologies Used
- Android Studio
- Java
- XML layouts
- SQLite
- RecyclerView
- Android Storage Access Framework image picker (`OpenDocument`)

## Project Structure
- `app/src/main/java/com/sit305/myapplication/MainActivity.java`
- `app/src/main/java/com/sit305/myapplication/CreateAdvertActivity.java`
- `app/src/main/java/com/sit305/myapplication/ItemListActivity.java`
- `app/src/main/java/com/sit305/myapplication/ItemDetailActivity.java`
- `app/src/main/java/com/sit305/myapplication/DatabaseHelper.java`
- `app/src/main/java/com/sit305/myapplication/LostFoundItem.java`
- `app/src/main/java/com/sit305/myapplication/ItemAdapter.java`

## Database Design
The app stores data in a local SQLite database called `lost_found.db`.

Table: `items`
- `id INTEGER PRIMARY KEY AUTOINCREMENT`
- `type TEXT`
- `name TEXT`
- `phone TEXT`
- `description TEXT`
- `category TEXT`
- `datetime TEXT`
- `location TEXT`
- `imageUri TEXT`

Database methods included:
- `insertItem(...)`
- `getAllItems()`
- `getItemsByCategory(category)`
- `getItemById(id)`
- `deleteItem(id)`

## How to Run the Project
1. Open the project in Android Studio.
2. Let Gradle sync the dependencies.
3. Run the app on an Android emulator or a connected device.
4. Start from the main screen and test the full workflow.

## Important Setup Notes
- The app uses the Android system file picker to choose an image.
- Because it uses `OpenDocument`, extra storage permission is not required in the manifest for normal image selection.
- The selected image URI is stored in SQLite and displayed again in the list and detail screens.

## Main App Workflow
1. Open the app.
2. Tap `Create a New Advert`.
3. Choose `Lost` or `Found`.
4. Enter the item details.
5. Select an image and confirm the preview appears.
6. Tap `Save Advert`.
7. Open `Show All Lost and Found Items`.
8. View all saved items.
9. Filter the list by category using the spinner.
10. Tap an item to open the detail screen.
11. Tap `Remove` to delete the advert after the owner is found.

## Screens to Demonstrate in the Video
- Main screen
- Create Advert screen
- Image selection and preview
- Automatic date/time stamp in saved records
- Item list screen
- Category filter
- Item detail screen
- Remove item function
- Java code structure
- `DatabaseHelper.java` and SQLite methods

## Notes for Demonstration
- `DatabaseHelper.java` is a good file to explain the database table and CRUD methods.
- `CreateAdvertActivity.java` shows validation, image picking, and automatic timestamp creation.
- `ItemListActivity.java` shows how items are loaded from SQLite and filtered by category.
- `ItemDetailActivity.java` shows how one item is displayed and deleted.

## Task 9.1P Update - Lost and Found Map Mobile App

### New Features Added
- Google Places Autocomplete opens when the location field is tapped
- `GET CURRENT LOCATION` fills the location using `FusedLocationProviderClient`
- Each advert now stores `latitude` and `longitude` in SQLite
- The home page now includes a `SHOW ON MAP` button
- A new Google Maps screen displays saved adverts as markers
- Radius-based search shows only adverts near the user's current location

### Files Updated for Task 9.1P
- `app/src/main/AndroidManifest.xml`
- `app/build.gradle.kts`
- `app/src/main/java/com/sit305/myapplication/DatabaseHelper.java`
- `app/src/main/java/com/sit305/myapplication/CreateAdvertActivity.java`
- `app/src/main/java/com/sit305/myapplication/MainActivity.java`
- `app/src/main/java/com/sit305/myapplication/LostFoundItem.java`
- `app/src/main/java/com/sit305/myapplication/MapActivity.java`
- `app/src/main/res/layout/activity_create_advert.xml`
- `app/src/main/res/layout/activity_main.xml`
- `app/src/main/res/layout/activity_map.xml`
- `app/src/main/res/values/strings.xml`

### Google Maps API Key Setup
Replace `YOUR_GOOGLE_MAPS_API_KEY_HERE` in both places below with your own Google Maps Platform API key:

- `app/src/main/AndroidManifest.xml`
- `app/src/main/java/com/sit305/myapplication/CreateAdvertActivity.java`
