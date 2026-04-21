package pro.sky.telegrambot.scheduler;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.request.SendMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import pro.sky.telegrambot.entity.NotificationTask;
import pro.sky.telegrambot.repository.NotificationTaskRepository;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class NotificationScheduler {

    private static final Logger log = LoggerFactory.getLogger(NotificationScheduler.class);
    private final TelegramBot telegramBot;
    private final NotificationTaskRepository notificationTaskRepository;

    public NotificationScheduler(TelegramBot telegramBot, NotificationTaskRepository notificationTaskRepository) {
        this.telegramBot = telegramBot;
        this.notificationTaskRepository = notificationTaskRepository;
    }

    @Scheduled(cron = "0 * * * * *")
    public void run() {
        LocalDateTime currentMinute = LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES);
        log.info("Шедулер запущен, проверка задачи для времени: {}", currentMinute);

        List<NotificationTask> tasks = notificationTaskRepository.findByDateTime(currentMinute);
        log.info("Найдено задач для отправки: {}", tasks.size());

        if (!tasks.isEmpty()) {
            for (NotificationTask task : tasks) {
                log.info("Отправка напоминания в чат {} : {}", task.getChatId(), task.getMessage());
                task.getChatId();
                task.getMessage();
                SendMessage message = new SendMessage(task.getChatId(), task.getMessage());
                telegramBot.execute(message);
                log.info("Напоминание отправлено в чат: {}", task.getChatId());
            }
        }
    }
}
