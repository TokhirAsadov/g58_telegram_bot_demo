package uz.pdp;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.UpdatesListener;
import com.pengrad.telegrambot.model.Update;

import java.util.ResourceBundle;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class TelegramBotMain {

    private static ExecutorService executorService = Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors()-1);

    private static ThreadLocal<TelegramBotMessageHandler> threadLocal = ThreadLocal.withInitial(TelegramBotMessageHandler::new);

    public static void main(String[] args) {
        TelegramBot bot = new TelegramBot(ResourceBundle.getBundle("settings").getString("bot.token"));
        TelegramBotMessageHandler messageHandler = new TelegramBotMessageHandler();
        bot.setUpdatesListener((updates) ->{
            for (Update update : updates) {
                CompletableFuture.runAsync(() -> {
                    threadLocal.get().handler(update);
                },executorService);
            }

            return UpdatesListener.CONFIRMED_UPDATES_ALL;
        }, Throwable::printStackTrace);
    }
}
