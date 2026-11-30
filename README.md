# WeatherPrep

A zero-dependency Java command-line weather advisor that fetches live forecast data and gives full-sentence clothing and gear recommendations based on temperature, snow codes, and precipitation probability.

## The Problem

Checking raw weather numbers—like temperature in Fahrenheit, wind speed, rain chance, or numeric weather codes—does not immediately tell you what to wear or pack before heading out. WeatherPrep solves this by turning live forecast data into clear, full-sentence clothing and gear recommendations right from the terminal, without requiring third-party libraries or a heavy setup.

## How It Works

WeatherPrep is organized into focused classes inside `src/weatherprep`:

- **`Config`**: Stores default coordinates (Purdue University) and validates optional `[latitude longitude]` CLI arguments.
- **`WeatherClient`**: Sends an HTTP `GET` request with a 10-second timeout to the Open-Meteo forecast API (using imperial units and automatic local timezone) and checks for an HTTP `200` response.
- **`WeatherParser`**: Extracts the `"current"` and `"daily"` JSON blocks using brace-depth scanning and pattern matching with zero external JSON libraries, reading today's index (`0`) for daily values.
- **`WeatherReport`**: Immutable Java `record` holding current temperature, daily high/low temperatures, wind speed, precipitation, max precipitation probability, and WMO weather code.
- **`GearAdvisor`**: Evaluates the lower of current or daily minimum temperature across temperature tiers (`< 10°F`, `<= 32°F`, `<= 50°F`, `<= 70°F`, `<= 90°F`, and `> 90°F`), checks snow WMO codes (`71–77`, `85–86`), and recommends an umbrella when precipitation probability is `30%` or higher.
- **`Geocoder`**: Resolves a city name into coordinates using the Open-Meteo Geocoding API when a single city argument is passed.
- **`Main`**: Coordinates the workflow, prints the forecast summary and recommended gear list, and handles errors with clean messages and non-zero exit codes.


## Tech Stack

- **Language**: Java (JDK 25)
- **Libraries**: Java Standard Library only (`java.net.http`, `java.net.URI`, `java.time.Duration`, `java.util.regex`, `java.util.ArrayList`, `java.util.List`) — no external dependencies
- **External Tools & APIs**: Open-Meteo Forecast API (`https://api.open-meteo.com/v1/forecast`), Open-Meteo Geocoding API (`https://geocoding-api.open-meteo.com/v1/search`), `javac` / `java` CLI, Git / GitHub
- **Data Storage**: None (stateless live API requests; no local database or file storage)

## Setup & Usage

### Prerequisites

- **JDK 25** (or compatible JDK) installed and available on your `PATH` (`java -version` and `javac -version`)
- **Git** and an active **internet connection** (to query the Open-Meteo APIs)

### Step-by-Step Instructions
1. **Clone the repository:**

    ```bash
    git clone [https://github.com/sadhaleshreya-web/weather-prep.git](https://github.com/sadhaleshreya-web/weather-prep.git)
    cd weather-prep
    ```

2. **Compile the source files into `out/`:**

    ```bash
    mkdir -p out
    javac -d out src/weatherprep/*.java
    ```

3. **Run with default coordinates (Purdue University):**

    ```bash
    java -cp out weatherprep.Main
    ```

4. **Run with a city name or custom latitude and longitude:**

    ```bash
    java -cp out weatherprep.Main "Chicago"
    java -cp out weatherprep.Main 38.6631 -90.5771
    ```

5. **Test invalid argument handling:**

    ```bash
    java -cp out weatherprep.Main 40.4240
    ```
## Roadmap

- [x] Initialize repository structure (`src/weatherprep/`) and configure `.gitignore` for `out/`
- [x] Implement `WeatherReport` record, `WeatherClient` HTTP client, and zero-dependency `WeatherParser`
- [x] Add optional `[latitude longitude]` CLI argument parsing and validation in `Config` and `Main`
- [x] Implement temperature tiers, snow WMO code rules, and `>= 30%` rain umbrella logic in `GearAdvisor`
- [x] Write `README.md`, embed architecture diagram, and prepare walkthrough link
- [x] Add city-name lookup / geocoding support so users can pass a city name alongside coordinate inputs
- [ ] Add saved favorite locations and unit tests covering edge-case temperatures, weather codes, and invalid inputs

## Demo

Watch the project walkthrough here: [WeatherPrep Video Walkthrough](https://drive.google.com/file/d/1r4XSqOk_R00exPkTkYHjgX7XVsVVGIcd/view?usp=sharing)
