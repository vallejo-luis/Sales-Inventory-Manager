package mx.unam.aragon.services;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Value("${spring.mail.from}")
    private String fromEmail;


    public void sendPurchaseReceiptEmail(String to, String subject, String body, byte[] pdfAttachment, String attachmentFilename) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true); // true indica que es multipart (para adjuntos)

            helper.setFrom(fromEmail);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(body, true); // true indica que el cuerpo es HTML, puedes poner false si es texto plano

            // Adjuntar el PDF
            if (pdfAttachment != null && pdfAttachment.length > 0) {
                helper.addAttachment(attachmentFilename, new ByteArrayResource(pdfAttachment));
            }

            mailSender.send(message);
            System.out.println("Correo de recibo enviado exitosamente a: " + to);

        } catch (MessagingException e) {
            // Manejar la excepción apropiadamente (loggear, etc.)
            System.err.println("Error al enviar correo: " + e.getMessage());
            e.printStackTrace();
            // Considera lanzar una excepción personalizada o re-lanzar si el flujo debe detenerse
        }
    }
}
