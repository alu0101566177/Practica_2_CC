package domain;

import java.util.Optional;

/**
 * Immutable record representing a complete transition in a Multi-Tape Turing Machine.
 * 
 * <p>A transition defines a single step of computation in a Turing machine, specifying
 * what happens when the machine is in a particular state and reads specific symbols
 * from all tapes. This record encapsulates the complete transition function δ:</p>
 * 
 * <pre>
 * δ(q, σ₁, σ₂, ..., σₙ) = (q', σ'₁, σ'₂, ..., σ'ₙ, m₁, m₂, ..., mₙ)
 * </pre>
 * 
 * <p>Where:</p>
 * <ul>
 *   <li><strong>q</strong> is the current state (from)</li>
 *   <li><strong>σᵢ</strong> are the symbols read from each tape (readSymbol)</li>
 *   <li><strong>q'</strong> is the next state (to)</li>
 *   <li><strong>σ'ᵢ</strong> are the symbols to write to each tape (writeSymbol)</li>
 *   <li><strong>mᵢ</strong> are the movements for each tape head (movements)</li>
 * </ul>
 * 
 * <p>Key characteristics:</p>
 * <ul>
 *   <li><strong>Immutable</strong>: Cannot be modified after creation</li>
 *   <li><strong>Complete specification</strong>: Contains all information needed for one computation step</li>
 *   <li><strong>Multi-tape support</strong>: Handles arbitrary numbers of tapes</li>
 *   <li><strong>Optional symbols</strong>: Supports blank cells via Optional.empty()</li>
 *   <li><strong>Deterministic</strong>: One transition per state-symbol configuration</li>
 * </ul>
 * 
 * <p>Array consistency requirements:</p>
 * <ul>
 *   <li>readSymbol.length == writeSymbol.length == movements.length</li>
 *   <li>All arrays must have the same length as the number of tapes</li>
 *   <li>Optional.empty() represents a blank cell in read/write operations</li>
 * </ul>
 * 
 * <p>Usage example:</p>
 * <pre>
 * // Transition: from q0 reading 'a' on tape 0, go to q1, write 'b', move right
 * MultiTapeTransition transition = new MultiTapeTransition(
 *     q0,                                    // from state
 *     q1,                                    // to state
 *     new Optional[]{Optional.of(symbol_a)}, // read 'a' from tape 0
 *     new Optional[]{Optional.of(symbol_b)}, // write 'b' to tape 0
 *     new Movement[]{Movement.Right}         // move right on tape 0
 * );
 * </pre>
 * 
 * @param from The source state of this transition
 * @param to The destination state of this transition
 * @param readSymbol Array of symbols that must be read for this transition to apply.
 *                   Optional.empty() represents a blank cell.
 * @param writeSymbol Array of symbols to write to the tapes.
 *                    Optional.empty() means erase (make blank).
 * @param movements Array of movements to apply to each tape head
 */
public record MultiTapeTransition(
  State from,
  State to,
  Optional<Symbol>[] readSymbol,
  Optional<Symbol>[] writeSymbol,
  Movement[] movements) {
  
  /**
   * Compact constructor with validation.
   * 
   * <p>Ensures that all arrays have consistent lengths and that required
   * components are not null. This validation helps catch configuration
   * errors early in the machine construction process.</p>
   * 
   * @throws IllegalArgumentException if arrays have inconsistent lengths,
   *                                  or if any required parameter is null
   */
  public MultiTapeTransition {
    // Validate required parameters
    if (from == null || to == null) {
      throw new IllegalArgumentException("From and to states cannot be null");
    }
    if (readSymbol == null || writeSymbol == null || movements == null) {
      throw new IllegalArgumentException("Arrays cannot be null");
    }
    
    // Validate array length consistency
    if (readSymbol.length != writeSymbol.length || 
        readSymbol.length != movements.length) {
      throw new IllegalArgumentException(
        "All arrays must have the same length (number of tapes). " +
        "readSymbol: " + readSymbol.length + 
        ", writeSymbol: " + writeSymbol.length + 
        ", movements: " + movements.length
      );
    }
    
    // Validate minimum tape count
    if (readSymbol.length == 0) {
      throw new IllegalArgumentException("At least one tape is required");
    }
  }
}