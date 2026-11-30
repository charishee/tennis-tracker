# tennis-tracker

A Java command-line tool for logging tennis matches with optional notes and listing recorded results from local JSON storage.
## The Problem

As a tennis player, I play a lot of matches and shorter games, and there's no one-place stop to log my matches and track my goals. Because of this, I'm making a comprehensive way to track my tournament and outside matches since not all of them get logged to UTR, and it'd be helpful to have a system in place to do so. 
 
Step 1: Set up Git repo and development environment<br>
Step 2: Create the match data model<br>
Step 3: Add Jackson JSON file storage engine<br>
Step 4: Build a raw string score validator<br>
Step 5: Integrate Picocli base command structure<br>
Step 6: Implement the 'add match' command<br>
Step 7: Implement the 'list matches' command<br>
Step 8: Test the program

## How It Works

- `tennis-tracker` uses Picocli subcommands (`add` and `list`) to parse arguments, validate scores and dates at the CLI boundary, and persist match records as JSON via Jackson. Existing match files without a `notes` field still deserialize cleanly with empty notes (`""`) for backward compatibility.
  
<img width="1372" height="551" alt="Tools Final Project Flowchart drawio" src="https://github.com/user-attachments/assets/1ac73e6e-ed36-4e7f-ba27-e02398ba7c11" />


## Tech Stack

- **Language:** Java 17 (planned future web UI: HTML/CSS)
- **CLI & Testing:** Picocli, JUnit 5
- **Build & Storage:** Apache Maven, Jackson JSON (`data/matches.json`)

## Setup

### Prerequisites
- Java 17 (`java -version`)
- Apache Maven (`mvn -version`)

### Clone, Build, and Test

git clone [https://github.com/charishee/tennis-tracker.git](https://github.com/charishee/tennis-tracker.git)<br>
cd tennis-tracker<br>
mvn clean test<br>
mvn dependency:build-classpath "-Dmdep.outputFile=cp.txt" -q<br>

## Usage

# PowerShell
$cp = "target\classes;" + (Get-Content cp.txt -Raw).Trim()<br>
java -cp $cp com.tennistracker.cli.TennisTrackerApp add -o "Jordan Lee" -s "6-4, 7-5" -d "2026-11-27" -n "Strong second serve on ad side" (Can input data of choice)<br>
java -cp $cp com.tennistracker.cli.TennisTrackerApp list<br>

# Bash / macOS / Linux
CP="target/classes:$(cat cp.txt)"<br>
java -cp "$CP" com.tennistracker.cli.TennisTrackerApp add -o "Jordan Lee" -s "6-4, 7-5" -d "2026-11-27" -n "Strong second serve on ad side" (Can input data of choice)<br>
java -cp "$CP" com.tennistracker.cli.TennisTrackerApp list<br>

# Example Output
Saved match [a1b2c3d4] vs Jordan Lee (6-4, 7-5) on 2026-11-27 | Notes: Strong second serve on ad side<br>
2026-11-27 | vs Jordan Lee | 6-4, 7-5 [a1b2c3d4] | Notes: Strong second serve on ad side<br>

# Demo
https://youtu.be/dsPTvPU2HWY

## Roadmap

### MVP (Completed)
- [x] Set up Maven project structure and Picocli CLI entry point (`TennisTrackerApp`)
- [x] Implement `add` command to log matches with opponent (`-o`), score (`-s`), and date (`-d`)
- [x] Implement `list` command to display saved match history in the terminal
- [x] Persist match records locally using Jackson JSON serialization (`data/matches.json`)
- [x] Add input validation and date parsing utilities (`DateParser`)
- [x] Write JUnit test suite covering match logging, persistence, and edge cases

### Post-MVP & Polish (Completed)
- [x] Add optional match notes (`-n` / `--notes`) to `add` and `list` commands with null-safe handling
- [x] Add full setup/usage documentation in `README.md`

### Future Enhancements
- [ ] Add `stats` command to calculate win-loss record and head-to-head summaries
- [ ] Support filtering matches by opponent, surface, or date range
- [ ] Expand CLI data layer into a web dashboard interface

# Eisenhower Matrix
[Tools Final Project  - Eisenhower Matrix.pdf](https://github.com/user-attachments/files/34308938/Tools.Final.Project.-.Eisenhower.Matrix.pdf)


## Author

Charishee Modgil
https://github.com/charishee
