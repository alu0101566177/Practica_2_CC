package infrastructure;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import domain.MultiTapeTransition;
import domain.State;
import domain.Symbol;
import interfaces.TransitionProvider;

public class MapTransitionProvider implements TransitionProvider {
  
  private final Map<String, List<MultiTapeTransition>> transitionMap;
  
  public MapTransitionProvider(List<MultiTapeTransition> transitions) {
    this.transitionMap = new HashMap<>();
    
    for (MultiTapeTransition transition : transitions) {
      String stateId = transition.from().id();
      transitionMap.computeIfAbsent(stateId, _ -> new ArrayList<>()).add(transition);
    }
  }
  
  @Override
  public Optional<MultiTapeTransition> calculateTransition(State currentState, Optional<Symbol>[] readSymbols) {
    String stateId = currentState.id();
    List<MultiTapeTransition> stateTransitions = transitionMap.get(stateId);
    
    if (stateTransitions == null || stateTransitions.isEmpty()) {
      return Optional.empty();
    }
    
    // Find a transition that matches the current read symbols
    for (MultiTapeTransition transition : stateTransitions) {
      if (symbolArraysMatch(transition.readSymbol(), readSymbols)) {
        return Optional.of(transition);
      }
    }
    
    return Optional.empty();
  }
  
  private boolean symbolArraysMatch(Optional<Symbol>[] array1, Optional<Symbol>[] array2) {
    for (int i = 0; i < array1.length; i++) {
      if (!optionalSymbolsMatch(array1[i], array2[i])) return false;
    }
    return true;
  }
  
  private boolean optionalSymbolsMatch(Optional<Symbol> opt1, Optional<Symbol> opt2) {
    // Both are empty
    if (opt1.isEmpty() && opt2.isEmpty()) {
      return true;
    }
    // One is empty, the other is not
    if (opt1.isEmpty() || opt2.isEmpty()) {
      return false;
    }
    // Both have values - compare the symbols
    return opt1.get().equals(opt2.get());
  }
}
