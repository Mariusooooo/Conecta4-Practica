package edu.epsevg.prop.lab.c4;

/**
 * Jugador automàtic per al joc Conecta 4 que utilitza intel·ligència artificial.
 * Implementa l'algorisme Minimax amb poda Alfa-Beta per optimitzar la presa de decisions.
 * La seva heurística es basa en el control del centre, la formació de línies i 
 * la detecció d'amenaces reals tenint en compte la gravetat del tauler.
 * * @author Equip 1
 * @version 1.0
 */
public class JugadorEquip1 implements Jugador, IAuto {

    /** Nom del jugador que es mostrarà a la interfície. */
    private String nom;
    
    /** Profunditat màxima de cerca de l'arbre Minimax (horitzó de previsió). */
    private int profunditatMaxima;
    
    /** Comptador de nodes avaluats durant l'últim moviment (per estadístiques). */
    private int nodesExplorats;

    /**
     * Constructor del jugador.
     * * @param profunditat Nivell de profunditat màxima per a l'algorisme Minimax.
     * Un valor de 8 és recomanable per a un bon rendiment en menys de 20s.
     */
    public JugadorEquip1(int profunditat) {
        this.nom = "Jugador Equip 1 (Tanc)";
        this.profunditatMaxima = profunditat;
    }

    /**
     * Funció principal que decideix el moviment a realitzar.
     * Abans d'executar l'algorisme complex, fa una comprovació d'emergència per 
     * detectar victòries o derrotes immediates en el següent torn.
     * @param t L'estat actual del tauler de joc.
     * @param color El color de la fitxa del nostre jugador (1 o -1).
     * @return El número de columna (0-7) on es dipositarà la fitxa.
     */
    @Override
    public int moviment(Tauler t, int color) {
        nodesExplorats = 0;

        // 1. INTEL·LIGÈNCIA IMMEDIATA (Guanyar o No Perdre JA)
        // Comprovem si podem guanyar immediatament
        for (int i = 0; i < 8; i++) {
            if (t.movpossible(i)) {
                if (t.solucio(i, color))
                    return i; // Guanyo jo
            }
        }
        // Comprovem si el rival guanya immediatament per bloquejar-lo
        for (int i = 0; i < 8; i++) {
            if (t.movpossible(i)) {
                if (t.solucio(i, -color))
                    return i; // Em guanyen ells -> TAPO
            }
        }

        // 2. ALGORISME MINIMAX
        // Si no hi ha res immediat, pensem profundament
        int col = decidirMoviment(t, color);

        System.out.println(
                "[" + nom + "] Col: " + col + " | Nodes: " + nodesExplorats + " | Profunditat: " + profunditatMaxima);
        return col;
    }

    /**
     * Retorna el nom del jugador.
     * @return El nom identificatiu del jugador.
     */
    @Override
    public String nom() {
        return nom;
    }

    /**
     * Prepara l'execució de l'algorisme Minimax iterant sobre les columnes possibles.
     * Utilitza un ordre d'exploració prioritzant les columnes centrals per millorar 
     * l'eficiència de la poda Alfa-Beta.
     * * @param t Tauler actual.
     * @param elMeuColor Color del nostre jugador.
     * @return La millor columna trobada després d'explorar l'arbre de joc.
     */
    private int decidirMoviment(Tauler t, int elMeuColor) {
        int millorCol = -1;
        int millorValor = Integer.MIN_VALUE;
        int alpha = Integer.MIN_VALUE;
        int beta = Integer.MAX_VALUE;

        // ORDRE CRÍTIC: Mirem primer les columnes centrals (3 i 4).
        // Això ajuda a trobar bones jugades ràpidament i maximitzar la poda.
        int[] ordre = { 3, 4, 2, 5, 1, 6, 0, 7 };

        for (int col : ordre) {
            if (t.movpossible(col)) {
                Tauler aux = new Tauler(t);
                aux.afegeix(col, elMeuColor);

                // Cridem al minimax
                int valor = minimax(aux, profunditatMaxima - 1, alpha, beta, false, elMeuColor);

                if (valor > millorValor) {
                    millorValor = valor;
                    millorCol = col;
                }
                // Actualitzem alpha perquè som el node arrel (MAX)
                alpha = Math.max(alpha, millorValor);
            }
        }

        // Si no trobem res millor (totes són iguals), agafem la primera possible seguint l'ordre central
        if (millorCol == -1) {
            for (int col : ordre)
                if (t.movpossible(col))
                    return col;
        }
        return millorCol;
    }

    /**
     * Algorisme recursiu Minimax amb poda Alfa-Beta.
     * Explora l'arbre de joc alternant entre maximitzar la nostra puntuació i 
     * minimitzar la del rival, tallant branques que no afecten el resultat final.
     * * @param t Tauler simulat.
     * @param prof Profunditat restant.
     * @param alpha Valor màxim assegurat per MAX.
     * @param beta Valor mínim assegurat per MIN.
     * @param esMax True si és el nostre torn (MAX), False si és el rival (MIN).
     * @param elMeuColor El color del nostre jugador.
     * @return La puntuació heurística del node.
     */
    private int minimax(Tauler t, int prof, int alpha, int beta, boolean esMax, int elMeuColor) {
        nodesExplorats++;
        int rival = -elMeuColor;

        // Cas base: hem arribat al límit de profunditat o el tauler està ple
        if (prof == 0 || !t.espotmoure()) {
            return heuristica(t, elMeuColor);
        }

        // Ordre optimitzat també per a la recursivitat
        int[] ordre = { 3, 4, 2, 5, 1, 6, 0, 7 };

        if (esMax) { // TORN DE MAX (Nosaltres)
            int maxEval = Integer.MIN_VALUE;
            for (int col : ordre) {
                if (t.movpossible(col)) {
                    Tauler aux = new Tauler(t);
                    aux.afegeix(col, elMeuColor);

                    // Si aquesta jugada guanya, retornem un valor molt alt
                    // Sumem 'prof' per preferir victòries més ràpides (a major profunditat restant)
                    if (aux.solucio(col, elMeuColor))
                        return 100000 + prof; 

                    int eval = minimax(aux, prof - 1, alpha, beta, false, elMeuColor);
                    maxEval = Math.max(maxEval, eval);
                    alpha = Math.max(alpha, eval);
                    
                    // Poda Beta
                    if (beta <= alpha)
                        break;
                }
            }
            return maxEval;
        } else { // TORN DE MIN (Rival)
            int minEval = Integer.MAX_VALUE;
            for (int col : ordre) {
                if (t.movpossible(col)) {
                    Tauler aux = new Tauler(t);
                    aux.afegeix(col, rival);

                    // Si el rival guanya, retornem un valor molt baix
                    // Restem 'prof' perquè el rival prefereix guanyar-nos ràpid
                    if (aux.solucio(col, rival))
                        return -100000 - prof; 

                    int eval = minimax(aux, prof - 1, alpha, beta, true, elMeuColor);
                    minEval = Math.min(minEval, eval);
                    beta = Math.min(beta, eval);
                    
                    // Poda Alfa
                    if (beta <= alpha)
                        break;
                }
            }
            return minEval;
        }
    }

    /**
     * Funció heurística que avalua la qualitat d'un tauler per al jugador.
     * Combina una estratègia posicional (centre) amb una anàlisi de patrons (finestres de 4).
     * * @param t Tauler a avaluar.
     * @param jo El color del jugador MAX.
     * @return Puntuació del tauler.
     */
    private int heuristica(Tauler t, int jo) {
        int score = 0;
        int rival = -jo;

        // 1. ESTRATÈGIA CENTRAL
        // Es donen punts extra per tenir fitxes al centre, ja que permeten més connexions.
        for (int f = 0; f < 8; f++) {
            if (t.getColor(f, 3) == jo) score += 6;
            if (t.getColor(f, 4) == jo) score += 6;
            if (t.getColor(f, 2) == jo) score += 3;
            if (t.getColor(f, 5) == jo) score += 3;
        }

        // 2. ESTRATÈGIA DE LÍNIES
        // Avaluem totes les possibles finestres de 4 fitxes
        score += avaluaTot(t, jo, rival);

        return score;
    }

    /**
     * Recorre tot el tauler (horitzontal, vertical i diagonals) per avaluar patrons de fitxes.
     * * @param t Tauler.
     * @param jo Color propi.
     * @param rival Color del rival.
     * @return Suma de puntuacions de totes les finestres analitzades.
     */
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

    /**
     * Avalua una finestra específica de 4 posicions consecutives.
     * Aplica lògica de gravetat per distingir amenaces reals de potencials.
     * * @param t Tauler.
     * @param r Fila inicial.
     * @param c Columna inicial.
     * @param dR Delta fila (direcció).
     * @param dC Delta columna (direcció).
     * @param jo Color propi.
     * @param rival Color rival.
     * @return Puntuació d'aquesta finestra.
     */
   private int finestra(Tauler t, int r, int c, int dR, int dC, int jo, int rival) {
        int m = 0; // Fitxes Meves
        int s = 0; // Fitxes Seves
        int b = 0; // Espais Buits
        
        // Guardem la posició del forat per mirar si és jugable (gravetat)
        int filaBuida = -1;
        int colBuida = -1;

        for (int i = 0; i < 4; i++) {
            int fActual = r + i * dR;
            int cActual = c + i * dC;
            
            int fitxa = t.getColor(fActual, cActual);
            if (fitxa == jo) {
                m++;
            } else if (fitxa == rival) {
                s++;
            } else {
                b++;
                filaBuida = fActual;
                colBuida = cActual;
            }
        }

        // --- SISTEMA DE PUNTUACIÓ ---

        // 1. VICTÒRIA (Tenim 4 fitxes)
        if (m == 4) return 100000;

        // 2. ATAC (Tenim 3 i un forat)
        if (m == 3 && b == 1) {
            if (esJugable(t, filaBuida, colBuida)) {
                return 1000; // AMENAÇA REAL: Guanyem al següent torn!
            } else {
                return 50;   // AMENAÇA FUTURA: Encara no podem posar la fitxa allà.
            }
        }
        
        // 3. DEFENSA (Rival té 3 i un forat)
        // Aquesta és la part més important per no perdre.
        if (s == 3 && b == 1) {
             if (esJugable(t, filaBuida, colBuida)) {
                 return -50000; // PÀNIC: Ens guanyen JA. Bloqueja o mor.
             } else {
                 return -100;   // ALERTA: Ens poden guanyar en el futur, compte.
             }
        }

        // 4. CONSTRUCCIÓ (Tenim 2 i dos forats)
        if (m == 2 && b == 2) return 10; 

        return 0;
    }
    
    /**
     * Comprova si una casella buida és "jugable" segons la gravetat.
     * En Conecta 4, només es pot jugar en una casella si és a la base (fila 7)
     * o si la casella immediatament inferior està ocupada.
     * * @param t Tauler.
     * @param r Fila de la casella.
     * @param c Columna de la casella.
     * @return True si es pot col·locar una fitxa en aquesta posició immediatament.
     */
    private boolean esJugable(Tauler t, int r, int c) {
        // Si és l'última fila (terra), és jugable
        if (r == 7) return true; 
        
        // Si la casella de sota (r+1) està ocupada (!=0), 
        // llavors podem posar fitxa a sobre (r).
        if (t.getColor(r + 1, c) != 0) return true;
        
        return false;
    }
}
