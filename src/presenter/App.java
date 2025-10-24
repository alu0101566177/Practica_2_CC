package presenter;

import java.util.List;

import domain.MultiTapeTuringMachine;
import domain.Symbol;
import domain.exceptions.MaxSimulationSteps;
import infrastructure.ConsoleTracer;
import infrastructure.FileMultiTapeTuringMachineReader;
import infrastructure.NoOpTracer;
import interfaces.Tracer;

public class App {
  
  public static void main(String[] args) {
    try {
      // Parse command line arguments
      ArgumentParser parser = new ArgumentParser(args);
      
      // Show help if requested
      if (parser.shouldShowHelp()) {
        parser.printHelp();
        return;
      }
      
      // Validate arguments
      parser.validate();
      
      // Read the Turing machine from file
      System.out.println("Loading Turing machine from: " + parser.getMachineFilePath());
      FileMultiTapeTuringMachineReader reader = new FileMultiTapeTuringMachineReader(parser.getMachineFilePath());
      MultiTapeTuringMachine machine = reader.read();
      System.out.println("Machine loaded successfully.");
      System.out.println();
      
      // Create appropriate tracer
      Tracer tracer = parser.isTraceEnabled() ? new ConsoleTracer() : new NoOpTracer();
      
      // Process each input string
      List<String> inputStrings = parser.getInputStrings();
      for (int i = 0; i < inputStrings.size(); i++) {
        String inputString = inputStrings.get(i);
        System.out.println("Processing input " + (i + 1) + ": \"" + inputString + "\"");
        
        try {
          // Convert string to list of symbols
          List<Symbol> input = Symbol.fromString(inputString);
          
          // Simulate the machine with tracer
          boolean accepted = machine.simulate(input, tracer);
          
          // Display result
          String result = accepted ? "ACCEPTED" : "REJECTED";
          System.out.println("Result: " + result);
          
        } catch (Exception e) {
          System.out.println("Error processing input: " + e.getMessage());
        }
        
        System.out.println();
      }
      
      System.out.println("Simulation completed.");
      
    } catch (IllegalArgumentException e) {
      System.err.println("Error: " + e.getMessage());
      System.err.println("Use --help for usage information.");
      System.exit(1);
    } catch (MaxSimulationSteps e) {
      System.err.println("Error: " + e.getMessage());
      System.exit(0);
    } catch (Exception e) {
      System.err.println("Unexpected error: " + e.getMessage());
      e.printStackTrace();
      System.exit(1);
    }
  }
}
