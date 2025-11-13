package utils;

public class TestResult {
    private String scenarioName;
    private String expected;
    private String actual;
    private String status;

    public TestResult(String scenarioName, String expected, String actual, String status) {
        this.scenarioName = scenarioName;
        this.expected = expected;
        this.actual = actual;
        this.status = status;
    }

    // Getters
    public String getScenarioName() { return scenarioName; }
    public String getExpected() { return expected; }
    public String getActual() { return actual; }
    public String getStatus() { return status; }
}