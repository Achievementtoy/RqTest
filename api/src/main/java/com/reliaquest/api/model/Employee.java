package com.reliaquest.api.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

public class Employee {
    @Getter
    @Setter
    private UUID id;

    @Getter
    @Setter
    @JsonProperty("employee_name")
    private String name;

    @Getter
    @Setter
    @JsonProperty("employee_salary")
    private Integer salary;

    @Getter
    @Setter
    @JsonProperty("employee_age")
    private Integer age;

    @Getter
    @Setter
    @JsonProperty("employee_title")
    private String title;

    @Getter
    @Setter
    @JsonProperty("employee_email")
    private String email;
}
