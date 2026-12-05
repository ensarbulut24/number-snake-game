package pbb_project2;

import java.io.File;
import java.io.FileWriter;
import java.util.Scanner;


public class HighScoreTable {
	// FIX: read and write now use the SAME file (before: read src/pbb_project2/..., write src/...)
	private static final String FILE_NAME = "HighScoreTable.txt";
	private NumberSnake game;
	public HighScoreTable(int score, NumberSnake game) throws Exception{
		this.game = game;
		HighScoreTablee(score);
	}
	private void ClearScreen() {
		StringBuilder blank = new StringBuilder();
		for (int i = 0; i < 99; i++)
			blank.append(' ');
		for (int y = 0; y < 30; y++) {
			game.cn.getTextWindow().setCursorPosition(0, y);
			System.out.print(blank);
		}
		game.cn.getTextWindow().setCursorPosition(0, 0);
	}
	private void HighScoreTablee(int score) throws Exception{
		ClearScreen();
		System.out.println("Your score: " + score);
		System.out.println("Write Your Name");
		Scanner scanner = new Scanner(System.in);
		String playername = scanner.nextLine().trim();
		if (playername.length() == 0)
			playername = "Player";
		
		DLL players = new DLL();
		File file = new File(FILE_NAME);
		// FIX: empty / missing file no longer crashes
		if (file.exists()) {
			Scanner filescanner = new Scanner(file);
			while (filescanner.hasNextLine()) {
				String line = filescanner.nextLine().trim();
				if (line.length() == 0 || line.equals("High Score Table"))
					continue;
				// FIX: the score is the last word, everything before it is the name (names with spaces work)
				int index = line.lastIndexOf(' ');
				if (index <= 0)
					continue;
				try {
					int namescore = Integer.parseInt(line.substring(index + 1));
					players.AddElement(line.substring(0, index), namescore);
				} catch (NumberFormatException e) {
					// ignore broken line
				}
			}
			filescanner.close();
		}
		players.AddElement(playername, score);
		
		FileWriter writer = new FileWriter(FILE_NAME, false);
		writer.write("High Score Table\n");
		writer.write(players.GetStringForm() + "\n");
		writer.close();
		
		ClearScreen();
		System.out.println("New High Score Table");
		System.out.println(players.GetStringForm());
	}
}
