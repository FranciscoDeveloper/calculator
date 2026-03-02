package com.raven.calculator.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;

public class EmailValidationResponse implements Serializable {
    private String email;

    @JsonProperty("did_you_mean")
    private String didYouMean;

    private String user;

    private String domain;

    @JsonProperty("format_valid")
    private boolean formatValid;

    @JsonProperty("mx_found")
    private boolean mxFound;

    @JsonProperty("smtp_check")
    private boolean smtpCheck;

    @JsonProperty("catch_all")
    private Boolean catchAll; // Boolean porque puede ser null

    private boolean role;

    private boolean disposable;

    private boolean free;

    private double score;

    // Constructor vacío (requerido por Jackson)
    public EmailValidationResponse() {}

    // Getters y Setters

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getDidYouMean() {
        return didYouMean;
    }

    public void setDidYouMean(String didYouMean) {
        this.didYouMean = didYouMean;
    }

    public String getUser() {
        return user;
    }

    public void setUser(String user) {
        this.user = user;
    }

    public String getDomain() {
        return domain;
    }

    public void setDomain(String domain) {
        this.domain = domain;
    }

    public boolean isFormatValid() {
        return formatValid;
    }

    public void setFormatValid(boolean formatValid) {
        this.formatValid = formatValid;
    }

    public boolean isMxFound() {
        return mxFound;
    }

    public void setMxFound(boolean mxFound) {
        this.mxFound = mxFound;
    }

    public boolean isSmtpCheck() {
        return smtpCheck;
    }

    public void setSmtpCheck(boolean smtpCheck) {
        this.smtpCheck = smtpCheck;
    }

    public Boolean getCatchAll() {
        return catchAll;
    }

    public void setCatchAll(Boolean catchAll) {
        this.catchAll = catchAll;
    }

    public boolean isRole() {
        return role;
    }

    public void setRole(boolean role) {
        this.role = role;
    }

    public boolean isDisposable() {
        return disposable;
    }

    public void setDisposable(boolean disposable) {
        this.disposable = disposable;
    }

    public boolean isFree() {
        return free;
    }

    public void setFree(boolean free) {
        this.free = free;
    }

    public double getScore() {
        return score;
    }

    public void setScore(double score) {
        this.score = score;
    }
}
