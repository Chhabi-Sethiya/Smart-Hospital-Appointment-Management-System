import java.util.*;
import java.util.function.*;
import java.util.stream.*;

public class DPM {

    record Doctor(int id, String name , String specialization, int fee) {}
    record Patient(int id, String name, String phone) {}


    static List<Doctor> doctors = List.of(
        new Doctor(101, "Dr. Amit", "Cardiologist", 800),
        new Doctor(102, "Dr. Priya", "Dermatologist", 600),
        new Doctor(103, "Dr. Rahul", "Neurologist", 1000),
        new Doctor(104, "Dr. Neha", "Dentist", 500),
        new Doctor(105, "Dr. Karan", "Orthopedic", 700)
    );


    static Map<Integer, Patient> patients = Map.of(
        201, new Patient(201, "Rahul", "9876543210"),
        202, new Patient(202, "Priya", "9876543211"),
        203, new Patient(203, "Aman", "9876543212"),
        204, new Patient(204, "Sneha", "9876543213"),
        205, new Patient(205, "Rohan", "9876543214")

    );


    public static void displayAllDoctors() {
        System.out.println("\\n========== ALL DOCTORS ========== ");

        Consumer<Doctor> display = doctor ->
            System.out.println(
                doctor.id() + " | " +
                doctor.name() + " | " +
                doctor.specialization() + " | Rs." +
                doctor.fee()
            );

        doctors.forEach(display);
    }


    public static void searchDoctorBySpecialization(String specialization) {

        System.out.println("\n========== SEARCH DOCTOR ==========");

        Predicate<Doctor> condition =
            doctor -> doctor.specialization()
                            .equalsIgnoreCase(specialization.strip());

        List<Doctor> result = doctors.stream()
                                     .filter(condition)
                                     .toList();

        if (result.isEmpty()) {
            System.out.println("No doctor found.");
        } else {
            result.forEach(System.out::println);
        }
    }


    public static void searchPatientById(int patientId) {

        System.out.println("\n========== SEARCH PATIENT ==========");

        Optional<Patient> patient =
            Optional.ofNullable(patients.get(patientId));

        patient.ifPresentOrElse(

            p -> System.out.println(
                "Patient ID: " + p.id() +
                "\nName: " + p.name() +
                "\nPhone: " + p.phone()
            ),

            () -> System.out.println("Patient not found.")

        );
    }


    public static void filterDoctorsByFee() {

        System.out.println("\n========== DOCTORS WITH FEE ABOVE 600 ==========");

        doctors.stream()
               .filter(doctor -> doctor.fee() > 600)
               .forEach(System.out::println);
    }


    public static void sortDoctorsByFee() {

        System.out.println("\n========== DOCTORS SORTED BY FEE ==========");

        doctors.stream()

               .sorted(Comparator.comparingInt(Doctor::fee))

               .forEach(System.out::println);
    }


    public static void showHospitalName() {

        Supplier<String> hospital =
            () -> "SMART HOSPITAL";

        System.out.println(hospital.get());
    }


    public static void displayDoctorNames() {

        Function<Doctor, String> getName =
            doctor -> doctor.name();

        doctors.stream()
               .map(getName)
               .forEach(System.out::println);
    }


    public static Optional<Doctor> findDoctorById(int doctorId) {

        return doctors.stream()
                      .filter(doctor -> doctor.id() == doctorId)
                      .findFirst();
    }


    public static Optional<Patient> findPatientById(int patientId) {

        return Optional.ofNullable(patients.get(patientId));
    }

}


