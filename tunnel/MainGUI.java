package tunnel;

import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Interface Graphique Principale de la Simulation (JavaFX).
 */
public class MainGUI extends Application {

    private Tunnel tunnel;
    // CopyOnWriteArrayList est thread-safe pour les itérations pendant qu'un thread ajoute/supprime
    private List<Voiture> voitures = new CopyOnWriteArrayList<>();
    private volatile boolean simulationRunning = false;

    // Elements graphiques d'information
    private Label lblDirection = new Label("Direction Actuelle : AUCUNE");
    private Label lblDansTunnel = new Label("En traversée : 0");
    private Label lblAttenteNord = new Label("Attente NORD : 0");
    private Label lblAttenteSud = new Label("Attente SUD : 0");

    private Button btnDemarrer;
    private Button btnArreter;
    private Canvas canvas;
    private AnimationTimer timer;
    private Thread spawnThread;
    
    // Dimensions du visuel
    private final double TUNNEL_LEFT = 250;
    private final double TUNNEL_RIGHT = 550;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Simulation Tunnel");

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: linear-gradient(to bottom, #17212b, #253341);");

        // --- Panel Supérieur : Contrôles et Statistiques ---
        VBox topPanel = new VBox(20);
        topPanel.setPadding(new Insets(20));
        topPanel.setAlignment(Pos.CENTER);

        HBox controls = new HBox(20);
        controls.setAlignment(Pos.CENTER);
        btnDemarrer = createStyledButton("Démarrer simulation", "#2ecc71");
        btnArreter = createStyledButton("Arrêter", "#e74c3c");
        btnArreter.setDisable(true);

        btnDemarrer.setOnAction(e -> demarrerSimulation());
        btnArreter.setOnAction(e -> arreterSimulation());

        controls.getChildren().addAll(btnDemarrer, btnArreter);

        HBox stats = new HBox(30);
        stats.setAlignment(Pos.CENTER);
        styleLabel(lblDirection);
        styleLabel(lblDansTunnel);
        styleLabel(lblAttenteNord);
        styleLabel(lblAttenteSud);
        stats.getChildren().addAll(lblDirection, lblDansTunnel, lblAttenteNord, lblAttenteSud);

        topPanel.getChildren().addAll(controls, stats);
        root.setTop(topPanel);

        // --- Zone de Dessin Centrale ---
        canvas = new Canvas(800, 450);
        root.setCenter(canvas);

        Scene scene = new Scene(root, 800, 650);
        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        
        // Quitter proprement tous les threads en fermant
        primaryStage.setOnCloseRequest(e -> {
            arreterSimulation();
            Platform.exit();
            System.exit(0); 
        });
        
        primaryStage.show();

        dessinerDecor(canvas.getGraphicsContext2D());

        // L'AnimationTimer se lance 60 fois par seconde (gère physique et rendu)
        timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                updateVisualsAndPhysics();
            }
        };
    }

    private Button createStyledButton(String text, String bgColor) {
        Button btn = new Button(text);
        btn.setStyle("-fx-background-color: " + bgColor + "; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 15px; -fx-padding: 10 25 10 25; -fx-background-radius: 8; -fx-cursor: hand;");
        return btn;
    }

    private void styleLabel(Label lbl) {
        lbl.setFont(Font.font("Segoe UI", FontWeight.BOLD, 15));
        lbl.setTextFill(Color.WHITE);
        lbl.setStyle("-fx-background-color: rgba(0,0,0,0.4); -fx-padding: 8 15 8 15; -fx-background-radius: 5;");
    }

    /**
     * Démarrage de la logique métier et du thread générant les voitures.
     */
    private void demarrerSimulation() {
        if (simulationRunning) return;
        simulationRunning = true;
        btnDemarrer.setDisable(true);
        btnArreter.setDisable(false);
        
        tunnel = new Tunnel(); 
        
        // Purge d'anciennes voitures éventuelles
        for (Voiture v : voitures) v.interrupt();
        voitures.clear();

        // Le spawner tourne en arrière plan de manière non bloquante
        spawnThread = new Thread(() -> {
            int noVoiture = 1;
            while (simulationRunning) {
                String direction = Math.random() > 0.5 ? "NORD" : "SUD";
                Voiture v = new Voiture("Car-" + noVoiture, direction, tunnel);
                voitures.add(v);
                v.start(); // Lance le Thread Voiture
                noVoiture++;
                
                try {
                    // Délai aléatoire entre d'apparition des voitures (1.0s à 2.5s)
                    Thread.sleep((long) (Math.random() * 1500) + 1000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        });
        spawnThread.start();
        timer.start(); // Démarre le rendu
    }

    private void arreterSimulation() {
        simulationRunning = false;
        btnDemarrer.setDisable(false);
        btnArreter.setDisable(true);
        
        if (spawnThread != null) spawnThread.interrupt();
        if (timer != null) timer.stop();
        
        for (Voiture v : voitures) v.interrupt();
        voitures.clear();
        
        dessinerDecor(canvas.getGraphicsContext2D());
        dessinerFilesAttente(canvas.getGraphicsContext2D());
        
        // Remise à zéro interface
        Platform.runLater(() -> {
            lblDirection.setText("Direction Actuelle : AUCUNE");
            lblDirection.setTextFill(Color.WHITE);
            lblDansTunnel.setText("En traversée : 0");
            lblAttenteNord.setText("Attente NORD : 0");
            lblAttenteSud.setText("Attente SUD : 0");
        });
    }

    /**
     * Méthode clé pour la synchro Visuel <-> Threads.
     * Cette boucle met à jour les coordonnées et libère les flag d'états des threads.
     */
    private void updateVisualsAndPhysics() {
        double distSafe = 42.0; // Distance anti-collision entre les voitures (file/tunnel)

        for (Voiture v : voitures) {
            boolean collision = false;

            if (v.getDirection().equals("NORD")) {
                double nextX = v.getX() + v.getVitesse();

                // 1. Détection de collision intelligente (File d'attente naturelle)
                for (Voiture other : voitures) {
                    if (other != v && other.getDirection().equals("NORD")) {
                        if (other.getX() > v.getX() && other.getX() - nextX < distSafe) {
                            collision = true; break;
                        }
                    }
                }

                // 2. Barrière stricte à l'entrée du tunnel si on n'a pas accès (SÉMAPHORE)
                if (!v.getEtat().equals("ROULE") && !v.getEtat().equals("SORTIE")) {
                    if (nextX >= TUNNEL_LEFT - 20) { // Stop juste devant l'entrée
                        nextX = TUNNEL_LEFT - 20;
                        collision = true;
                        
                        // Informe le thread qu'il a physiquement atteint le péage (la queue)
                        if (v.getEtat().equals("APPROCHE")) {
                            v.setAAtteintEntree(true);
                        }
                    }
                }

                if (!collision) v.setX(nextX); // Avance

                // 3. Constater sortie
                if (v.getEtat().equals("ROULE") && v.getX() >= TUNNEL_RIGHT + 10) {
                    v.setAAtteintSortie(true); // Autorise le libération de Mutex/Sémaphore
                }
                
                // 4. Disparition
                if (v.getEtat().equals("SORTIE") && v.getX() > 850) {
                    v.setAQuitteEcran(true);
                    voitures.remove(v);
                }

            } else { 
                // ======= Sens Inverse (SUD) =======
                double nextX = v.getX() - v.getVitesse();

                for (Voiture other : voitures) {
                    if (other != v && other.getDirection().equals("SUD")) {
                        if (other.getX() < v.getX() && nextX - other.getX() < distSafe) {
                            collision = true; break;
                        }
                    }
                }

                if (!v.getEtat().equals("ROULE") && !v.getEtat().equals("SORTIE")) {
                    if (nextX <= TUNNEL_RIGHT + 20) { 
                        nextX = TUNNEL_RIGHT + 20;
                        collision = true;
                        if (v.getEtat().equals("APPROCHE")) {
                            v.setAAtteintEntree(true);
                        }
                    }
                }

                if (!collision) v.setX(nextX);

                if (v.getEtat().equals("ROULE") && v.getX() <= TUNNEL_LEFT - 10) {
                    v.setAAtteintSortie(true);
                }
                if (v.getEtat().equals("SORTIE") && v.getX() < -50) {
                    v.setAQuitteEcran(true);
                    voitures.remove(v);
                }
            }
        }

        // ================= RENDU =================
        GraphicsContext gc = canvas.getGraphicsContext2D();
        dessinerDecor(gc);
        dessinerFilesAttente(gc);

        for (Voiture v : voitures) {
            Color color = v.getDirection().equals("NORD") ? Color.web("#3498db") : Color.web("#e74c3c");
            
            // Si la voiture attend, on la fait clignoter ou légèrement opaque
            if (v.getEtat().equals("ATTENTE")) {
                 color = color.deriveColor(0, 1, 1, 0.8); 
            }

            // Dessin du châssis circulaire
            gc.setFill(color);
            gc.fillOval(v.getX() - 17, v.getY() - 17, 34, 34);
            
            // Ajout du petit contour
            gc.setStroke(Color.WHITE);
            gc.setLineWidth(1.5);
            gc.strokeOval(v.getX() - 17, v.getY() - 17, 34, 34);
            
            // Lettre N ou S au centre
            gc.setFill(Color.WHITE);
            gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
            gc.fillText(v.getDirection().substring(0, 1), v.getX() - 5, v.getY() + 5);
        }

        // ================= MAJ TEXTES (non bloquant sur les sémaphores) =================
        if (tunnel != null) {
            String dirText = tunnel.getDirectionActuelle();
            String dirColorStyle = "#FFFFFF";
            
            if (dirText.equals("NORD")) dirColorStyle = "#3498db"; // Bleu ciel
            else if (dirText.equals("SUD")) dirColorStyle = "#e74c3c"; // Rouge
            
            lblDirection.setText("Direction : " + dirText);
            lblDirection.setTextFill(Color.web(dirColorStyle));
            
            lblDansTunnel.setText("En traversée : " + tunnel.getNombreVoitures());
            lblAttenteNord.setText("Attente NORD : " + tunnel.getAttenteNord());
            lblAttenteSud.setText("Attente SUD : " + tunnel.getAttenteSud());
        }
    }

    private void dessinerDecor(GraphicsContext gc) {
        // Efface tout (Sol herbeux/pierreux)
        gc.setFill(Color.web("#8da399"));
        gc.fillRect(0, 0, 800, 450);

        // --- Structure Route ---
        gc.setFill(Color.web("#546e7a")); 
        gc.fillRect(0, 250, 800, 100);

        // Ligne médiane en pointillé (jaune)
        gc.setStroke(Color.web("#fbc02d"));
        gc.setLineWidth(3);
        gc.setLineDashes(18, 15); // Style tiret
        gc.strokeLine(0, 300, TUNNEL_LEFT, 300);   // Approche gauche
        gc.strokeLine(TUNNEL_RIGHT, 300, 800, 300); // Approche droite
        gc.setLineDashes(0); // On remet normal

        // --- Le Tunnel central ---
        // Le corps principal (toit arrondi/mur)
        gc.setFill(Color.web("#37474f"));
        gc.fillRoundRect(TUNNEL_LEFT, 215, (TUNNEL_RIGHT - TUNNEL_LEFT), 170, 25, 25);
        
        // Bord du tunnel (ombre/style)
        gc.setStroke(Color.web("#263238"));
        gc.setLineWidth(5);
        gc.strokeRoundRect(TUNNEL_LEFT, 215, (TUNNEL_RIGHT - TUNNEL_LEFT), 170, 25, 25);

        // Peinture asphalte au sol dans l'obscurité du tunnel
        gc.setFill(Color.web("#212121"));
        gc.fillRect(TUNNEL_LEFT, 250, (TUNNEL_RIGHT - TUNNEL_LEFT), 100);

        // Panneaux directionnels esthétiques
        gc.setFill(Color.web("#1e88e5")); // Panneau BLEU
        gc.fillRoundRect(15, 10, 80, 40, 8, 8);
        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 15));
        gc.fillText("NORD ➡️", 22, 35);

        gc.setFill(Color.web("#e53935")); // Panneau ROUGE
        gc.fillRoundRect(705, 10, 80, 40, 8, 8);
        gc.setFill(Color.WHITE);
        gc.fillText("⬅️ SUD", 718, 35);
    }

    private void dessinerFilesAttente(GraphicsContext gc) {
        if (tunnel == null) {
            return;
        }

        int attenteNord = tunnel.getAttenteNord();
        int attenteSud = tunnel.getAttenteSud();

        gc.setFill(Color.web("rgba(255,255,255,0.14)"));
        gc.fillRoundRect(80, 365, 160, 55, 14, 14);
        gc.fillRoundRect(560, 365, 160, 55, 14, 14);

        gc.setFill(Color.web("#3498db"));
        gc.fillText("File NORD: " + attenteNord, 95, 398);
        gc.setFill(Color.web("#e74c3c"));
        gc.fillText("File SUD: " + attenteSud, 575, 398);
    }
}
