package domain.exceptions;

public class MaxSimulationSteps extends Exception {
  public MaxSimulationSteps() {
    super("Simulation exceeded maximum allowed steps - possible infinite loop detected");
  }
  
  public MaxSimulationSteps(int maxSteps) {
    super("Simulation exceeded maximum allowed steps (" + maxSteps + ") - possible infinite loop detected");
  }
}
