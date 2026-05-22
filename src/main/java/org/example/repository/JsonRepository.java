package org.example.repository;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class JsonRepository {

    private static final Logger logger = LoggerFactory.getLogger(JsonRepository.class);

    private final ObjectMapper mapper;

    public JsonRepository() {

        mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());

        logger.info("инициализация json репозитория завершена");
    }

    public <T> List<T> loadFromFile(String filename, TypeReference<List<T>> typeReference) {

        try {

            File file = new File(filename);

            if (!file.exists()) {

                logger.warn("файл {} не найден, создан пустой список", filename);

                return new ArrayList<>();
            }

            logger.info("загрузка данных из файла {}", filename);

            return mapper.readValue(file, typeReference);

        } catch (Exception e) {

            logger.error("ошибка загрузки файла {}", filename, e);

            return new ArrayList<>();
        }
    }

    public <T> void saveToFile(String filename, List<T> data) {
        try {

            logger.info("сохранение данных в файл {}", filename);

            mapper.writerWithDefaultPrettyPrinter()
                    .writeValue(new File(filename), data);

            logger.info("успешное сохранение файла {}", filename);

        } catch (Exception e) {

            logger.error("ошибка сохранения файла {}", filename, e);
        }
    }
}