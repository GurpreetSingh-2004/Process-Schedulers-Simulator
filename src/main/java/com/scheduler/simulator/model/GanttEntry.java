package com.scheduler.simulator.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class GanttEntry {
    @JsonProperty("pid")
    private int pid;

    @JsonProperty("start")
    private int start;

    @JsonProperty("end")
    private int end;

    @JsonProperty("queue_level")
    private Integer queueLevel;

    public GanttEntry() {
    }

    public int getPid() {
        return pid;
    }

    public int getStart() {
        return start;
    }

    public int getEnd() {
        return end;
    }

    public Integer getQueueLevel() {
        return queueLevel;
    }
}
