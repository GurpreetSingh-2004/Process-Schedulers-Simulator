package com.scheduler.simulator.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SimulationRequest {
    @JsonProperty("algorithm")
    private String algorithm;

    @JsonProperty("processes")
    private List<ProcessDTO> processes;

    @JsonProperty("params")
    private Map<String, Object> params = new HashMap<>();

    public SimulationRequest() {
    }

    public SimulationRequest(String algorithm, List<ProcessDTO> processes, Map<String, Object> params) {
        this.algorithm = algorithm;
        this.processes = processes;
        this.params = params;
    }

    public String getAlgorithm() {
        return algorithm;
    }

    public void setAlgorithm(String algorithm) {
        this.algorithm = algorithm;
    }

    public List<ProcessDTO> getProcesses() {
        return processes;
    }

    public void setProcesses(List<ProcessDTO> processes) {
        this.processes = processes;
    }

    public Map<String, Object> getParams() {
        return params;
    }

    public void setParams(Map<String, Object> params) {
        this.params = params;
    }
}
