import java.util.*;
import java.time.*;
import java.util.concurrent.atomic.AtomicInteger;

public class AppointmentManagement {

    record Appointment(
        int appointmentId,
        int patientId,
        String patientName,
        String doctorName,
        LocalDate appointmentDate,
        LocalTime appointmentTime,
        int fee,
        String status
    ) {}

    static List<Appointment> appointments = new ArrayList<>();

    static AtomicInteger appointmentCounter = new AtomicInteger(1);


    public static void bookAppointment(
        int patientId,
        int doctorId,
        String date,
        String time) {

    Optional<DoctorPatientManagement.Patient> patient =
            DoctorPatientManagement.findPatientById(patientId);

    Optional<DoctorPatientManagement.Doctor> doctor =
            DoctorPatientManagement.findDoctorById(doctorId);

    if (patient.isEmpty()) {
        System.out.println("Invalid Patient ID!");
        return;
    }

    if (doctor.isEmpty()) {
        System.out.println("Invalid Doctor ID!");
        return;
    }

    LocalDate appointmentDate = LocalDate.parse(date);
    LocalTime appointmentTime = LocalTime.parse(time);

    boolean alreadyBooked = appointments.stream()
            .anyMatch(a ->
                    a.doctorName().equals(doctor.get().name())
                    && a.appointmentDate().equals(appointmentDate)
                    && a.appointmentTime().equals(appointmentTime)
                    && a.status().equals("BOOKED"));

    if (alreadyBooked) {
        System.out.println("Doctor is already booked at this date and time!");
        return;
    }

    int appointmentId = appointmentCounter.getAndIncrement();
    int fee = doctor.get().fee();

    Appointment appointment = new Appointment(
            appointmentId,
            patientId,
            patient.get().name(),
            doctor.get().name(),
            appointmentDate,
            appointmentTime,
            fee,
            "BOOKED"
    );

    appointments.add(appointment);

    System.out.println("\nAppointment booked successfully!");
    System.out.println(appointment);
}


public static void searchAppointmentById(int id) {

    Optional<Appointment> appointment = appointments.stream()
            .filter(a -> a.appointmentId() == id)
            .findFirst();

    appointment.ifPresentOrElse(
            System.out::println,
            () -> System.out.println("Appointment not found!")
    );
}


public static void displayAllAppointments() {

    if (appointments.isEmpty()) {
        System.out.println("No appointments found!");
        return;
    }

    System.out.println("\n===== ALL APPOINTMENTS =====");

    appointments.forEach(System.out::println);
}



public static void cancelAppointment(int id) {

    Optional<Appointment> appointment = appointments.stream()
            .filter(a -> a.appointmentId() == id)
            .findFirst();

    if (appointment.isEmpty()) {
        System.out.println("Appointment not found!");
        return;
    }

    Appointment oldAppointment = appointment.get();

    if (oldAppointment.status().equals("CANCELLED")) {
        System.out.println("Appointment is already cancelled!");
        return;
    }

    Appointment cancelledAppointment = new Appointment(
            oldAppointment.appointmentId(),
            oldAppointment.patientId(),
            oldAppointment.patientName(),
            oldAppointment.doctorName(),
            oldAppointment.appointmentDate(),
            oldAppointment.appointmentTime(),
            oldAppointment.fee(),
            "CANCELLED"
    );

    int index = appointments.indexOf(oldAppointment);
    appointments.set(index, cancelledAppointment);

    System.out.println("Appointment cancelled successfully!");
}


public static void displayTodaysAppointments() {

    LocalDate today = LocalDate.now();

    List<Appointment> todaysAppointments = appointments.stream()
            .filter(a -> a.appointmentDate().equals(today))
            .toList();

    if (todaysAppointments.isEmpty()) {
        System.out.println("No appointments scheduled for today!");
        return;
    }

    System.out.println("\n===== TODAY'S APPOINTMENTS =====");

    todaysAppointments.forEach(System.out::println);
}


public static boolean validateInput(String input) {

    if (input == null || input.isBlank()) {
        System.out.println("Input cannot be empty!");
        return false;
    }

    input = input.strip();

    return true;
}


public static String getStatusMessage(String status) {

    return switch (status) {
        case "BOOKED" -> "Appointment is confirmed.";
        case "CANCELLED" -> "Appointment has been cancelled.";
        default -> "Unknown appointment status.";
    };
}

sealed interface BookingResult
        permits BookingSuccess, BookingFailure {
}

record BookingSuccess(String message)
        implements BookingResult {
}

record BookingFailure(String message)
        implements BookingResult {
}

public static void displayBookingResult(BookingResult result) {

    String message = switch (result) {

        case BookingSuccess success -> success.message();

        case BookingFailure failure -> failure.message();
    };

    System.out.println(message);
}

}
