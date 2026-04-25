package com.scheduler.simulator.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ProcessDTO {
    @JsonProperty("pid")
    private int pid;

    @JsonProperty("arrival_time")
    private int arrivalTime;

    @JsonProperty("burst_time")
    private int burstTime;

    @JsonProperty("priority")
    private int priority;

    @JsonProperty("waiting_time")
    private Integer waitingTime;

    @JsonProperty("turnaround_time")
    private Integer turnaroundTime;

    @JsonProperty("response_time")
    private Integer responseTime;

    public ProcessDTO() {
    }

    public ProcessDTO(int pid, int arrivalTime, int burstTime, int priority) {
        this.pid = pid;
        this.arrivalTime = arrivalTime;
        this.burstTime = burstTime;
        this.priority = priority;
    }

    public int getPid() {
        return pid;
    }

    public int getArrivalTime() {
        return arrivalTime;
    }

    public int getBurstTime() {
        return burstTime;
    }

    public int getPriority() {
        return priority;
    }

    public Integer getWaitingTime() {
        return waitingTime;
    }

    public Integer getTurnaroundTime() {
        return turnaroundTime;
    }

    public Integer getResponseTime() {
        return responseTime;
    }
}
