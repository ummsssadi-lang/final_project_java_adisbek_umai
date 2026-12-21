package kg.ecla.album.game;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Rules of "Экзамен БЧТ": 5 rounds. Donya draws the number of her question on
 * Umi's back, Umi answers the question she understood. The result counts how
 * well Donya drew, how often Umi understood and how many answers were right.
 */
public class ExamGame {

    public static final int ROUNDS = 5;

    private final List<ExamQuestion> ticket;
    private final List<Integer> order = new ArrayList<>();   // question numbers 1..5 in the order asked
    private int round;                                       // 0..4
    private double accuracySum;
    private int understood;
    private int correct;

    public ExamGame(Random random) {
        ticket = ExamQuestion.ticket(random);
        for (int i = 1; i <= ROUNDS; i++) {
            order.add(i);
        }
        Collections.shuffle(order, random);
    }

    /** The number (1..5) of the question Donya needs in this round. */
    public int currentNumber() {
        return order.get(round);
    }

    /** Like currentNumber(), but after the last round it still returns the last number (for drawing). */
    public int currentNumberOrLast() {
        return order.get(Math.min(round, ROUNDS - 1));
    }

    /** Question by its number in the ticket (1..5). */
    public ExamQuestion question(int number) {
        return ticket.get(number - 1);
    }

    /**
     * Ends a round.
     *
     * @param drawn the drawing on Umi's back
     * @param understoodNumber the number Umi understood (0 = nothing)
     * @param answerRight did Umi give the right answer to the question she understood
     * @return true if Donya got the right answer for HER question
     */
    public boolean finishRound(boolean[][] drawn, int understoodNumber, boolean answerRight) {
        int needed = currentNumber();
        accuracySum += DigitRecognizer.similarity(drawn, needed);
        boolean sameQuestion = understoodNumber == needed;
        if (sameQuestion) {
            understood++;
        }
        boolean helped = sameQuestion && answerRight;
        if (helped) {
            correct++;
        }
        round++;
        return helped;
    }

    public boolean isOver() {
        return round >= ROUNDS;
    }

    public int getRound() {
        return round + 1;
    }

    /** Average drawing accuracy in percent. */
    public int getAccuracyPercent() {
        return round == 0 ? 0 : (int) Math.round(accuracySum / round * 100);
    }

    public int getUnderstood() {
        return understood;
    }

    public int getCorrect() {
        return correct;
    }

    /** Score = 20 for every right answer (0..100). */
    public int getScore() {
        return 20 * correct;
    }
}
