package interfaces;

import domain.MultiTapeTuringMachine;

/**
 * Interface for reading and constructing Multi-Tape Turing Machine instances from external sources.
 * 
 * <p>This interface abstracts the process of creating Turing machine instances from various
 * input formats and sources. It follows the Factory pattern, allowing different implementations
 * to handle different input formats while providing a consistent interface for machine creation.</p>
 * 
 * <p>Common implementations include:</p>
 * <ul>
 *   <li><strong>FileMultiTapeTuringMachineReader</strong>: Reads from text files with specific format</li>
 *   <li><strong>JsonMultiTapeTuringMachineReader</strong>: Parses JSON machine definitions</li>
 *   <li><strong>XmlMultiTapeTuringMachineReader</strong>: Handles XML-based machine descriptions</li>
 *   <li><strong>DatabaseMultiTapeTuringMachineReader</strong>: Loads machines from database</li>
 *   <li><strong>WebMultiTapeTuringMachineReader</strong>: Fetches machine definitions from web services</li>
 * </ul>
 * 
 * <p>The reader is responsible for:</p>
 * <ul>
 *   <li>Parsing the input format and extracting machine components</li>
 *   <li>Validating the machine definition for completeness and consistency</li>
 *   <li>Creating and properly configuring all necessary components</li>
 *   <li>Assembling the final MultiTapeTuringMachine instance</li>
 *   <li>Providing meaningful error messages for invalid inputs</li>
 * </ul>
 * 
 * <p>This abstraction allows the same machine definitions to be stored and loaded
 * from different sources without changing the core simulation logic.</p>
 */
public interface MultiTapeTuringMachineReader {
  
  /**
   * Reads and constructs a Multi-Tape Turing Machine from the configured source.
   * 
   * <p>This method performs the complete process of loading a machine definition
   * and creating a fully functional MultiTapeTuringMachine instance. The process
   * typically involves:</p>
   * 
   * <ol>
   *   <li><strong>Input validation</strong>: Verify source accessibility and format</li>
   *   <li><strong>Parsing</strong>: Extract machine components (states, alphabet, transitions, etc.)</li>
   *   <li><strong>Validation</strong>: Ensure machine definition is complete and consistent</li>
   *   <li><strong>Component creation</strong>: Instantiate States, Symbols, Transitions</li>
   *   <li><strong>Provider setup</strong>: Configure TransitionProvider with transitions</li>
   *   <li><strong>Tape configuration</strong>: Set up MultiTape with correct number of tapes</li>
   *   <li><strong>Machine assembly</strong>: Create final MultiTapeTuringMachine instance</li>
   * </ol>
   * 
   * <p>The method should validate that:</p>
   * <ul>
   *   <li>All states referenced in transitions are defined in the state set</li>
   *   <li>All symbols used in transitions are part of the tape alphabet</li>
   *   <li>The initial state exists in the state set</li>
   *   <li>All final states exist in the state set</li>
   *   <li>The number of tapes is consistent across all transitions</li>
   *   <li>The blank symbol is properly defined</li>
   * </ul>
   * 
   * @return A fully configured and ready-to-use MultiTapeTuringMachine instance
   * @throws Exception if the source cannot be read, the format is invalid,
   *                   the machine definition is incomplete or inconsistent,
   *                   or any other error occurs during construction
   * @throws java.io.IOException if there are I/O problems accessing the source
   * @throws IllegalArgumentException if the machine definition is malformed
   * @throws java.text.ParseException if the format cannot be parsed
   */
  MultiTapeTuringMachine read() throws Exception;
}
