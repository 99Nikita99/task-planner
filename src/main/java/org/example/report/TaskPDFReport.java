package org.example.report;

import org.example.model.Task;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.pdf.*;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.io.font.PdfEncodings;

import java.io.IOException;
import java.util.List;

public class TaskPDFReport {
    private static final Logger logger = LoggerFactory.getLogger(TaskPDFReport.class);

    private PdfFont createFont() throws IOException {
        return PdfFontFactory.createFont("C:/Windows/Fonts/times.ttf", PdfEncodings.IDENTITY_H);
    }

    public void generateSingleReport(Task task, String filename) {

        try {
            logger.info("начато формирование отчёта по задаче: {}", task.getTitle());

            PdfWriter writer = new PdfWriter(filename);

            PdfDocument pdf = new PdfDocument(writer);

            Document doc = new Document(pdf);

            doc.setFont(createFont());

            doc.add(new Paragraph("ОТЧЁТ ПО ЗАДАЧЕ").setFontSize(16));

            doc.add(new Paragraph("\n"));

            doc.add(new Paragraph("Название: " + task.getTitle()));

            doc.add(new Paragraph("Описание: " + task.getDescription()));

            doc.add(new Paragraph("Дедлайн: " + task.getDeadline()));

            doc.add(new Paragraph("Приоритет: " + task.getPriority()));

            doc.add(new Paragraph("Статус: " + (task.isCompleted() ? "Выполнено" : "Не выполнено")));

            doc.add(new Paragraph("Затрачено часов: " + task.getSpentHours()));

            doc.close();

            logger.info("отчёт по задаче успешно создан: {}", filename);

        } catch (Exception e) {
            logger.error("ошибка формирования отчёта по задаче", e);
        }
    }
    public void generateListReport(List<Task> tasks, String filename) {
        try {
            logger.info("начато формирование общего отчёта");

            PdfWriter writer = new PdfWriter(filename);

            PdfDocument pdf = new PdfDocument(writer);

            Document doc = new Document(pdf);

            doc.setFont(createFont());

            doc.add(new Paragraph("ОТЧЁТ ПО ЗАДАЧАМ").setFontSize(16));

            doc.add(new Paragraph("\n"));

            Table table = new Table(6);

            table.addHeaderCell("Название");

            table.addHeaderCell("Дедлайн");

            table.addHeaderCell("Приоритет");

            table.addHeaderCell("Статус");

            table.addHeaderCell("Часы");

            table.addHeaderCell("Владелец");

            int done = 0;

            int totalHours = 0;

            for (Task t : tasks) {

                table.addCell(t.getTitle());

                table.addCell(String.valueOf(t.getDeadline()));

                table.addCell(String.valueOf(t.getPriority()));

                table.addCell(t.isCompleted() ? "Выполнено" : "Не выполнено");

                table.addCell(String.valueOf(t.getSpentHours()));

                table.addCell(t.getOwner());

                if (t.isCompleted()) {
                    done++;
                }

                totalHours += t.getSpentHours();

            }
            doc.add(table);
            doc.add(new Paragraph("\nСтатистика:"));
            doc.add(new Paragraph("Всего задач: " + tasks.size()));
            doc.add(new Paragraph("Выполнено задач: " + done));
            doc.add(new Paragraph("Активных задач: " + (tasks.size() - done)));
            doc.add(new Paragraph("Общее количество часов: " + totalHours));

            double avgHours = tasks.isEmpty() ? 0 : Math.round((double) totalHours / tasks.size() * 100.0) / 100.0;

            doc.add(new Paragraph("Среднее количество часов на задачу: " + avgHours));
            doc.close();
            logger.info(
                    "общий отчёт успешно создан: {}",
                    filename
            );
        } catch (Exception e) {
            logger.error("ошибка формирования общего отчёта", e);
        }
    }
}