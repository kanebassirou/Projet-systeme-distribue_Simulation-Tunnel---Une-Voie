package tunnel;

/**
 * Classe représentant une Voiture sous forme de Thread.
 * Chaque voiture tente de traverser le tunnel.
 */
public class Voiture extends Thread {
    private final String direction; // "NORD" ou "SUD"
    private final Tunnel tunnel;
    
    public Voiture(String nom, String direction, Tunnel tunnel) {
        super(nom); // Assigne le nom au thread
        this.direction = direction;
        this.tunnel = tunnel;
    }
    
    @Override
    public void run() {
        try {
            // 1. Simule le temps mis par la voiture pour arriver jusqu'au tunnel (aléatoire)
            Thread.sleep((long) (Math.random() * 3000));
            
            // 2. La voiture tente d'entrer
            if (direction.equals("NORD")) {
                tunnel.entrerNord(getName());
            } else {
                tunnel.entrerSud(getName());
            }
            
            // 3. Simule le temps mis pour rouler à l'intérieur du tunnel
            Thread.sleep((long) (Math.random() * 2500) + 1000); 
            
            // 4. La voiture sort du tunnel
            if (direction.equals("NORD")) {
                tunnel.sortirNord(getName());
            } else {
                tunnel.sortirSud(getName());
            }
            
        } catch (InterruptedException e) {
            System.err.println("La " + getName() + " a été interrompue en cours de route.");
            Thread.currentThread().interrupt();
        }
    }
}
