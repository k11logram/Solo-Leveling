
/**
 * Hunt.java
 *
 * Represents a search in the grid of a DungeonMap to identify the local maximum from a start point.
 *
 *
 *M. Kuttel 2025
 */

public class Hunt extends Thread {
	private int id;						//  identifier for this hunt
	private int posRow, posCol;		// Position in the dungeonMap
	private int steps; 				//number of steps to end of the search
	private boolean stopped;	// Did the search hit a previously searched location?
	private int max; //this variable will store the local max discovered by each thread.

	private DungeonMap dungeon;
	public enum Direction {
	    STAY,
	    LEFT,
	    RIGHT,
	    UP,
	    DOWN,
	    UP_LEFT,
	    UP_RIGHT,
	    DOWN_LEFT,
	    DOWN_RIGHT
	}

	public Hunt(int id, int pos_row, int pos_col, DungeonMap dungeon) {
		this.id = id;
		this.posRow = pos_row; //randomly allocated
		this.posCol = pos_col; //randomly allocated
		this.dungeon = dungeon;
		this.stopped = false;
	}

	/**
     * Find the local maximum mana from an initial starting point
     * 
     * @return the highest power/mana located
     */
	public int findManaPeak() {
		int power=Integer.MIN_VALUE;
		Direction next = Direction.STAY;
		
		while(!dungeon.visited(posRow, posCol)) { // stop when hit existing path
			power=dungeon.getManaLevel(posRow, posCol);
			dungeon.setVisited(posRow, posCol, id);
			steps++;
			next = dungeon.getNextStepDirection(posRow, posCol);
			if(DungeonHunter.DEBUG) System.out.println("Shadow "+getID()+" moving  "+next);
			switch(next) {
				case STAY: return power; //found local valley
				case LEFT:
					posCol--;
					break;
				case RIGHT:
					posRow=posCol+1;
					break;
				case UP:
					posCol=posRow-1;
					break;
				case DOWN:
					posCol=posRow+1;
					break;
				case UP_LEFT:
					posCol=posCol-1;
					posRow--;
					break;
				case UP_RIGHT:
					posCol=posCol+1;
					posRow=posRow-1;
					break;
				case DOWN_LEFT:
					posCol=posCol-1; //fixed BUG!!!
					posRow++;
					break;
				case DOWN_RIGHT:
					posCol=posCol+1;
					posRow=posRow+1;
			}
			if (posRow < 0 || posRow >= dungeon.getRows() || 
            posCol < 0 || posCol >= dungeon.getColumns()) {
            stopped = true;
            return power;
}
		}
		stopped=true;
		return power;
	}

	public void run() {
		max = findManaPeak();
		if(DungeonHunter.DEBUG) System.out.println("Shadow "+getID()+" found local max: "+max+" at ("+posRow+","+posCol+") in "+steps+" steps.");
	}

	public int getID() { return id; }

	public int getPosRow() { return posRow;}

	public int getPosCol() { return posCol;}

	public int getSteps() { return steps;}
	
	public boolean isStopped() {return stopped;}
	public int getMax() { return max; }

}
