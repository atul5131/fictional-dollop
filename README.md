# Typing Speed Detector

A colorful desktop app, built with Java Swing, that measures your typing speed and accuracy and tracks your progress over time.

## Features
- Multiple local profiles (name, gender, age)
- Tests of 1, 2, 4, 5 or 10 minutes
- Random sentences in a new order
- Timer starts on your first keystroke and submits automatically
- Live WPM and accuracy
- Correct words highlighted green, wrong words red
- Daily average WPM to show whether you are improving
- Copy-paste disabled in the typing box

## Tech Stack
Java, Swing, AWT, Java file handling (no external libraries)

## How to Run
Requires JDK 17 or newer.

```bash
git clone https://github.com/<your-username>/typing-speed-detector.git
cd typing-speed-detector
javac -encoding UTF-8 TypingApp.java
java TypingApp
```

## How Scores Are Calculated
- **WPM** = (characters in correct words, including spaces / 5) / minutes
- **Accuracy** = correct words / attempted words x 100

## Data Storage
Profiles and results are saved on your computer in `typing_data.txt`.

## Future Improvements
- Progress chart
- Difficulty levels
- More sentences
- Database storage
