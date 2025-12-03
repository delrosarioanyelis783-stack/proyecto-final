package com.sakila.controllers;

import com.sakila.data.ActorDAO;
import com.sakila.models.Actor;
import java.util.List;

public class ActorController {
    ActorDAO dao = new ActorDAO();

    public void listar() {
        List<Actor> list = dao.get();
        list.forEach(a -> System.out.println(a.actor_id + " - " + a.first_name + " " + a.last_name));
    }

    public void agregar(String f, String l) {
        dao.post(new Actor(0, f, l));
    }

    public void buscar(String txt) {
        dao.search(txt).forEach(a -> System.out.println(a.actor_id + " - " + a.first_name));
    }
}
