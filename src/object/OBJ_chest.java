package object;

import java.io.*;

import javax.imageio.ImageIO;

public class OBJ_chest extends SuperObject{
    
    public OBJ_chest() {
        name = "Chest";
        try {
            image = ImageIO.read(getClass().getResourceAsStream("/res/objects/chest.png"));
            
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
