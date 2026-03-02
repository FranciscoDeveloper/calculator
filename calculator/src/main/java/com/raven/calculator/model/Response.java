package com.raven.calculator.model;

import java.io.Serializable;

public class Response implements Serializable {

    public Response() {
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getDetail() {
        return detail;
    }

    public void setDetail(String detail) {
        this.detail = detail;
    }

    private String status;
    private String message;
    private String detail;

    public static Builder builder() {
        return new Builder();
    }

    private Response(Builder builder) {
        this.status = builder.status;
        this.message = builder.message;
        this.detail = builder.detail;
    }

    public static class Builder {

        private String status;
        private String message;
        private String detail;


        public Builder status(String status) {
            this.status = status;
            return this;
        }

        public Builder message(String message) {
            this.message = message;
            return this;
        }

        public Builder detail(String detail) {
            this.detail = detail;
            return this;
        }

        public Response build() {
            return new Response(this);
        }
    }
}
