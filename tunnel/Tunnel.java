package tunnel;

import java.util.concurrent.Semaphore;

/**
 * Classe représentant le Tunnel à voie unique.
 * Gère la synchronisation des voitures avec des Sémaphores.
 */
public class Tunnel {
    // Variables demandées
    private volatile String directionActuelle = "AUCUNE";
    private volatile int nombreVoitures = 0;
    
    // Variables pour gérer la famine (starvation)
    private volatile int attenteNord = 0;
    private volatile int attenteSud = 0;

    // Mutex pour l'exclusion mutuelle permettant de modifier les variables en toute sécurité
    private final Semaphore mutex = new Semaphore(1, true);
    
    // Sémaphores servant de files d'attente pour bloquer les voitures quand le tunnel est occupé
    private final Semaphore fileNord = new Semaphore(0, true);
    private final Semaphore fileSud = new Semaphore(0, true);

    public void entrerNord(String nom) throws InterruptedException {
        mutex.acquire(); // Début de section critique
        System.out.println("👀 " + nom + " (NORD) arrive devant le tunnel.");

        // On vérifie s'il faut attendre : 
        // 1. La direction actuelle est le SUD
        // 2. OU la direction est NORD mais des voitures SUD attendent (Prévention de la Famine !)
        if (directionActuelle.equals("SUD") || (directionActuelle.equals("NORD") && attenteSud > 0)) {
            attenteNord++;
            System.out.println("  ⏳ " + nom + " (NORD) s'arrête et attend. (Voitures NORD en attente: " + attenteNord + ")");
            mutex.release(); // Libère le mutex avant de bloquer pour ne pas figer le système
            
            fileNord.acquire(); // La voiture se bloque ici en attendant son tour
            
            mutex.acquire(); // Re-obtient le mutex après avoir été réveillée
            attenteNord--;
        }

        // On enregistre l'entrée dans le tunnel
        directionActuelle = "NORD";
        nombreVoitures++;
        System.out.println("🟢 " + nom + " (NORD) ENTRE. Direction: " + directionActuelle + " | Voitures dedans: " + nombreVoitures);
        
        mutex.release(); // Fin de section critique
    }

    public void sortirNord(String nom) throws InterruptedException {
        mutex.acquire();
        nombreVoitures--;
        System.out.println("🔴 " + nom + " (NORD) SORT. Voitures restantes: " + nombreVoitures);

        // Si le tunnel devient complètement vide, on peut laisser passer la direction opposée
        if (nombreVoitures == 0) {
            if (attenteSud > 0) {
                // On privilégie le SUD car ils attendaient : on évite la famine
                directionActuelle = "SUD";
                System.out.println("🔄 Changement de direction : Le tunnel passe en SUD. (" + attenteSud + " voitures vont être réveillées)");
                
                // On réveille toutes les voitures SUD en attente
                int nbAReveiller = attenteSud;
                for (int i = 0; i < nbAReveiller; i++) {
                    fileSud.release();
                }
            } else if (attenteNord > 0) {
                // Cas rare où des NORD attendent mais aucun SUD
                directionActuelle = "NORD";
                System.out.println("🔄 Le tunnel reste en NORD. (" + attenteNord + " voitures vont être réveillées)");
                int nbAReveiller = attenteNord;
                for (int i = 0; i < nbAReveiller; i++) {
                    fileNord.release();
                }
            } else {
                directionActuelle = "AUCUNE";
                System.out.println("⚪ Le tunnel est maintenant VIDE, accès libre.");
            }
        }
        mutex.release();
    }

    public void entrerSud(String nom) throws InterruptedException {
        mutex.acquire();
        System.out.println("👀 " + nom + " (SUD) arrive devant le tunnel.");

        // Vérification avec prévention de famine
        if (directionActuelle.equals("NORD") || (directionActuelle.equals("SUD") && attenteNord > 0)) {
            attenteSud++;
            System.out.println("  ⏳ " + nom + " (SUD) s'arrête et attend. (Voitures SUD en attente: " + attenteSud + ")");
            mutex.release();
            
            fileSud.acquire();
            
            mutex.acquire();
            attenteSud--;
        }

        directionActuelle = "SUD";
        nombreVoitures++;
        System.out.println("🟢 " + nom + " (SUD) ENTRE. Direction: " + directionActuelle + " | Voitures dedans: " + nombreVoitures);
        
        mutex.release();
    }

    public void sortirSud(String nom) throws InterruptedException {
        mutex.acquire();
        nombreVoitures--;
        System.out.println("🔴 " + nom + " (SUD) SORT. Voitures restantes: " + nombreVoitures);

        if (nombreVoitures == 0) {
            if (attenteNord > 0) {
                directionActuelle = "NORD";
                System.out.println("🔄 Changement de direction : Le tunnel passe en NORD. (" + attenteNord + " voitures vont être réveillées)");
                int nbAReveiller = attenteNord;
                for (int i = 0; i < nbAReveiller; i++) {
                    fileNord.release();
                }
            } else if (attenteSud > 0) {
                directionActuelle = "SUD";
                System.out.println("🔄 Le tunnel reste en SUD. (" + attenteSud + " voitures vont être réveillées)");
                int nbAReveiller = attenteSud;
                for (int i = 0; i < nbAReveiller; i++) {
                    fileSud.release();
                }
            } else {
                directionActuelle = "AUCUNE";
                System.out.println("⚪ Le tunnel est maintenant VIDE, accès libre.");
            }
        }
        mutex.release();
    }

    // -- Getters pour l'interface graphique JavaFX --
    public String getDirectionActuelle() { return directionActuelle; }
    public int getNombreVoitures() { return nombreVoitures; }
    public int getAttenteNord() { return attenteNord; }
    public int getAttenteSud() { return attenteSud; }
}
