package main;

import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Color;
import javax.swing.JPanel;

import entity.Player;
import object.SuperObject;
import tile.TileManager;

public class GamePanel extends JPanel implements Runnable{
    
    // Screen settings
    public final int origionalTileSize = 16; // 16 x 16 size
    public final int scale = 3;

    public final int tileSize = origionalTileSize * scale; // 48 x 48 tile size
    public final int maxScreenCol = 16;
    public final int maxScreenRow = 12;
    public final int screenWidth = tileSize * maxScreenCol; // 768 Pixels
    public final int screenHeight = tileSize * maxScreenRow; // 576 Pixels
    
    // World settings
    public final int maxWorldCol = 50;
    public final int maxWorldRow = 50;

    // FPS settings
    final int FPS = 60;

    TileManager tileM = new TileManager(this);
    KeyHandler keyH = new KeyHandler();
    Sound se= new Sound(); // Sound object to handle music and sound effects
    Sound music = new Sound();
    public CollisionChecker cChecker = new CollisionChecker(this);
    public AssetSetter aSetter = new AssetSetter(this); // AssetSetter to initialize objects
    public UI ui = new UI(this); // UI object to handle user interface elements
    
     Thread gameThread;
    
    public Player player = new Player(this, keyH);
    public SuperObject obj[] = new SuperObject[10]; // Array to hold objects


    // Construictor of GamePanel
    public GamePanel () {
        this.setPreferredSize(new Dimension(screenWidth,screenHeight));
        this.setBackground(Color.BLACK);
        this.setDoubleBuffered(true);
        this.addKeyListener(keyH);
        this.setFocusable(true);

    }

    public void setupGame() {
        aSetter.setObject();
        playMusic(0); 
        

        }
       
     public void startGameThread(){
        gameThread = new Thread(this);
        gameThread.start();
     }

    @Override
    public void run() {
        double drawInterval = 1000000000 / FPS; 
        double nextDrawTime = System.nanoTime() + drawInterval;

        
        while(gameThread != null) {

            update();

            repaint();

            try{
                double remainingTime = nextDrawTime - System.nanoTime();
                remainingTime = remainingTime / 1000000; // Convert nanoseconds to milliseconds
                if (remainingTime < 0) {
                    remainingTime = 0; // Ensure we don't sleep for a negative time
                }
                Thread.sleep((long) remainingTime); // Convert nanoseconds to milliseconds
                nextDrawTime += drawInterval; // Update the next draw time
            }catch(InterruptedException e) {
                e.printStackTrace();
            }
        }
    }
    public void update() {
       player.update();
    }   




    public void paintComponent(Graphics g){
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        // tile draw
        tileM.draw(g2);
        // Draw objects
        for (int i = 0; i < obj.length; i++) {
            if (obj[i] != null) {
                obj[i].draw(g2, this);
            }
        }
        //player draw
        player.draw(g2);

        // UI draw
        ui.draw(g2);
        
        g2.dispose();


    }
    
    public void playMusic(int i) {
        music.setFile(i);
        music.play();
        music.loop();
    }
    public void stopMusic() {
        music.stop();
    }
    public void playSE(int i) {
        se.setFile(i);
        se.play();
    }

}
