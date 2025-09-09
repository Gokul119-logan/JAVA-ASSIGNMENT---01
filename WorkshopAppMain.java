package com.carworkshop;
import java.util.*;
import java.time.LocalDate;


class Vehicle {
    private String regNo;
    private String ownerName;
    private String model;
    private int mileage;
    private LocalDate lastServiceDate;

    public Vehicle(String regNo, String ownerName, String model, int mileage, LocalDate lastServiceDate) {
        this.regNo = regNo;
        this.ownerName = ownerName;
        this.model = model;
        this.mileage = mileage;
        this.lastServiceDate = lastServiceDate;
    }

    public String getRegNo() { return regNo; }
    public String getOwnerName() { return ownerName; }
    public String getModel() { return model; }
    public int getMileage() { return mileage; }
    public LocalDate getLastServiceDate() { return lastServiceDate; }

    public void setMileage(int mileage) { this.mileage = mileage; }
    public void setLastServiceDate(LocalDate date) { this.lastServiceDate = date; }

    @Override
    public String toString() {
        return "Vehicle{" + regNo + ", " + ownerName + ", " + model + ", " + mileage + ", " + lastServiceDate + "}";
    }
}


abstract class ServiceJob {
    protected static int counter = 1000;

    protected int jobId;
    protected Vehicle vehicle;
    protected String serviceType;
    protected List<String> partsUsed;
    protected String status; // Encapsulated status control
    protected double partsCost;

    public ServiceJob(Vehicle vehicle, String serviceType, List<String> partsUsed, double partsCost) {
        this.jobId = counter++;
        this.vehicle = vehicle;
        this.serviceType = serviceType;
        this.partsUsed = partsUsed;
        this.status = "OPEN";
        this.partsCost = partsCost;
    }

    public int getJobId() { return jobId; }
    public Vehicle getVehicle() { return vehicle; }
    public String getServiceType() { return serviceType; }
    public List<String> getPartsUsed() { return partsUsed; }
    public String getStatus() { return status; }

    public boolean updateStatus(String newStatus) {
        List<String> validTransitions = Arrays.asList("OPEN", "IN_PROGRESS", "READY", "DELIVERED");
        int current = validTransitions.indexOf(this.status);
        int next = validTransitions.indexOf(newStatus);
        if (next == current + 1) {
            this.status = newStatus;
            return true;
        }
        return false;
    }

    public abstract double calculateLaborCost();
    public double calculateTotalCost() {
        return partsCost + calculateLaborCost();
    }


    public String generateInvoice() {
        return "Invoice for Job #" + jobId + " | Total: $" + calculateTotalCost();
    }

    public String generateInvoice(double coupon) {
        double total = calculateTotalCost();
        double discount = Math.min(coupon, total);
        return "Invoice for Job #" + jobId + " | Total: $" + (total - discount) + " (Coupon: $" + discount + ")";
    }

    @Override
    public String toString() {
        return "Job#" + jobId + " - " + serviceType + " [" + status + "]";
    }
}


class BasicServiceJob extends ServiceJob {
    public BasicServiceJob(Vehicle vehicle, String serviceType, List<String> partsUsed, double partsCost) {
        super(vehicle, serviceType, partsUsed, partsCost);
    }

    @Override
    public double calculateLaborCost() {
        return 100.0;
    }
}

class PremiumServiceJob extends ServiceJob {
    public PremiumServiceJob(Vehicle vehicle, String serviceType, List<String> partsUsed, double partsCost) {
        super(vehicle, serviceType, partsUsed, partsCost);
    }

    @Override
    public double calculateLaborCost() {
        return 200.0;
    }
}

class Mechanic {
    private int mechId;
    private String name;
    private String grade;
    private List<String> skills;
    private List<ServiceJob> assignedJobs;

    public Mechanic(int mechId, String name, String grade, List<String> skills) {
        this.mechId = mechId;
        this.name = name;
        this.grade = grade;
        this.skills = skills;
        this.assignedJobs = new ArrayList<>();
    }

    public void assignJob(ServiceJob job) {
        assignedJobs.add(job);
    }

    public int getProductivity() {
        return assignedJobs.size();
    }

    public String getName() {
        return name;
    }

    public List<ServiceJob> getAssignedJobs() {
        return assignedJobs;
    }

    @Override
    public String toString() {
        return "Mechanic " + name + " (Grade: " + grade + ")";
    }
}

class WorkshopService {
    private List<Vehicle> vehicles;
    private List<ServiceJob> jobs;
    private List<Mechanic> mechanics;

    public WorkshopService() {
        vehicles = new ArrayList<>();
        jobs = new ArrayList<>();
        mechanics = new ArrayList<>();
    }

    public void registerVehicle(Vehicle v) {
        vehicles.add(v);
        System.out.println("Registered: " + v);
    }

    public void addMechanic(Mechanic m) {
        mechanics.add(m);
        System.out.println("Mechanic added: " + m);
    }

    public ServiceJob createJob(String type, Vehicle vehicle, List<String> partsUsed, double partsCost) {
        ServiceJob job;
        if (type.equalsIgnoreCase("premium")) {
            job = new PremiumServiceJob(vehicle, type, partsUsed, partsCost);
        } else {
            job = new BasicServiceJob(vehicle, type, partsUsed, partsCost);
        }
        jobs.add(job);
        System.out.println("Created job: " + job);
        return job;
    }

    public void assignJobToMechanic(ServiceJob job, Mechanic mechanic) {
        mechanic.assignJob(job);
        System.out.println("Assigned Job#" + job.getJobId() + " to " + mechanic.getName());
    }

    public void updateJobStatus(ServiceJob job, String status) {
        if (job.updateStatus(status)) {
            System.out.println("Updated Job#" + job.getJobId() + " to " + status);
        } else {
            System.out.println("Invalid status transition for Job#" + job.getJobId());
        }
    }

    public void printInvoices() {
        for (ServiceJob job : jobs) {
            if (job.getStatus().equals("DELIVERED")) {
                System.out.println(job.generateInvoice());
            }
        }
    }

    public void printMechanicProductivity() {
        for (Mechanic m : mechanics) {
            System.out.println(m.getName() + " handled " + m.getProductivity() + " jobs today.");
        }
    }
}

public class WorkshopAppMain {
    public static void main(String[] args) {
        WorkshopService service = new WorkshopService();

        Vehicle v1 = new Vehicle("MH12AB1234", "John Doe", "Honda City", 45000, LocalDate.of(2023, 10, 5));
        Vehicle v2 = new Vehicle("MH14CD5678", "Jane Smith", "Toyota Corolla", 30000, LocalDate.of(2024, 5, 20));

        service.registerVehicle(v1);
        service.registerVehicle(v2);

        Mechanic m1 = new Mechanic(1, "Mike", "A", Arrays.asList("Oil Change", "Brake Repair"));
        Mechanic m2 = new Mechanic(2, "Sara", "B", Arrays.asList("AC Repair", "Engine Tune-up"));

        service.addMechanic(m1);
        service.addMechanic(m2);

        ServiceJob job1 = service.createJob("basic", v1, Arrays.asList("Oil Filter", "Engine Oil"), 500);
        ServiceJob job2 = service.createJob("premium", v2, Arrays.asList("Brake Pads", "Coolant"), 1000);

        service.assignJobToMechanic(job1, m1);
        service.assignJobToMechanic(job2, m2);

        service.updateJobStatus(job1, "IN_PROGRESS");
        service.updateJobStatus(job1, "READY");
        service.updateJobStatus(job1, "DELIVERED");

        service.updateJobStatus(job2, "IN_PROGRESS");
        service.updateJobStatus(job2, "READY");
        service.updateJobStatus(job2, "DELIVERED");

        System.out.println("\n--- Invoices ---");
        service.printInvoices();

        System.out.println("\n--- Mechanic Productivity ---");
        service.printMechanicProductivity();
    }
}
	