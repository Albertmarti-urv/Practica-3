package src.clases;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.Serializable;

/**
 * Classe abstracta que representa un pacient que arriba a la sala d'espera
 * d'urgències. Conté les dades comunes a totes les especialitats; cada
 * subclasse hi afegeix les seves dades i els seus punts extra d'urgència.
 */
public abstract class Pacient implements Serializable {
    private String codi;
    private String nom;
    private int edat;
    private boolean alergia;
    private double grauUrgencia;
    private static final double GRAU_MAXIM = 5.0;

    /**
     * Constructor de la classe Pacient.
     * El pacient arriba sense grau d'urgència (val -1 fins al cribratge).
     *
     * @param codi    codi identificador donat al mostrador
     * @param nom     nom del pacient
     * @param edat    edat del pacient en anys
     * @param alergia true si té al·lèrgia a algun medicament
     */
    public Pacient(String codi, String nom, int edat, boolean alergia) {
        this.codi = codi;
        this.nom = nom;
        this.edat = edat;
        this.alergia = alergia;
        this.grauUrgencia = -1;
    }

    /**
     * Retorna un String amb les dades comunes del pacient, amb salts de línia
     * i tabulacions.
     *
     * @return text amb la informació del pacient
     */
    @Override
    public String toString() {
        String aux = "\n\tCodi:" + codi + "\n\tNom:" + nom + "\n\tEdat:" + edat +
                "\n\tEspecialitat:" + getEspecialitat() + "\n\tAl·lèrgia:" + alergia +
                "\n\tGrau d'urgència:" + grauUrgencia;
        return aux;
    }

    /**
     * Consulta el codi identificador del pacient.
     *
     * @return el codi del pacient
     */
    public String getCodi() {
        return codi;
    }

    /**
     * Consulta el nom del pacient.
     *
     * @return el nom del pacient
     */
    public String getNom() {
        return nom;
    }

    /**
     * Consulta l'edat del pacient.
     *
     * @return l'edat en anys
     */
    public int getEdat() {
        return edat;
    }

    /**
     * Indica si el pacient té al·lèrgia a algun medicament.
     *
     * @return true si té al·lèrgia, false si no
     */
    public boolean getAlergia() {
        return alergia;
    }

    /**
     * Consulta el grau d'urgència del pacient.
     *
     * @return el grau d'urgència, o -1 si encara no s'ha fet el cribratge
     */
    public double getGrauUrgencia() {
        return grauUrgencia;
    }

    /**
     * Calcula el grau d'urgència del pacient: edat/20 més els punts extra
     * de la seva especialitat. El resultat es limita a 5 (el màxim del rang 0..5).
     *
     * @return el grau d'urgència calculat, com a màxim 5
     */
    public double calcularGrauUrgencia() {
        double grau = edat / 20.0 + puntsExtra();
        if (grau > GRAU_MAXIM) {
            grau = GRAU_MAXIM;
        }
        return grau;
    }

    /**
     * Modifica el grau d'urgència del pacient. Només el fan servir les
     * subclasses, per copiar el grau d'urgència quan es fa una còpia.
     *
     * @param grauUrgencia nou grau d'urgència
     */
    protected void setGrauUrgencia(double grauUrgencia) {
        this.grauUrgencia = grauUrgencia;
    }

    /**
     * Assigna al pacient el grau d'urgència calculat (moment del cribratge).
     */
    public void assignarGrauUrgencia() {
        grauUrgencia = calcularGrauUrgencia();
    }

    /**
     * Suma x punts al grau d'urgència dels pacients de la llista que tenen
     * grau assignat, sense passar del grau màxim (5).
     *
     * @param x punts a sumar
     */

    public void incrementarUrgencia(double x) {
        if (grauUrgencia != -1) {
            grauUrgencia = grauUrgencia + x;
            if (grauUrgencia > GRAU_MAXIM) {
                grauUrgencia = GRAU_MAXIM;
            }
        }
    }

    /**
     * Calcula els punts extra que l'especialitat suma al grau d'urgència.
     *
     * @return punts extra (0 si l'especialitat no en suma)
     */
    public abstract double puntsExtra();

    /**
     * Consulta el nom de l'especialitat del pacient.
     *
     * @return el nom de l'especialitat
     */
    public abstract String getEspecialitat();

    /**
     * Retorna una còpia del pacient amb les mateixes dades, inclòs el grau
     * d'urgència. La llista guarda i retorna còpies perquè ningú de fora pugui
     * modificar els pacients que hi ha a dins.
     *
     * @return còpia del pacient
     */
    public abstract Pacient copia();

    /**
     * Retorna les dades del pacient en una sola línia, amb el mateix format
     * que el fitxer de text d'entrada (camps separats per ';').
     *
     * @return línia amb les dades del pacient
     */
    public abstract String toLiniaFitxer();

    /**
     * Retorna la part comuna de la línia de fitxer: codi;nom;edat;alergia.
     * Les subclasses la fan servir a toLiniaFitxer().
     *
     * @return dades comunes separades per ';'
     */
    protected String dadesComunsFitxer() {
        return codi + ";" + nom + ";" + edat + ";" + alergia;
    }

    /**
     * Afegeix les dades del pacient al final d'un fitxer de text, juntament
     * amb el seu grau d'urgència. Si el fitxer no existeix, el crea.
     *
     * @param nomFitxer nom (camí) del fitxer de text
     * @throws IOException si hi ha un error en escriure el fitxer
     */
    public void guardarEnFitxer(String nomFitxer) throws IOException {
        PrintWriter sortida = new PrintWriter(new FileWriter(nomFitxer, true)); // true: afegir al final
        sortida.println(toLiniaFitxer() + ";grau=" + grauUrgencia);
        sortida.close();
    }

}