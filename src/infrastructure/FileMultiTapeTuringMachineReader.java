package infrastructure;

import java.io.BufferedReader;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import domain.Movement;
import domain.MultiTapeTransition;
import domain.MultiTapeTuringMachine;
import domain.State;
import domain.Symbol;
import interfaces.MultiTapeTuringMachineReader;

public class FileMultiTapeTuringMachineReader implements MultiTapeTuringMachineReader {
  
  private final String filePath;
  
  public FileMultiTapeTuringMachineReader(String filePath) {
    this.filePath = filePath;
  }
  
  @Override
  public MultiTapeTuringMachine read() throws Exception {
    try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
      List<String> lines = new ArrayList<>();
      String line;
      
      // Read all non-comment lines
      while ((line = reader.readLine()) != null) {
        line = line.trim();
        if (!line.isEmpty() && !line.startsWith("#")) {
          // Remove inline comments
          int commentIndex = line.indexOf('#');
          if (commentIndex != -1) {
            line = line.substring(0, commentIndex).trim();
          }
          if (!line.isEmpty()) {
            lines.add(line);
          }
        }
      }
      
      if (lines.size() < 6) {
        throw new IllegalArgumentException("File format incomplete. Expected at least 6 lines.");
      }
      
      // Parse states Q
      String[] stateIds = lines.get(0).split("\\s+");
      Map<String, State> states = new HashMap<>();
      for (String stateId : stateIds) {
        states.put(stateId, new State(stateId, false)); // Initially not final
      }
      
      // Parse input alphabet Σ (stored for validation but not used directly)
      String[] inputAlphabet = lines.get(1).split("\\s+");
      
      // Parse tape alphabet Γ
      String[] tapeAlphabet = lines.get(2).split("\\s+");
      Map<String, Symbol> symbols = new HashMap<>();
      for (String symbolStr : tapeAlphabet) {
        if (symbolStr.length() == 1) {
          symbols.put(symbolStr, new Symbol(symbolStr.charAt(0)));
        } else {
          throw new IllegalArgumentException("Symbols must be single characters: " + symbolStr);
        }
      }
      
      // Parse initial state
      String initialStateId = lines.get(3);
      if (!states.containsKey(initialStateId)) {
        throw new IllegalArgumentException("Initial state " + initialStateId + " not found in state set");
      }
      State initialState = states.get(initialStateId);
      
      // Parse blank symbol
      String blankSymbolStr = lines.get(4);
      if (blankSymbolStr.length() != 1) {
        throw new IllegalArgumentException("Blank symbol must be a single character: " + blankSymbolStr);
      }

      if (!List.of(tapeAlphabet).contains(blankSymbolStr)) {
        throw new IllegalArgumentException("Blank symbol must be in tape alphabet");
      }

      if (List.of(inputAlphabet).contains(blankSymbolStr)) {
        throw new IllegalArgumentException("Blank symbol must not be in input alphabet");
      }
      
      // Parse final states
      String[] finalStateIds = lines.get(5).split("\\s+");
      for (String finalStateId : finalStateIds) {
        if (states.containsKey(finalStateId)) {
          // Replace with final version
          states.put(finalStateId, new State(finalStateId, true));
        }
      }
      
      // Parse number of tapes (optional - defaults to 1 if not present)
      int numberOfTapes = 1; // Default value
      int transitionStartIndex = 6;
      
      if (lines.size() > 6) {
        // Check if line 6 is a number (number of tapes) or a transition
        String possibleNumberOfTapes = lines.get(6);
        try {
          numberOfTapes = Integer.parseInt(possibleNumberOfTapes);
          transitionStartIndex = 7; // Transitions start at line 7
        } catch (NumberFormatException e) {
          // Line 6 is not a number, so it's a transition and numberOfTapes remains 1
          transitionStartIndex = 6; // Transitions start at line 6
        }
      }
      
      // Update initial state reference if it became final
      if (states.get(initialStateId).isFinal()) {
        initialState = states.get(initialStateId);
      }
      
      // Parse transitions
      List<MultiTapeTransition> transitions = new ArrayList<>();
      for (int i = transitionStartIndex; i < lines.size(); i++) {
        transitions.add(parseTransition(lines.get(i), states, symbols, numberOfTapes, blankSymbolStr));
      }
      
      // Create components
      MapTransitionProvider transitionProvider = new MapTransitionProvider(transitions);
      MapMultiTape tapes = new MapMultiTape(numberOfTapes);
      
      return new MultiTapeTuringMachine(transitionProvider, tapes, initialState);
    }
  }
  
  private MultiTapeTransition parseTransition(String line, Map<String, State> states, 
                                            Map<String, Symbol> symbols, int numberOfTapes, String blankSymbolStr) {
    String[] parts = line.split("\\s+");
    
    // Expected format for multi-tape: fromState readSymbol1 readSymbol2 ... toState writeSymbol1 writeSymbol2 ... movement1 movement2 ...
    int expectedParts = 2 + (numberOfTapes * 3); // fromState + toState + (read + write + movement) * numberOfTapes
    
    if (parts.length != expectedParts) {
      throw new IllegalArgumentException("Invalid transition format: " + line + 
                                       ". Expected " + expectedParts + " parts, got " + parts.length);
    }
    
    // Parse from state
    State fromState = states.get(parts[0]);
    if (fromState == null) {
      throw new IllegalArgumentException("Unknown state: " + parts[0]);
    }
    
    // Parse read symbols
    @SuppressWarnings("unchecked")
    Optional<Symbol>[] readSymbols = new Optional[numberOfTapes];
    for (int i = 0; i < numberOfTapes; i++) {
      String symbolStr = parts[1 + i];
      if (blankSymbolStr.equals(symbolStr)) {
        readSymbols[i] = Optional.empty(); // Blank/empty
      } else {
        Symbol symbol = symbols.get(symbolStr);
        if (symbol == null) {
          if (symbolStr.length() == 1) {
            symbols.put(symbolStr, new Symbol(symbolStr.charAt(0)));
            symbol = symbols.get(symbolStr);
          } else {
            throw new IllegalArgumentException("Symbol must be a single character: " + symbolStr);
          }
        }
        readSymbols[i] = Optional.of(symbol);
      }
    }
    
    // Parse to state
    State toState = states.get(parts[1 + numberOfTapes]);
    if (toState == null) {
      throw new IllegalArgumentException("Unknown state: " + parts[1 + numberOfTapes]);
    }
    
    // Parse write symbols
    @SuppressWarnings("unchecked")
    Optional<Symbol>[] writeSymbols = new Optional[numberOfTapes];
    for (int i = 0; i < numberOfTapes; i++) {
      String symbolStr = parts[2 + numberOfTapes + i];
      if (blankSymbolStr.equals(symbolStr)) {
        writeSymbols[i] = Optional.empty(); // Blank/empty
      } else {
        Symbol symbol = symbols.get(symbolStr);
        if (symbol == null) {
          if (symbolStr.length() == 1) {
            symbols.put(symbolStr, new Symbol(symbolStr.charAt(0)));
            symbol = symbols.get(symbolStr);
          } else {
            throw new IllegalArgumentException("Symbol must be a single character: " + symbolStr);
          }
        }
        writeSymbols[i] = Optional.of(symbol);
      }
    }
    
    // Parse movements
    Movement[] movements = new Movement[numberOfTapes];
    for (int i = 0; i < numberOfTapes; i++) {
      String movementStr = parts[2 + (numberOfTapes * 2) + i];
      movements[i] = parseMovement(movementStr);
    }
    
    return new MultiTapeTransition(fromState, toState, readSymbols, writeSymbols, movements);
  }
  
  private Movement parseMovement(String movementStr) {
    return switch (movementStr.toLowerCase()) {
      case "l", "left" -> Movement.Left;
      case "r", "right" -> Movement.Right;
      case "s", "stay" -> Movement.Stay;
      default -> throw new IllegalArgumentException("Unknown movement: " + movementStr);
    };
  }
}