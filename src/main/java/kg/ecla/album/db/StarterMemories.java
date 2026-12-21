package kg.ecla.album.db;

import kg.ecla.album.model.Location;
import kg.ecla.album.model.Memory;
import kg.ecla.album.model.SceneCode;

import java.util.List;

/**
 * Our six real stories. They are added once, when the account is created,
 * so the album is not empty on the first login. They can be edited or
 * deleted like any other memory. Dates are approximate; what matters is the order.
 */
public final class StarterMemories {

    private StarterMemories() {
    }

    /** The six story memories, each marked with the code of its scene. */
    public static List<Memory> forUser(int userId) {
        List<Memory> list = texts(userId);
        SceneCode[] codes = SceneCode.values();
        for (int i = 0; i < list.size(); i++) {
            list.get(i).setSceneCode(codes[i]);
        }
        return list;
    }

    /** A fresh copy of the story memory of one scene. */
    public static Memory forScene(int userId, SceneCode code) {
        return forUser(userId).get(code.ordinal());
    }

    /** The memories in story order (the same order as SceneCode). */
    private static List<Memory> texts(int userId) {
        return List.of(
                new Memory(0, userId, "Девочки, есть сметана?", "Общага", Location.DORM_ROOM,
                        "2019-09-05", 10,
                        "Начало 7 класса, мы только заселились. Ночь, темно, в комнате пять двухъярусных "
                                + "кроватей. Абла проверяет, спим ли мы. Тут резко заходит Доня, видит Аблу "
                                + "и первое, что приходит ей в голову: «Девочки, есть сметана?» "
                                + "После этого уже никто не спал, все смеялись.",
                        "До сих пор не знаем, зачем ей была нужна сметана."),
                new Memory(0, userId, "Прятки под одеялом", "Общага", Location.DORM_BED,
                        "2019-11-14", 8,
                        "После отбоя мы лежали вдвоём на одной нижней койке и болтали шёпотом. "
                                + "Это было запрещено, могли дать выговор. Как только в коридоре слышались "
                                + "шаги, я накрывала Доню одеялом и делала вид, что сплю.",
                        "Нас так ни разу и не поймали."),
                new Memory(0, userId, "Шпаргалка на спине", "Учёба", Location.CLASSROOM,
                        "2021-03-15", 9,
                        "Экзамен БЧТ, мы оказались в одном классе. Доня села сзади и весь экзамен "
                                + "чертила мне на спине номер вопроса, а я показывала пальцами ответ: "
                                + "1, 2, 3, 4 или А, Б, В, Г. Иногда я не понимала, что она начертила, "
                                + "и подсказывала неправильно.",
                        "Она списала у меня. Оценку не скажу."),
                new Memory(0, userId, "Накрасила Доню", "Красота", Location.DORM_DAY,
                        "2022-04-10", 9,
                        "Я накрасила Доню. Получился очень розовый и неаккуратный макияж, но ей "
                                + "пришлось ходить так до конца дня. Она всем говорила, что это сделала я, "
                                + "а я ходила за ней и говорила, что это не я.",
                        "Это была я."),
                new Memory(0, userId, "Насколько ты меня знаешь", "Игры", Location.LOUNGE,
                        "2022-12-03", 7,
                        "Мы играли в игру: по очереди называли любимые вещи друг друга и снимали "
                                + "это на камеру. Телефоны в лицее были запрещены, поэтому мы взяли "
                                + "телефон Аблы.",
                        "Мои любимые: красный, жёлтый, розовый; суши, онигири, пицца; "
                                + "«Игра престолов»; математика и физика; торт Захер; спрайт; "
                                + "Eminem «Without Me»."),
                new Memory(0, userId, "Брови-брёвна", "Красота", Location.SALON,
                        "2025-08-20", 10,
                        "Мы пошли вместе: Доня делать брови, я ресницы. Заплатили кучу денег, "
                                + "болтали и смотрели «Сумерки». На выходе Доня поняла, что брови "
                                + "слишком широкие, прямо брёвна, и по Азия Моллу ходила, прикрывая лоб "
                                + "рукой, даже когда встретила знакомых. Мои ресницы вообще не было видно.",
                        "А у меня ещё 5 дней чесались глаза от аллергии."));
    }
}
