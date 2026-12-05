package pbb_project2;


import java.awt.Color;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.Random;

import enigma.console.TextAttributes;

public class Board {
	private char[][] map; // only treasures, traps and walls
	public Queue queue = new Queue(100);
	private long timer;
	private Random rnd = new Random();
	
	private NumberSnake game;
	
	public int GetWidth() {
		return map[0].length;
	}
	public int GetHeight() {
		return map.length;
	}
	public boolean IsInside(Coordinate coor) {
		return coor.y >= 0 && coor.y < map.length && coor.x >= 0 && coor.x < map[0].length;
	}
	// FIX: out of range coordinates are treated as wall instead of throwing ArrayIndexOutOfBounds
	public char GetCoor(Coordinate coor) {
		if (!IsInside(coor))
			return '#';
		return map[coor.y][coor.x];
	}
	public void SetCoor(Coordinate coor, char set) {
		if (IsInside(coor))
			map[coor.y][coor.x] = set;
	}

	public Board(NumberSnake game) {
		this.game = game;
		loadMap("map.txt");
		inputQueue();
		displayInputQueue();
	}
	public boolean TimeElapse(long elapsedtime) {
		timer += elapsedtime;
		if (timer > 1000) {
			timer -= 1000;
			InputFromQueue();
			displayInputQueue();
			return true;
		}
		return false;
	}
	private void loadMap(String fileName) {
		try {
			BufferedReader br = new BufferedReader(new FileReader(fileName));
			String line;
			int y = 0;
			int maxLength = 0;

			while ((line = br.readLine()) != null) {
				if (line.length() > maxLength) {
					maxLength = line.length();
				}
				y++;
			}
			br.close();

			map = new char[y][maxLength];

			br = new BufferedReader(new FileReader(fileName));
			y = 0;

			while ((line = br.readLine()) != null) {
				for (int x = 0; x < maxLength; x++) {
					if (x < line.length()) {
						map[y][x] = line.charAt(x);
					} else {
						map[y][x] = ' ';
					}
				}
				y++;
			}
			br.close();

		} catch (IOException e) {
			throw new RuntimeException("Could not load map: " + e.getMessage(), e);
		}
		for(int i = 0; i < 30; i++) {
			firstElements();
		}
	}
	// picks a random item with the given probabilities
	private char RandomItem() {
		int x = rnd.nextInt(100) + 1;
		if (x <= 50) return '1';
		if (x <= 75) return '2';
		if (x <= 88) return '3';
		if (x <= 97) return '@';
		return 'S';
	}

	private void inputQueue() {
		for (int i = 0; i < 15; i++) {
			queue.enqueue(RandomItem());
		}
	}
	private void PrintAt(int x, int y, String text) {
		for (int i = 0; i < text.length(); i++)
			game.cn.getTextWindow().output(x + i, y, text.charAt(i));
	}
	private void displayInputQueue() {
		int startX = 61;
		int startY = 2;
		PrintAt(startX, startY, "Input");
		PrintAt(startX, startY + 1, "<<<<<<<<<<<<<<<");
		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < 15; i++) {
			Object o = queue.get(i);
			sb.append(o == null ? ' ' : (Character) o);
		}
		PrintAt(startX, startY + 2, sb.toString());
		PrintAt(startX, startY + 3, "<<<<<<<<<<<<<<<");
	}
	// finds an empty cell (not wall / treasure / player / computer / snake)
	private Coordinate FindEmptyCell(boolean awayFromPlayer) {
		int refx = 5, refy = 5;
		if (game.player != null) {
			refx = game.player.position.x;
			refy = game.player.position.y;
		}
		for (int t = 0; t < 100000; t++) {
			int x = rnd.nextInt(GetWidth());
			int y = rnd.nextInt(GetHeight());
			if (map[y][x] != ' ')
				continue;
			Coordinate c = new Coordinate(x, y);
			if (game.player != null && game.computer != null && !game.isAvailableToMove(c))
				continue;
			if (awayFromPlayer && Math.abs(x - refx) + Math.abs(y - refy) < 6)
				continue;
			return c;
		}
		return null;
	}
	private void InputFromQueue(){
		char ch = (Character) queue.peek();
		if (ch == 'S') {
			Coordinate c = FindEmptyCell(true);
			if (c != null)
				game.snakecontroller.AddSnake(c);
		}
		else {
			Coordinate c = FindEmptyCell(false);
			if (c != null)
				map[c.y][c.x] = ch;
		}
		queue.dequeue();
		UpdateQueue();
	}

	public void displayTimer(int time) {
		game.cn.getTextWindow().setCursorPosition(61, 8);
		System.out.print("Time    : " + time + "   ");
	}

	public void printMap() {
		for (int y = 0; y < map.length; y++) {
			for (int x = 0; x < map[y].length; x++) {
				char c = map[y][x];
				if (c == '\u0000') c = ' ';
				TextAttributes ta;
				if (c == '#') {
					ta = new TextAttributes(Color.blue, new Color(165,42,42));
				}
				else if (c == '1' || c == '2' || c == '3'){
					ta = new TextAttributes(Color.yellow, Color.black);
				}
				else if (c == '=') {
					ta = new TextAttributes(Color.red, Color.black);
				}
				else {
					ta = new TextAttributes(Color.white, Color.black);
				}
				game.cn.getTextWindow().output(x, y, c, ta);
			}
		}
	}
	
	public void UpdateQueue() {
		queue.enqueue(RandomItem());
	}
	// places one random item at the beginning of the game
	public void firstElements() {
		char inp = RandomItem();
		Coordinate c = FindEmptyCell(inp == 'S');
		if (c == null)
			return;
		if (inp == 'S')
			game.snakecontroller.AddSnake(c);
		else
			map[c.y][c.x] = inp;
	}
}
