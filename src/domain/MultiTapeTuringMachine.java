package domain;

import java.util.List;
import java.util.Optional;

import domain.exceptions.MaxSimulationSteps;
import infrastructure.NoOpTracer;
import interfaces.MultiTape;
import interfaces.Tracer;
import interfaces.TransitionProvider;

/**
 * Represents a complete Multi-Tape Turing Machine simulator.
 * 
 * <p>This class implements the formal definition of a Multi-Tape Turing Machine (MTTM):
 * M = (Q, Σ, Γ, δ, q₀, F) where:</p>
 * <ul>
 *   <li><strong>Q</strong> - Finite set of states (managed via TransitionProvider)</li>
 *   <li><strong>Σ</strong> - Input alphabet (subset of Symbol)</li>
 *   <li><strong>Γ</strong> - Tape alphabet (Symbol with blank represented as Optional.empty())</li>
 *   <li><strong>δ</strong> - Transition function (TransitionProvider implementation)</li>
 *   <li><strong>q₀</strong> - Start state (startState)</li>
 *   <li><strong>F</strong> - Final states (State.isFinal() == true)</li>
 * </ul>
 * 
 * <p>The simulation follows the standard algorithm:</p>
 * <ol>
 *   <li>Initialize all tapes with input on tape 0, others blank</li>
 *   <li>Set current state to start state</li>
 *   <li>Repeat until final state or no transition exists:
 *     <ol>
 *       <li>Read symbols from all tape heads</li>
 *       <li>Look up transition δ(current_state, read_symbols)</li>
 *       <li>If no transition exists, reject (return false)</li>
 *       <li>Apply transition: write symbols, move heads, change state</li>
 *     </ol>
 *   </li>
 *   <li>Accept if final state reached, reject otherwise</li>
 * </ol>
 * 
 * <p>Key features:</p>
 * <ul>
 *   <li><strong>Deterministic execution</strong>: Single transition per configuration</li>
 *   <li><strong>Infinite loop protection</strong>: Configurable step limits</li>
 *   <li><strong>Tracing support</strong>: Pluggable observers for debugging</li>
 *   <li><strong>Flexible architecture</strong>: Strategy pattern for transitions and tapes</li>
 *   <li><strong>Exception safety</strong>: Clear error conditions and handling</li>
 * </ul>
 * 
 * <p>Usage patterns:</p>
 * <pre>
 * // Basic simulation
 * boolean accepted = machine.simulate(inputSymbols);
 * 
 * // With step limit
 * boolean accepted = machine.simulate(inputSymbols, 10000);
 * 
 * // With tracing for debugging
 * boolean accepted = machine.simulate(inputSymbols, new ConsoleTracer());
 * 
 * // Full control
 * boolean accepted = machine.simulate(inputSymbols, 5000, new ConsoleTracer());
 * </pre>
 * 
 * <p>Thread safety: This class is <strong>not</strong> thread-safe. The internal tape
 * state is modified during simulation. Create separate instances for concurrent use.</p>
 * 
 * @see TransitionProvider for transition function implementations
 * @see MultiTape for tape management
 * @see Tracer for execution observation
 */
public class MultiTapeTuringMachine {
  
  /**
   * Default maximum number of simulation steps before throwing MaxSimulationSteps.
   * 
   * <p>This conservative limit prevents infinite loops while allowing most
   * reasonable computations to complete. Increase if working with machines
   * that require longer execution times.</p>
   */
  public static final int DEFAULT_MAX_STEPS = 20000;

  /** Provides the transition function δ(q, σ₁, ..., σₙ) → (q', σ'₁, ..., σ'ₙ, m₁, ..., mₙ) */
  private final TransitionProvider transitionProvider;
  
  /** Manages the n-tape storage and head positions */
  private final MultiTape tapes;
  
  /** Initial state q₀ where simulation begins */
  private final State startState;

  /**
   * Constructs a new Multi-Tape Turing Machine.
   * 
   * <p>The machine is fully configured upon construction and ready for simulation.
   * All components must be properly initialized and compatible (same number of
   * tapes in transitions and tape manager).</p>
   * 
   * @param transitionProvider Implementation of the transition function δ
   * @param tapes Multi-tape storage manager
   * @param startState Initial state q₀ for simulations
   * @throws IllegalArgumentException if any parameter is null
   */
  public MultiTapeTuringMachine(TransitionProvider transitionProvider, MultiTape tapes, State startState) {
    if (transitionProvider == null || tapes == null || startState == null) {
      throw new IllegalArgumentException("All constructor parameters must be non-null");
    }
    this.transitionProvider = transitionProvider;
    this.tapes = tapes;
    this.startState = startState;
  }

  /**
   * Simulates the machine with default settings.
   * 
   * <p>Uses default step limit and no tracing. This is the simplest way to
   * run a simulation when debugging information is not needed.</p>
   * 
   * @param input List of input symbols to place on tape 0
   * @return true if machine accepts (reaches final state), false if rejects
   * @throws MaxSimulationSteps if simulation exceeds DEFAULT_MAX_STEPS
   * @throws IllegalArgumentException if input is null
   */
  public boolean simulate(List<Symbol> input) throws MaxSimulationSteps {
    return simulate(input, DEFAULT_MAX_STEPS, new NoOpTracer());
  }
  
  /**
   * Simulates the machine with tracing enabled.
   * 
   * <p>Uses default step limit but enables execution tracing for debugging.
   * Useful when you need to observe the machine's execution without custom limits.</p>
   * 
   * @param input List of input symbols to place on tape 0
   * @param tracer Observer to receive simulation events
   * @return true if machine accepts (reaches final state), false if rejects
   * @throws MaxSimulationSteps if simulation exceeds DEFAULT_MAX_STEPS
   * @throws IllegalArgumentException if input or tracer is null
   */
  public boolean simulate(List<Symbol> input, Tracer tracer) throws MaxSimulationSteps {
    return simulate(input, DEFAULT_MAX_STEPS, tracer);
  }
  
  /**
   * Simulates the machine with custom step limit.
   * 
   * <p>Allows control over maximum execution time without tracing overhead.
   * Useful for testing or when working with machines that may require longer
   * execution times than the default.</p>
   * 
   * @param input List of input symbols to place on tape 0
   * @param maxSteps Maximum number of computation steps before timeout
   * @return true if machine accepts (reaches final state), false if rejects
   * @throws MaxSimulationSteps if simulation exceeds maxSteps
   * @throws IllegalArgumentException if input is null or maxSteps ≤ 0
   */
  public boolean simulate(List<Symbol> input, int maxSteps) throws MaxSimulationSteps {
    return simulate(input, maxSteps, new NoOpTracer());
  }

  /**
   * Simulates the machine with full control over execution parameters.
   * 
   * <p>This is the master simulation method that all other overloads delegate to.
   * Provides complete control over step limits and tracing for maximum flexibility.</p>
   * 
   * <p>Simulation algorithm:</p>
   * <ol>
   *   <li>Reset tapes and load input on tape 0</li>
   *   <li>Set current state to start state</li>
   *   <li>Notify tracer of simulation start</li>
   *   <li>Execute up to maxSteps transitions:
   *     <ol>
   *       <li>Check if current state is final (accept)</li>
   *       <li>Read symbols from all tape heads</li>
   *       <li>Look up transition for (state, symbols)</li>
   *       <li>If no transition exists (reject)</li>
   *       <li>Apply transition: write, move, change state</li>
   *       <li>Notify tracer of step completion</li>
   *     </ol>
   *   </li>
   *   <li>If maxSteps reached, throw exception</li>
   * </ol>
   * 
   * <p>Postconditions:</p>
   * <ul>
   *   <li>Tapes contain the final configuration</li>
   *   <li>Tracer has been notified of simulation end</li>
   *   <li>Return value indicates acceptance/rejection</li>
   * </ul>
   * 
   * @param input List of input symbols to place on tape 0 (other tapes start blank)
   * @param maxSteps Maximum number of computation steps before timeout (must be > 0)
   * @param tracer Observer to receive detailed simulation events (never null)
   * @return true if machine accepts (reaches State.isFinal() == true), false if no transition exists
   * @throws MaxSimulationSteps if simulation exceeds maxSteps without reaching final state or rejection
   * @throws IllegalArgumentException if any parameter is null or maxSteps ≤ 0
   */
  public boolean simulate(List<Symbol> input, int maxSteps, Tracer tracer) throws MaxSimulationSteps {
    // Validate input parameters
    if (input == null) {
      throw new IllegalArgumentException("Input cannot be null");
    }
    if (maxSteps <= 0) {
      throw new IllegalArgumentException("Maximum steps must be positive, got: " + maxSteps);
    }
    if (tracer == null) {
      throw new IllegalArgumentException("Tracer cannot be null");
    }
    
    // Initialize machine state
    this.tapes.reset(input);
    State currentState = startState;
    
    // Begin simulation tracing
    tracer.startSimulation(currentState, input, tapes);

    // Main simulation loop
    for (int i = 0; i < maxSteps; i++) {
      // Check for acceptance (final state reached)
      if (currentState.isFinal()) {
        tracer.endSimulation(currentState, true, "final state", tapes);
        return true;
      }

      // Read current symbols from all tape heads
      Optional<Symbol>[] readSymbols = tapes.read();
      
      // Look up transition function: δ(current_state, read_symbols)
      Optional<MultiTapeTransition> transition = this.transitionProvider.calculateTransition(currentState, readSymbols);
      
      // Trace this computation step
      tracer.step(i + 1, currentState, readSymbols, transition.orElse(null));
      
      // Check for rejection (no applicable transition)
      if (transition.isEmpty()) {
        tracer.endSimulation(currentState, false, "no transition", tapes);
        return false;
      }
      
      // Apply the transition: write symbols, move heads, change state
      tapes.write(transition.get().writeSymbol());
      tapes.applyMovements(transition.get().movements());
      currentState = transition.get().to();
    }

    // Maximum steps exceeded - this indicates potential infinite loop
    tracer.endSimulation(currentState, false, "max steps exceeded", tapes);
    throw new MaxSimulationSteps(maxSteps);
  }
}
