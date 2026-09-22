package edu.sfsu.csc413.chess.model;

import java.util.Objects;

/** A square on the board: a 0-based file and rank, plus algebraic notation. */
public final class Position {

    public static final int BOARD_SIZE = 8;

    private final int file;
    private final int rank;

    public Position(int file, int rank) {
        if (file < 0 || file >= BOARD_SIZE || rank < 0 || rank >= BOARD_SIZE) {
            throw new IllegalArgumentException("Position off board: file=" + file + ", rank=" + rank);
        }
        this.file = file;
        this.rank = rank;
    }

    public int file() {
        return file;
    }

    public int rank() {
        return rank;
    }

    public static Position parse(String algebraic) {
        if (algebraic == null || algebraic.length() != 2) {
            throw new IllegalArgumentException("Not algebraic notation: " + algebraic);
        }
        int file = algebraic.charAt(0) - 'a';
        int rank = algebraic.charAt(1) - '1';
        return new Position(file, rank);
    }

    public Position offsetOrNull(int fileOffset, int rankOffset) {
        int newFile = file + fileOffset;
        int newRank = rank + rankOffset;
        if (newFile < 0 || newFile >= BOARD_SIZE || newRank < 0 || newRank >= BOARD_SIZE) {
            return null;
        }
        return new Position(newFile, newRank);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Position that)) {
            return false;
        }
        return file == that.file && rank == that.rank;
    }

    @Override
    public int hashCode() {
        return Objects.hash(file, rank);
    }

    @Override
    public String toString() {
        return "" + (char) ('a' + file) + (rank + 1);
    }
}
