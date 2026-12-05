package pbb_project2;

import java.awt.Color;

import enigma.console.TextAttributes;

public class SnakeController {
	NumberSnake game;// link to the game
	Snake[] snakes = new Snake[1000];// list of snakes
	private int top = 0;//how much snake game has
	private long timer = 0;// for timing
	public SnakeController(NumberSnake game) {
		this.game = game;
	}
	public int GetSnakeCount() {
		return top;
	}
	public void PrintSnakes() {
		for (int i = 0; i < top; i++) {
			//print heads
			TextAttributes ta = new TextAttributes(Color.pink, Color.black);
			game.cn.getTextWindow().output(snakes[i].current.x, snakes[i].current.y, 'S', ta);
			//prints rest
			SLLNode temp =snakes[i].body.headnode;
			while (temp != null) 
			{
				ta = new TextAttributes(Color.cyan, Color.BLACK);
				game.cn.getTextWindow().output(temp.location.x, temp.location.y, temp.value, ta);
				temp = temp.GetNext();
			}
		}
	}
	public boolean ContainCoordinate(Coordinate coordinate) {// looks for any snake has occupy that coor
		for (int i = 0; i < top; i++) {                                                //head or body
			if (!snakes[i].Gettobedeleted()) {//snakes should not be marked as to be deleted
				if (coordinate.x == snakes[i].current.x && coordinate.y == snakes[i].current.y)
					return true;
				if (snakes[i].body.Contains(coordinate))
					return true;
			}
		}
		return false;
	
	}
	public boolean TimeElapse(long elapsedtime) {//classic on Update
		timer += elapsedtime;
		if (timer>800) {
			timer -= 800;
			Playmove();
			return true;//result says does the map changed
		}
		return false;
	}
	public Snake AddSnake(Coordinate location) {
		if (top >= snakes.length)
			return null;
		snakes[top] = new Snake(new Coordinate(location.x, location.y), this); 
		top++;
		return snakes[top - 1];
	}
	// FIX: the old version corrupted the array when the snake was not found / was deleted twice
	// (and it also touched board.srob, which could be a different number than the real snake count)
	void DeleteSnake(Snake snake) {
		int index = -1;
		for (int i = 0; i < top; i++) {
			if (snakes[i] == snake) {
				index = i;
				break;
			}
		}
		if (index < 0)
			return;
		snakes[index] = snakes[top - 1];
		snakes[top - 1] = null;
		top--;
	}
	// player trap kills the snake heads in the 3x3 area around the player
	public void KillSnakesNear(Coordinate position) {
		for (int i = top - 1; i >= 0; i--) {
			Coordinate head = snakes[i].current;
			if (Math.abs(head.x - position.x) <= 1 && Math.abs(head.y - position.y) <= 1)
				DeleteSnake(snakes[i]);
		}
	}
	public boolean AvailabletoSnakeMove(Coordinate coordinate, Snake snake) {
		//result says can snake move that coordinate
		boolean result = game.isAvailableToMove(coordinate);
		if (!result) {
			result = IsFromAnotherSnake(coordinate, snake) != null;
		}
		return result;
	}
	private Snake IsFromAnotherSnake(Coordinate coordinate, Snake snake) {
		for (int i = 0; i < top; i++) {
			if (!snakes[i].Gettobedeleted()) {//snakes should not be marked as to be deleted
				//looks for head
				if (coordinate.x == snakes[i].current.x && coordinate.y == snakes[i].current.y)
					if (snakes[i] != snake)
						return snakes[i];
				//looks for body
				if (snakes[i].body.Contains(coordinate))
					if (snakes[i] != snake)
						return snakes[i];
			}
		}
		return null;
	}
	private void DeleteToBeDeletedOnes() {
		// checks for a trap around the head. FIX: direction list had (-1,-1) twice and no (1,1)
		int[][] directions = { {0, 0}, {0, 1}, {1, 0}, {0, -1}, {-1, 0}, {-1, 1}, {1, -1}, {-1, -1}, {1, 1} };
		for (int i = 0; i < top; i++) {
			for (int j = 0; j < directions.length; j++) {
				Coordinate tocheck = snakes[i].current.Add(new Coordinate(directions[j][0], directions[j][1]));
				for (int k = 0; k < game.player.trapPositions.length; k++) {
					if (tocheck.IsSame(game.player.trapPositions[k]))
						snakes[i].Kill();
				}
			}
		}
		// every marked snake is deleted exactly once (going backwards because of the swap with the last one)
		for (int i = top - 1; i >= 0; i--) {
			if (snakes[i].Gettobedeleted())
				DeleteSnake(snakes[i]);
		}
	}
	private void Playmove() {
		//plays move
		for (int i = 0; i < top; i++) {
			boolean flag = true;
			while (flag && !snakes[i].Gettobedeleted()) {//snakes should not be marked as to be deleted
				//if its stuck it reverses and skip move
				if (snakes[i].IsStuck()) {
					snakes[i].Reverse();
					//if still cannot move deletes it
					if (snakes[i].IsStuck()) {
						snakes[i].Kill();
					}
					flag = false;
				}
				else {
					//gets moverequest from the snake
					Coordinate moverequest = snakes[i].GetMoveRequest();
					Coordinate targetcoor = moverequest.Add(snakes[i].current);
					//if collide with snake than makes collision
					Snake tocheck = IsFromAnotherSnake(targetcoor, snakes[i]);
					if (tocheck != null) {
						snakes[i].Collide(tocheck, targetcoor);
						flag = false;
					}
					else if (game.isAvailableToMove(targetcoor)) {
						//play normally
						snakes[i].AcceptRequest();
						flag = false;
					}
					else 
						snakes[i].RejectRequest();
				}
			}
		}
		//lastly delete which ones are need to be deleted
		DeleteToBeDeletedOnes();
	}
}
