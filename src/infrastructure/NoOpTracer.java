package infrastructure;

import java.util.List;
import java.util.Optional;

import domain.MultiTapeTransition;
import domain.State;
import domain.Symbol;
import interfaces.MultiTape;
import interfaces.Tracer;

/**
 * A no-operation tracer that doesn't output anything.
 * Useful for production environments where tracing is not needed.
 */
public class NoOpTracer implements Tracer {
  
  @Override
  public void startSimulation(State initialState, List<Symbol> input, MultiTape tapes) {
    // Do nothing
  }
  
  @Override
  public void step(int step, State currentState, Optional<Symbol>[] readSymbols, MultiTapeTransition transition) {
    // Do nothing
  }
  
  @Override
  public void endSimulation(State finalState, boolean accepted, String reason, MultiTape tapes) {
    // Do nothing
  }
}