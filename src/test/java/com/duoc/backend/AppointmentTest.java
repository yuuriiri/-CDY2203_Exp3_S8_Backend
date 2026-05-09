package com.duoc.backend;

import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

class AppointmentTest {

    @Test
    void constructorShouldSetAllFields() {
        LocalDate date = LocalDate.of(2026, 5, 10);
        LocalTime time = LocalTime.of(10, 30);

        Appointment appt = new Appointment(1, date, time, "Control", "Dr. Soto");

        assertEquals(1, appt.getPatientId());
        assertEquals(date, appt.getDate());
        assertEquals(time, appt.getTime());
        assertEquals("Control", appt.getReason());
        assertEquals("Dr. Soto", appt.getVeterinarian());
    }

    @Test
    void defaultConstructorShouldCreateEmptyAppointment() {
        Appointment appt = new Appointment();
        assertNull(appt.getId());
        assertNull(appt.getPatientId());
        assertNull(appt.getDate());
        assertNull(appt.getTime());
        assertNull(appt.getReason());
        assertNull(appt.getVeterinarian());
    }

    @Test
    void settersShouldUpdateAllFields() {
        Appointment appt = new Appointment();
        LocalDate date = LocalDate.of(2026, 6, 1);
        LocalTime time = LocalTime.of(9, 0);

        appt.setId(5);
        appt.setPatientId(2);
        appt.setDate(date);
        appt.setTime(time);
        appt.setReason("Vacunación");
        appt.setVeterinarian("Dra. Ríos");

        assertEquals(5, appt.getId());
        assertEquals(2, appt.getPatientId());
        assertEquals(date, appt.getDate());
        assertEquals(time, appt.getTime());
        assertEquals("Vacunación", appt.getReason());
        assertEquals("Dra. Ríos", appt.getVeterinarian());
    }
}