
package application;

import model.Board;
import model.Space;

import java.util.*;
import java.util.stream.Stream;

import static util.BoardTemplate.BOARD_TEMPLATE;
import static java.util.Objects.isNull;
import static java.util.Objects.nonNull;
import static java.util.stream.Collectors.toMap;

public class Main {

	private final static Scanner scanner = new Scanner(System.in);
	private static Board board;
	private final static int BOARD_LIMIT = 9;

	public static void main(String[] args) {
		final var positions = Stream.of(args).collect(toMap(k -> k.split(";")[0], v -> v.split(";")[1]));

		if (positions.isEmpty()) {
			int[][] puzzle = generateSudokuPuzzle();
			for (int i = 0; i < BOARD_LIMIT; i++) {
				for (int j = 0; j < BOARD_LIMIT; j++) {
					if (puzzle[i][j] == 0) {
						positions.put("%s,%s".formatted(i, j), "0,false");
					} else {
						positions.put("%s,%s".formatted(i, j), puzzle[i][j] + ",true");
					}
				}
			}
		}

		var option = -1;
		while (true) {
			System.out.println("Selecione uma das opções a seguir");
			System.out.println("1 - Iniciar um novo Jogo");
			System.out.println("2 - Colocar um novo número");
			System.out.println("3 - Remover um número");
			System.out.println("4 - Visualizar jogo atual");
			System.out.println("5 - Verificar status do jogo");
			System.out.println("6 - limpar jogo");
			System.out.println("7 - Finalizar jogo");
			System.out.println("8 - Sair");

			option = scanner.nextInt();

			switch (option) {
			case 1 -> startGame(positions);
			case 2 -> inputNumber();
			case 3 -> removeNumber();
			case 4 -> showCurrentGame();
			case 5 -> showGameStatus();
			case 6 -> clearGame();
			case 7 -> finishGame();
			case 8 -> System.exit(0);
			default -> System.out.println("Opção inválida, selecione uma das opções do menu");
			}
		}
	}

	private static void startGame(final Map<String, String> positions) {
		if (nonNull(board)) {
			System.out.println("O jogo já foi iniciado");
			return;
		}

		List<List<Space>> spaces = new ArrayList<>();
		for (int i = 0; i < BOARD_LIMIT; i++) {
			spaces.add(new ArrayList<>());
			for (int j = 0; j < BOARD_LIMIT; j++) {
				var positionConfig = positions.get("%s,%s".formatted(i, j));
				if (positionConfig == null) {
					spaces.get(i).add(new Space(0, false));
					continue;
				}
				var expected = Integer.parseInt(positionConfig.split(",")[0]);
				var fixed = Boolean.parseBoolean(positionConfig.split(",")[1]);
				var currentSpace = new Space(expected, fixed);
				spaces.get(i).add(currentSpace);
			}
		}

		board = new Board(spaces);
		System.out.println("O jogo está pronto para começar");
	}

	private static void inputNumber() {
		if (isNull(board)) {
			System.out.println("O jogo ainda não foi iniciado iniciado");
			return;
		}

		System.out.println("Informe a coluna que em que o número será inserido");
		var col = runUntilGetValidNumber(0, 8);
		System.out.println("Informe a linha que em que o número será inserido");
		var row = runUntilGetValidNumber(0, 8);
		System.out.printf("Informe o número que vai entrar na posição [%s,%s]\n", col, row);
		var value = runUntilGetValidNumber(1, 9);
		if (!board.changeValue(col, row, value)) {
			System.out.printf("A posição [%s,%s] tem um valor fixo\n", col, row);
		}
	}

	private static void removeNumber() {
		if (isNull(board)) {
			System.out.println("O jogo ainda não foi iniciado iniciado");
			return;
		}

		System.out.println("Informe a coluna que em que o número será inserido");
		var col = runUntilGetValidNumber(0, 8);
		System.out.println("Informe a linha que em que o número será inserido");
		var row = runUntilGetValidNumber(0, 8);
		if (!board.clearValue(col, row)) {
			System.out.printf("A posição [%s,%s] tem um valor fixo\n", col, row);
		}
	}

	private static void showCurrentGame() {
		if (isNull(board)) {
			System.out.println("O jogo ainda não foi iniciado iniciado");
			return;
		}

		var args = new Object[81];
		var argPos = 0;
		for (int i = 0; i < BOARD_LIMIT; i++) {
			for (var col : board.getSpaces()) {
				args[argPos++] = " " + ((isNull(col.get(i).getActual())) ? " " : col.get(i).getActual());
			}
		}
		System.out.println("Seu jogo se encontra da seguinte forma");
		System.out.printf((BOARD_TEMPLATE) + "\n", args);
	}

	private static void showGameStatus() {
		if (isNull(board)) {
			System.out.println("O jogo ainda não foi iniciado iniciado");
			return;
		}

		System.out.printf("O jogo atualmente se encontra no status %s\n", board.getStatus().getLabel());
		if (board.hasErrors()) {
			System.out.println("O jogo contém erros");
		} else {
			System.out.println("O jogo não contém erros");
		}
	}

	private static void clearGame() {
		if (isNull(board)) {
			System.out.println("O jogo ainda não foi iniciado iniciado");
			return;
		}

		System.out.println("Tem certeza que deseja limpar seu jogo e perder todo seu progresso?");
		var confirm = scanner.next();
		while (!confirm.equalsIgnoreCase("sim") && !confirm.equalsIgnoreCase("não")) {
			System.out.println("Informe 'sim' ou 'não'");
			confirm = scanner.next();
		}

		if (confirm.equalsIgnoreCase("sim")) {
			board.reset();
		}
	}

	private static void finishGame() {
		if (isNull(board)) {
			System.out.println("O jogo ainda não foi iniciado iniciado");
			return;
		}

		if (board.gameIsFineshed()) {
			System.out.println("Parabéns você concluiu o jogo");
			showCurrentGame();
			board = null;
		} else if (board.hasErrors()) {
			System.out.println("Seu jogo contém, erros, verifique seu board e ajuste");
		} else {
			System.out.println("Você ainda precisa preenhcer algum espaço");
		}
	}

	private static int runUntilGetValidNumber(final int min, final int max) {
		var current = scanner.nextInt();
		while (current < min || current > max) {
			System.out.printf("Informe um número entre %s e %s\n", min, max);
			current = scanner.nextInt();
		}
		return current;
	}

	private static int[][] generateSudokuPuzzle() {
		int[][] board = new int[BOARD_LIMIT][BOARD_LIMIT];
		fillDiagonalBlocks(board);
		solveSudoku(board);
		removeNumbers(board, 40);
		return board;
	}

	private static void fillDiagonalBlocks(int[][] board) {
		for (int i = 0; i < BOARD_LIMIT; i += 3) {
			fillBlock(board, i, i);
		}
	}

	private static void fillBlock(int[][] board, int row, int col) {
		List<Integer> nums = new ArrayList<>();
		for (int i = 1; i <= 9; i++)
			nums.add(i);
		Collections.shuffle(nums);
		int idx = 0;
		for (int r = 0; r < 3; r++) {
			for (int c = 0; c < 3; c++) {
				board[row + r][col + c] = nums.get(idx++);
			}
		}
	}

	private static boolean solveSudoku(int[][] board) {
		for (int row = 0; row < BOARD_LIMIT; row++) {
			for (int col = 0; col < BOARD_LIMIT; col++) {
				if (board[row][col] == 0) {
					for (int num = 1; num <= 9; num++) {
						if (isSafe(board, row, col, num)) {
							board[row][col] = num;
							if (solveSudoku(board))
								return true;
							board[row][col] = 0;
						}
					}
					return false;
				}
			}
		}
		return true;
	}

	private static boolean isSafe(int[][] board, int row, int col, int num) {
		for (int x = 0; x < BOARD_LIMIT; x++) {
			if (board[row][x] == num || board[x][col] == num)
				return false;
		}
		int startRow = row - row % 3;
		int startCol = col - col % 3;
		for (int r = 0; r < 3; r++) {
			for (int c = 0; c < 3; c++) {
				if (board[startRow + r][startCol + c] == num)
					return false;
			}
		}
		return true;
	}

	private static void removeNumbers(int[][] board, int count) {
		Random rand = new Random();
		while (count > 0) {
			int row = rand.nextInt(9);
			int col = rand.nextInt(9);
			if (board[row][col] != 0) {
				board[row][col] = 0;
				count--;
			}
		}
	}
}
