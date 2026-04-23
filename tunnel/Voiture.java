package tunnel;

/**
 * Classe représentant une Voiture sous forme de Thread.
 * Adaptée pour fonctionner en tandem avec une interface graphique JavaFX.
 */
public class Voiture extends Thread {
    private final String direction; // "NORD" ou "SUD"
    private final Tunnel tunnel;
    
    // Variables de position et d'état pour la visualisation (partagées avec le GUI)
    private volatile double x, y;
    private volatile String etat = "APPROCHE"; // APPROCHE, ATTENTE, ROULE, SORTIE, FIN
    private double vitesse;
    
    // Flags de synchronisation visuelle (modifiés par l'AnimationTimer)
    private volatile boolean aAtteintEntree = false;
    private volatile boolean aAtteintSortie = false;
    private volatile boolean aQuitteEcran = false;

    public Voiture(String nom, String direction, Tunnel tunnel) {
        super(nom);
        this.direction = direction;
        this.tunnel = tunnel;
        
        // Vitesse aléatoire pour un effet plus naturel (entre 1.5 et 3.0)
        this.vitesse = 1.5 + Math.random() * 1.5; 
        
        // Initialisation de la position de départ selon la direction
        if (direction.equals("NORD")) {
            this.x = -30; // Commence hors de l'écran à gauche
            this.y = 280; // Voie du haut pour l'approche NORD
        } else {
            this.x = 830; // Commence hors de l'écran à droite
            this.y = 320; // Voie du bas pour l'approche SUD
        }
    }
    
    @Override
    public void run() {
        try {
            // Etape 1 : Le thread attend que l'animation amène la voiture à l'entrée
            while (!aAtteintEntree) {
                Thread.sleep(15); 
            }

            // Etape 2 : La voiture est devant le tunnel, on tente d'entrer
            this.etat = "ATTENTE"; 
            if (direction.equals("NORD")) {
                tunnel.entrerNord(getName());
            } else {
                tunnel.entrerSud(getName());
            }
            
            // Etape 3 : Le sémaphore a été obtenu, on la déclare en circulation (ROULE)
            this.etat = "ROULE";
            while (!aAtteintSortie) {
                Thread.sleep(15); // Attend que l'animation traverse physiquement le tunnel
            }
            
            // Etape 4 : Sortie tunnel : on libère les ressources
            if (direction.equals("NORD")) {
                tunnel.sortirNord(getName());
            } else {
                tunnel.sortirSud(getName());
            }
            
            // Etape 5 : S'éloigne jusqu'à disparaître de l'écran
            this.etat = "SORTIE";
            while (!aQuitteEcran) {
                Thread.sleep(15);
            }
            
            this.etat = "FIN";
            
        } catch (InterruptedException e) {
            System.err.println("La " + getName() + " a été brusquement interrompue (fin de simulation).");
            Thread.currentThread().interrupt();
        }
    }
    
    // -- Getters et setters utilisés par l'AnimationTimer (MainGUI) -- //
    
    public String getDirection() { return direction; }
    
    public double getX() { return x; }
    public void setX(double x) { this.x = x; }
    
    public double getY() { return y; }
    public void setY(double y) { this.y = y; }
    
    public String getEtat() { return etat; }
    public double getVitesse() { return vitesse; }
    
    public void setAAtteintEntree(boolean aAtteintEntree) { 
        this.aAtteintEntree = aAtteintEntree; 
    }
    
    public void setAAtteintSortie(boolean aAtteintSortie) { 
        this.aAtteintSortie = aAtteintSortie; 
    }
    
    public void setAQuitteEcran(boolean aQuitteEcran) { 
        this.aQuitteEcran = aQuitteEcran; 
    }
}
