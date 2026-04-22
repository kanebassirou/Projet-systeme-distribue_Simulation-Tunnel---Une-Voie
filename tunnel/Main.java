package tunnel;

/**
 * Point d'entrée pour lancer notre simulation.
 */
public class Main {
    public static void main(String[] args) {
        Tunnel tunnel = new Tunnel();
        System.out.println("🚥 === Début de la Simulation du Tunnel === 🚥\n");
        
        // Création de 15 voitures aléatoires (NORD ou SUD)
        int nombreTotalVoitures = 15;
        
        for (int i = 1; i <= nombreTotalVoitures; i++) {
            // Direction aléatoire
            String direction = (Math.random() > 0.5) ? "NORD" : "SUD";
            
            // Création et lancement du thread Voiture
            Voiture voiture = new Voiture("Voiture-" + i, direction, tunnel);
            voiture.start();
        }
        
    }
}
