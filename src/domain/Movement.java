package domain;

/**
 * Enumeration representing the possible movements of a tape head in a Turing machine.
 * 
 * <p>In a Turing machine, after reading a symbol and potentially writing a new symbol,
 * each tape head must move according to the transition function. This enum defines
 * the three possible movements that a tape head can make.</p>
 * 
 * <p>Movements are part of the transition function δ in the formal definition:</p>
 * <pre>
 * δ: Q × Γⁿ → Q × Γⁿ × {L,R,S}ⁿ
 * </pre>
 * 
 * <p>Where {L,R,S} represents the set of possible movements for each tape.</p>
 * 
 * <p>Usage in multi-tape machines:</p>
 * <ul>
 *   <li>Each tape can have independent movement</li>
 *   <li>Movements are applied simultaneously to all tapes</li>
 *   <li>Different tapes can move in different directions in the same step</li>
 * </ul>
 */
public enum Movement {
  
  /**
   * Move the tape head one position to the left.
   * 
   * <p>This decreases the head position by 1. If the head is at position 0,
   * it moves to position -1. Turing machine tapes are conceptually infinite
   * in both directions, so there is no lower bound on head positions.</p>
   * 
   * <p>Commonly represented as 'L' in textual machine descriptions.</p>
   */
  Left,
  
  /**
   * Move the tape head one position to the right.
   * 
   * <p>This increases the head position by 1. There is no upper bound on
   * head positions since Turing machine tapes are conceptually infinite.</p>
   * 
   * <p>Commonly represented as 'R' in textual machine descriptions.</p>
   */
  Right,
  
  /**
   * Keep the tape head in the same position.
   * 
   * <p>The head position remains unchanged. This is useful for transitions
   * that only need to read or write without moving, or for implementing
   * multi-tape algorithms where some tapes need to pause while others move.</p>
   * 
   * <p>Commonly represented as 'S' (Stay) or '-' in textual machine descriptions.</p>
   */
  Stay
}
