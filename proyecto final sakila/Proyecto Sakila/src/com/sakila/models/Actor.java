package com.sakila.models;

public class Actor {
    public int actor_id;
    public String first_name;
    public String last_name;

    public Actor() {}

    public Actor(int id, String f, String l) {
        this.actor_id = id;
        this.first_name = f;
        this.last_name = l;
    }
}
