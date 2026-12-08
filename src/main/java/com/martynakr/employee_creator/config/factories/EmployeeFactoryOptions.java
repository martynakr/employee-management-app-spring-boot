package com.martynakr.employee_creator.config.factories;

public class EmployeeFactoryOptions {
    String firstName;
    String lastName;
    String personalEmail;
    String workEmail;

    private EmployeeFactoryOptions(Builder builder) {
        this.firstName = builder.firstName;
        this.lastName = builder.lastName;
        this.personalEmail = builder.personalEmail;
        this.workEmail = builder.workEmail;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {

        String firstName;
        String lastName;
        String personalEmail;
        String workEmail;

        public Builder firstName(String firstName) {
            this.firstName = firstName;
            return this;

        }

        public Builder lastName(String lastName) {
            this.lastName = lastName;
            return this;

        }

        public Builder personalEmail(String personalEmail) {
            this.personalEmail = personalEmail;
            return this;

        }

        public Builder workEmail(String workEmail) {
            this.workEmail = workEmail;
            return this;

        }

        public EmployeeFactoryOptions build() {
            return new EmployeeFactoryOptions(this);

        }
    }
}
