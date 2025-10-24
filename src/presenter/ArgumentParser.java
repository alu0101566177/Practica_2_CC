package presenter;

import java.util.List;

public class ArgumentParser {
  
  private String machineFilePath;
  private List<String> inputStrings;
  private boolean showHelp;
  private boolean enableTrace;
  
  public ArgumentParser(String[] args) {
    parseArguments(args);
  }
  
  private void parseArguments(String[] args) {
    if (args.length == 0) {
      showHelp = true;
      return;
    }
    
    // Check for help flag
    for (String arg : args) {
      if ("--help".equals(arg) || "-h".equals(arg)) {
        showHelp = true;
        return;
      }
    }
    
    if (args.length < 2) {
      throw new IllegalArgumentException("Insufficient arguments. Use --help for usage information.");
    }
    
    // Parse flags and collect non-flag arguments
    java.util.ArrayList<String> nonFlagArgs = new java.util.ArrayList<>();
    
    for (String arg : args) {
      if ("--trace".equals(arg)) {
        enableTrace = true;
      } else if (!"--help".equals(arg) && !"-h".equals(arg)) {
        nonFlagArgs.add(arg);
      }
    }
    
    if (nonFlagArgs.size() < 2) {
      throw new IllegalArgumentException("Insufficient arguments. Need at least machine file and one input string. Use --help for usage information.");
    }
    
    // First non-flag argument is the machine file path
    machineFilePath = nonFlagArgs.get(0);
    
    // Remaining non-flag arguments are input strings to process
    inputStrings = nonFlagArgs.subList(1, nonFlagArgs.size());
  }
  
  public String getMachineFilePath() {
    return machineFilePath;
  }
  
  public List<String> getInputStrings() {
    return inputStrings;
  }
  
  public boolean shouldShowHelp() {
    return showHelp;
  }
  
  public boolean isTraceEnabled() {
    return enableTrace;
  }
  
  public void printHelp() {
    System.out.println("Multi-Tape Turing Machine Simulator");
    System.out.println("===================================");
    System.out.println();
    System.out.println("Usage:");
    System.out.println("  java App [options] <machine_file> <input1> [input2] [input3] ...");
    System.out.println();
    System.out.println("Arguments:");
    System.out.println("  machine_file    Path to the Turing machine definition file");
    System.out.println("  input1, input2  Input strings to process with the machine");
    System.out.println();
    System.out.println("Options:");
    System.out.println("  --help, -h      Show this help message");
    System.out.println("  --trace         Enable detailed tracing of the simulation");
    System.out.println();
    System.out.println("Machine file format:");
    System.out.println("  Line 1: States (q1 q2 q3 ...)");
    System.out.println("  Line 2: Input alphabet (a b c ...)");
    System.out.println("  Line 3: Tape alphabet (A B C _ ...)");
    System.out.println("  Line 4: Initial state (q1)");
    System.out.println("  Line 5: Blank symbol (_)");
    System.out.println("  Line 6: Final states (q2 q3 ...)");
    System.out.println("  Line 7: Number of tapes (optional, defaults to 1)");
    System.out.println("  Line 8+: Transitions (q1 a1 a2 q2 b1 b2 L R)");
    System.out.println();
    System.out.println("Examples:");
    System.out.println("  java App machine.txt \"abc\" \"def\"");
    System.out.println("  java App --trace machine.txt \"abc\"");
    System.out.println("  java App --help");
  }
  
  public void validate() {
    if (showHelp) {
      return;
    }
    
    if (machineFilePath == null || machineFilePath.trim().isEmpty()) {
      throw new IllegalArgumentException("Machine file path cannot be empty");
    }
    
    if (inputStrings == null || inputStrings.isEmpty()) {
      throw new IllegalArgumentException("At least one input string must be provided");
    }
    
    // Check for empty input strings
    for (String input : inputStrings) {
      if (input == null) {
        throw new IllegalArgumentException("Input strings cannot be null");
      }
    }
  }
}