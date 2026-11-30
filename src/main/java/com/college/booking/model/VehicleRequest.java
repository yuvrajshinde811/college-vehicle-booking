package com.college.booking.model;

import java.sql.Date;
import java.sql.Time;
import java.sql.Timestamp;

public class VehicleRequest {
    private int requestId;
    private int staffId;
    private String destination;
    private Date travelDate;
    private Time travelTime;
    private String purpose;
    private int passengerCount;
    private String requestStatus; // PENDING, APPROVED, REJECTED
    private String adminRemarks;
    private Timestamp createdAt;

    // Joined display fields
    private String staffName;
    private String staffDepartment;
    private String allocatedVehicleNumber;
    private String allocatedVehicleModel;
    private String allocatedDriverName;
    private String allocatedDriverPhone;
    private String tripStatus;

    public int getRequestId() { return requestId; }
    public void setRequestId(int requestId) { this.requestId = requestId; }

    public int getStaffId() { return staffId; }
    public void setStaffId(int staffId) { this.staffId = staffId; }

    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }

    public Date getTravelDate() { return travelDate; }
    public void setTravelDate(Date travelDate) { this.travelDate = travelDate; }

    public Time getTravelTime() { return travelTime; }
    public void setTravelTime(Time travelTime) { this.travelTime = travelTime; }

    public String getPurpose() { return purpose; }
    public void setPurpose(String purpose) { this.purpose = purpose; }

    public int getPassengerCount() { return passengerCount; }
    public void setPassengerCount(int passengerCount) { this.passengerCount = passengerCount; }

    public String getRequestStatus() { return requestStatus; }
    public void setRequestStatus(String requestStatus) { this.requestStatus = requestStatus; }

    public String getAdminRemarks() { return adminRemarks; }
    public void setAdminRemarks(String adminRemarks) { this.adminRemarks = adminRemarks; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public String getStaffName() { return staffName; }
    public void setStaffName(String staffName) { this.staffName = staffName; }

    public String getStaffDepartment() { return staffDepartment; }
    public void setStaffDepartment(String staffDepartment) { this.staffDepartment = staffDepartment; }

    public String getAllocatedVehicleNumber() { return allocatedVehicleNumber; }
    public void setAllocatedVehicleNumber(String allocatedVehicleNumber) { this.allocatedVehicleNumber = allocatedVehicleNumber; }

    public String getAllocatedVehicleModel() { return allocatedVehicleModel; }
    public void setAllocatedVehicleModel(String allocatedVehicleModel) { this.allocatedVehicleModel = allocatedVehicleModel; }

    public String getAllocatedDriverName() { return allocatedDriverName; }
    public void setAllocatedDriverName(String allocatedDriverName) { this.allocatedDriverName = allocatedDriverName; }

    public String getAllocatedDriverPhone() { return allocatedDriverPhone; }
    public void setAllocatedDriverPhone(String allocatedDriverPhone) { this.allocatedDriverPhone = allocatedDriverPhone; }

    public String getTripStatus() { return tripStatus; }
    public void setTripStatus(String tripStatus) { this.tripStatus = tripStatus; }
}
