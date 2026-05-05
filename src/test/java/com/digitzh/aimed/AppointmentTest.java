package com.digitzh.aimed;

import com.digitzh.aimed.entity.Appointment;
import com.digitzh.aimed.service.AppointmentService;
import com.digitzh.aimed.tools.AppointmentTools;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
public class AppointmentTest {

    @Autowired
    private AppointmentTools appointmentTools;

    @Autowired
    private AppointmentService appointmentService;

    @Test
    public void testBookAppointment() {
        Appointment appointment = new Appointment();
        appointment.setUsername("TestUser");
        appointment.setIdCard("1234567890");
        appointment.setDepartment("Cardiology");
        appointment.setDate("2026-01-20");
        appointment.setTime("Morning");

        // Ensure cleanup before test
        Appointment query = new Appointment();
        query.setUsername("TestUser");
        Appointment existing = appointmentService.getOne(query);
        if (existing != null) {
            appointmentService.removeById(existing.getId());
        }

        System.out.println("Starting bookAppointment...");
        String result = appointmentTools.bookAppointment(appointment);
        System.out.println("Result: " + result);
    }
}
