package service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import model.Board;
import model.GameStatusEnum;
import model.Space;

public class BoardService {

	private final static int BOARD_LIMIT = 9;

	private final Board board;

	public BoardService(final Map<String, String> gameConfig) {
		this.board = new Board(initBoard(gameConfig));

	}

	public List<List<Space>> getSpaces(){
		return this.board.getSpaces();
	}
	
	public void reset() {
		this.board.reset();
	}
	
	public boolean hasErrors() {
		return board.hasErrors();
	}
	
	public GameStatusEnum getStatus() {
		return board.getStatus();
	}
	
	public boolean gameIsFinished() {
		return board.gameIsFineshed();
	}
	
	private List<List<Space>> initBoard(Map<String, String> gameConfig) {
	    List<List<Space>> spaces = new ArrayList<>();
	    java.util.Random random = new java.util.Random();

	    for (int i = 0; i < BOARD_LIMIT; i++) {
	        spaces.add(new ArrayList<>());
	        for (int j = 0; j < BOARD_LIMIT; j++) {
	            var positionConfig = gameConfig.get("%s,%s".formatted(i, j));
	            if (positionConfig != null) {
	                var expected = Integer.parseInt(positionConfig.split(",")[0]);
	                var fixed = Boolean.parseBoolean(positionConfig.split(",")[1]);
	                spaces.get(i).add(new Space(expected, fixed));
	            } else {
	                if (random.nextDouble() < 0.3) {
	                    int num = random.nextInt(9) + 1;
	                    spaces.get(i).add(new Space(num, true));
	                } else {
	                    spaces.get(i).add(new Space(0, false));
	                }
	            }
	        }
	    }
	    return spaces;
	}
}
