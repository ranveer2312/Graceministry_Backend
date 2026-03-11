package com.graceministry.service;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.time.format.DateTimeFormatter;

import org.springframework.stereotype.Service;

import com.graceministry.model.Payment;
import com.itextpdf.barcodes.BarcodeQRCode;
import com.itextpdf.io.image.ImageDataFactory;
import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.geom.PageSize;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Image;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.HorizontalAlignment;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;

@Service
public class PdfService {

    public byte[] generateReceipt(Payment payment) throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PdfWriter writer = new PdfWriter(baos);
        PdfDocument pdf = new PdfDocument(writer);
        Document document = new Document(pdf, PageSize.A4);
        document.setMargins(40, 40, 40, 40);

        try {
            InputStream logoStream = getClass().getResourceAsStream("/static/logo.png");
            if (logoStream != null) {
                Image logo = new Image(ImageDataFactory.create(logoStream.readAllBytes()));
                logo.setWidth(80);
                logo.setHorizontalAlignment(HorizontalAlignment.CENTER);
                document.add(logo);
            }
        } catch (Exception e) {
            System.out.println("Logo not found, skipping...");
        }

        document.add(new Paragraph("GRACE MINISTRY")
                .setBold()
                .setFontSize(22)
                .setTextAlignment(TextAlignment.CENTER));

        document.add(new Paragraph("Grace Ministry, India")
                .setFontSize(10)
                .setTextAlignment(TextAlignment.CENTER));

        document.add(new Paragraph("\n"));

        document.add(new Paragraph("DONATION RECEIPT")
                .setBold()
                .setFontSize(16)
                .setFontColor(ColorConstants.BLUE)
                .setTextAlignment(TextAlignment.CENTER));

        document.add(new Paragraph("\n"));

        document.add(new Paragraph("Receipt No: " + payment.getReceiptNo())
                .setBold()
                .setTextAlignment(TextAlignment.RIGHT));

        document.add(new Paragraph("\n"));

        Table table = new Table(UnitValue.createPercentArray(new float[]{30, 70}));
        table.setWidth(UnitValue.createPercentValue(100));

        table.addCell(new Cell().add(new Paragraph("Donor Name").setBold()));
        table.addCell(payment.getName());
        table.addCell(new Cell().add(new Paragraph("Email").setBold()));
        table.addCell(payment.getEmail());
        table.addCell(new Cell().add(new Paragraph("Amount Donated").setBold()));
        table.addCell("₹ " + payment.getAmount());
        table.addCell(new Cell().add(new Paragraph("Payment ID").setBold()));
        table.addCell(payment.getPaymentId());
        table.addCell(new Cell().add(new Paragraph("Order ID").setBold()));
        table.addCell(payment.getOrderId());
        table.addCell(new Cell().add(new Paragraph("Payment Date").setBold()));
        table.addCell(payment.getPaymentDate().format(DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm")));
        table.addCell(new Cell().add(new Paragraph("Status").setBold()));
        table.addCell(payment.getStatus());

        document.add(table);
        document.add(new Paragraph("\n"));

        String qrText = "http://localhost:8081/api/receipt/" + payment.getPaymentId() + "\n\nReceipt: " + payment.getReceiptNo() + "\nDonor: " + payment.getName() + "\nAmount: ₹" + payment.getAmount() + "\nDate: " + payment.getPaymentDate().format(DateTimeFormatter.ofPattern("dd MMM yyyy"));
        BarcodeQRCode qrCode = new BarcodeQRCode(qrText);
        Image qrImage = new Image(qrCode.createFormXObject(pdf));
        qrImage.setWidth(100);
        qrImage.setHorizontalAlignment(HorizontalAlignment.CENTER);
        document.add(qrImage);
        
        document.add(new Paragraph("Scan to verify or download receipt")
                .setTextAlignment(TextAlignment.CENTER)
                .setFontSize(8)
                .setItalic());

        document.add(new Paragraph("\n"));

        document.add(new Paragraph("Thank you for your generous donation. Your support helps us continue our mission.")
                .setTextAlignment(TextAlignment.CENTER)
                .setFontSize(10));

        document.add(new Paragraph("\n\n"));

        Table footer = new Table(2);
        footer.setWidth(UnitValue.createPercentValue(100));
        footer.addCell(new Cell().add(new Paragraph("Donor Signature")).setBorder(null));
        footer.addCell(new Cell().add(new Paragraph("Authorized Signature\nGrace Ministry")).setTextAlignment(TextAlignment.RIGHT).setBorder(null));
        document.add(footer);

        document.close();
        return baos.toByteArray();
    }
}
