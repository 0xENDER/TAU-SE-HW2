package il.ac.tau.cs.software1.pacman;

import java.io.*;
import java.util.*;

public class PacmanSceneReader {
	// Notice that the inconsistency of the rendering (bonus-wise)
	// starts from the line the player initially spawns in - 
	// and specifically from the moment other items are rendered after the player.
	// To combat this, we must render the player last!
	private static PacmanGridComponent playerLoc = null;

	public static List<PacmanGameObject> readScene(String filepath) {
		List<PacmanGameObject> objects = new ArrayList<>();
		
		BufferedReader reader;
		
		try {
			reader = new BufferedReader(new FileReader(filepath));
			String line = reader.readLine();
			int row = 0;
			while (line != null) {
				PacmanSceneReader.parseLine(line, row, objects);
				line = reader.readLine();
				row++;
			}
			reader.close();
			
		} catch (IOException e) {
			e.printStackTrace();
		}

		// Render the player last!
		objects.add(PacmanObjectFactory.spawnPlayer(playerLoc));

		return objects;
	}
	
	private static void parseLine(String line, int row, List<PacmanGameObject> objects) {
		for (int col = 0; col < line.length(); col++)
			PacmanSceneReader.parseChar(line.charAt(col), row, col, objects);
	}
	
	private static void parseChar(char c, int row, int col, List<PacmanGameObject> objects) {
		PacmanGridComponent location = new PacmanGridComponent(col, PacmanConstants.gridHeight - 1 - row);
		
		if (c == 'x')
			objects.add(PacmanObjectFactory.spawnObstacle(location));
		else if (c == 'P')
			playerLoc = location;
		else if (c == '+')
			objects.add(PacmanObjectFactory.spawnBonusDot(location));
		
	};

}
