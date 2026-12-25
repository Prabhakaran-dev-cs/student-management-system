package com.college.sms.model;

public class Department {

    private final Long departmentId ;
    private String departmentCode ;
    private String departmentName ;
    private String description ;
    private String officeLocation ;

    public Department(String departmentCode, String departmentName, String description , String officeLocation ) {
        this(null, departmentCode , departmentName , description ,officeLocation) ;
    }

    public Department(Long departmentId, String departmentCode, String departmentName, String description , String officeLocation) {
        this.departmentId = departmentId;
        this.departmentCode = departmentCode;
        this.departmentName = departmentName;
        this.description = description;
        this.officeLocation = officeLocation ;
    }

    public Long getDepartmentId() {
        return departmentId;
    }

    public String getDepartmentCode() {
        return departmentCode;
    }

    public String getDepartmentName() {
        return departmentName;
    }

    public String getDescription() {
        return description;
    }

    public String getOfficeLocation() {
        return officeLocation ;
    }

    // Update methods
    public void updateDepartmentName(String departmentName) {
        this.departmentName = departmentName;
    }

    public void updateDescription(String description) {
        this.description = description;
    }

    @Override
    public String toString() {
        return "Department{" +
                "departmentId=" + departmentId +
                ", departmentCode='" + departmentCode + '\'' +
                ", departmentName='" + departmentName + '\'' +
                ", description='" + description + '\'' +
                '}';
    }

}
