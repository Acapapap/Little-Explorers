package com.example.little_explorer.learning;

public class LessonItem {

    // Category names stored once as constants, so a typo can't break the app.
    public static final String ALPHABET = "alphabet";
    public static final String NUMBER = "number";
    public static final String ANIMAL = "animal";
    public static final String COLOUR = "colour";
    public static final String SHAPE = "shape";


    private final String id;        // unique key, e.g. "animal_elephant" (also used for QR + audio file name)
    private final String category;  // ALPHABET, NUMBER or ANIMAL
    private final String label;     // what is shown big on screen, e.g. "A", "3", "Elephant"
    private final String word;      // the sentence, e.g. "A is for Apple!"

    public LessonItem(String id, String category, String label, String word) {
        this.id = id;
        this.category = category;
        this.label = label;
        this.word = word;
    }

    public String getId() {
        return id;
    }

    public String getCategory() {
        return category;
    }

    public String getLabel() {
        return label;

    }

    public String getWord() {
        return word;
    }
}
