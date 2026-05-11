# Citation Network Analyzer

A Java application that analyzes academic citation networks from JSON datasets. Builds a directed graph using an adjacency matrix and calculates bibliometric impact metrics including H-Index, H-Core, and H-Median. Results are visualized through an interactive Java Swing GUI.

## Features

- Custom JSON parser (no external libraries)
- Directed graph modeled with adjacency matrix
- Detects incoming citations and outgoing references for any article
- Calculates H-Index, H-Core, and H-Median metrics
- Interactive graph visualization with hover-to-inspect nodes

## How It Works

1. Reads `data.json` and parses it into `Article` objects
2. Builds an NxN adjacency matrix representing citation relationships
3. User enters an article ID to analyze
4. System finds all articles citing it (incoming) and all references it makes (outgoing)
5. Sorts citing articles by global citation count and computes H-Index
6. Opens a Swing window visualizing the citation graph

## Metrics

- **H-Index** — Largest h where h articles have at least h citations
- **H-Core** — The set of articles forming the H-Index
- **H-Median** — Median citation count within the H-Core

## Technologies

- Java
- Java Swing
- Maven

## Files

- `src/` — Full source code
- `data.json` — Academic article dataset
- `report.pdf` — Detailed project report with pseudocode and results
- `pom.xml` — Maven build configuration

## Usage

```bash
mvn compile
mvn exec:java
```