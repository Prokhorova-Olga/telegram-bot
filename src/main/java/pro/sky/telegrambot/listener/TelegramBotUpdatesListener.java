package pro.sky.telegrambot.listener;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.UpdatesListener;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import pro.sky.telegrambot.service.NotificationTaskService;

import javax.annotation.PostConstruct;
import java.util.List;

@Service
public class TelegramBotUpdatesListener implements UpdatesListener {

    private Logger log = LoggerFactory.getLogger(TelegramBotUpdatesListener.class);


    private final TelegramBot telegramBot;
    private final NotificationTaskService notificationTaskService;

    public TelegramBotUpdatesListener(TelegramBot telegramBot, NotificationTaskService notificationTaskService) {
        this.telegramBot = telegramBot;
        this.notificationTaskService = notificationTaskService;
    }

    @PostConstruct
    public void init() {
        telegramBot.setUpdatesListener(this);
    }

    @Override
    public int process(List<Update> updates) {
        log.info("Получено обновлений: {}", updates.size());
        updates.forEach(update -> {
            log.info("Обновление данных: {}", update);
            if (update.message() != null) {
                String text = update.message().text();
                Long chatId = update.message().chat().id();
                log.info("Получено сообщение от chatId {} : {}", chatId, text);

                if (text.startsWith("/start")) {
                    log.info("Обработка команды /start от chatId: {}", chatId);
                    SendMessage message = new SendMessage(chatId, "Привет! Я бот - напоминалка!");

                    telegramBot.execute(message);
                    log.info("Приветствие отправлено в chatId: {}", chatId);
                } else {
                    SendMessage echo = new SendMessage(chatId, "Ок! Напомню об этом событии");
                    telegramBot.execute(echo);
                    log.info("Подтверждение отправлено в чат: {}", chatId);

                    try {
                        notificationTaskService.parseAndSave(text, chatId);
                        log.info("Напоминание успешно сохранено от chatId: {}", chatId);
                    } catch (IllegalArgumentException e) {
                        log.warn("Ошибка формата от chatId {} : {}", chatId, e.getMessage());
                        SendMessage errorMessage = new SendMessage(chatId, "Неверный формат. Используйте: ДД.ММ.ГГГГ ЧЧ:ММ текст");
                        telegramBot.execute(errorMessage);
                    } catch (Exception e) {
                        log.error("Ошибка при сохранении напоминания от chatId: {}", chatId, e);
                        SendMessage errorMessage = new SendMessage(chatId, "Произошла ошибка. Попробуйте позже");
                        telegramBot.execute(errorMessage);
                    }

                }
            }
        });
        return UpdatesListener.CONFIRMED_UPDATES_ALL;
    }

}
