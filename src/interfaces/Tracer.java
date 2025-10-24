package interfaces;

import domain.State;
import domain.Symbol;
import domain.MultiTapeTransition;
import java.util.Optional;

/**
 * Interface for tracing and debugging the execution of a Multi-Tape Turing Machine.
 * 
 * <p>This interface follows the Observer pattern, allowing different implementations
 * to observe and log the machine's execution without coupling the tracing logic
 * to the simulation logic. Implementations can provide different levels of detail,
 * output formats (console, file, GUI), or no output at all.</p>
 * 
 * <p>Common implementations:</p>
 * <ul>
 *   <li><strong>ConsoleTracer</strong>: Outputs detailed trace to console</li>
 *   <li><strong>FileTracer</strong>: Logs execution to a file</li>
 *   <li><strong>NoOpTracer</strong>: Silent tracer for production use</li>
 * </ul>
 * 
 * <p>The tracer provides hooks for the main phases of simulation:</p>
 * <ol>
 *   <li>Simulation start - shows initial configuration</li>
 *   <li>Each step - shows state transitions and tape operations</li>
 *   <li>Simulation end - shows final result and tape state</li>
 * </ol>
 */
public interface Tracer {
  
  /**
   * Called at the beginning of the simulation to initialize tracing.
   * 
   * <p>This method is invoked once when the simulation starts, before any
   * computation steps are executed. It provides the initial configuration
   * of the machine and can be used to log the starting conditions.</p>
   * 
   * @param initialState The initial state of the machine (q₀)
   * @param input The input symbols placed on the first tape
   * @param tapes The tapes object to show initial state of all tapes
   */
  void startSimulation(State initialState, java.util.List<Symbol> input, MultiTape tapes);
  
  /**
   * Called for each computational step of the simulation.
   * 
   * <p>This method is invoked during each iteration of the simulation loop,
   * providing detailed information about the current state, symbols being
   * read, and the transition being applied. If no transition is found,
   * the transition parameter will be null.</p>
   * 
   * @param step The current step number (1-based)
   * @param currentState The current state before applying the transition
   * @param readSymbols The symbols read from all tapes at current head positions
   * @param transition The transition being applied, or null if no transition found
   */
  void step(int step, State currentState, Optional<Symbol>[] readSymbols, MultiTapeTransition transition);
  
  /**
   * Called when the simulation ends to finalize tracing.
   * 
   * <p>This method is invoked once when the simulation terminates, regardless
   * of whether the input was accepted, rejected, or the simulation was stopped
   * due to reaching the maximum step limit. It provides the final state and
   * the reason for termination.</p>
   * 
   * @param finalState The final state reached when simulation ended
   * @param accepted Whether the input was accepted (true) or rejected (false)
   * @param reason The reason for ending: "final state", "no transition", or "max steps exceeded"
   * @param tapes The tapes object to show final state of all tapes
   */
  void endSimulation(State finalState, boolean accepted, String reason, MultiTape tapes);
}