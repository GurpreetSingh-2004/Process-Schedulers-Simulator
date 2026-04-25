package com.scheduler.simulator.model;

public class Metrics {
    private final double avgWaiting;
    private final double avgTurnaround;
    private final double avgResponse;
    private final double cpuUtilisation;
    private final double throughput;
    private final int contextSwitches;

    public Metrics(double avgWaiting, double avgTurnaround, double avgResponse,
                   double cpuUtilisation, double throughput, int contextSwitches) {
        this.avgWaiting = avgWaiting;
        this.avgTurnaround = avgTurnaround;
        this.avgResponse = avgResponse;
        this.cpuUtilisation = cpuUtilisation;
        this.throughput = throughput;
        this.contextSwitches = contextSwitches;
    }

    public double getAvgWaiting() {
        return avgWaiting;
    }

    public double getAvgTurnaround() {
        return avgTurnaround;
    }

    public double getAvgResponse() {
        return avgResponse;
    }

    public double getCpuUtilisation() {
        return cpuUtilisation;
    }

    public double getThroughput() {
        return throughput;
    }

    public int getContextSwitches() {
        return contextSwitches;
    }
}
