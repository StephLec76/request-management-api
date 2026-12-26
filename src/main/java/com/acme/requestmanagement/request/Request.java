package com.acme.requestmanagement.request;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotEmpty;

@Entity
@Table(name = "requests")
public class Request {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotEmpty
    private String title;

    @Enumerated(EnumType.STRING)
    private RequestStatus status;
    private String description;

    public Request() {

    }

    public Request(String title, RequestStatus status, String description) {
        this.title = title;
        this.status = status;
        this.description = description;
    }

    public Request(Long id, String title, RequestStatus status, String description) {
        this.id = id;
        this.title = title;
        this.status = status;
        this.description = description;
    }

    public Request(String title, String description) {
        this.title = title;
        this.status = RequestStatus.TODO;
        this.description = description;
    }

    public Long getId() {
        return this.id;
    }

    public String getTitle() {
        return this.title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public RequestStatus getStatus() {
        return this.status;
    }

    public void setStatus(RequestStatus status) {
        this.status = status;
    }

    public String getDescription() {
        return this.description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

}
