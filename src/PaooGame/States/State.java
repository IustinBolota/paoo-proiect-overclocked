package PaooGame.States;

import PaooGame.RefLinks;

import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;
import java.awt.*;
import java.io.IOException;

/*! \class State
    \brief Implementeaza notiunea abstracta de stare a jocului/programului.

    Un joc odata ce este lansat in executie nu trebuie "sa arunce jucatorul direct in lupta", este nevoie de
    un meniu care sa contine optiuni: New Game, Load Game, Settings, About etc. Toate aceste optiuni nu sunt altceva
    decat stari ale programului (jocului) ce trebuiesc incarcate si afisate functie de starea curenta.
 */
public abstract class State
{
    ///Urmatoarele atribute sunt statice pentru a evita dealocarea spatiului de memorie la trecerea dintr-o stare in alta.
    protected static State previousState  = null; /*!< Referinta catre starea anterioara a jocului.*/
    protected static State currentState   = null; /*!< Referinta catre starea curenta a jocului: game, meniu, settings, about etc.*/
    protected static State nextState   = null; /*!< Referinta catre starea viitoare a jocului: game, meniu, settings, about etc.*/
    protected RefLinks refLink;

    private boolean paused = false;

    public State(RefLinks refLink) {
        this.refLink = refLink;
    }

    /*! \fn public static void SetState(State state)
        \brief Seteaza starea curenta a jocului.

        \param state Noua stare a programului (jocului).
     */
    public static void SetState(State state) {
        previousState = currentState;
        currentState = state;
    }

    public static State GetState() {
        return currentState;
    }

    public static void SetNextState(State state) {
        nextState = state;
    }

    public State getNextState() {
        return nextState;
    }

    public void clearNextState() {
        nextState = null;
    }

    ///Metoda abstracta destinata actualizarii starii curente
    public abstract void Update() throws UnsupportedAudioFileException, LineUnavailableException, IOException;
    ///Metoda abstracta destinata desenarii starii curente
    public abstract void Draw(Graphics g);

    public boolean isPaused() {
        return paused;
    }

    public void setPaused(boolean paused) {
        this.paused = paused;
    }
}