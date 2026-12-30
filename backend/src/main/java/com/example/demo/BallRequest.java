
package com.example.demo;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class BallRequest {

    @NotNull
    @Min(1)
    @Max(2)
    private Integer innings;

    // Runs scored by the batter
    @NotNull
    @Min(0)
    @Max(6)
    private Integer runs;

    // NORMAL, WIDE, NO_BALL, BYE, LEG_BYE
    @NotBlank
    private String extraType = "NORMAL";

    // Includes automatic penalty for wides and no-balls
    @NotNull
    @Min(0)
    @Max(100)
    private Integer extraRuns = 0;

    private Boolean wicket = false;

    public Integer getInnings() {
        return innings;
    }

    public void setInnings(Integer innings) {
        this.innings = innings;
    }

    public Integer getRuns() {
        return runs;
    }

    public void setRuns(Integer runs) {
        this.runs = runs;
    }

    public String getExtraType() {
        return extraType;
    }

    public void setExtraType(String extraType) {
        this.extraType = extraType;
    }

    public Integer getExtraRuns() {
        return extraRuns;
    }

    public void setExtraRuns(Integer extraRuns) {
        this.extraRuns = extraRuns;
    }

    public Boolean getWicket() {
        return wicket;
    }

    public void setWicket(Boolean wicket) {
        this.wicket = wicket;
    }
}
