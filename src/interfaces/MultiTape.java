package interfaces;

import java.util.List;
import java.util.Optional;

import domain.Symbol;
import domain.Movement;

/**
 * Interface representing the tape system of a Multi-Tape Turing Machine.
 * 
 * <p>This interface abstracts the concept of multiple infinite tapes, each with
 * its own read/write head that can move independently. The tapes can store symbols
 * or be empty (represented as Optional.empty()). This design allows for various
 * implementations such as array-based, map-based, or memory-efficient sparse
 * representations.</p>
 * 
 * <p>Key characteristics:</p>
 * <ul>
 *   <li><strong>Multi-tape support</strong>: Can handle 1 to N tapes simultaneously</li>
 *   <li><strong>Infinite capacity</strong>: Tapes can theoretically extend infinitely in both directions</li>
 *   <li><strong>Independent heads</strong>: Each tape has its own read/write head with independent movement</li>
 *   <li><strong>Optional symbols</strong>: Empty cells are represented as Optional.empty()</li>
 *   <li><strong>Coordinated operations</strong>: All operations work across all tapes simultaneously</li>
 * </ul>
 * 
 * <p>The interface follows the Command pattern for tape operations, where each
 * method represents a specific operation that can be performed on all tapes.</p>
 */
public interface MultiTape {
  
  /**
   * Reads the symbols at the current head positions of all tapes.
   * 
   * <p>This method returns an array where each element corresponds to the symbol
   * currently under the read/write head of the corresponding tape. If a tape
   * position is empty (blank), it returns Optional.empty() for that position.</p>
   * 
   * <p>The returned array size always matches the number of tapes in the machine.
   * This operation does not modify the tapes or move the heads.</p>
   * 
   * @return Array of Optional symbols, one for each tape at current head positions.
   *         Optional.empty() represents a blank cell.
   */
  Optional<Symbol>[] read();
  
  /**
   * Writes symbols to the current head positions of all tapes.
   * 
   * <p>This method writes the provided symbols to the current positions of the
   * tape heads. If a symbol is Optional.empty(), it effectively erases the
   * content at that position (making it blank). If a symbol is present, it
   * overwrites whatever was previously at that position.</p>
   * 
   * <p>The array size must match the number of tapes. Each element in the array
   * corresponds to the symbol to write on the respective tape.</p>
   * 
   * @param writeSymbols Array of symbols to write, one for each tape.
   *                     Optional.empty() means erase/make blank.
   * @throws IllegalArgumentException if the array size doesn't match the number of tapes
   */
  void write(Optional<Symbol>[] writeSymbols);
  
  /**
   * Moves the read/write heads of all tapes according to the specified movements.
   * 
   * <p>This method simultaneously moves all tape heads according to the provided
   * movement array. Each tape head moves independently - some can move left,
   * others right, and others can stay in place.</p>
   * 
   * <p>Head positions can become negative (moving left from position 0) and there
   * is no upper bound (tapes are conceptually infinite). The implementation
   * should handle these cases gracefully.</p>
   * 
   * @param movements Array of movements, one for each tape head.
   *                  Must match the number of tapes.
   * @throws IllegalArgumentException if the array size doesn't match the number of tapes
   */
  void applyMovements(Movement[] movements);
  
  /**
   * Resets all tapes to initial state and places input on the first tape.
   * 
   * <p>This method performs a complete reset of the tape system:</p>
   * <ul>
   *   <li>Clears all content from all tapes</li>
   *   <li>Resets all head positions to position 0</li>
   *   <li>Places the input symbols on the first tape starting at position 0</li>
   *   <li>Leaves other tapes empty</li>
   * </ul>
   * 
   * <p>This operation is typically called at the beginning of a simulation
   * to prepare the machine for processing a new input string.</p>
   * 
   * @param input List of symbols to place on the first tape. Can be empty.
   *              null is treated as an empty input.
   */
  void reset(List<Symbol> input);
  
  /**
   * Returns a human-readable string representation of all tapes.
   * 
   * <p>This method provides a visual representation of the current state of all
   * tapes, typically showing:</p>
   * <ul>
   *   <li>The content of each tape around the current head position</li>
   *   <li>The position of each head (usually marked with brackets or similar)</li>
   *   <li>Blank cells (usually represented as underscores or dots)</li>
   * </ul>
   * 
   * <p>The exact format depends on the implementation, but should be consistent
   * and readable for debugging and tracing purposes.</p>
   * 
   * @return String representation of the tape system state
   */
  String toString();
}
