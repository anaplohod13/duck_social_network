package com.ubb.ui;

import com.ubb.domain.*;
import com.ubb.service.*;

import java.time.LocalDate;
import java.util.Scanner;
import java.util.Set;

public class Console {
    private final UserService userSrv;
    private final FriendshipService friendSrv;
    private final CommunityService commSrv;
    private final CardService cardSrv;
    private final EventService eventSrv;

    public Console(UserService userSrv, FriendshipService friendSrv, CommunityService commSrv, CardService cardSrv,EventService eventSrv) {
        this.userSrv = userSrv;
        this.friendSrv = friendSrv;
        this.commSrv = commSrv;
        this.cardSrv= cardSrv;
        this.eventSrv = eventSrv;
    }

    public void run() {
        Scanner sc = new Scanner(System.in);
        while (true) {
            printMenu();
            System.out.print("> ");
            String cmd = sc.nextLine().trim();

            try {
                switch (cmd) {
                    case "1" -> addPerson(sc);
                    case "2" -> addDuck(sc);
                    case "3" -> removeUser(sc);
                    case "4" -> addFriendship(sc);
                    case "5" -> removeFriendship(sc);
                    case "6" -> listUsers();
                    case "7" -> listFriendships();
                    case "8" -> System.out.println("Comunitati: " + commSrv.numberOfCommunities());
                    case "9" -> showMostSociable();
                    case "10" -> addRaceEvent(sc);
                    case "11" -> subscribeUserToEvent(sc);
                    case "12" -> startEvent(sc);
                    case "13" -> listEvents();
                    case "A" -> addCard(sc);
                    case "B" -> listCards();
                    case "C" -> addDuckToCard(sc);
                    case "D" -> showCardAverage(sc);
                    case "0" -> { return; }
                    default -> System.out.println("Comanda invalida");
                }
            } catch (RuntimeException ex) {
                System.out.println("Eroare: " + ex.getMessage());
            }
        }
    }

    private void printMenu() {
        System.out.println("""
            ================== Meniu ==================
            1) Adauga PERSON
            2) Adauga DUCK
            3) Sterge USER
            4) Adauga FRIENDSHIP
            5) Sterge FRIENDSHIP
            6) Lista USERS
            7) Lista FRIENDSHIPS
            8) Numar de comunitati
            9) Cea mai sociabila comunitate
            10) Add RACE EVENT
            11) Subscribe USER to EVENT
            12) Start EVENT
            13) List EVENTS
            A) Adauga card
            B) Lista carduri
            C) Adauga rata la card
            D) Card average performance
            0) Exit
            ==========================================""");
    }

    //Useri
    private void addPerson(Scanner sc) {
        System.out.println("=== Adauga persoana ===");

        Long id = readLong(sc, "ID: ");
        String username = readString(sc, "Username: ");
        String email = readString(sc, "Email: ");
        String password = readString(sc, "Password: ");
        String nume = readString(sc, "Nume: ");
        String prenume = readString(sc, "Prenume: ");
        String ocupatie = readString(sc, "Ocupatie: ");
        int emp = readInt(sc, "Nivel empatie (0..10): ");
        LocalDate dn = readDate(sc, "Data nasterii (YYYY-MM-DD sau gol): ");

        User p = new Person(id, username, email, password, nume, prenume, ocupatie, emp, dn);
        userSrv.addUser(p);
        System.out.println("Persoana adaugata cu succes.");
    }


    private void addDuck(Scanner sc) {
        System.out.println("=== Adauga rata ===");

        Long id = readLong(sc, "ID: ");
        String username = readString(sc, "Username: ");
        String email = readString(sc, "Email: ");
        String password = readString(sc, "Password: ");

        TipRata tip = null;
        while (tip == null) {
            try {
                System.out.print("Tip (FLYING / SWIMMING / FLYING_AND_SWIMMING): ");
                tip = TipRata.valueOf(sc.nextLine().trim().toUpperCase());
            } catch (IllegalArgumentException e) {
                System.out.println("Tip invalid. Reincearca.");
            }
        }

        double viteza = readDouble(sc, "Viteza (>0): ");
        double rezistenta = readDouble(sc, "Rezistenta (>=0): ");

        User d;
        if (tip == TipRata.SWIMMING) {
            d = new SwimmingDuck(id, username, email, password, viteza, rezistenta);
        } else if (tip == TipRata.FLYING) {
            d = new FlyingDuck(id, username, email, password, viteza, rezistenta);
        } else {
            d = new HybridDuck(id, username, email, password, viteza, rezistenta);
        }
        userSrv.addUser(d);
        System.out.println("Rata adaugata cu succes.");
    }


    private void removeUser(Scanner sc) {
        System.out.print("Id user de sters > ");
        Long id = parseLong(sc.nextLine(), "id invalid");
        userSrv.removeUser(id);
        System.out.println("User sters (si toate prieteniile lui)");
    }

    private void listUsers() {
        System.out.println("USERS :");
        for (User u : userSrv.getAllUsers()) {
            System.out.println(u.getId() + " | " + u.displayName() + " | " + u.getUsername() + " | " + u.getEmail());
        }
    }

    //Prietenii

    private void addFriendship(Scanner sc) {
        System.out.print("ID1 ID2 > ");
        String[] t = sc.nextLine().trim().split("\\s+");
        if (t.length < 2) { System.out.println("Dati doua Id-uri"); return; }
        Long a = parseLong(t[0], "id1 invalid");
        Long b = parseLong(t[1], "id2 invalid");



        friendSrv.addFriendship(a, b);
        System.out.println("Prietenie adaugata");
    }

    private void removeFriendship(Scanner sc) {
        System.out.print("ID1 ID2 > ");
        String[] t = sc.nextLine().trim().split("\\s+");
        if (t.length < 2) { System.out.println("Dati doua Id-uri"); return; }
        Long a = parseLong(t[0], "id1 invalid");
        Long b = parseLong(t[1], "id2 invalid");

        friendSrv.removeFriendship(a, b);
        System.out.println("Prietenie stearsa");
    }

    private void listFriendships() {
        System.out.println("Friendships:");
        friendSrv.getAllFriendships().forEach(f ->
                System.out.println(f.getId1() + " - " + f.getId2() )
        );
    }

    //Comunitati

    private void showMostSociable() {
        Set<Long> comp = commSrv.mostSociableCommunity();
        if (comp.isEmpty()) {
            System.out.println("Nu exista comunitati");
            return;
        }
        System.out.println("Cea mai sociabila comunitate: " + comp);
        System.out.println("Membri (nume afisat:");
        for (Long id : comp) {
            User u = userSrv.findUser(id);
            if (u != null) System.out.println("  " + id + " -> " + u.displayName());
        }
    }
    //Carduri


    private void addCard(Scanner sc) {
        System.out.print("cardId nume > ");
        String[] t = sc.nextLine().trim().split("\\s+", 2);
        if (t.length < 2) { System.out.println("Format: id nume"); return; }
        Long id = parseLong(t[0], "id invalid");
        String nume = t[1];
        cardSrv.addCard(id, nume);
        System.out.println("Card adaugat.");
    }

    private void listCards() {
        System.out.println("Carduri:");
        for (Card c : cardSrv.getAllCards()) {
            System.out.println(c.getId() + " | " + c.getNume() + " | membri=" + c.getMembri().size());
        }
    }

    private void addDuckToCard(Scanner sc) {
        System.out.print("cardId duckId > ");
        String[] t = sc.nextLine().trim().split("\\s+");
        if (t.length < 2) { System.out.println("Dati cardId și duckId"); return; }
        Long cardId = parseLong(t[0], "cardId invalid");
        Long duckId = parseLong(t[1], "duckId invalid");
        cardSrv.addDuckToCard(cardId, duckId);
        System.out.println("Rata adaugata in card");
    }

    private void showCardAverage(Scanner sc) {
        System.out.print("cardId > ");
        Long cardId = parseLong(sc.nextLine(), "cardId invalid");
        double[] avg = cardSrv.performantaMedie(cardId);
        System.out.printf("Performanta medie: viteza = %.2f, rezistenta = %.2f%n", avg[0], avg[1]);
    }
    //Events


        private void addRaceEvent(Scanner sc) {
            System.out.println("=== Add RACE EVENT ===");

            // citim id (doar verificam sa fie numar long)
            Long id;
            while (true) {
                System.out.print("ID event: ");
                String line = sc.nextLine().trim();
                try {
                    id = Long.parseLong(line);
                    break;
                } catch (NumberFormatException e) {
                    System.out.println("ID invalid");
                }
            }

            // citim numele (poate contine spatii)
            String name;
            while (true) {
                System.out.print("Nume event: ");
                name = sc.nextLine().trim();
                if (!name.isEmpty()) break;
                System.out.println("Numele nu poate fi gol");
            }

            // citim M (doar verificam sa fie int)
            int M;
            while (true) {
                System.out.print("Numar balize (M): ");
                String line = sc.nextLine().trim();
                try {
                    M = Integer.parseInt(line);
                    break;
                } catch (NumberFormatException e) {
                    System.out.println("Valoare invalida pentru M");
                }
            }

            // TOT restul validarii in service
            try {
                eventSrv.addRaceEvent(id, name, M);
                System.out.println("RaceEvent adaugat");
            } catch (RuntimeException e) {
                // aici ajung toate regulile de business din EventService / EventValidator
                System.out.println("Eroare: " + e.getMessage());
            }
        }



    private void subscribeUserToEvent(Scanner sc) {
        System.out.println("Introdu: eventId userId");
        System.out.print("> ");
        String[] t = sc.nextLine().trim().split("\\s+");
        if (t.length < 2) { System.out.println("Prea putine campuri"); return; }

        Long evId = parseLong(t[0], "eventId invalid");
        Long userId = parseLong(t[1], "userId invalid");

        eventSrv.subscribeUser(evId, userId);
        System.out.println("User abonat la event");
    }

    private void startEvent(Scanner sc) {
        System.out.println("Introdu: eventId");
        System.out.print("> ");
        Long evId = parseLong(sc.nextLine().trim(), "eventId invalid");

        eventSrv.startEvent(evId,sc); // va apela RaceEvent.startEvent(users)
        System.out.println("Event pornit");
    }

    private void listEvents() {
        System.out.println("---- EVENTS ----");
        for (Event e : eventSrv.getAllEvents()) {
            System.out.println(e);
        }
    }


    //Exceptii

    private Long parseLong(String s, String err) {
        try { return Long.parseLong(s); } catch (Exception e) { throw new RuntimeException(err); }
    }
    private int parseInt(String s, String err) {
        try { return Integer.parseInt(s); } catch (Exception e) { throw new RuntimeException(err); }
    }
    private double parseDouble(String s, String err) {
        try { return Double.parseDouble(s); } catch (Exception e) { throw new RuntimeException(err); }
    }

    //Functii de citire
    private String readString(Scanner sc, String mesaj) {
        String s;
        do {
            System.out.print(mesaj);
            s = sc.nextLine().trim();
            if (s.isEmpty()) System.out.println("Camp obligatoriu");
        } while (s.isEmpty());
        return s;
    }

    private Long readLong(Scanner sc, String mesaj) {
        while (true) {
            System.out.print(mesaj);
            try {
                return Long.parseLong(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Valoare invalida");
            }
        }
    }

    private int readInt(Scanner sc, String mesaj) {
        while (true) {
            System.out.print(mesaj);
            try {
                return Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Valoare invalida");
            }
        }
    }

    private double readDouble(Scanner sc, String mesaj) {
        while (true) {
            System.out.print(mesaj);
            try {
                return Double.parseDouble(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Valoare invalida");
            }
        }
    }

    private LocalDate readDate(Scanner sc, String mesaj) {
        System.out.print(mesaj);
        String line = sc.nextLine().trim();
        if (line.equalsIgnoreCase("gol") || line.isEmpty()) return null;
        try {
            return LocalDate.parse(line);
        } catch (Exception e) {
            System.out.println("Format invalid (YYYY-MM-DD)");
            return null;
        }
    }

}