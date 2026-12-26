
package hospital_management.controller;

import hospital_management.entity.Appointment;
import hospital_management.repository.AppointmentRepository;

import com.lowagie.text.Document;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Element;
import com.lowagie.text.pdf.PdfWriter;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayOutputStream;

@RestController
@RequestMapping("/api/invoices")
public class InvoiceController {

    private final AppointmentRepository repository;

    public InvoiceController(AppointmentRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/{id}")
    public ResponseEntity<byte[]> downloadInvoice(@PathVariable Long id)
            throws Exception {

        Appointment appointment = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Appointment not found"));

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

        Document document = new Document();
        PdfWriter.getInstance(document, outputStream);

        document.open();

        Font titleFont = FontFactory.getFont(
                FontFactory.HELVETICA_BOLD, 22);

        Font headingFont = FontFactory.getFont(
                FontFactory.HELVETICA_BOLD, 14);

        document.add(new Paragraph("CAREPLUS HOSPITAL", titleFont));
        document.add(new Paragraph("Hospital Appointment Invoice"));
        document.add(new Paragraph(" "));

        document.add(new Paragraph("Appointment Details", headingFont));
        document.add(new Paragraph("Invoice ID: CP-" + appointment.getId()));
        document.add(new Paragraph("Patient Name: " + appointment.getPatientName()));
        document.add(new Paragraph("Email: " + appointment.getEmail()));
        document.add(new Paragraph("Phone: " + appointment.getPhone()));
        document.add(new Paragraph("Doctor: " + appointment.getDoctor()));
        document.add(new Paragraph("Department: " + appointment.getDepartment()));
        document.add(new Paragraph("Appointment Date: " + appointment.getAppointmentDate()));
        document.add(new Paragraph("Appointment Time: " + appointment.getAppointmentTime()));
        document.add(new Paragraph("Status: " + appointment.getStatus()));

        document.add(new Paragraph(" "));
        document.add(new Paragraph("Thank you for choosing CarePlus Hospital."));
        document.add(new Paragraph("This is an appointment confirmation document."));

        document.close();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData(
                "attachment", "CarePlus-Invoice-" + id + ".pdf");

        return ResponseEntity.ok()
                .headers(headers)
                .body(outputStream.toByteArray());
    }
}
