<img src="screenshots/icon.webp" width="96" alt="App icon" />

# MAP-ME

An Android app for keeping maps of the places you love, written in Kotlin with the Google Maps SDK.

[Watch the demo](https://youtu.be/NjA_heloCZ4) (recorded before the redesign)

## Screenshots

<p>
  <img src="screenshots/1.webp" width="200" alt="List of maps with previews" />
  <img src="screenshots/2.webp" width="200" alt="A map with three places" />
  <img src="screenshots/3.webp" width="200" alt="Adding a place" />
  <img src="screenshots/4.webp" width="200" alt="Hybrid map" />
</p>

## Features

- Create as many maps as you like, each with its own places
- Long press the map to add a place with a title and description
- A preview of every map in the list
- Normal, hybrid, satellite and terrain views
- Tap a place's label to remove it while you are making a map
- Long press a map in the list to delete it
- Maps are stored on your phone
- Light and dark mode

## Built with

- Kotlin and Material Components
- Google Maps SDK, with lite mode for the previews
- Google Play services for location
- [Animatoo](https://github.com/AtifSayings/Animatoo) for screen transitions

## Run it

1. Clone the repo and open it in Android Studio.
2. Get a [Google Maps API key](https://developers.google.com/maps/documentation/android-sdk/get-api-key) and add it to `local.properties`:

   ```properties
   MAPS_API_KEY=your_key
   ```

3. Run it on a phone or emulator with Android 6.0 or newer and Google Play services.

## License

    Copyright [2022] [SAGNIK DAS]

    Licensed under the Apache License, Version 2.0 (the "License");
    you may not use this file except in compliance with the License.
    You may obtain a copy of the License at

        http://www.apache.org/licenses/LICENSE-2.0

    Unless required by applicable law or agreed to in writing, software
    distributed under the License is distributed on an "AS IS" BASIS,
    WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
    See the License for the specific language governing permissions and
    limitations under the License.
