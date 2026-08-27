# Assignment 2 OS - Page Replacement Algorithms

This program simulates various page replacement algorithms for Operating Systems.

## Algorithms Implemented
1. FIFO (First In First Out)
2. Optimal Replacement
3. LRU Using time-of-use (Clock)
4. LRU Approximation Using a reference byte
5. LFU (Least Frequently Used)

## How to Run
1. Compile: `javac src/App.java`
2. Run: `java -cp src App`
3. Follow the prompts to enter reference string, choose algorithm, and number of frames.
4. Enter 9999 as reference string to exit.

## Input Format
- Reference string: comma-separated digits (0-9), up to 15 references
- Algorithm: choose 1-5
- Frames: 2-9

## Output
- Shows frame contents only on page faults
- For Clock: shows reference bits
- For Reference Byte: shows reference bytes and shifts every 3 pages
- Total page faults

Meanwhile, the compiled output files will be generated in the `bin` folder by default.

> If you want to customize the folder structure, open `.vscode/settings.json` and update the related settings there.

## Dependency Management

The `JAVA PROJECTS` view allows you to manage your dependencies. More details can be found [here](https://github.com/microsoft/vscode-java-dependency#manage-dependencies).
