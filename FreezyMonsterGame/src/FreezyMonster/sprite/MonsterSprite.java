package FreezyMonster.sprite;

import spriteframework.sprite.BadSprite;
import javax.swing.ImageIcon;

public class MonsterSprite extends BadSprite {

    private boolean frozen = false;
    private Gosma gosma;
    private String normalImage;
    private String frozenImage;


    public MonsterSprite(int x, int y, int monsterNumber) {
        this.normalImage = "/images/monster" + monsterNumber + ".png";
        this.frozenImage = "/images/monster" + monsterNumber + "bg.png";
        initMonster(x, y);
    }

    private void initMonster(int x, int y) {
        this.x = x;
        this.y = y;
        gosma = new Gosma(x, y);
        ImageIcon ii = new ImageIcon(getClass().getResource(normalImage));
        setImage(ii.getImage());
    }
    
    public void freeze() {
        this.frozen = true;
        ImageIcon ii = new ImageIcon(getClass().getResource(frozenImage));
        setImage(ii.getImage());
    }

    public boolean isFrozen() {
        return frozen;
    }

    public Gosma getGosma() {
        return gosma;
    }
}
