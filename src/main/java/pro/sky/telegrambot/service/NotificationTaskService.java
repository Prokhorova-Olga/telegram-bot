package pro.sky.telegrambot.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import pro.sky.telegrambot.entity.NotificationTask;
import pro.sky.telegrambot.repository.NotificationTaskRepository;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class NotificationTaskService {

    private static final Logger log = LoggerFactory.getLogger(NotificationTaskService.class);
    private final NotificationTaskRepository notificationTaskRepository;
    private static final Pattern PATTERN = Pattern.compile("(\\d{2}\\.\\d{2}\\.\\d{4}\\s\\d{2}:\\d{2})(\\s+)(.+)");

    public NotificationTaskService(NotificationTaskRepository notificationTaskRepository) {
        this.notificationTaskRepository = notificationTaskRepository;
    }

    public void save(NotificationTask task) {
        notificationTaskRepository.save(task);
    }

    public void parseAndSave(String message, Long chatId) {
        log.info("Парсинг сообщения: '{}' от chatId {}", message, chatId);

        Matcher matcher = PATTERN.matcher(message);
        if (matcher.matches()) {
            String date = matcher.group(1);
            String item = matcher.group(3);
            NotificationTask task = new NotificationTask();
            task.setChatId(chatId);
            task.setMessage(item);

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
            LocalDateTime dateTime = LocalDateTime.parse(date, formatter);
            task.setDateTime(dateTime);
            notificationTaskRepository.save(task);
            log.info("Задача сохранена в БД: id={}, chatId={}, dateTime={}",
                    task.getId(), task.getChatId(), task.getDateTime());
        } else {
            log.warn("Сообщение не соответствует формату: '{}' от chatId {}", message, chatId);
            throw new IllegalArgumentException("Некорректные параметры. Формат: ДД.ММ.ГГГГ ЧЧ:ММ текст");
        }
    }
}
