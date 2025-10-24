package interfaces;

import java.util.Optional;

import domain.MultiTapeTransition;
import domain.State;
import domain.Symbol;

/**
 * Interface for providing transition functions in a Multi-Tape Turing Machine.
 * 
 * <p>This interface encapsulates the transition function δ (delta) of a Turing machine,
 * which determines the next action based on the current state and the symbols currently
 * being read from all tapes. The mathematical representation is:</p>
 * 
 * <pre>
 * δ: Q × Γⁿ → Q × Γⁿ × {L,R,S}ⁿ
 * </pre>
 * 
 * <p>Where:</p>
 * <ul>
 *   <li><strong>Q</strong> is the set of states</li>
 *   <li><strong>Γ</strong> is the tape alphabet</li>
 *   <li><strong>n</strong> is the number of tapes</li>
 *   <li><strong>{L,R,S}</strong> represents the possible movements (Left, Right, Stay)</li>
 * </ul>
 * 
 * <p>Different implementations can provide various strategies for storing and
 * retrieving transitions:</p>
 * <ul>
 *   <li><strong>MapTransitionProvider</strong>: Hash-based lookup for fast access</li>
 *   <li><strong>TableTransitionProvider</strong>: 2D table representation</li>
 *   <li><strong>RuleBasedProvider</strong>: Pattern-based or algorithmic transitions</li>
 *   <li><strong>DatabaseProvider</strong>: Persistent storage of large transition sets</li>
 * </ul>
 * 
 * <p>The provider should handle deterministic machines (at most one transition per
 * configuration) and can optionally support non-deterministic machines by providing
 * a consistent strategy for choosing among multiple valid transitions.</p>
 */
public interface TransitionProvider {
  
  /**
   * Calculates the appropriate transition for the given state and tape configuration.
   * 
   * <p>This method implements the core transition function δ of the Turing machine.
   * Given the current state and the symbols currently under each tape head, it
   * determines what transition (if any) should be applied.</p>
   * 
   * <p>The method should:</p>
   * <ul>
   *   <li>Search for a transition that matches the current configuration exactly</li>
   *   <li>Return Optional.empty() if no valid transition exists (leading to rejection)</li>
   *   <li>Handle blank cells (represented as Optional.empty() in readSymbols)</li>
   *   <li>Ensure deterministic behavior for deterministic machines</li>
   * </ul>
   * 
   * <p>For multi-tape machines, the matching must be exact: the current state must
   * match the transition's source state, and each symbol (or blank) under each
   * tape head must match the corresponding symbol in the transition's read pattern.</p>
   * 
   * @param currentState The current state of the machine (q ∈ Q)
   * @param readSymbols Array of symbols currently under each tape head.
   *                    Optional.empty() represents a blank cell.
   *                    Array length must match the number of tapes.
   * @return Optional containing the matching transition, or Optional.empty()
   *         if no valid transition exists for this configuration
   * @throws IllegalArgumentException if readSymbols array size doesn't match
   *                                  the expected number of tapes
   */
  Optional<MultiTapeTransition> calculateTransition(State currentState, Optional<Symbol>[] readSymbols);
}
