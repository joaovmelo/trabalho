package FreezyMonster;

import FreezyMonster.sprite.FreezyMonsterPlayer;
import FreezyMonster.sprite.Gosma;
import FreezyMonster.sprite.MonsterSprite;
import FreezyMonster.sprite.Ray;
import spriteframework.AbstractBoard;
import spriteframework.Commons;
import spriteframework.sprite.BadSprite;
import spriteframework.sprite.Player;

import java.awt.Graphics;
import java.awt.event.KeyEvent;
import java.util.Iterator;
import java.util.Random;

public class FreezyMonsterBoard extends AbstractBoard {
    private Ray ray;
    private int direction = -1;
    private int monstersKilled = 0;

    @Override
    protected Player createPlayer() {
        return new FreezyMonsterPlayer();
    }

    @Override
    protected void createBadSprites() {
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 5; j++) {
                int monsterNumber = (i * 5 + j) % 9 + 1; // 9 tipos de monstros
                MonsterSprite monster = new MonsterSprite(150 + 18 * j, 5 + 18 * i, monsterNumber);
                badSprites.add(monster);
            }
        }
    }

    @Override
    protected void createOtherSprites() {
        ray = new Ray(0, 0);
        ray.die();
    }

    @Override
    protected void processOtherSprites(Player player, KeyEvent e) {
        int key = e.getKeyCode();
        if (key == KeyEvent.VK_SPACE) {
            if (inGame && !ray.isVisible()) {
                ray = new Ray(player.getX(), player.getY());
            }
        }
    }

    @Override
    protected void drawOtherSprites(Graphics g) {
        if (ray.isVisible()) {
            g.drawImage(ray.getImage(), ray.getX(), ray.getY(), this);
        }

        for (BadSprite monster : badSprites) {
            MonsterSprite ms = (MonsterSprite) monster;
            Gosma gosma = ms.getGosma();
            if (!gosma.isDestroyed()) {
                g.drawImage(gosma.getImage(), gosma.getX(), gosma.getY(), this);
            }
        }
    }

    @Override
    protected void update() {
        if (monstersKilled == badSprites.size()) {
            inGame = false;
            timer.stop();
            message = "Game won!";
        }

        for (Player player : players) {
            player.act();
        }

        // Atualiza o raio
        if (ray.isVisible()) {
            int rayX = ray.getX();
            int rayY = ray.getY();

            for (BadSprite monster : badSprites) {
                if (monster.isVisible() && ray.isVisible()) {
                    if (ray.getRect().intersects(monster.getRect())) {
                        MonsterSprite ms = (MonsterSprite) monster;
                        if (!ms.isFrozen()) {
                            ms.freeze();
                        } else {
                            ms.die();
                            monstersKilled++;
                        }
                        ray.die();
                    }
                }
            }

            int y = ray.getY();
            y -= 4;
            if (y < 0) {
                ray.die();
            } else {
                ray.setY(y);
            }
        }

        // Movimento dos monstros
        for (BadSprite monster : badSprites) {
            int x = monster.getX();
            if (x >= Commons.BOARD_WIDTH - Commons.BORDER_RIGHT && direction != -1) {
                direction = -1;
                for (BadSprite m2 : badSprites) {
                    m2.setY(m2.getY() + Commons.GO_DOWN);
                }
            }
            if (x <= Commons.BORDER_LEFT && direction != 1) {
                direction = 1;
                for (BadSprite m2 : badSprites) {
                    m2.setY(m2.getY() + Commons.GO_DOWN);
                }
            }
        }
        
        for (BadSprite monster : badSprites) {
            if (monster.isVisible()) {
                if (monster.getY() > Commons.GROUND - 12) {
                    inGame = false;
                    message = "Invasion!";
                }
                monster.moveX(direction);
            }
        }
        
        // Monstros atirando
        Random generator = new Random();
        for (BadSprite monster : badSprites) {
            int shot = generator.nextInt(15);
            MonsterSprite ms = (MonsterSprite) monster;
            Gosma gosma = ms.getGosma();

            if (shot == 5 && ms.isVisible() && gosma.isDestroyed()) {
                gosma.setDestroyed(false);
                gosma.setX(ms.getX());
                gosma.setY(ms.getY());
            }

            // Colisão da gosma com o jogador
            Player player = players.get(0);
            if (player.isVisible() && !gosma.isDestroyed()) {
                if (gosma.getRect().intersects(player.getRect())) {
                    player.setDying(true);
                    gosma.setDestroyed(true);
                }
            }
            
            // Movimento da gosma
            if (!gosma.isDestroyed()) {
                gosma.setY(gosma.getY() + 1);
                if (gosma.getY() >= Commons.GROUND - 5) {
                    gosma.setDestroyed(true);
                }
            }
        }
    }
}
