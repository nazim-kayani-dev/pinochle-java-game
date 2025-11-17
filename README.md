# Pinochle Card Game (SWEN30006 Project)

This project is a fully-featured Pinochle card game written in Java, based on a university group project. It was designed to enhance a base game with advanced AI, new game modes, and a scalable, maintainable codebase using GRASP principles and GoF Design Patterns.


## Key Features

The game includes several advanced features that go beyond a simple implementation:

* **Smart AI Bidding:** The computer player uses a rule-based system to evaluate its hand and make intelligent bids, rather than bidding randomly.
* **Smart Trick-Taking:** A "Smart Mode" for the computer AI that tracks played cards and uses a Strategy Pattern to determine the optimal card to play during a trick.
* **Advanced Meld System:** The game supports eight additional types of melds. This logic is built using a **Strategy Pattern**, making the system modular and easy to extend with new meld rules.
* **Cut-Throat Mode:** An optional game mode that alters the dealing and card-play rules for a more challenging experience.

## Tech Stack

* **Core Language:** Java
* **Build System:** Gradle
* **Game Library:** [JGameGrid](http://www.aplu.ch/jgamegrid/) (a 2D game engine for Java)
* **Testing:** JUnit

## How to Run

This is a Gradle project.

1.  Clone the repository:
    ```bash
    git clone [https://github.com/YOUR-USERNAME/pinochle-java-game.git](https://github.com/YOUR-USERNAME/pinochle-java-game.git)
    cd pinochle-java-game
    ```
2.  Run the application using the Gradle wrapper:
    ```bash
    ./gradlew run
    ```
    (On Windows, you may need to use `gradlew.bat run`)

The main class for the application is `Driver`.

## Project Acknowledgments

This was a group project for SWEN30006. I'd like to acknowledge the contributions of my collaborators:

* **Eugene Yap**
* **Nazim Aminuddin**
* **Trieu Khai Luu**
