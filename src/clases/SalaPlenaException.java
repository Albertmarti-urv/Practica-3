package src.clases;

/**
 * Excepció pròpia que es llança quan s'intenta afegir un pacient a la sala
 * d'espera d'urgències i ja està plena.
 */
public class SalaPlenaException extends Exception {


    /**
     * Constructor que crea l'excepció amb un missatge que indica la capacitat de la sala.
     *
     * @param capacitat nombre màxim de pacients que hi caben
     */
    public SalaPlenaException(int capacitat) {
        super("La sala d'espera és plena (màxim " + capacitat + " pacients).");
    }


}
