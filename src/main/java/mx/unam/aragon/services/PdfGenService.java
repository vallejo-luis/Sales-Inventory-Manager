package mx.unam.aragon.services;

import mx.unam.aragon.dto.PurchaseDTO;
import mx.unam.aragon.entity.ClientEntity;
import mx.unam.aragon.entity.ProductEntity;
import mx.unam.aragon.repository.ProductRepository;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Optional;

@Service
public class PdfGenService {

    @Autowired
    private ProductRepository productRepository;


    public byte[] generatePurchasePdf(PurchaseDTO purchase, ClientEntity client) throws IOException {
        try (PDDocument document = new PDDocument()) {
            PDPage page = new PDPage();
            document.addPage(page);

            try (PDPageContentStream contentStream = new PDPageContentStream(document, page)) {
                // Configuración de fuente y tamaño
                contentStream.setFont(PDType1Font.HELVETICA_BOLD, 16);
                contentStream.beginText();
                contentStream.newLineAtOffset(50, 750);
                contentStream.showText("Recibo de Venta - El Zorro");
                contentStream.endText();

                contentStream.setFont(PDType1Font.HELVETICA, 12);

                // Información del Cliente
                contentStream.beginText();
                contentStream.newLineAtOffset(50, 700);
                contentStream.showText("Cliente: " + (client != null ? client.getFirstName() + " " + client.getLastName() : "N/A"));
                contentStream.newLineAtOffset(0, -15); // Mover a la siguiente línea
                contentStream.showText("Email: " + (client != null ? client.getEmail() : "N/A"));
                contentStream.newLineAtOffset(0, -15);
                String currentDate = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(new Date());
                contentStream.showText("Fecha: " + currentDate);
                contentStream.newLineAtOffset(0, -15);
                contentStream.showText("Método de Pago: " + purchase.getPaymentMethod());
                contentStream.endText();

                // Encabezados de la tabla de productos
                float yPosition = 630;
                contentStream.setFont(PDType1Font.HELVETICA_BOLD, 10);
                contentStream.beginText();
                contentStream.newLineAtOffset(50, yPosition);
                contentStream.showText("Producto");
                contentStream.newLineAtOffset(200, 0);
                contentStream.showText("Cantidad");
                contentStream.newLineAtOffset(100, 0);
                contentStream.showText("Precio Unit.");
                contentStream.newLineAtOffset(100, 0);
                contentStream.showText("Subtotal");
                contentStream.endText();
                yPosition -= 5; // Espacio
                // Línea debajo de los encabezados
                contentStream.moveTo(50, yPosition);
                contentStream.lineTo(500, yPosition);
                contentStream.stroke();
                yPosition -= 15; // Espacio para el primer item

                // Detalles de los productos
                contentStream.setFont(PDType1Font.HELVETICA, 10);
                double granTotal = 0;

                if (purchase.getItems() != null) {
                    for (PurchaseDTO.PurchaseItemDTO item : purchase.getItems()) {
                        if (item.getQuantity() == null || item.getQuantity() <= 0) {
                            continue; // Saltar si no hay cantidad
                        }
                        // Necesitas obtener los detalles del producto (nombre, precio) usando el productID
                        // Aquí estoy asumiendo que tienes una ProductEntity y un ProductRepository
                        Optional<ProductEntity> productOpt = productRepository.findById(item.getProductID());
                        String productName = "Desconocido";
                        double productPrice = 0.0;

                        if (productOpt.isPresent()) {
                            ProductEntity product = productOpt.get();
                            productName = product.getName(); // Asumiendo que ProductEntity tiene getName()
                            productPrice = product.getSalePrice(); // Asumiendo que ProductEntity tiene getSalePrice()
                        }

                        double subtotal = item.getQuantity() * productPrice;
                        granTotal += subtotal;

                        contentStream.beginText();
                        contentStream.newLineAtOffset(50, yPosition);
                        contentStream.showText(productName);
                        contentStream.newLineAtOffset(200, 0);
                        contentStream.showText(String.valueOf(item.getQuantity()));
                        contentStream.newLineAtOffset(100, 0);
                        contentStream.showText(String.format("%.2f", productPrice));
                        contentStream.newLineAtOffset(100, 0);
                        contentStream.showText(String.format("%.2f", subtotal));
                        contentStream.endText();
                        yPosition -= 15; // Siguiente línea
                    }
                }

                // Total
                yPosition -= 10; // Espacio antes del total
                contentStream.moveTo(350, yPosition + 8);
                contentStream.lineTo(500, yPosition + 8);
                contentStream.stroke();

                contentStream.setFont(PDType1Font.HELVETICA_BOLD, 12);
                contentStream.beginText();
                contentStream.newLineAtOffset(350, yPosition - 5);
                contentStream.showText("TOTAL: ");
                contentStream.newLineAtOffset(100, 0);
                contentStream.showText(String.format("%.2f", granTotal));
                contentStream.endText();


                // Mensaje de agradecimiento
                contentStream.setFont(PDType1Font.HELVETICA_OBLIQUE, 10);
                contentStream.beginText();
                contentStream.newLineAtOffset(200, yPosition - 50);
                contentStream.showText("¡Gracias por su compra!");
                contentStream.endText();

            } // ContentStream se cierra aquí

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            document.save(baos);
            return baos.toByteArray();

        } // PDDocument se cierra aquí
    }
}
