package pbb_project2;

// sorted (descending by score) linked list used by the high score table
public class DLL {
	private DLL next;
	private String playername;
	private int score;
	public DLL() {
		score = Integer.MIN_VALUE;
		playername = null;
		next = null;
	}
	public DLL(String playername, int score) {
		this.playername = playername;
		this.score = score;
	}
	public void AddElement(String playername, int score) {
		if (this.playername == null) {
			this.playername = playername;
			this.score = score;
			return;
		}
		// FIX: a bigger score has to go BEFORE this node (old code inserted it after, so the order was wrong)
		if (score > this.score) {
			DLL moved = new DLL(this.playername, this.score);
			moved.next = this.next;
			this.playername = playername;
			this.score = score;
			this.next = moved;
			return;
		}
		if (next == null)
			next = new DLL(playername, score);
		else
			next.AddElement(playername, score);
	}
	public String GetStringForm() {
		String result = "";
		if (playername == null)
			return result;
		result = playername + " " + score;
		if (next == null)
			return result;
		return result + "\n" + next.GetStringForm();
	}
}
