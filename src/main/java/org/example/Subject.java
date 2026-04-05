package org.example;

public class Subject {
    private String name;
    private String code;
    private int difficulty;

    public Subject(String name, String code, int difficulty) {
        this.name = name;
        this.code = code;
        this.difficulty = difficulty;
    }

    public String getName() {
        return name;
    }

    public String getCode() {
        return code;
    }

    public int getDifficulty() {
        return difficulty;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public void setDifficulty(int difficulty) {
        this.difficulty = difficulty;
    }

    @Override
    public String toString() {
        return name + " (" + code + ") - Difficulty: " + difficulty;
    }
}