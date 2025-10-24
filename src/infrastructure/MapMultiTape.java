package infrastructure;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import domain.Movement;
import domain.Symbol;
import interfaces.MultiTape;

public class MapMultiTape implements MultiTape {
  
  private final Map<Integer, Symbol>[] tapes;
  private final int[] cursors;
  private final int numberOfTapes;
  
  @SuppressWarnings("unchecked")
  public MapMultiTape(int numberOfTapes) {
    this.numberOfTapes = numberOfTapes;
    this.tapes = new Map[numberOfTapes];
    this.cursors = new int[numberOfTapes];
    
    // Initialize each tape as an empty HashMap
    for (int i = 0; i < numberOfTapes; i++) {
      this.tapes[i] = new HashMap<>();
      this.cursors[i] = 0;
    }
  }
  
  @Override
  public Optional<Symbol>[] read() {
    @SuppressWarnings("unchecked")
    Optional<Symbol>[] result = new Optional[numberOfTapes];
    
    for (int i = 0; i < numberOfTapes; i++) {
      Symbol symbol = tapes[i].get(cursors[i]);
      result[i] = Optional.ofNullable(symbol);
    }
    
    return result;
  }
  
  @Override
  public void write(Optional<Symbol>[] writeSymbols) {
    for (int i = 0; i < numberOfTapes; i++) {
      if (writeSymbols[i].isPresent()) {
        tapes[i].put(cursors[i], writeSymbols[i].get());
      } else {
        tapes[i].remove(cursors[i]);
      }
    }
  }

  @Override
  public void applyMovements(Movement[] movements) {
    for (int i = 0; i < numberOfTapes; i++) {
      switch (movements[i]) {
        case Left:
          cursors[i]--;
          break;
        case Right:
          cursors[i]++;
          break;
        case Stay:
          // Do nothing, cursor stays in the same position
          break;
      }
    }
  }
  
  @Override
  public void reset(List<Symbol> input) {
    // Clear all tapes
    for (int i = 0; i < numberOfTapes; i++) {
      tapes[i].clear();
      cursors[i] = 0;
    }
    
    // Put input symbols on the first tape starting at position 0
    if (input != null) {
      for (int pos = 0; pos < input.size(); pos++) {
        tapes[0].put(pos, input.get(pos));
      }
    }
  }
  
  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    for (int tapeIndex = 0; tapeIndex < numberOfTapes; tapeIndex++) {
      sb.append("Tape ").append(tapeIndex).append(": ");
      
      // Find the range of positions to display
      Map<Integer, Symbol> tape = tapes[tapeIndex];
      if (tape.isEmpty()) {
        // Empty tape, just show cursor position
        sb.append("_[").append(cursors[tapeIndex]).append("]_");
      } else {
        // Find min and max positions with some padding around cursor
        int minPos = Math.min(tape.keySet().stream().min(Integer::compare).orElse(0), cursors[tapeIndex] - 3);
        int maxPos = Math.max(tape.keySet().stream().max(Integer::compare).orElse(0), cursors[tapeIndex] + 3);
        
        // Build tape representation
        for (int pos = minPos; pos <= maxPos; pos++) {
          if (pos == cursors[tapeIndex]) {
            // Show cursor position
            Symbol symbol = tape.get(pos);
            if (symbol == null) {
              sb.append("[_]");
            } else {
              sb.append("[").append(symbol.toString()).append("]");
            }
          } else {
            // Regular position
            Symbol symbol = tape.get(pos);
            if (symbol == null) {
              sb.append("_");
            } else {
              sb.append(symbol.toString());
            }
          }
        }
      }
      
      sb.append("\t");
    }
    
    return sb.toString();
  }
}
