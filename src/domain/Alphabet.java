package domain;

import java.util.TreeSet;

/**
 * Represents a finite alphabet of symbols used in Turing machine operations.
 * 
 * <p>In formal automata theory, an alphabet Σ (Sigma) is a finite, non-empty set
 * of symbols. This class provides a concrete implementation using TreeSet to ensure:</p>
 * <ul>
 *   <li><strong>Uniqueness</strong>: No duplicate symbols (Set property)</li>
 *   <li><strong>Ordering</strong>: Symbols sorted by natural order (TreeSet)</li>
 *   <li><strong>Efficiency</strong>: O(log n) containment checks and operations</li>
 *   <li><strong>Predictability</strong>: Consistent iteration order for debugging</li>
 * </ul>
 * 
 * <p>Common usage patterns:</p>
 * 
 * <p><strong>Input alphabet construction:</strong></p>
 * <pre>
 * Alphabet inputAlphabet = new Alphabet();
 * inputAlphabet.add(new Symbol('a'));
 * inputAlphabet.add(new Symbol('b'));
 * inputAlphabet.add(new Symbol('0'));
 * inputAlphabet.add(new Symbol('1'));
 * </pre>
 * 
 * <p><strong>Tape alphabet (includes input alphabet + working symbols):</strong></p>
 * <pre>
 * Alphabet tapeAlphabet = new Alphabet();
 * tapeAlphabet.addAll(inputAlphabet);           // Include all input symbols
 * tapeAlphabet.add(new Symbol('X'));            // Working symbol
 * tapeAlphabet.add(new Symbol('Y'));            // Marker symbol
 * // Note: blank symbol (Optional.empty()) is implicit
 * </pre>
 * 
 * <p><strong>Validation and membership testing:</strong></p>
 * <pre>
 * if (alphabet.contains(symbol)) {
 *     // Symbol is valid for this machine
 * }
 * 
 * boolean isValidInput = inputSymbols.stream()
 *     .allMatch(alphabet::contains);
 * </pre>
 * 
 * <p>The alphabet automatically maintains symbols in sorted order based on the
 * natural ordering of Symbol (character-based). This ensures that alphabet
 * representations are consistent across different program runs and facilitates
 * debugging by providing predictable symbol enumeration.</p>
 * 
 * <p>Note: The blank symbol (represented as Optional.empty() in tape operations)
 * is not explicitly stored in the alphabet, as it is implicitly available on
 * all Turing machine tapes.</p>
 * 
 * <p>Thread safety: This class inherits TreeSet's thread safety characteristics.
 * It is <strong>not</strong> synchronized and requires external synchronization
 * for concurrent access.</p>
 * 
 * @see Symbol for individual symbol representation
 * @see TreeSet for underlying set implementation details
 */
public class Alphabet extends TreeSet<Symbol> {
  
  /**
   * Creates an empty alphabet.
   * 
   * <p>Symbols can be added using the standard Set operations inherited from TreeSet:</p>
   * <ul>
   *   <li>{@code add(Symbol)} - Add a single symbol</li>
   *   <li>{@code addAll(Collection<Symbol>)} - Add multiple symbols</li>
   *   <li>{@code contains(Symbol)} - Check membership</li>
   *   <li>{@code remove(Symbol)} - Remove a symbol</li>
   *   <li>{@code size()} - Get alphabet size</li>
   *   <li>{@code isEmpty()} - Check if alphabet is empty</li>
   * </ul>
   * 
   * <p>The alphabet maintains symbols in sorted order automatically.</p>
   */
  public Alphabet() {
    super();
  }
}