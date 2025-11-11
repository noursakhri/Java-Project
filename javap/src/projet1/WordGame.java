package javap;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Timer;  
import java.util.TimerTask;
import java.util.Scanner;

public class WordGame {
    private static final int TIMER_DURATION = 240000; 
    private static final int MAX_WORDS_PER_PLAYER = 2;
    private static final int MAX_ROUNDS = 3;
    private int currentRound;
    private String winnerName;

    private Timer timer;

    private PlayerWindow player1Window;
    private PlayerWindow player2Window;
    private GameWindow gameWindow;

    private List<String> dictionary;
    private int currentPlayerIndex;
    private int wordsCorrectPlayer1;
    private int wordsCorrectPlayer2;
    private long startTime;

    public WordGame() {
        initializeDictionary();
        initializeUI();
        initializeGame();
    }

    private void initializeDictionary() {
        dictionary = new ArrayList<>();
        try (Scanner scanner = new Scanner(WordGame.class.getResourceAsStream("french_dictionary.txt"), StandardCharsets.UTF_8)) {
            while (scanner.hasNext()) {
                dictionary.add(scanner.next().toUpperCase());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    private void initializeUI() {
        player1Window = new PlayerWindow("Player 1");
        player2Window = new PlayerWindow("Player 2");

        List<Character> lettersPlayer1 = generateRandomLetters();
        List<Character> lettersPlayer2 = generateRandomLetters();

        gameWindow = new GameWindow("Game for Player 1", lettersPlayer1, e -> handleButtonClick(e));
        GameWindow gameWindowPlayer2 = new GameWindow("Game for Player 2", lettersPlayer2, e -> handleButtonClick(e));

        player1Window.addSubmitListener(e -> handlePlayerSubmit(player1Window));
        player2Window.addSubmitListener(e -> handlePlayerSubmit(player2Window));

        gameWindow.setButtonClickListener(e -> handleButtonClick(e));
        gameWindowPlayer2.setButtonClickListener(e -> handleButtonClick(e));

        player1Window.setVisible(true);
        player2Window.setVisible(false);
        gameWindow.setVisible(true);
        gameWindowPlayer2.setVisible(false);
    }





    private List<Character> generateRandomLetters() {
        List<Character> letters = new ArrayList<>();
        int vowelsCount = 3;
        int consonantsCount = 2;
        int otherConsonantsCount = 1; 

        for (int i = 0; i < vowelsCount; i++) {
            letters.add('A');
            letters.add('O');
            letters.add('U');
        }
        for (int i = 0; i < vowelsCount; i++) {
            letters.add('A');
            letters.add('O');
            letters.add('U');
        }
        for (int i = 0; i < vowelsCount; i++) {
            letters.add('A');
            letters.add('O');
            letters.add('U');
        }

        for (int i = 0; i < consonantsCount; i++) {
            letters.add('Y');
            letters.add('E');
            letters.add('I');
        }
        for (int i = 0; i < consonantsCount; i++) {
            letters.add('Y');
            letters.add('E');
            letters.add('I');
        }

        for (int i = 0; i < otherConsonantsCount; i++) {
            letters.add('B');
            letters.add('C');
            letters.add('D');
            letters.add('F');
            letters.add('G');
            letters.add('H');
            letters.add('J');
            letters.add('K');
            letters.add('L');
            letters.add('M');
            letters.add('N');
            letters.add('P');
            letters.add('Q');
            letters.add('R');
            letters.add('S');
            letters.add('T');
            letters.add('V');
            letters.add('W');
            letters.add('X');
            letters.add('Z');
        }

        Collections.shuffle(letters);
        return letters.subList(0, 20); 
    }


    private void initializeGame() {
        currentPlayerIndex = 0;
        wordsCorrectPlayer1 = 0;
        wordsCorrectPlayer2 = 0;
        currentRound = 0; 

        timer = new Timer();
    }

    private void handleButtonClick(ActionEvent e) {
        char clickedLetter = gameWindow.getClickedLetter(e);
        gameWindow.disableLetterButton(clickedLetter);
        player1Window.addLetter(clickedLetter);
        player2Window.addLetter(clickedLetter);
    }

    private void handlePlayerSubmit(PlayerWindow playerWindow) {
        String playerName = playerWindow.getPlayerName();
        String word = playerWindow.proposeWord();
    
        if (!playerName.isEmpty() && !word.isEmpty()) {
            if (isValidWord(word)) {
                if (currentPlayerIndex == 0) {
                    wordsCorrectPlayer1++;
                } else {
                    wordsCorrectPlayer2++;
                }
                JOptionPane.showMessageDialog(null, "Correct word!");
            } else {
                JOptionPane.showMessageDialog(null, "Incorrect word!");
            }
        } else {
            JOptionPane.showMessageDialog(null, "Please enter both name and word!");
            return; 
        }
    
        if (currentPlayerIndex == 0) {
            currentPlayerIndex = 1;
            player2Window.setVisible(true);
            player1Window.setVisible(false);
            player2Window.resetWordArea();
        } else {
            currentPlayerIndex = 0;
            player1Window.setVisible(true);
            player2Window.setVisible(false);
            player1Window.resetWordArea();
            currentRound++;

        }
    
        if (currentRound < MAX_ROUNDS) { 
            
            startRound();
        } else {
            endGame();
        }
    }
    

    private boolean isValidWord(String word) {
        return dictionary.contains(word);
    }

    private void startRound() {
    	
        startTime = System.currentTimeMillis();
        gameWindow.enableAllLetterButtons();
        timer.schedule(new TimerTask() {
            @Override
            public void run() {
                
                JOptionPane.showMessageDialog(null, "Time's up!");
                handlePlayerSubmit(currentPlayerIndex == 0 ? player1Window : player2Window);
            }
        }, TIMER_DURATION);
        gameWindow.setVisible(true);
    }

    private void endGame() {
        timer.cancel(); 

        
        long endTime = System.currentTimeMillis();
        long elapsedTime = endTime - startTime;
        int seconds = (int) (elapsedTime / 1000) % 60;
        int minutes = (int) (elapsedTime / (1000 * 60));
        String resultMessage = String.format("Game over!\n\n%s: %d correct words\n%s: %d correct words\nTime: %d minutes %d seconds",
                player1Window.getPlayerName(), wordsCorrectPlayer1,
                player2Window.getPlayerName(), wordsCorrectPlayer2,
                minutes, seconds);

        JOptionPane.showMessageDialog(null, resultMessage);
        determineWinner();

        System.exit(0);

    }
    private void determineWinner() {
        if (wordsCorrectPlayer1 > wordsCorrectPlayer2) {
            winnerName = player1Window.getPlayerName();
        } else if (wordsCorrectPlayer2 > wordsCorrectPlayer1) {
            winnerName = player2Window.getPlayerName();
        } else {
            winnerName = "It's a tie!";
        }

        JOptionPane.showMessageDialog(null, "Player " + winnerName + " is the winner!");
    }


    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            WordGame wordGame = new WordGame();
            wordGame.player2Window.setVisible(true);
            wordGame.player1Window.setVisible(true);

            wordGame.startRound();
        });
    }

	public static int getMaxRounds() {
		return MAX_ROUNDS;
	}

	public int getCurrentRound() {
		return currentRound;
	}

	public void setCurrentRound(int currentRound) {
		this.currentRound = currentRound;
	}

	public static int getMaxWordsPerPlayer() {
		return MAX_WORDS_PER_PLAYER;
	}
}
