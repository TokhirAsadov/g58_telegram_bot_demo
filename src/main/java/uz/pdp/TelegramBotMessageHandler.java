package uz.pdp;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.CallbackQuery;
import com.pengrad.telegrambot.model.Message;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.model.User;
import com.pengrad.telegrambot.model.request.InlineKeyboardButton;
import com.pengrad.telegrambot.model.request.InlineKeyboardMarkup;
import com.pengrad.telegrambot.request.DeleteMessage;
import com.pengrad.telegrambot.request.SendMessage;

import java.util.ResourceBundle;
import java.util.concurrent.ConcurrentHashMap;

public class TelegramBotMessageHandler {
    private final TelegramBot bot = new TelegramBot(ResourceBundle.getBundle("settings").getString("bot.token"));

    private static ConcurrentHashMap<Long, UserState> userStates = new ConcurrentHashMap<>();

    public void handler(Update update) {
        Message message = update.message();
        if (message != null) {
            Long chatID = message.chat().id();
            String text = message.text();
            if (text.equals("/start")) {
                SendMessage request = new SendMessage(chatID, "G58 - Mentor botga xush kelibsiz!");
                bot.execute(request);
                SendMessage language = new SendMessage(chatID, "Please choose language:");
                language.replyMarkup(new InlineKeyboardMarkup(
                        new InlineKeyboardButton("🇺🇿 UZ").callbackData("uz"),
                        new InlineKeyboardButton("🇷🇺 RU").callbackData("ru"),
                        new InlineKeyboardButton("🇬🇧 EN").callbackData("en"))
                );
                bot.execute(language);
                userStates.put(chatID, UserState.LANGUAGE_SELECTION);
            } else if (UserState.LANGUAGE_SELECTION.equals(userStates.get(chatID))) {
                SendMessage language = new SendMessage(chatID, "Please choose language:");
                language.replyMarkup(new InlineKeyboardMarkup(
                        new InlineKeyboardButton("🇺🇿 UZ").callbackData("uz"),
                        new InlineKeyboardButton("🇷🇺 RU").callbackData("ru"),
                        new InlineKeyboardButton("🇬🇧 EN").callbackData("en"))
                );
                bot.execute(language);
            } else if (UserState.ENTERING_NAME.equals(userStates.get(chatID))) {
                userStates.put(chatID, UserState.ENTERING_AGE);
                SendMessage ageRequest = new SendMessage(chatID, "Please enter your age:");
                bot.execute(ageRequest);
            } else {
                DeleteMessage deleteMessage = new DeleteMessage(chatID, message.messageId());
                bot.execute(deleteMessage);
            }
        } else {
            CallbackQuery callbackQuery = update.callbackQuery();
            User from = callbackQuery.from();
            Long chatID = from.id();
            System.out.println(callbackQuery.data());
            String data = callbackQuery.data();
            
            if (UserState.LANGUAGE_SELECTION.equals(userStates.get(chatID))){
                userStates.put(chatID, UserState.ENTERING_NAME);
                SendMessage nameRequest = new SendMessage(chatID, "Please enter your name:");
                bot.execute(nameRequest);
            }
            
            //--------
        }
    }
}
