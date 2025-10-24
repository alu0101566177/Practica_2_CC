package domain;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a single symbol in a Turing machine alphabet.
 * 
 * <p>Symbols are immutable value objects that encapsulate a single character and
 * form the basic units of computation in Turing machines. They are used to represent
 * elements of both the input alphabet Σ and the tape alphabet Γ.</p>
 * 
 * <p>Key characteristics:</p>
 * <ul>
 *   <li><strong>Immutable</strong>: Once created, a symbol cannot be changed</li>
 *   <li><strong>Value semantics</strong>: Two symbols are equal if they represent the same character</li>
 *   <li><strong>Comparable</strong>: Symbols can be ordered lexicographically</li>
 *   <li><strong>Thread-safe</strong>: Immutability ensures safe concurrent access</li>
 * </ul>
 * 
 * <p>This class implements Comparable to allow symbols to be used in sorted
 * collections such as TreeSet (used in the Alphabet class) and to enable
 * deterministic ordering in transition tables.</p>
 * 
 * <p>Usage examples:</p>
 * <pre>
 * Symbol a = new Symbol('a');
 * Symbol b = new Symbol('b');
 * List&lt;Symbol&gt; symbols = Symbol.fromString("hello");
 * </pre>
 */
public class Symbol implements Comparable<Symbol> {
  /** The character represented by this symbol. Immutable after construction. */
  private final char character;

  /**
   * Converts a string into a list of Symbol objects.
   * 
   * <p>This utility method creates a Symbol for each character in the input string,
   * preserving the order. This is commonly used to convert input strings into
   * the format expected by Turing machine operations.</p>
   * 
   * <p>Example: "abc" → [Symbol('a'), Symbol('b'), Symbol('c')]</p>
   * 
   * @param string The string to convert. Can be empty but not null.
   * @return A list of Symbol objects representing each character in the string.
   *         Returns an empty list if the input string is empty.
   * @throws NullPointerException if the input string is null
   */
  public static List<Symbol> fromString(String string) {
    List<Symbol> result = new ArrayList<Symbol>();
    for (char rawSymbol : string.toCharArray()) {
      result.add(new Symbol(rawSymbol));
    }
    return result;
  }

  /**
   * Constructs a new Symbol with the specified character.
   * 
   * <p>Creates an immutable symbol representing the given character. All characters
   * are valid symbols, including whitespace, punctuation, and Unicode characters.</p>
   * 
   * @param character The character to be represented by this symbol
   */
  public Symbol(char character) {
    this.character = character;
  }

  /**
   * Checks if this symbol is equal to another symbol.
   * 
   * <p>Two symbols are considered equal if and only if they represent the same
   * character. This method provides value semantics for Symbol objects.</p>
   * 
   * <p>Note: This method should be used instead of == for symbol comparison,
   * as == compares object references, not the underlying character values.</p>
   * 
   * @param other The symbol to compare with. Cannot be null.
   * @return true if the symbols represent the same character, false otherwise
   * @throws NullPointerException if other is null
   */
  public boolean equals(Symbol other) {
    return this.character == other.character;
  }

  /**
   * Compares this symbol with another symbol for ordering.
   * 
   * <p>Symbols are ordered lexicographically based on their character values.
   * This enables deterministic ordering in collections and ensures consistent
   * behavior across different runs of the program.</p>
   * 
   * <p>The comparison is based on the Unicode code point values of the characters.</p>
   * 
   * @param other The symbol to compare with. Cannot be null.
   * @return 0 if the symbols are equal, a negative integer if this symbol
   *         is less than the other, or a positive integer if this symbol
   *         is greater than the other
   * @throws NullPointerException if other is null
   */
  @Override
  public int compareTo(Symbol other) {
    if (this.equals(other))
      return 0;
    return this.character > other.character ? 1 : -1;
  }
  
  /**
   * Returns the string representation of this symbol.
   * 
   * <p>The string representation is simply the character that this symbol
   * represents. This method is useful for debugging, logging, and displaying
   * symbols in user interfaces.</p>
   * 
   * @return The character represented by this symbol as a string
   */
  @Override
  public String toString() {
    return String.valueOf(this.character);
  }
}