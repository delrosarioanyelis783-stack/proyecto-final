package com.sakila.ui;

import com.sakila.controllers.ActorController;
import java.util.Scanner;

public class App {
1
    public static void main(String[] args) {

        Scanner s = new Scanner(System.in);
        ActorController ac = new ActorController();

        int op;
        do {
            System.out.println("\n--- MENU ACTOR ---");
            System.out.println("1. Listar actores");
            System.out.println("2. Agregar actor");
            System.out.println("3. Buscar");
            System.out.println("0. Salir");
            op = s.nextInt(); s.nextLine();

            switch (op) {
                case 1 -> ac.listar();
                case 2 -> {
                    System.out.print("Nombre: "); String f = s.nextLine();
                    System.out.print("Apellido: "); String l = s.nextLine();
                    ac.agregar(f, l);
                }
                case 3 -> {
                    System.out.print("Buscar: "); String txt = s.nextLine();
                    ac.buscar(txt);
                }
            }

        } while (op != 0);
    }
}
