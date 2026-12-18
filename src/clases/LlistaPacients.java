package src.clases;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.Scanner;

/**
 * Llista dels pacients de la sala d'espera d'urgències, implementada amb una
 * taula i un comptador d'elements (sense estructures de dades predefinides de
 * Java).
 */
public class LlistaPacients implements Serializable {
    private Pacient[] llista;
    private int nElem;

    /**
     * Constructor que crea una llista buida amb capacitat per a mida pacients.
     *
     * @param mida nombre màxim de pacients que caben a la sala (30)
     */
    public LlistaPacients(int mida) {
        llista = new Pacient[mida];
        nElem = 0;
    }

    /**
     * Consulta el nombre de pacients que hi ha a la llista.
     *
     * @return nombre de pacients guardats
     */
    public int getNumElem() {
        return nElem;
    }

    /**
     * Consulta el pacient d'una posició de la llista.
     *
     * @param pos posició a consultar (de 0 a getNumElem()-1)
     * @return una còpia del pacient de la posició, o null si la posició no és
     *         vàlida
     */
    public Pacient getElement(int pos) {
        if (pos < 0 || pos >= nElem)
            return null;
        return llista[pos].copia();
    }

    /**
     * Retorna un String amb tots els pacients de la llista, numerats.
     *
     * @return text amb el contingut de la llista
     */
    @Override
    public String toString() {
        String aux = "Llista amb " + nElem + " pacients:";
        for (int i = 0; i < nElem; i++) {
            aux = aux + "\n" + (i + 1) + ":" + llista[i].toString();
        }
        return aux;
    }

    /**
     * Afegeix un pacient al final de la llista (ordre d'arribada).
     *
     * @param p pacient que arriba a la sala d'espera
     * @throws SalaPlenaException si la sala ja és plena
     */
    public void afegir(Pacient p) throws SalaPlenaException {
        if (nElem == llista.length) {
            // La sala ja és plena, no es pot afegir el pacient
            throw new SalaPlenaException(llista.length);
        }
        llista[nElem] = p.copia(); 
        nElem++;
    }

    /**
     * Comprova si ja hi ha un pacient amb el codi indicat.
     *
     * @param codi codi identificador del pacient
     * @return true si ja hi ha un pacient amb aquest codi, false si no
     */
    public boolean conteCodi(String codi) {
        for (int i = 0; i < nElem; i++) {
            if (llista[i].getCodi().equalsIgnoreCase(codi)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Elimina de la llista el pacient amb el codi indicat, desplaçant els
     * elements següents perquè no quedin posicions buides.
     *
     * @param codi codi identificador del pacient a eliminar
     * @return el pacient eliminat, o null si no hi ha cap pacient amb aquest codi
     */
    public Pacient eliminar(String codi) {
        int i = 0;
        while (i < nElem && !llista[i].getCodi().equalsIgnoreCase(codi)) {
            i++;
        }
        if (i == nElem) // no s'ha trobat
            return null;
        Pacient eliminat = llista[i];
        // desplacem a l'esquerra tots els elements a partir de i
        for (int j = i; j < nElem - 1; j++) {
            llista[j] = llista[j + 1];
        }
        llista[nElem - 1] = null;
        nElem--;
        return eliminat;
    }

    /**
     * Assigna el grau d'urgència (cribratge) al pacient amb el codi indicat.
     *
     * @param codi codi identificador del pacient
     * @return true si s'ha trobat el pacient, false si no
     */
    public boolean assignarGrau(String codi) {
        int i = 0;
        boolean trobat = false;
        while (i < nElem && !trobat) {
            if (llista[i].getCodi().equalsIgnoreCase(codi)) {
                trobat = true;
            } else {
                i++;
            }
        }
        if (trobat) {
            llista[i].assignarGrauUrgencia();
            return true;
        }
        return false;
    }

    /**
     * Suma x punts al grau d'urgència dels pacients de la llista que tenen
     * grau assignat, sense passar del grau màxim (5).
     *
     * @param x punts a sumar
     */
    public void incrementarUrgencia(double x) {
        for (int i = 0; i < nElem; i++) {
            llista[i].incrementarUrgencia(x);
        }
    }

    /**
     * Treu de la llista el pacient amb el grau d'urgència més alt. Només es
     * tenen en compte els pacients que ja tenen grau assignat (cribratge fet).
     * En cas d'empat, el que va arribar primer.
     *
     * @return el pacient tret, o null si cap pacient té grau assignat
     */
    public Pacient treureMesUrgent() {
        int posMax = -1;
        for (int i = 0; i < nElem; i++) {
            if (llista[i].getGrauUrgencia() != -1) { // només els que tenen grau
                // '>' estricte: si hi ha empat, es queda amb el que ja hi havia (arribà abans)
                if (posMax == -1 || llista[i].getGrauUrgencia() > llista[posMax].getGrauUrgencia()) {
                    posMax = i;
                }
            }
        }
        if (posMax == -1) {
            return null;
        }
        return eliminar(llista[posMax].getCodi());
    }

    /**
     * Compta quants pacients hi ha d'una especialitat.
     *
     * @param especialitat nom de l'especialitat (no distingeix majúscules i
     *                     minúscules)
     * @return nombre de pacients de l'especialitat
     */
    public int comptarEspecialitat(String especialitat) {
        int comptador = 0;
        for (int i = 0; i < nElem; i++) {
            if (llista[i].getEspecialitat().equalsIgnoreCase(especialitat)) {
                comptador++;
            }
        }
        return comptador;
    }

    /**
     * Busca el grau d'urgència més alt d'una especialitat.
     *
     * @param especialitat nom de l'especialitat (no distingeix majúscules i
     *                     minúscules)
     * @return el grau més alt, o -1 si no hi ha cap pacient d'aquesta especialitat
     */
    public double maxUrgenciaEspecialitat(String especialitat) {
        double max = -1;
        for (int i = 0; i < nElem; i++) {
            if (llista[i].getEspecialitat().equalsIgnoreCase(especialitat)) {
                if (llista[i].getGrauUrgencia() > max) {
                    max = llista[i].getGrauUrgencia();
                }
            }
        }
        return max;
    }

    /**
     * Compta quants pacients tenen al·lèrgia a algun medicament.
     *
     * @return nombre de pacients amb al·lèrgia
     */
    public int comptarAlergies() {
        int comptador = 0;
        for (int i = 0; i < nElem; i++) {
            if (llista[i].getAlergia()) {
                comptador++;
            }
        }
        return comptador;
    }

    /**
     * Compta quantes pacients de ginecologia tenen diabetis gestacional.
     *
     * @return nombre de pacients amb diabetis gestacional
     */
    public int comptarDiabetisGestacional() {
        int comptador = 0;
        for (int i = 0; i < nElem; i++) {
            if (llista[i] instanceof PacientGinecologia) {
                PacientGinecologia g = (PacientGinecologia) llista[i];
                if (g.getDiabetisGestacional()) {
                    comptador++;
                }
            }
        }
        return comptador;
    }

    /**
     * Compta quants pacients de cardiologia porten més de x minuts des de
     * l'inici dels símptomes.
     *
     * @param x minuts amb què es compara
     * @return nombre de pacients de cardiologia amb més de x minuts
     */
    public int comptarCardiologiaMesMinuts(int x) {
        int comptador = 0;
        for (int i = 0; i < nElem; i++) {
            if (llista[i] instanceof PacientCardiologia) {
                PacientCardiologia c = (PacientCardiologia) llista[i];
                if (c.getMinutsSimptomes() > x) {
                    comptador++;
                }
            }
        }
        return comptador;
    }

    /**
     * Guarda tota la llista (amb tots els pacients) en un fitxer serialitzat.
     *
     * @param nomFitxer nom (camí) del fitxer on es guarda
     * @throws IOException si hi ha un error en escriure el fitxer
     */
    public void guardarSerialitzat(String nomFitxer) throws IOException {
        ObjectOutputStream sortida = new ObjectOutputStream(new FileOutputStream(nomFitxer));
        sortida.writeObject(this);
        sortida.close();
    }

    /**
     * Llegeix una llista de pacients d'un fitxer serialitzat.
     *
     * @param nomFitxer nom (camí) del fitxer serialitzat
     * @return la llista llegida del fitxer
     * @throws FileNotFoundException  si el fitxer no existeix
     * @throws IOException            si hi ha un error en llegir el fitxer
     * @throws ClassNotFoundException si el fitxer no conté una LlistaPacients
     */
    public static LlistaPacients carregarSerialitzat(String nomFitxer)
            throws FileNotFoundException, IOException, ClassNotFoundException {
        ObjectInputStream entrada = new ObjectInputStream(new FileInputStream(nomFitxer));
        LlistaPacients llegida = (LlistaPacients) entrada.readObject();
        entrada.close();
        return llegida;
    }

    /**
     * Afegeix a la llista els pacients d'un fitxer de text. Cada línia té el
     * format tipus;codi;nom;edat;alergia;dades pròpies, on el tipus és
     * G (ginecologia), T (traumatologia), C (cardiologia) o A (altres).
     * Les línies incorrectes o amb un codi repetit no s'afegeixen.
     *
     * @param nomFitxer nom (camí) del fitxer de text
     * @return nombre de línies que no s'han pogut afegir perquè eren incorrectes
     * @throws FileNotFoundException si el fitxer no existeix
     * @throws SalaPlenaException    si la sala s'omple abans d'acabar el fitxer
     *                               (els pacients llegits fins aquell moment hi
     *                               queden)
     */
    public int carregarFitxerText(String nomFitxer) throws FileNotFoundException, SalaPlenaException {
        Scanner fitxer = new Scanner(new File(nomFitxer), "UTF-8");
        int incorrectes = 0;
        try {
            while (fitxer.hasNextLine()) {
                String linia = fitxer.nextLine().trim();
                if (!linia.isEmpty()) {
                    Pacient p = crearPacient(linia);
                    if (p == null || conteCodi(p.getCodi())) {
                        incorrectes++;
                    } else {
                        afegir(p); // pot llançar SalaPlenaException
                    }
                }
            }
        } finally {
            fitxer.close(); // es tanca el fitxer tant si hi ha excepció com si no
        }
        return incorrectes;
    }

    /**
     * Crea un pacient a partir d'una línia del fitxer de text.
     *
     * @param linia línia amb les dades separades per ';'
     * @return el pacient creat, o null si la línia és incorrecta
     */
    private Pacient crearPacient(String linia) {
        String[] camps = linia.split(";");
        try {
            String tipus = camps[0];
            String codi = camps[1];
            String nom = camps[2];
            int edat = Integer.parseInt(camps[3]);
            boolean alergia = Boolean.parseBoolean(camps[4]);
            switch (tipus) {
                case "G":
                    return new PacientGinecologia(codi, nom, edat, alergia,
                            Boolean.parseBoolean(camps[5]), Boolean.parseBoolean(camps[6]));
                case "T":
                    return new PacientTraumatologia(codi, nom, edat, alergia, camps[5]);
                case "C":
                    return new PacientCardiologia(codi, nom, edat, alergia, Integer.parseInt(camps[5]));
                case "A":
                    return new PacientAltres(codi, nom, edat, alergia, camps[5]);
                default:
                    return null; // tipus desconegut
            }
        } catch (NumberFormatException e) {
            return null; // l'edat o els minuts no són un número
        } catch (ArrayIndexOutOfBoundsException e) {
            return null; // falten camps a la línia
        }
    }

    /**
     * Comprova si la sala d'espera està plena.
     *
     * @return true si la sala ha arribat a la seva capacitat màxima, false en cas
     *         contrari
     */
    public boolean salaPlena() {
        if (nElem == llista.length) {
            return true;
        }
        return false;
    }
}