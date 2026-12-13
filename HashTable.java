/**
 * HashTable.java
 *
 * DSA CONCEPTS USED:
 *  - Hash Table with a HASH FUNCTION (division method: key % size)
 *  - Collision handling using LINEAR PROBING
 *
 * The bot uses this table to REMEMBER the score of board positions it
 * has already calculated. So in Hard mode it never solves the same
 * position twice.
 *
 * Example: key = 12345 -> index = 12345 % 10007 = 2338
 * If slot 2338 is already taken by another key (a collision),
 * we move to 2339, then 2340, ... until we find a free slot.
 */
public class HashTable {

    // 10007 is a prime number > 5478 (total possible tic-tac-toe boards),
    // so the table can never become completely full.
    private static final int SIZE = 10007;

    private int[]     keys   = new int[SIZE];
    private int[]     values = new int[SIZE];
    private boolean[] used   = new boolean[SIZE];

    /** Hash function: turns a key into an array index (division method) */
    private int hash(int key) {
        return key % SIZE;
    }

    /** Store a key/value pair. Uses LINEAR PROBING if the slot is taken. */
    public void put(int key, int value) {
        int index = hash(key);
        while (used[index] && keys[index] != key) {
            index = (index + 1) % SIZE;   // linear probing: try next slot
        }
        used[index]   = true;
        keys[index]   = key;
        values[index] = value;
    }

    /** Returns true if this key was stored before. */
    public boolean contains(int key) {
        int index = hash(key);
        while (used[index]) {
            if (keys[index] == key) return true;
            index = (index + 1) % SIZE;   // linear probing: keep looking
        }
        return false;                     // hit an empty slot: not stored
    }

    /** Returns the value for a key. Call contains() first. */
    public int get(int key) {
        int index = hash(key);
        while (used[index]) {
            if (keys[index] == key) return values[index];
            index = (index + 1) % SIZE;
        }
        return 0;
    }

    /** Empty the whole table. */
    public void clear() {
        for (int i = 0; i < SIZE; i++) used[i] = false;
    }
}
