package com.scheduler.simulator.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class SimulationResult {
    @JsonProperty("gantt")
    private List<GanttEntry> gantt = new ArrayList<>();

    @JsonProperty("processes")
    private List<ProcessDTO> processes = new ArrayList<>();

    @JsonProperty("context_switches")
    private int contextSwitches;

    @JsonProperty("avg_waiting_time")
    private double avgWaitingTime;

    @JsonProperty("avg_turnaround_time")
    private double avgTurnaroundTime;

    @JsonProperty("avg_response_time")
    private double avgResponseTime;

    @JsonProperty("cpu_utilisation")
    private double cpuUtilisation;

    @JsonProperty("throughput")
    private double throughput;

    public SimulationResult() {
    }

    public List<GanttEntry> getGantt() {
        return gantt;
    }

    public List<ProcessDTO> getProcesses() {
        return processes;
    }

    public int getContextSwitches() {
        return contextSwitches;
    }

    public double getAvgWaitingTime() {
        return avgWaitingTime;
    }

    public double getAvgTurnaroundTime() {
        return avgTurnaroundTime;
    }

    public double getAvgResponseTime() {
        return avgResponseTime;
    }

    public double getCpuUtilisation() {
        return cpuUtilisation;
    }

    public double getThroughput() {
        return throughput;
    }

    public Metrics toMetrics() {
        return new Metrics(
                avgWaitingTime,
                avgTurnaroundTime,
                avgResponseTime,
                cpuUtilisation,
                throughput,
                contextSwitches
        );
    }
}
