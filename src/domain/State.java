package domain;

/**
 * Immutable record representing a state in a Multi-Tape Turing Machine.
 * 
 * <p>A state is a fundamental component of a Turing machine that represents a particular
 * condition or control point in the computation. Each state has a unique identifier and a
 * flag indicating whether it is a final (accepting) state. States form the set Q in the
 * formal definition of a Turing machine.</p>
 * 
 * <p>Key characteristics:</p>
 * <ul>
 *   <li><strong>Immutable</strong>: Once created, a state cannot be modified</li>
 *   <li><strong>Unique identity</strong>: Each state is identified by a unique string ID</li>
 *   <li><strong>Acceptance capability</strong>: Final states indicate successful computation</li>
 *   <li><strong>Control flow</strong>: States determine available transitions</li>
 * </ul>
 * 
 * <p>States are used to control the flow of computation in the machine. The current
 * state, combined with the symbols read from the tapes, determines which transitions
 * are possible. Final states are used to determine when an input string is accepted.</p>
 * 
 * <p>The equality of states is determined solely by their ID, regardless of their
 * final state flag. This design allows the same state concept to be referenced in
 * different contexts (e.g., as final in one machine definition, non-final in another)
 * while maintaining referential integrity.</p>
 * 
 * <p>Usage examples:</p>
 * <pre>
 * State q0 = new State("q0", false);  // Initial state
 * State qf = new State("qf", true);   // Final accepting state
 * State q1 = new State("q1", false);  // Intermediate state
 * </pre>
 * 
 * @param id A unique string identifier for this state. Cannot be null or empty.
 * @param isFinal Whether this state is a final/accepting state of the automaton
 */
public record State(String id, boolean isFinal) {
  
  /**
   * Compact constructor with validation.
   * 
   * <p>Ensures that the state ID is not null or empty, which would be invalid
   * for a state identifier.</p>
   * 
   * @throws IllegalArgumentException if id is null or empty
   */
  public State {
    if (id == null || id.trim().isEmpty()) {
      throw new IllegalArgumentException("State ID cannot be null or empty");
    }
  }
  
  /**
   * Checks if this state is equal to another state.
   * 
   * <p>Two states are considered equal if and only if they have the same ID,
   * regardless of their final status. This design decision allows for flexible
   * state management where the same logical state might be final in one context
   * but not in another.</p>
   * 
   * <p>Note: This method provides custom equality semantics that differ from
   * the default record equality (which would compare both id and isFinal).</p>
   * 
   * @param other The state to compare with. Cannot be null.
   * @return true if both states have the same ID, false otherwise
   * @throws NullPointerException if other is null
   */
  public boolean equals(State other) { 
    return this.id.equals(other.id); 
  }
}
