# Othello
Othello is a personal project of my that's focus on developing machine learning concept.
I am still working on it so it isn't completed yet

## The making
Othello is developed in java with the knowledge I gained through my cs class and other personal project. 
I am using some helper function that's provided by the class for javafx in general, not related to othello itself. 

## Running the project

Run these commands from this directory with a JDK that includes JavaFX.

```sh
mkdir -p out
javac -d out *.java
java -cp out othellos.Othellos.App
```

The preview shows the starting board and the right-side menu. The player
options can be selected, and Quit closes the window. Apply Settings and
Reset are disabled while gameplay is absent.

There is three difficulty for the computer: level 1,2, and 3 which refer to the number of move that they will look ahead. 

## Playing in the browser

The `web/` folder is a version of the game that runs in a browser, written in
plain HTML, CSS and JavaScript. It has the same rules, menu, labels and
computer levels as the JavaFX version, and the computer players use the same
minimax search and board weights. Open `web/index.html` in a browser to play
it locally.

`vercel.json` tells Vercel to serve only the `web/` folder, so the Java source
is not part of the website.

## Reference 
Any online textbook or video about Othello MinMax should work.

## AI Disclosure 
I did not use AI
