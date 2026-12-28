
package com.example.demo;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class BallRequest {

    @NotNull
    @Min(1)
    private Integer innings;

    @NotNull
    @Min(0)
    private Integer runs;

    private Boolean wicket = false;

    private Boolean legalDelivery = true;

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

    public Boolean getWicket() {
        return wicket;
    }

    public void setWicket(Boolean wicket) {
        this.wicket = wicket;
    }

    public Boolean getLegalDelivery() {
        return legalDelivery;
    }

    public void setLegalDelivery(Boolean legalDelivery) {
        this.legalDelivery = legalDelivery;
    }
}
