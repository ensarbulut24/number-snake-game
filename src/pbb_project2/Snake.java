package pbb_project2;

import java.util.Random;

public class Snake {
	private Random random = new Random();
	private boolean decidetoturn = false;
	private int randommove = 0;
	
	SLL body = new SLL();
	
	private boolean tobedeleted = false;
	
	private Coordinate moveinprocess;
	private Coordinate lastmove;
	private Coordinate target = null;
	
	Coordinate current;
	SnakeController controller;
	public Snake(Coordinate location, SnakeController controller) {
		current = location.Copy();
		this.controller = controller;
		FindRandomTarget();
	}
	public void Kill() {
		tobedeleted = true;
	}
	public boolean Gettobedeleted() {
		return tobedeleted;
	}
	private static int Sign(int input) {
		if (input > 0)
			return 1;
		if (input < 0)
			return -1;
		return 0;
	}
	private static boolean IsTreasure(char c) {
		return c == '1' || c == '2' || c == '3';
	}
	public boolean IsStuck() {
		if (lastmove == null) 
		{
			boolean result = !controller.AvailabletoSnakeMove(current.Add(new Coordinate(0, 1)), this);
			result = result && !controller.AvailabletoSnakeMove(current.Add(new Coordinate(0, -1)), this);
			result = result && !controller.AvailabletoSnakeMove(current.Add(new Coordinate(1, 0)), this);
			result = result && !controller.AvailabletoSnakeMove(current.Add(new Coordinate(-1, 0)), this);
			return result;
		}
		boolean result = !controller.AvailabletoSnakeMove(current.Add(lastmove), this);
		result = result && !controller.AvailabletoSnakeMove(current.Add(lastmove.TurnLeft()), this);
		result = result && !controller.AvailabletoSnakeMove(current.Add(lastmove.TurnRight()), this);
		return result;
	}
	
	public void Reverse() { //reverses snake
		Coordinate tempp = current.Copy();
		lastmove = null;
		SLLNode toprocess = body.headnode;
		Coordinate toassign = tempp;
		while (toprocess != null) 
		{
			Coordinate temp = toprocess.location;
			toprocess.location = toassign;
			toassign = temp;
			toprocess = toprocess.GetNext();
		}
		current = toassign;
		body.Reverse();
	}
	
	public Coordinate GetMoveRequest() {
		//if there is no target (or it has been eaten) finds a new target
		// FIX: the target was never renewed, so snakes created at the beginning walked to (0,0) forever
		if (target == null || !IsTreasure(controller.game.board.GetCoor(target)))
			FindRandomTarget();
		//if it has played any move
		if (lastmove != null) {
			if (randommove == 0 && target != null) {
				//goes to the target
				int dx = Sign(target.x - current.x);
				int dy = Sign(target.y - current.y);
				if (dx != 0)
					moveinprocess = new Coordinate(dx, 0);
				else
					moveinprocess = new Coordinate(0, dy);
				return moveinprocess;
			}
			// FIX: randommove was never decreased, so a snake stayed in random mode forever
			if (randommove > 0)
				randommove--;
			//chooses from 3 direction (%80 goes same way)
			int randomnumber = random.nextInt(100);
			if ((randomnumber < 80 && !decidetoturn)||randomnumber < 1) {
				moveinprocess = lastmove.Copy();
				return moveinprocess;
			}
			decidetoturn = true;
			randomnumber = random.nextInt(100);
			if (randomnumber < 50){
				moveinprocess = lastmove.TurnRight();
				return moveinprocess;
			}
			moveinprocess = lastmove.TurnLeft();
			return moveinprocess;
		}
		//if it has not played a move it plays random 4 direction
		int randomint = random.nextInt(4);
		if (randomint == 0)
			moveinprocess = new Coordinate(0, 1);
		else if (randomint == 1)
			moveinprocess = new Coordinate(0, -1);
		else if (randomint == 2)
			moveinprocess = new Coordinate(1, 0);
		else
			moveinprocess = new Coordinate(-1, 0);
		return moveinprocess;
	}
	public void AcceptRequest() {
		//plays last move
		decidetoturn = false;
		lastmove = moveinprocess;
		Coordinate tempp = current.Copy();
		current = current.Add(lastmove);
		char currentdata = controller.game.board.GetCoor(current);
		if (currentdata == '1' || currentdata == '2' || currentdata == '3') 
		{
			//eats that treasure
			body.Add(tempp, currentdata);
			controller.game.board.SetCoor(current, ' ');
			if (currentdata == '1') {
				controller.game.computer.computer_score += 1;
			}
			else if (currentdata == '2') {
				controller.game.computer.computer_score += 4;
			}
			else {
				controller.game.computer.computer_score += 16;
			}
		}
		else 
		{
			//pushes its body
			SLLNode toprocess = body.headnode;
			Coordinate toassign = tempp;
			while (toprocess != null) 
			{
				Coordinate temp = toprocess.location;
				toprocess.location = toassign;
				toassign = temp;
				toprocess = toprocess.GetNext();
			}
		}
		if (currentdata == '@') {
			controller.game.board.SetCoor(current, ' ');
			controller.game.computer.computer_score += 10;
		}
	}
	
	private SLL SplitFrom(SLLNode node) {
		//makes previous next null and returns node as SLL
		SLLNode headnode = body.headnode;
		if (node == null || headnode == null)
			return null;

		if (headnode == node) {
			SLL newList = new SLL(headnode); 
			body.headnode = null; 
			return newList;
		}

		SLLNode temp = headnode;
		while (temp != null && temp.GetNext() != null) {
			if (temp.GetNext() == node) {
				SLL newList = new SLL(node);      
				temp.SetNext(null);              
				return newList;
			}
			temp = temp.GetNext();
		}

		return null;
	}
	
	private void Combine(Snake other , Coordinate collisioncoordinate) {
		//some precalculations
		int totalsize = body.Size() + other.body.Size();
		int toaddstart = 0;
		SLLNode tocheck = other.body.headnode;
		if (tocheck == null)
			return;
		// direction from the head of the other snake to its first body part
		Coordinate lastdirection = tocheck.location.Minus(other.current);
		// FIX: the condition used '&&' so it stopped as soon as x OR y matched (wrong node).
		// It has to go on until BOTH x and y are the collision coordinate.
		while (tocheck != null && !(tocheck.location.x == collisioncoordinate.x 
				&& tocheck.location.y == collisioncoordinate.y)) {
			toaddstart++;
			SLLNode temp = tocheck;
			tocheck = tocheck.GetNext();
			if (tocheck != null)
				lastdirection = tocheck.location.Minus(temp.location);
		}
		if (tocheck == null)
			return;
		SLL otherbody =  new SLL(other.body.headnode);
		SLL thisbody = new SLL(body.headnode);
		SLL lastpart = new SLL(tocheck.GetNext());
		tocheck.SetNext(null);
		tobedeleted = true;
		int targetsize = totalsize - toaddstart - 1;
		SLL coordinatestoadd = new SLL();
		SLL alladdedcoordinates = new SLL();
		Coordinate lastcoor = tocheck.location;
		//finding way to add remaining parts
		while (coordinatestoadd.Size() < targetsize) {
			// tries every possible way
			int triedways = 0;
			Coordinate coortocheck = lastcoor.Add(lastdirection);
			boolean iscontains = controller.game.isAvailableToMove(coortocheck) 
					&& !alladdedcoordinates.Contains(coortocheck);
			while (triedways < 4 && !iscontains) {
				lastdirection = lastdirection.TurnRight();
				triedways++;
				coortocheck = lastcoor.Add(lastdirection);
				iscontains = controller.game.isAvailableToMove(coortocheck) 
						&& !alladdedcoordinates.Contains(coortocheck);
			}
			// FIX: it used 'triedways == 4', which also fired when the 4th direction was free
			if (!iscontains) {
				//if all ways are closed
				//if there is no way to add that much part both disappear
				if (coordinatestoadd.headnode == null) {
					other.tobedeleted = true;
					return;
				}
				coordinatestoadd.RemoveFirst();
				if (coordinatestoadd.headnode != null)
					lastcoor = coordinatestoadd.headnode.location;
				else 
					lastcoor = tocheck.location;
			}
			else {
				lastcoor = coortocheck;
				coordinatestoadd.Add(lastcoor, '-');
				alladdedcoordinates.Add(lastcoor, '-');
			}
		}
		//execute precalculations
		otherbody.Reverse();
		thisbody.Reverse();
		lastpart.Reverse();
		coordinatestoadd.Reverse();
		SLL newbody = new SLL();
		// execute results
		while (coordinatestoadd.Size() > 0) {
			if (lastpart.Size() > 0) {
				newbody.Add(coordinatestoadd.headnode.location, lastpart.headnode.value);
				lastpart.RemoveFirst();
			}
			else if (thisbody.Size() > 0){
				newbody.Add(coordinatestoadd.headnode.location, thisbody.headnode.value);
				thisbody.RemoveFirst();
			}
			else {
				break;
			}
			coordinatestoadd.RemoveFirst();
		}
		newbody.Reverse();
		while (otherbody.Size() > 0) {
			newbody.Add(otherbody.headnode.location, otherbody.headnode.value);
			otherbody.RemoveFirst();
		}
		other.body = newbody;
	}
	
	public void Collide(Snake snake , Coordinate collisioncoordinate) {
		if(snake.current.x == collisioncoordinate.x && snake.current.y == collisioncoordinate.y) {
			//delete both
			tobedeleted = true;
			snake.tobedeleted = true;
			return;
		}
		SLLNode colNode = snake.body.getData(collisioncoordinate);
		if (colNode == null)
			return;
		if(colNode.value == '1') {
			//combining
			Combine(snake, collisioncoordinate);
		}
		else if(colNode.value == '2' || colNode.value == '3') {
			// splitting
			SLLNode rest = colNode.GetNext();
			snake.SplitFrom(colNode);
			// FIX: the new snake's head is the collision node, its body is only the part AFTER it
			// (before, the collision node was in the body too, so the head was duplicated)
			Snake addedsnake = controller.AddSnake(colNode.location.Copy());
			if (addedsnake != null) {
				addedsnake.body = new SLL(rest);
				addedsnake.Reverse();
			}
			this.Reverse();
		}
	}
	public void RejectRequest() {
		//enters randommode if it does not in randommode
		if (randommove == 0)
			randommove += 20;
	}
	// FIX: old version had its try counter outside the loop (could loop forever when no treasure is left)
	private void FindRandomTarget() {
		Board b = controller.game.board;
		if (b == null)
			return;
		int count = 0;
		for (int y = 0; y < b.GetHeight(); y++)
			for (int x = 0; x < b.GetWidth(); x++)
				if (IsTreasure(b.GetCoor(new Coordinate(x, y))))
					count++;
		if (count == 0) {
			target = null;
			return;
		}
		int pick = random.nextInt(count);
		for (int y = 0; y < b.GetHeight(); y++) {
			for (int x = 0; x < b.GetWidth(); x++) {
				if (IsTreasure(b.GetCoor(new Coordinate(x, y)))) {
					if (pick == 0) {
						target = new Coordinate(x, y);
						return;
					}
					pick--;
				}
			}
		}
	}
	public SLL getBody() {
	    return body;
	}
}
