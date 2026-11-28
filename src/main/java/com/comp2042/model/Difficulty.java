package com.comp2042.model;

/** game difficulty levels, each with its own speed and border rule */
public enum Difficulty {
    EASY("Easy", 8.5, true, "You can wrap around walls. Normal Speed."),
    NORMAL("Normal", 8.5, false, "You cannot wrap around walls. Normal Speed."),
    HARD("Hard", 13, false, "You cannot wrap around walls. Fast");

    private final String name;
    private final double speed;
    private final boolean noBorder;
    private final String description;

    Difficulty(String name, double speed, boolean noBorder, String description){
        this.name = name;
        this.speed = speed;
        this.noBorder = noBorder;
        this.description = description;
    }

    /** @return moves per secomd */
    public double getSpeed() {
        return speed;
    }

    /** @return true if snake can wrap around edges instead of dying */
    public boolean isNoBorder() {
        return noBorder;
    }

    public String getDescription() {
        return description;
    }

    public String getName(){return name;}

    @Override
    public String toString(){
        return getName();
    }
}
