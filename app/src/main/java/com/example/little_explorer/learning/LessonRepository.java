package com.example.little_explorer.learning;

import java.util.ArrayList;
import java.util.List;

//Hold all lesson content and lets other screens look items up.
public class LessonRepository {

    private final List<LessonItem> items = new ArrayList<>();

    public LessonRepository(){
        addAlphabet();
        addNumbers();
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
