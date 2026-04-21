package pro.sky.telegrambot.configuration;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.DeleteMyCommands;
import org.slf4j.ILoggerFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TelegramBotConfiguration {

    private static final Logger log = LoggerFactory.getLogger(TelegramBotConfiguration.class);
    @Value("${telegram.bot.token}")
    private String token;

    @Bean
    public TelegramBot telegramBot() {
        log.info("Инициализация телеграм бота с токеном: {}", token.substring(0, 10) + "..." );
        TelegramBot bot = new TelegramBot(token);
        bot.execute(new DeleteMyCommands());
        log.info("Телеграм бот инициализирован. Команды удалены");
        return bot;
    }

}
