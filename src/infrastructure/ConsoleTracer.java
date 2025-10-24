package infrastructure;

import java.util.List;
import java.util.Optional;

import domain.MultiTapeTransition;
import domain.State;
import domain.Symbol;
import interfaces.MultiTape;
import interfaces.Tracer;

public class ConsoleTracer implements Tracer {
  
  @Override
  public void startSimulation(State initialState, List<Symbol> input, MultiTape tapes) {
    System.out.println("=== Starting Turing Machine Simulation ===");
    System.out.println("Initial state: " + initialState.id());
    System.out.print("Input: ");
    if (input.isEmpty()) {
      System.out.println("(empty string)");
    } else {
      for (Symbol symbol : input) {
        System.out.print(symbol.toString());
      }
      System.out.println();
    }
    System.out.println();
    System.out.println("Initial tapes state:");
    System.out.println(tapes.toString());
    System.out.println();
  }
  
  @Override
  public void step(int step, State currentState, Optional<Symbol>[] readSymbols, MultiTapeTransition transition) {
    System.out.println("Step " + step + ":");
    System.out.println("  Current state: " + currentState.id());
    
    System.out.print("  Read symbols: ");
    for (int i = 0; i < readSymbols.length; i++) {
      if (i > 0) System.out.print(", ");
      System.out.print("Tape " + i + ": ");
      if (readSymbols[i].isPresent()) {
        System.out.print(readSymbols[i].get().toString());
      } else {
        System.out.print("_");
      }
    }
    System.out.println();
    
    if (transition != null) {
      System.out.println("  Transition: " + currentState.id() + " -> " + transition.to().id());
      
      System.out.print("  Write symbols: ");
      Optional<Symbol>[] writeSymbols = transition.writeSymbol();
      for (int i = 0; i < writeSymbols.length; i++) {
        if (i > 0) System.out.print(", ");
        System.out.print("Tape " + i + ": ");
        if (writeSymbols[i].isPresent()) {
          System.out.print(writeSymbols[i].get().toString());
        } else {
          System.out.print("_");
        }
      }
      System.out.println();
      
      System.out.print("  Movements: ");
      for (int i = 0; i < transition.movements().length; i++) {
        if (i > 0) System.out.print(", ");
        System.out.print("Tape " + i + ": " + transition.movements()[i]);
      }
      System.out.println();
    } else {
      System.out.println("  No transition found");
    }
    System.out.println();
  }
  
  @Override
  public void endSimulation(State finalState, boolean accepted, String reason, MultiTape tapes) {
    System.out.println("=== Simulation Ended ===");
    System.out.println("Final state: " + finalState.id());
    System.out.println("Result: " + (accepted ? "ACCEPTED" : "REJECTED"));
    System.out.println("Reason: " + reason);
    System.out.println();
    System.out.println("Final tapes state:");
    System.out.println(tapes.toString());
  }
}