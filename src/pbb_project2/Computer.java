package pbb_project2;
import java.util.Random;

public class Computer {
	private static final char DOT = '\u00B7';
	NumberSnake game;//link to the game
	private Random random = new Random();
	private Coordinate target = new Coordinate(0,0);
	Coordinate current;
	private Coordinate[] path = new Coordinate[0];
	private int pathLen = 0;
	private int pathPos = 0;
	private long timer = 0;
	public int computer_score = 0; // FIX: was 200 (leftover from testing)
	
	public Computer(Coordinate start , NumberSnake game) {
		current = start;
		this.game = game;
	}
	public Coordinate GetTarget() {
		return target.Copy();
	}
	private boolean IsTreasure(char c) {
		return c == '1' || c == '2' || c == '3';
	}
	public boolean TimeElapse(long elapsedtime) {
		//result says does the map changed
		timer += elapsedtime;
		if (timer > 400) {
			timer -= 400;
			PlayMove();
			//collecting treasure
			char c = game.board.GetCoor(current);
			if (c == DOT) {
				game.board.SetCoor(current, ' ');
			}
			else if (c == '1') {
				computer_score += 1;
				game.board.SetCoor(current, ' ');
			}
			else if (c == '2') {
				computer_score += 4;
				game.board.SetCoor(current, ' ');
			}
			else if (c == '3') {
				computer_score += 16;
				game.board.SetCoor(current, ' ');
			}
			else if (c == '@') {
				computer_score += 50;
				game.board.SetCoor(current, ' ');
			}
			return true;
		}
		return false;
	}
	// FIX: breadth first search -> shortest path. The old DFS gave very long paths and,
	// after backtracking to an empty path, forgot the start cell so it could miss routes.
	private void findPath(Coordinate targetCoordinate) {
		pathLen = 0;
		pathPos = 0;
		int w = game.board.GetWidth();
		int h = game.board.GetHeight();
		path = new Coordinate[w * h];
		int[][] direction = new int[h][w];
		boolean[][] seen = new boolean[h][w];
		int[] dx = {1, 0, -1, 0};
		int[] dy = {0, 1, 0, -1};
		Queue q = new Queue(w * h + 1);
		q.enqueue(current.Copy());
		seen[current.y][current.x] = true;
		boolean found = false;
		while (!q.isEmpty() && !found) {
			Coordinate c = (Coordinate) q.dequeue();
			for (int d = 0; d < 4 && !found; d++) {
				Coordinate n = new Coordinate(c.x + dx[d], c.y + dy[d]);
				if (!game.board.IsInside(n) || seen[n.y][n.x])
					continue;
				if (!game.isAvailableToMove(n))
					continue;
				seen[n.y][n.x] = true;
				direction[n.y][n.x] = d;
				q.enqueue(n);
				if (n.x == targetCoordinate.x && n.y == targetCoordinate.y)
					found = true;
			}
		}
		if (!found)
			return;
		//walks back from the target to build the path
		Stack s = new Stack(w * h);
		int x = targetCoordinate.x;
		int y = targetCoordinate.y;
		while (x != current.x || y != current.y) {
			s.Push(new Coordinate(x, y));
			int d = direction[y][x];
			x -= dx[d];
			y -= dy[d];
		}
		while (!s.isEmpty())
			path[pathLen++] = (Coordinate) s.Pop();
	}
	private void ClearPathDots() {
		for (int i = pathPos; i < pathLen; i++) {
			if (game.board.GetCoor(path[i]) == DOT)
				game.board.SetCoor(path[i], ' ');
		}
	}
	private void ShowPath() {
		for (int i = pathPos; i < pathLen; i++) {
			if (game.board.GetCoor(path[i]) == ' ')
				game.board.SetCoor(path[i], DOT);
		}
	}
	private void PlayMove() {
		//if target has been eaten or reached, finds a new one
		if (!IsTreasure(game.board.GetCoor(target)) || pathPos >= pathLen) {
			ClearPathDots();
			pathLen = 0;
			pathPos = 0;
			if (!findRandomTarget())
				return;
			findPath(target);
			// if there is no way to go it waits for 1 computer tick
			if (pathLen == 0)
				return;
		}
		Coordinate next = path[pathPos];
		if (game.isAvailableToMove(next)) {
			current = next.Copy();
			pathPos++;
		}
		else {
			//something (a snake) is in the way, calculates again next tick
			ClearPathDots();
			pathLen = 0;
			pathPos = 0;
			return;
		}
		ShowPath();
	}
	
	// picks one of the treasures on the map randomly (no endless random tries)
	private boolean findRandomTarget() {
		int w = game.board.GetWidth();
		int h = game.board.GetHeight();
		int count = 0;
		for (int y = 0; y < h; y++)
			for (int x = 0; x < w; x++)
				if (IsTreasure(game.board.GetCoor(new Coordinate(x, y))))
					count++;
		if (count == 0)
			return false;
		int pick = random.nextInt(count);
		for (int y = 0; y < h; y++) {
			for (int x = 0; x < w; x++) {
				if (IsTreasure(game.board.GetCoor(new Coordinate(x, y)))) {
					if (pick == 0) {
						target = new Coordinate(x, y);
						return true;
					}
					pick--;
				}
			}
		}
		return false;
	}
}
