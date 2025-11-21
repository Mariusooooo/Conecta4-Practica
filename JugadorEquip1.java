package edu.epsevg.prop.lab.c4;

/**
 * Jugador Equip 1 - Versió TANCA (Prioritat Centre + Profunditat 8)
 */
public class JugadorEquip1 implements Jugador, IAuto {

    private String nom;
    private int profunditatMaxima;
    private int nodesExplorats;

    // Constructor
    public JugadorEquip1(int profunditat) {
        this.nom = "Jugador Equip 1 (Tanc)";
        this.profunditatMaxima = profunditat;
    }

    @Override
    public int moviment(Tauler t, int color) {
        nodesExplorats = 0;

        // 1. INTEL·LIGÈNCIA IMMEDIATA (Guanyar o No Perdre JA)
        for (int i = 0; i < 8; i++) {
            if (t.movpossible(i)) {
                if (t.solucio(i, color))
                    return i; // Guanyo jo
            }
        }
        for (int i = 0; i < 8; i++) {
            if (t.movpossible(i)) {
                if (t.solucio(i, -color))
                    return i; // Em guanyen ells -> TAPO
            }
        }

        // 2. ALGORISME MINIMAX
        int col = decidirMoviment(t, color);

        System.out.println(
                "[" + nom + "] Col: " + col + " | Nodes: " + nodesExplorats + " | Profunditat: " + profunditatMaxima);
        return col;
    }

    @Override
    public String nom() {
        return nom;
    }

    private int decidirMoviment(Tauler t, int elMeuColor) {
        int millorCol = -1;
        int millorValor = Integer.MIN_VALUE;
        int alpha = Integer.MIN_VALUE;
        int beta = Integer.MAX_VALUE;

        // ORDRE CRÍTIC: Mirem primer les columnes centrals (3 i 4).
        // Això és el que fa que guanyis al Profe: dominar el mig.
        int[] ordre = { 3, 4, 2, 5, 1, 6, 0, 7 };

        for (int col : ordre) {
            if (t.movpossible(col)) {
                Tauler aux = new Tauler(t);
                aux.afegeix(col, elMeuColor);

                int valor = minimax(aux, profunditatMaxima - 1, alpha, beta, false, elMeuColor);

                if (valor > millorValor) {
                    millorValor = valor;
                    millorCol = col;
                }
                alpha = Math.max(alpha, millorValor);
            }
        }

        // Si no trobem res millor, agafem la primera possible (centre)
        if (millorCol == -1) {
            for (int col : ordre)
                if (t.movpossible(col))
                    return col;
        }
        return millorCol;
    }

    private int minimax(Tauler t, int prof, int alpha, int beta, boolean esMax, int elMeuColor) {
        nodesExplorats++;
        int rival = -elMeuColor;

        if (prof == 0 || !t.espotmoure()) {
            return heuristica(t, elMeuColor);
        }

        // Ordre optimitzat per la recursivitat també
        int[] ordre = { 3, 4, 2, 5, 1, 6, 0, 7 };

        if (esMax) { // JO
            int maxEval = Integer.MIN_VALUE;
            for (int col : ordre) {
                if (t.movpossible(col)) {
                    Tauler aux = new Tauler(t);
                    aux.afegeix(col, elMeuColor);

                    if (aux.solucio(col, elMeuColor))
                        return 100000 + prof; // Victòria

                    int eval = minimax(aux, prof - 1, alpha, beta, false, elMeuColor);
                    maxEval = Math.max(maxEval, eval);
                    alpha = Math.max(alpha, eval);
                    if (beta <= alpha)
                        break;
                }
            }
            return maxEval;
        } else { // RIVAL
            int minEval = Integer.MAX_VALUE;
            for (int col : ordre) {
                if (t.movpossible(col)) {
                    Tauler aux = new Tauler(t);
                    aux.afegeix(col, rival);

                    if (aux.solucio(col, rival))
                        return -100000 - prof; // Derrota

                    int eval = minimax(aux, prof - 1, alpha, beta, true, elMeuColor);
                    minEval = Math.min(minEval, eval);
                    beta = Math.min(beta, eval);
                    if (beta <= alpha)
                        break;
                }
            }
            return minEval;
        }
    }

    // --- HEURÍSTICA SIMPLIFICADA I POTENT ---
    private int heuristica(Tauler t, int jo) {
        int score = 0;
        int rival = -jo;

        // 1. ESTRATÈGIA CENTRAL (La clau per guanyar)
        // Comptem quantes fitxes tenim a la columna central (la columna 3 i 4 són les
        // millors)
        // Multipliquem x6 perquè la IA tingui OBSESSIÓ per aquestes columnes.
        for (int f = 0; f < 8; f++) {
            if (t.getColor(f, 3) == jo)
                score += 6;
            if (t.getColor(f, 4) == jo)
                score += 6;
            if (t.getColor(f, 2) == jo)
                score += 3;
            if (t.getColor(f, 5) == jo)
                score += 3;
        }

        // 2. ESTRATÈGIA DE LÍNIES (Avaluar finestres de 4)
        score += avaluaTot(t, jo, rival);

        return score;
    }

    private int avaluaTot(Tauler t, int jo, int rival) {
        int punts = 0;
        // Horitzontal
        for (int f = 0; f < 8; f++)
            for (int c = 0; c < 5; c++)
                punts += finestra(t, f, c, 0, 1, jo, rival);
        // Vertical
        for (int c = 0; c < 8; c++)
            for (int f = 0; f < 5; f++)
                punts += finestra(t, f, c, 1, 0, jo, rival);
        // Diagonal /
        for (int f = 0; f < 5; f++)
            for (int c = 0; c < 5; c++)
                punts += finestra(t, f, c, 1, 1, jo, rival);
        // Diagonal \
        for (int f = 3; f < 8; f++)
            for (int c = 0; c < 5; c++)
                punts += finestra(t, f, c, -1, 1, jo, rival);

        return punts;
    }

    private int finestra(Tauler t, int r, int c, int dR, int dC, int jo, int rival) {
        int m = 0; // Meves
        int s = 0; // Seves
        int b = 0; // Buides

        for (int i = 0; i < 4; i++) {
            int fitxa = t.getColor(r + i * dR, c + i * dC);
            if (fitxa == jo)
                m++;
            else if (fitxa == rival)
                s++;
            else
                b++;
        }

        // Puntuacions
        if (m == 4)
            return 100000;
        if (m == 3 && b == 1)
            return 100;
        if (m == 2 && b == 2)
            return 5;

        // DEFENSA: Si el rival en té 3 i una buida, penalitzem fort
        if (s == 3 && b == 1)
            return -1000;

        return 0;
    }
}