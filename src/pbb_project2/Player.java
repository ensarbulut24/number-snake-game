package pbb_project2;
import java.awt.Color;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

import enigma.console.TextAttributes;

public class Player {
	public NumberSnake game;//link to the game
    private KeyListener klis;
    private int energy=10000;
    private int life=50000;
    private int trap=0;
    private int score = 0;
    
    private long invincibilitytime = 3000;//spare 3 second invincibility
    
    public boolean isdead = false;
    
    char symbol = 'P';

    volatile int keypr = 0;
    volatile int rkey;

    Coordinate position;
    
    long timer = 0;//for timing
    private long interfacetimer = 0;

    public Player(NumberSnake game) throws Exception {
    	position = new Coordinate(5, 5);
    	this.game = game;
        klis = new KeyListener() {
            public void keyTyped(KeyEvent e) {}
            public void keyPressed(KeyEvent e) {
                if (keypr == 0) {
                	// FIX: key code is stored first, then the flag is raised (race condition before)
                    rkey = e.getKeyCode();
                    keypr = 1;
                }
            }
            public void keyReleased(KeyEvent e) {}
        };
        game.cn.getTextWindow().addKeyListener(klis);
    }
    public boolean TimeElapse(long elapsedtime) {
    	//result says does map changed
    	neighborDamage(elapsedtime);
    	timer += elapsedtime;
		if (energy > 0) {
			//if player has an energy update time gets shorter
			timer += elapsedtime;
		}
		// panel does not need to be rewritten every millisecond
		interfacetimer += elapsedtime;
		if (interfacetimer > 100) {
			interfacetimer = 0;
			Interface();
		}
		if (timer > 200) {
			timer -= 200;
			return update();
		}
		return false;
    }
    public int GetScore(){
    	return score;
    }
    private boolean update() {
    	boolean result = false;
        if (keypr == 1) {
        	int key = rkey;
        	if(energy>0) {
            	energy-=200;
            	if(energy<0)energy=0;
            }
            int newX = position.x, newY = position.y;
            if (key == KeyEvent.VK_LEFT && canMove(position.x - 1, position.y)) {
            	newX--;
            	result = true;
            }
            else if (key == KeyEvent.VK_RIGHT && canMove(position.x + 1, position.y)) {
            	newX++;
            	result = true;
            }
            else if (key == KeyEvent.VK_UP && canMove(position.x, position.y - 1)) {
            	newY--;
            	result = true;
            }
            else if (key == KeyEvent.VK_DOWN && canMove(position.x, position.y + 1)) {
            	newY++;
            	result = true;
            }
            position.x = newX;
            position.y = newY;
            keypr = 0;
            updatePlayer();//collecting treasures
            // FIX: trap is placed once per SPACE press (old code kept rkey = SPACE forever,
            // so pressing space twice in a row did nothing)
            if (key == KeyEvent.VK_SPACE && PlaceTrap())
            	result = true;
        }
        return result;
    }

    public boolean canMove(int newX, int newY) {
    	return game.isAvailableToMove(new Coordinate(newX, newY));
    }
    public void Interface() {//shows player interface
    	game.cn.getTextWindow().setCursorPosition(61, 10);
    	System.out.print("---Player---");
    	game.cn.getTextWindow().setCursorPosition(62, 11);
    	System.out.print("Energy : " + energy/10 + "     " );
    	game.cn.getTextWindow().setCursorPosition(62, 12);
    	System.out.print("Life   : " + life/100 + "     " );
    	game.cn.getTextWindow().setCursorPosition(62, 13);
    	System.out.print("Trap   : " + trap + "   ");
    	game.cn.getTextWindow().setCursorPosition(62, 14);
    	System.out.print("Score  : "+ score + "     ");
    	
    	game.cn.getTextWindow().setCursorPosition(61, 17);
    	System.out.print("---Computer---");
    	game.cn.getTextWindow().setCursorPosition(62, 18);
    	System.out.print("S Robot : " + game.snakecontroller.GetSnakeCount() + "   ");
    	game.cn.getTextWindow().setCursorPosition(62, 19);
    	System.out.print("Score   : " + game.computer.computer_score + "     ");
    	TextAttributes ta = new TextAttributes(Color.blue, new Color(165,42,42));
    	game.cn.getTextWindow().output(0, 0, '#', ta);//solves a problem causes by enigma
    }
    private void updatePlayer() {
    	//player eating
    	char c = game.board.GetCoor(position);
    	if (c == '1') {
			energy+=500;
			score+=1;
			game.board.SetCoor(position, ' ');
		}
    	else if (c == '2') {
			energy+=1500;
			score+=4;
			game.board.SetCoor(position, ' ');
		}
    	else if (c == '3') {
			energy+=2500;
			score+=16;
			game.board.SetCoor(position, ' ');
		}
    	else if (c == '@') {
			trap++;
			score+=50;
			game.board.SetCoor(position, ' ');
		}
    }

    //variables for trap (SnakeController reads trapPositions)
    long[] trapTimes = new long[50];
    Coordinate[] trapPositions = new Coordinate[50]; 
    private int trapcount = 0;

    private boolean PlaceTrap() {
    	if (trap <= 0 || trapcount >= trapPositions.length)
    		return false;
    	if (game.board.GetCoor(position) == '=')
    		return false;
    	//insta kill snakes nearby
    	game.snakecontroller.KillSnakesNear(position);
    	//placing
    	game.board.SetCoor(position, '=');
    	trapPositions[trapcount] = position.Copy();
    	trapTimes[trapcount] = System.currentTimeMillis();
    	trapcount++;
    	trap--;
    	return true;
    }
    public void updateTraps() {
        long now = System.currentTimeMillis();
        int i = 0;
        // FIX: the old removal copied from index 'trapcount' (one past the last trap) and lost traps
        while (i < trapcount) {
        	//if it exceeds time limit then deletes
            if (now - trapTimes[i] >= 10000) {
                game.board.SetCoor(trapPositions[i], ' ');
                int last = trapcount - 1;
                trapTimes[i] = trapTimes[last];
                trapPositions[i] = trapPositions[last];
                trapTimes[last] = 0;
                trapPositions[last] = null;
                trapcount--;
            }
            else
            	i++;
        }
    }
    public int getLife() {
        return life;
    }
    public void setLife(int life) {
        this.life = life;
    }

    public void takeDamage(int amount) {
        life -= amount;
        if (life < 0) life = 0;
    }
    private void neighborDamage(long elapsedtime) {
    	//if it is invincible skips that
    	if (invincibilitytime > 0) {
    		invincibilitytime -= elapsedtime;
    		return;
    	}
    	//deals damage as per the rules
	    int x = position.x;
	    int y = position.y;
	    long damage = 0;

	    int[][] directions = { {0, 1}, {1, 0}, {0, -1}, {-1, 0} };

	    for (int i = 0; i < directions.length; i++) {
	        Coordinate neighborCoord = new Coordinate(x + directions[i][0], y + directions[i][1]);
	        if (game.computer.current.IsSame(neighborCoord)) {
	        	damage += 30 * elapsedtime;
	        }
	        // FIX: snake head damage was a flat 1, body damage was per ms (inconsistent)
	        else if (game.snakecontroller.ContainCoordinate(neighborCoord)) {
	        	damage += elapsedtime;
	        }
	    }
	    life -= (int) damage;
	    if (life < 0) life = 0;
	    isdead = life <= 0;
	}
}
