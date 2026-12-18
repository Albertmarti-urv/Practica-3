package src;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.Scanner;

import src.clases.LlistaPacients;
import src.clases.Pacient;
import src.clases.PacientAltres;
import src.clases.PacientCardiologia;
import src.clases.PacientGinecologia;
import src.clases.PacientTraumatologia;
import src.clases.SalaPlenaException;

/**
 * Programa principal de la gestió de la sala d'espera d'urgències.
 * Mostra el menú i s'ocupa només de l'entrada/sortida amb l'usuari.
 */
public class Main {
    /** Lector de teclat compartit per tot el programa. */
    private static final Scanner teclat = new Scanner(System.in);

    /** Capacitat de la sala d'espera. */
    private static final int CAPACITAT = 30;

    /** Fitxer de text amb pacients de prova. */
    private static final String FITXER_TEXT = "./dades/pacients.txt";

    /** Fitxer de text on es guarden els pacients que passen a tractament. */
    private static final String FITXER_ATESOS = "./dades/atesos.txt";

    /** Fitxer serialitzat amb tota la sala. */
    private static final String FITXER_SERIALITZAT = "./dades/sala.dat";

    /**
     * Mètode principal: crea la sala d'espera i mostra el menú fins que
     * l'usuari tria sortir.
     *
     * @param args no s'utilitzen
     */
    public static void main(String[] args) {
        LlistaPacients llista = new LlistaPacients(CAPACITAT);

        boolean sortir = false;
        while (!sortir) {
            mostrarMenu();
            int opcio = llegirEnter("Tria una opció: ");

            switch (opcio) {
                case 1:
                    afegirPacient(llista);
                    break;
                case 2:
                    assignarGrau(llista);
                    break;
                case 3:
                    incrementarUrgencia(llista);
                    break;
                case 4:
                    treureMesUrgent(llista);
                    break;
                case 5:
                    guardarSerialitzat(llista);
                    break;
                case 6:
                    LlistaPacients carregada = carregarSerialitzat();
                    if (carregada != null) {
                        llista = carregada; // substituïm la sala actual per la del fitxer
                    }
                    break;
                case 7:
                    carregarFitxerText(llista);
                    break;
                case 8:
                    mostrarPacients(llista);
                    break;
                case 9:
                    consultes(llista);
                    break;
                case 10:
                    sortir = true;
                    System.out.println("Fins aviat!");
                    break;
                default:
                    System.out.println("Opció no vàlida.");
            }
        }
        teclat.close();
    }

    /**
     * Mostra les opcions del menú principal per pantalla.
     */
    private static void mostrarMenu() {
        System.out.println("\n--- MENÚ PRINCIPAL ---");
        System.out.println("1. Afegir un nou pacient a la sala d'espera.");
        System.out.println("2. Assignar el grau d'urgència a un pacient (cribratge).");
        System.out.println("3. Incrementar el grau d'urgència a tots els pacients.");
        System.out.println("4. Treure el pacient més urgent de la sala.");
        System.out.println("5. Guardar la sala en un fitxer serialitzat.");
        System.out.println("6. Carregar la sala d'un fitxer serialitzat.");
        System.out.println("7. Carregar pacients d'un fitxer de text.");
        System.out.println("8. Mostrar tots els pacients.");
        System.out.println("9. Consultes.");
        System.out.println("10. Sortir del programa.");
    }

    /**
     * Demana per teclat les dades d'un pacient nou, el crea segons la seva
     * especialitat i l'afegeix a la llista. Abans de demanar les dades
     * comprova si la sala és plena i, si ho és, avisa i no demana res. Si
     * igualment la llista llança l'excepció de sala plena, la captura i
     * mostra el missatge.
     *
     * @param llista llista de pacients de la sala d'espera
     */
    private static void afegirPacient(LlistaPacients llista) {
        if (llista.salaPlena()) {
            System.out.println("La sala està plena.");
            return;
        }

        System.out.print("Codi: ");
        String codi = teclat.nextLine();
        if (llista.conteCodi(codi)) {
            System.out.println("Ja hi ha un pacient amb el codi " + codi + ".");
            return;
        }
        System.out.print("Nom: ");
        String nom = teclat.nextLine();
        int edat = llegirMinMax("Edat: ", 0, 120);

        boolean alergia = llegirSiNo("Té al·lèrgia a algun medicament? (s/n): ");

        System.out.println("Especialitat: 1. Ginecologia  2. Traumatologia  3. Cardiologia  4. Altres");
        int tipus = llegirMinMax("Tria l'especialitat: ", 1, 4);

        Pacient p;
        switch (tipus) {
            case 1:
                boolean primerFill = llegirSiNo("És el primer fill? (s/n): ");
                boolean diabetis = llegirSiNo("Té diabetis gestacional? (s/n): ");
                p = new PacientGinecologia(codi, nom, edat, alergia, primerFill, diabetis);
                break;
            case 2:
                System.out.print("Zona del cos on té la lesió: ");
                String zona = teclat.nextLine();
                p = new PacientTraumatologia(codi, nom, edat, alergia, zona);
                break;
            case 3:
                int minuts = llegirMinMax("Minuts des de l'inici dels símptomes: ", 0, 1440); // 1440 minuts = 24 hores
                p = new PacientCardiologia(codi, nom, edat, alergia, minuts);
                break;
            case 4:
                System.out.print("Breu explicació del que li passa: ");
                String descripcio = teclat.nextLine();
                p = new PacientAltres(codi, nom, edat, alergia, descripcio);
                break;
            default:
                System.out.println("Especialitat no vàlida, no s'ha afegit el pacient.");
                return;
        }

        try {
            llista.afegir(p);
            System.out.println("Pacient afegit:" + p.toString());
        } catch (SalaPlenaException e) {
            System.out.println(e.getMessage());
        }
    }

    /**
     * Demana el codi d'un pacient i li assigna el grau d'urgència (cribratge).
     *
     * @param llista llista de pacients de la sala d'espera
     */
    private static void assignarGrau(LlistaPacients llista) {
        System.out.print("Codi del pacient: ");
        String codi = teclat.nextLine();
        if (llista.assignarGrau(codi)) {
            System.out.println("S'ha assignat el grau d'urgència al pacient " + codi + ".");
        } else {
            System.out.println("No hi ha cap pacient amb el codi " + codi + ".");
        }
    }

    /**
     * Demana un increment positiu (o zero) per teclat i l'afegeix al grau
     * d'urgència dels pacients que ja el tenen assignat, sense passar del
     * màxim (5).
     *
     * @param llista llista de pacients de la sala d'espera
     */
    private static void incrementarUrgencia(LlistaPacients llista) {
        double x = llegirDoubleMinMax("Introdueix l'increment d'urgència: ", 0.0, 5.0);
        llista.incrementarUrgencia(x);
        System.out.println("S'han sumat " + x + " punts als pacients amb grau assignat.");
    }

    /**
     * Treu de la sala el pacient més urgent, el mostra per pantalla i guarda
     * les seves dades al fitxer de text de pacients atesos.
     *
     * @param llista llista de pacients de la sala d'espera
     */
    private static void treureMesUrgent(LlistaPacients llista) {
        Pacient p = llista.treureMesUrgent();
        if (p == null) {
            System.out.println("No hi ha cap pacient amb grau d'urgència assignat.");
            return;
        }
        System.out.println("Passa a tractament:" + p.toString());
        try {
            p.guardarEnFitxer(FITXER_ATESOS);
            System.out.println("Dades guardades a " + FITXER_ATESOS + ".");
        } catch (IOException e) {
            System.out.println("Error en escriure el fitxer: " + e.getMessage());
        }
    }

    /**
     * Guarda tota la sala en el fitxer serialitzat.
     *
     * @param llista llista de pacients de la sala d'espera
     */
    private static void guardarSerialitzat(LlistaPacients llista) {
        try {
            llista.guardarSerialitzat(FITXER_SERIALITZAT);
            System.out.println("Sala guardada a " + FITXER_SERIALITZAT + " (" + llista.getNumElem() + " pacients).");
        } catch (IOException e) {
            System.out.println("Error en guardar el fitxer: " + e.getMessage());
        }
    }

    /**
     * Carrega la sala del fitxer serialitzat.
     *
     * @return la llista carregada, o null si no s'ha pogut carregar
     */
    private static LlistaPacients carregarSerialitzat() {
        try {
            LlistaPacients carregada = LlistaPacients.carregarSerialitzat(FITXER_SERIALITZAT);
            System.out
                    .println("Sala carregada de " + FITXER_SERIALITZAT + " (" + carregada.getNumElem() + " pacients).");
            return carregada;
        } catch (FileNotFoundException e) {
            System.out
                    .println("No existeix el fitxer " + FITXER_SERIALITZAT + ". Primer cal guardar la sala (opció 5).");
        } catch (IOException e) {
            System.out.println("Error en llegir el fitxer: " + e.getMessage());
        } catch (ClassNotFoundException e) {
            System.out.println("El fitxer no conté una sala de pacients vàlida.");
        }
        return null;
    }

    /**
     * Demana el nom d'un fitxer de text (per defecte el de proves), n'afegeix
     * els pacients a la sala i informa de quants s'han afegit i quantes
     * línies eren incorrectes.
     *
     * @param llista llista de pacients de la sala d'espera
     */
    private static void carregarFitxerText(LlistaPacients llista) {
        System.out.print("Nom del fitxer (Enter per a " + FITXER_TEXT + "): ");
        String nomFitxer = teclat.nextLine().trim();
        if (nomFitxer.isEmpty()) {
            nomFitxer = FITXER_TEXT;
        }
        int abans = llista.getNumElem();
        try {
            int incorrectes = llista.carregarFitxerText(nomFitxer);
            System.out.println("S'han afegit " + (llista.getNumElem() - abans) + " pacients.");
            if (incorrectes > 0) {
                System.out.println("No s'han afegit " + incorrectes + " línies (incorrectes o amb codi repetit).");
            }
        } catch (FileNotFoundException e) {
            System.out.println("No s'ha trobat el fitxer " + nomFitxer + ".");
        } catch (SalaPlenaException e) {
            System.out.println(e.getMessage() + " S'han afegit " + (llista.getNumElem() - abans)
                    + " pacients i la resta del fitxer no s'ha llegit.");
        }
    }

    /**
     * Mostra per pantalla tots els pacients de la sala, o un missatge si és buida.
     *
     * @param llista llista de pacients de la sala d'espera
     */
    private static void mostrarPacients(LlistaPacients llista) {
        if (llista.getNumElem() == 0) {
            System.out.println("La sala d'espera és buida.");
        } else {
            System.out.println(llista.toString());
        }
    }

    /**
     * Mostra el submenú de consultes repetidament i executa la consulta triada
     * fins que l'usuari tria tornar al menú principal.
     *
     * @param llista llista de pacients de la sala d'espera
     */
    private static void consultes(LlistaPacients llista) {
        boolean tornar = false;

        while (!tornar) {
            System.out.println("\n--- CONSULTES ---");
            System.out.println("1. Quants pacients hi ha d'una especialitat.");
            System.out.println("2. Grau d'urgència més alt d'una especialitat.");
            System.out.println("3. Quants pacients tenen al·lèrgies.");
            System.out.println("4. Quantes dones tenen diabetis gestacional.");
            System.out.println("5. Quants pacients de cardiologia porten més de x minuts amb símptomes.");
            System.out.println("6. Tornar al menú principal.");
            int opcio = llegirEnter("Tria una consulta: ");

            switch (opcio) {
                case 1:
                    String esp1 = llegirEspecialitat();
                    if (esp1 != null) {
                        System.out.println("Hi ha " + llista.comptarEspecialitat(esp1) + " pacients de " + esp1 + ".");
                    }
                    break;
                case 2:
                    String esp2 = llegirEspecialitat();
                    if (esp2 != null) {
                        double max = llista.maxUrgenciaEspecialitat(esp2);
                        if (max == -1) {
                            System.out.println("No hi ha cap pacient de " + esp2 + " amb grau assignat.");
                        } else {
                            System.out.println("El grau d'urgència més alt de " + esp2 + " és " + max + ".");
                        }
                    }
                    break;
                case 3:
                    System.out.println("Hi ha " + llista.comptarAlergies() + " pacients amb al·lèrgies.");
                    break;
                case 4:
                    System.out.println(
                            "Hi ha " + llista.comptarDiabetisGestacional() + " dones amb diabetis gestacional.");
                    break;
                case 5:
                    int x = llegirEnter("Minuts (x): ");
                    System.out.println("Hi ha " + llista.comptarCardiologiaMesMinuts(x)
                            + " pacients de cardiologia amb més de " + x + " minuts.");
                    break;
                case 6:
                    tornar = true;
                    break;
                default:
                    System.out.println("Consulta no vàlida.");
            }
        }
    }

    /**
     * Demana a l'usuari que triï una especialitat. L'opció es llegeix amb
     * llegirMinMax, que només accepta valors de 1 a 4, de manera que el cas
     * default del switch només hi és perquè Java exigeix un retorn a totes
     * les branques.
     *
     * @return el nom de l'especialitat triada, o null si l'opció no és vàlida
     */
    private static String llegirEspecialitat() {
        System.out.println("Especialitat: 1. Ginecologia  2. Traumatologia  3. Cardiologia  4. Altres");
        int tipus = llegirMinMax("Tria l'especialitat: ", 1, 4);
        switch (tipus) {
            case 1:
                return "Ginecologia";
            case 2:
                return "Traumatologia";
            case 3:
                return "Cardiologia";
            case 4:
                return "Altres";
            default:
                System.out.println("Especialitat no vàlida.");
                return null;
        }
    }

    /**
     * Llegeix un número enter per teclat. Si l'usuari no escriu un número,
     * captura l'excepció i el torna a demanar.
     *
     * @param missatge text que es mostra abans de llegir
     * @return el número enter llegit
     */
    private static int llegirEnter(String missatge) {
        while (true) {
            System.out.print(missatge);
            try {
                return Integer.parseInt(teclat.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Cal escriure un número enter.");
            }
        }
    }

    /**
     * Llegeix un enter i comprova que estigui dins el rang indicat. Si no hi
     * és, el torna a demanar.
     *
     * @param missatge text que es mostra per demanar el número
     * @param min      valor mínim permès
     * @param max      valor màxim permès
     * @return el número enter vàlid introduït per l'usuari
     */
    private static int llegirMinMax(String missatge, int min, int max) {
        int num = 0;
        boolean correcte = false;
        while (!correcte) {
            num = llegirEnter(missatge);
            if (num >= min && num <= max) {
                correcte = true;
            } else {
                System.out.println("El número no és vàlid, ha d'estar entre " + min + " i " + max + ".");
            }
        }
        return num;
    }

    /**
     * Mostra una pregunta a l'usuari i llegeix una resposta afirmativa (s) o
     * negativa (n), sense distingir majúscules i minúscules. Repeteix la
     * pregunta fins que s'introdueix un valor vàlid.
     *
     * @param missatge text de la pregunta que es mostra per pantalla
     * @return true si l'usuari respon s, false si respon n
     */
    private static boolean llegirSiNo(String missatge) {
        while (true) {
            System.out.print(missatge);
            String resposta = teclat.nextLine().trim().toLowerCase();

            if (resposta.equals("s")) {
                return true;
            } else if (resposta.equals("n")) {
                return false;
            } else {
                System.out.println("Cal respondre s o n.");
            }
        }
    }

    /**
     * Llegeix un número decimal per teclat comprovant que sigui un número vàlid
     * i que estigui entre min i max. Si el valor introduït és NaN o queda fora
     * del rang, el torna a demanar.
     *
     * @param missatge text que es mostra a l'usuari
     * @param min      valor mínim permès
     * @param max      valor màxim permès
     * @return el número decimal llegit (entre min i max)
     */
    private static double llegirDoubleMinMax(String missatge, double min, double max) {
        double valor = llegirDouble(missatge);
        while (Double.isNaN(valor) || valor < min || valor > max) {
            System.out.println("El número no és vàlid, ha d'estar entre " + min + " i " + max + ".");
            valor = llegirDouble(missatge);
        }
        return valor;
    }

    /**
     * Llegeix un número decimal per teclat (accepta punt o coma decimal).
     * Si l'usuari no escriu un número, captura l'excepció i el torna a demanar.
     *
     * @param missatge text que es mostra abans de llegir
     * @return el número decimal llegit
     */
    private static double llegirDouble(String missatge) {
        while (true) {
            System.out.print(missatge);
            try {
                return Double.parseDouble(teclat.nextLine().trim().replace(',', '.'));
            } catch (NumberFormatException e) {
                System.out.println("Cal escriure un número decimal (per exemple 0.5).");
            }
        }
    }

}