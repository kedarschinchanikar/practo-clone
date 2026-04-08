package com.practo.appointmentsystem.service;

import com.practo.appointmentsystem.event.AppointmentEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final JavaMailSender mailSender;

    @Async
    public void sendBookingConfirmation(AppointmentEvent event) {
        // Notify patient
        sendEmail(event.getPatientEmail(),
                "Appointment Confirmed - #" + event.getAppointmentId(),
                String.format("""
                    Dear %s,

                    Your appointment has been confirmed!

                    Doctor: Dr. %s
                    Date: %s
                    Time: %s - %s

                    Please arrive 10 minutes early.

                    Regards,
                    Practo Healthcare
                    """,
                    event.getPatientName(),
                    event.getDoctorName(),
                    event.getSlotDate(),
                    event.getStartTime(),
                    event.getEndTime()));

        // Notify doctor
        sendEmail(event.getDoctorEmail(),
                "New Appointment - #" + event.getAppointmentId(),
                String.format("""
                    Dear Dr. %s,

                    A new appointment has been booked.

                    Patient: %s
                    Date: %s
                    Time: %s - %s

                    Regards,
                    Practo Healthcare
                    """,
                    event.getDoctorName(),
                    event.getPatientName(),
                    event.getSlotDate(),
                    event.getStartTime(),
                    event.getEndTime()));
    }

    @Async
    public void sendCancellationNotification(AppointmentEvent event) {
        sendEmail(event.getPatientEmail(),
                "Appointment Cancelled - #" + event.getAppointmentId(),
                String.format("Dear %s,\n\nYour appointment #%d with Dr. %s on %s has been cancelled.\n\nRegards,\nPracto Healthcare",
                    event.getPatientName(), event.getAppointmentId(),
                    event.getDoctorName(), event.getSlotDate()));

        sendEmail(event.getDoctorEmail(),
                "Appointment Cancelled - #" + event.getAppointmentId(),
                String.format("Dear Dr. %s,\n\nAppointment #%d with %s on %s has been cancelled.\n\nRegards,\nPracto Healthcare",
                    event.getDoctorName(), event.getAppointmentId(),
                    event.getPatientName(), event.getSlotDate()));
    }

    @Async
    public void sendRescheduleNotification(AppointmentEvent event) {
        sendEmail(event.getDoctorEmail(),
                "Appointment Rescheduled - #" + event.getAppointmentId(),
                String.format("Dear Dr. %s,\n\nAppointment #%d with %s has been rescheduled to %s at %s.\n\nRegards,\nPracto Healthcare",
                    event.getDoctorName(), event.getAppointmentId(),
                    event.getPatientName(), event.getSlotDate(), event.getStartTime()));
    }

    private void sendEmail(String to, String subject, String body) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(to);
            message.setSubject(subject);
            message.setText(body);
            message.setFrom("noreply@practo.com");
            mailSender.send(message);
            log.info("Email sent to {}: {}", to, subject);
        } catch (Exception e) {
            log.error("Failed to send email to {}: {}", to, e.getMessage());
        }
    }
}
