/**
 * MoveStack.java
 *
 * DSA CONCEPTS USED:
 *  3. Singly Linked List - each Node points to the next one
 *  4. Stack (LIFO)       - built ON TOP of the linked list
 *                          push() = add to top, pop() = remove from top
 *
 * This stack records every move so the player can UNDO.
 */
public class MoveStack {

    // -- DSA: Singly Linked List Node -----------------------------------------
    private static class Node {
        int row;
        int col;
        char mark;    // 'X' or 'O'
        Node next;    // pointer to the node below in the stack

        Node(int row, int col, char mark) {
            this.row  = row;
            this.col  = col;
            this.mark = mark;
            this.next = null;
        }
    }

    // -- DSA: Stack using Linked List -----------------------------------------
    private Node top;   // top of the stack
    private int size;

    public MoveStack() {
        top  = null;
        size = 0;
    }

    /** Push a move onto the stack (LIFO - last in, first out) */
    public void push(int row, int col, char mark) {
        Node newNode = new Node(row, col, mark);
        newNode.next = top;   // new node points to old top
        top = newNode;        // new node becomes the new top
        size++;
    }

    /**
     * Pop the most recent move off the stack.
     * Returns int[]{row, col} or null if stack is empty.
     */
    public int[] pop() {
        if (isEmpty()) return null;
        int[] move = { top.row, top.col };
        top = top.next;   // move top pointer down one node
        size--;
        return move;
    }

    /** Peek at the top without removing */
    public int[] peek() {
        if (isEmpty()) return null;
        return new int[]{ top.row, top.col };
    }

    public boolean isEmpty() { return top == null; }
    public int size()        { return size; }

    /** Clear all moves (used on game reset) */
    public void clear() {
        top  = null;
        size = 0;
    }
}
