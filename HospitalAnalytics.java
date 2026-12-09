import java.util.*;
import java.util.concurrent.*;
import java.util.stream.*;

public class HospitalAnalytics {

    
    public static void displayHospitalReport() {

        List<AppointmentManagement.Appointment> appointments = AppointmentManagement.appointments;
        long totalAppointments = appointments.size();
        long bookedAppointments = appointments.stream() 
                                  .filter(a -> a.status().equals("BOOKED"))
                                  .count();
        long cancelledAppointments = appointments.stream()
                                     .filter(a -> a.status().equals("CANCELLED"))
                                     .count();

        int totalRevenue = appointments.stream()
                .filter(a -> a.status().equals("BOOKED"))
                .mapToInt(AppointmentManagement.Appointment::fee)
                .sum();

        System.out.println("\n========== HOSPITAL REPORT ==========");
        System.out.println("Total Appointments     : " + totalAppointments);
        System.out.println("Booked Appointments    : " + bookedAppointments);
        System.out.println("Cancelled Appointments : " + cancelledAppointments);
        System.out.println("Total Revenue          : Rs. " + totalRevenue);

        
        var doctorCounts = appointments.stream()
                .collect(Collectors.groupingBy(
                        AppointmentManagement.Appointment::doctorName,
                        Collectors.counting()
                ));

        var highestDoctor = doctorCounts.entrySet().stream()
                .max(Map.Entry.comparingByValue());

        if (highestDoctor.isPresent()) {
            System.out.println("Doctor with Highest Appointments: "
                    + highestDoctor.get().getKey()
                    + " (" + highestDoctor.get().getValue() + ")");
        } else {
            System.out.println("No appointment records available.");
        }

        System.out.println("\n===== APPOINTMENTS GROUPED BY DOCTOR =====");

        var groupedAppointments = appointments.stream()
                .collect(Collectors.groupingBy(
                        AppointmentManagement.Appointment::doctorName
                ));

        if (groupedAppointments.isEmpty()) {
            System.out.println("No appointments available.");
        } else {
            groupedAppointments.forEach((doctor, appointmentList) -> {
                System.out.println("\nDoctor: " + doctor);

                appointmentList.forEach(System.out::println);
            });
        }

        System.out.println("=====================================");
    }


    public static void generateAsyncReport() {

        List<AppointmentManagement.Appointment> appointments =
                AppointmentManagement.appointments;

        ExecutorService executor = Executors.newFixedThreadPool(2);

        try {

            Callable<String> statisticsTask = () -> {

                long total = appointments.size();

                long booked = appointments.stream()
                        .filter(a -> a.status().equals("BOOKED"))
                        .count();

                long cancelled = appointments.stream()
                        .filter(a -> a.status().equals("CANCELLED"))
                        .count();

                return "Total Appointments: " + total
                        + "\nBooked Appointments: " + booked
                        + "\nCancelled Appointments: " + cancelled;
            };

            Callable<Integer> revenueTask = () -> {

                return appointments.stream()
                        .filter(a -> a.status().equals("BOOKED"))
                        .mapToInt(AppointmentManagement.Appointment::fee)
                        .sum();
            };

            Future<String> statisticsFuture =
                    executor.submit(statisticsTask);

            Future<Integer> revenueFuture =
                    executor.submit(revenueTask);

            String statistics = statisticsFuture.get();
            int revenue = revenueFuture.get();

            CompletableFuture.supplyAsync(() -> {

                return """
                        =================================
                            ASYNC HOSPITAL REPORT
                        =================================

                        %s

                        Total Revenue: Rs. %d

                        =================================
                        Report generated successfully!
                        =================================
                        """.formatted(statistics, revenue);

            }, executor)

            .thenApply(report -> report + "\nReport Status: COMPLETED")

            .thenAccept(System.out::println)

            .join();

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();
            System.out.println("Report generation interrupted!");

        } catch (ExecutionException e) {

            System.out.println("Error generating report: "
                    + e.getMessage());

        } finally {

            executor.shutdown();
        }
    }
}

