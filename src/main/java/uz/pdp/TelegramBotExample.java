package uz.pdp;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.UpdatesListener;
import com.pengrad.telegrambot.model.CallbackQuery;
import com.pengrad.telegrambot.model.Message;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.model.request.InlineKeyboardButton;
import com.pengrad.telegrambot.model.request.InlineKeyboardMarkup;
import com.pengrad.telegrambot.model.request.KeyboardButton;
import com.pengrad.telegrambot.model.request.ReplyKeyboardMarkup;
import com.pengrad.telegrambot.request.DeleteMessage;
import com.pengrad.telegrambot.request.SendMessage;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.ResourceBundle;

public class TelegramBotExample {

    public static ResourceBundle resources = ResourceBundle.getBundle("settings");

    public static void main(String[] args) {
        TelegramBot bot = new TelegramBot(resources.getObject("bot.token").toString());

        bot.setUpdatesListener(new UpdatesListener() {
            @Override
            public int process(List<Update> list) {
                for (Update update : list) {
                    Message message = update.message();
                    if (message != null){
                        Long chatID = message.chat().id();
                        String text = message.text();
                        if (text.equals("/start")){
                            SendMessage request = new SendMessage(chatID,"G58 - Mentor botga xush kelibsiz!\n Please choose language:");
                            inlineKeyboardExample(request);
                            bot.execute(request);
                        }
                        else {
                            DeleteMessage deleteMessage = new DeleteMessage(chatID, message.messageId());
                            bot.execute(deleteMessage);
                        }
                    }
                    else {
                        CallbackQuery callbackQuery = update.callbackQuery();
                        System.out.println(callbackQuery.data());
                        //--------
                    }
                }
                return UpdatesListener.CONFIRMED_UPDATES_ALL;
            }
        });

        System.out.println("Message sent successfully!");
    }

    private static void inlineKeyboardExample(SendMessage request) {
        request.replyMarkup(new InlineKeyboardMarkup(
                new InlineKeyboardButton[]{
                        new InlineKeyboardButton("🇺🇿 UZ").callbackData("uz")

                },
                new InlineKeyboardButton[]{
                        new InlineKeyboardButton("🇷🇺 RU").callbackData("ru"),
                        new InlineKeyboardButton("🇬🇧 EN").callbackData("en")
                }
        ));
    }

    private static @NotNull SendMessage sendKeyboardButtonExample() {
        SendMessage request = new SendMessage(Long.valueOf(resources.getObject("bot.admin.chatId").toString()),
                "Choose an option:");

        KeyboardButton contact = new KeyboardButton("☎\uFE0F Share Contact");
        contact.requestContact(true);

        KeyboardButton location = new KeyboardButton("\uD83D\uDCCD Location");
        location.requestLocation(true);

        ReplyKeyboardMarkup replyKeyboardMarkup = new ReplyKeyboardMarkup(
                location,
                contact,
                new KeyboardButton("⚙\uFE0F Settings")

        ).resizeKeyboard(true).oneTimeKeyboard(true);
        request.replyMarkup(replyKeyboardMarkup);
        return request;
    }
}
