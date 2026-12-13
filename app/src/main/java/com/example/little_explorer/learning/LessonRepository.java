package com.example.little_explorer.learning;

import java.util.ArrayList;
import java.util.List;

//Hold all lesson content and lets other screens look items up.
public class LessonRepository {

    private final List<LessonItem> items = new ArrayList<>();

    public LessonRepository(){
        addAlphabet();
        addNumbers();
        addAnimals();
        addColours();
        addShapes();
    }

    // Content

    private void addAlphabet(){
        String[] words = {
                "Apple", "Ball", "Cat", "Dog", "Egg", "Fish", "Goat", "Hat",
                "Ice cream", "Juice", "Kite", "Lion", "Moon", "Nest", "Orange", "Pig",
                "Queen", "Rabbit", "Sun", "Tree", "Umbrella", "Van", "Watch",
                "Xylophone", "Yo-yo", "Zebra"
        };

        for (char c = 'A'; c<= 'Z'; c++) {
            String word = words[c - 'A'];
            String id = "alphabet_" + Character.toLowerCase(c); // e.g "alphabet_a"
            String label = Character.toString(c);               // e.g "A"
            String sentences = c + " is for " + word + "!";     // e,g "A is for Apple"
            items.add(new LessonItem(id, LessonItem.ALPHABET, label, sentences));
        }
    }

    private void addNumbers(){
        String[] numberWords = {
                "One", "Two", "Three", "Four", "Five", "Six", "Seven", "Eight", "Nine", "Ten"
        };

        for (int i = 1; i <= 10; i++) {
            String id = "number_" + i;                                  // `number_1`
            String label = String.valueOf(i);                           // "1"
            String sentences = i + " - " + numberWords[i - 1] + "!";    // 1 - One
            items.add(new LessonItem(id, LessonItem.NUMBER, label, sentences));
        }
    }

    private void addAnimals(){
        items.add(new LessonItem("animal_cat", LessonItem.ANIMAL, "Cat", "This is a Cat! Meow!"));
        items.add(new LessonItem("animal_dog", LessonItem.ANIMAL, "Dog", "This is a Dog! Woof!"));
        items.add(new LessonItem("animal_cow", LessonItem.ANIMAL, "Cow", "This is a Cow! Moo!"));
        items.add(new LessonItem("animal_duck", LessonItem.ANIMAL, "Duck", "This is a Duck! Quack!"));
        items.add(new LessonItem("animal_elephant", LessonItem.ANIMAL, "Elephant", "This is an Elephant!"));
        items.add(new LessonItem("animal_lion", LessonItem.ANIMAL, "Lion", "This is a Lion! Roar!"));
        items.add(new LessonItem("animal_monkey", LessonItem.ANIMAL, "Monkey", "This is a Monkey!"));
        items.add(new LessonItem("animal_tiger", LessonItem.ANIMAL, "Tiger", "This is a Malayan Tiger!"));
        items.add(new LessonItem("animal_orangutan", LessonItem.ANIMAL, "Orangutan", "This is an Orangutan!"));
        items.add(new LessonItem("animal_turtle", LessonItem.ANIMAL, "Turtle", "This is a Turtle!"));
    }

    // Colour lessons
    private void addColours() {
        items.add(new LessonItem("colour_red", LessonItem.COLOUR,
                "Red", "This is the colour Red!"));
        items.add(new LessonItem("colour_blue", LessonItem.COLOUR,
                "Blue", "This is the colour Blue!"));
        items.add(new LessonItem("colour_yellow", LessonItem.COLOUR,
                "Yellow", "This is the colour Yellow!"));
        items.add(new LessonItem("colour_green", LessonItem.COLOUR,
                "Green", "This is the colour Green!"));
        items.add(new LessonItem("colour_orange", LessonItem.COLOUR,
                "Orange", "This is the colour Orange!"));
        items.add(new LessonItem("colour_purple", LessonItem.COLOUR,
                "Purple", "This is the colour Purple!"));
        items.add(new LessonItem("colour_pink", LessonItem.COLOUR,
                "Pink", "This is the colour Pink!"));
        items.add(new LessonItem("colour_black", LessonItem.COLOUR,
                "Black", "This is the colour Black!"));
        items.add(new LessonItem("colour_white", LessonItem.COLOUR,
                "White", "This is the colour White!"));
        items.add(new LessonItem("colour_brown", LessonItem.COLOUR,
                "Brown", "This is the colour Brown!"));
    }

    // Shape lessons
    private void addShapes() {
        items.add(new LessonItem("shape_circle", LessonItem.SHAPE,
                "Circle", "This is a Circle!"));
        items.add(new LessonItem("shape_square", LessonItem.SHAPE,
                "Square", "This is a Square!"));
        items.add(new LessonItem("shape_triangle", LessonItem.SHAPE,
                "Triangle", "This is a Triangle!"));
        items.add(new LessonItem("shape_rectangle", LessonItem.SHAPE,
                "Rectangle", "This is a Rectangle!"));
        items.add(new LessonItem("shape_star", LessonItem.SHAPE,
                "Star", "This is a Star!"));
        items.add(new LessonItem("shape_heart", LessonItem.SHAPE,
                "Heart", "This is a Heart!"));
    }

    // Return all lessons in a selected category
    public List<LessonItem> getByCategory(String category) {
        List<LessonItem> result = new ArrayList<>();
        for (LessonItem item : items) {
            if (item.getCategory().equals(category)) {
                result.add(item);
            }
        }
        return result;
    }

    /** Returns the item with this id, or null if it doesn't exist (used by the QR scanner). */
    public LessonItem getById(String id) {
        for (LessonItem item : items) {
            if (item.getId().equals(id)) {
                return item;
            }
        }
        return null;
    }
}
