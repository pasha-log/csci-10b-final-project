# Wiki Web Crawler

## Purpose of Project

This project implements a Wikipedia web crawler in Java to explore the "Getting to Philosophy" conjecture. Starting from a Wikipedia article, the program follows the first valid link in the article body, skipping invalid links such as links inside parentheses, non-article links, and previously visited pages. It can also run a default batch of starter links and display a comparative histogram showing how many page hops each one takes to reach Philosophy.

## Demo

![Crawler Demo](docs/wiki-web-crawler-demo.gif)

## Version / Date

Version 1.0  
May 2026

## How to Start This Project in BlueJ

1. Ensure you have Java installed.
2. Download the jsoup (version 1.22.2) library from [jsoup download page](https://jsoup.org/download).
3. Open this project folder in BlueJ.
4. Add the downloaded jsoup jar as an external library in BlueJ.
   - Use BlueJ's Tools => Libraries settings to include the jar file.
5. Compile all `.java` files in the project folder.
6. Close and reopen BlueJ.
7. Run the main class `WikiPhilosophy`.

## How to Start This Project Within VS Code

1. Clone or download this repository.
2. Download the jsoup jar from [jsoup download page](https://jsoup.org/download).
3. Create a `lib/` folder in the project root and place the jsoup jar inside it.
   ```bash
   mkdir -p lib
   ```
4. Create a `.vscode/settings.json` file in the project root if it does not already exist, and add:
   ```json
   {
     "java.project.referencedLibraries": ["lib/**/*.jar"]
   }
   ```
5. Reload Java projects in VS Code.
   - Open the Command Palette and run `Java: Reload Projects`
   - If needed, run `Java: Clean Java Language Server Workspace`
6. Compile the program from the project directory:
   ```bash
   javac -cp "lib/jsoup-1.22.2.jar:." WikiFetcher.java WikiNodeIterable.java WikiPhilosophy.java
   ```
7. Run the program:
   ```bash
   java -cp "lib/jsoup-1.22.2.jar:." WikiPhilosophy
   ```

## Authors

- Pasha Loguinov
- Allen B. Downey inspiration from Think Data Structures

## User Instructions

- Run the program through `WikiPhilosophy`.
- Choose whether to test the conjecture with the default set of Wikipedia starter links.
- If you choose the default tests, the program will display the number of page hops for each starter link and render a comparative histogram.
- If you choose not to run the default tests, enter a full Wikipedia article URL when prompted.
- The crawler follows the first valid article link on each page until it reaches Philosophy.
- After a run completes, you can choose to test another Wikipedia article or quit the program.

## Project Notes

- This project uses jsoup to fetch and parse Wikipedia HTML into a DOM tree.
- The crawler traverses paragraph nodes with a depth-first iterator to locate the first valid link in reading order.
- Requests are throttled to avoid sending too many requests to Wikipedia too quickly.
- ANSI terminal colors are used for output styling, so appearance may vary depending on the terminal or IDE console.
