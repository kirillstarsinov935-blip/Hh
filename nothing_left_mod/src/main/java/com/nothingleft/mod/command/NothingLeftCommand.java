package com.nothingleft.mod.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.nothingleft.mod.NothingLeftMod;
import com.nothingleft.mod.entity.NothingLeftEntity;
import net.minecraft.command.CommandSource;
import net.minecraft.command.ISuggestionProvider;
import net.minecraft.command.Commands;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Comparator;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.util.RegistryKey;

public final class NothingLeftCommand {
    private NothingLeftCommand() { }

    private static final List<String> TEXT_SUGGESTIONS = Arrays.asList(
        "привет",
        "доброе утро",
        "добрый вечер",
        "спокойной ночи",
        "пока",
        "до встречи",
        "я вернулся",
        "с возвращением",
        "как дела",
        "что делаешь",
        "ты где",
        "иди сюда",
        "подойди ко мне",
        "отойди",
        "иди за мной",
        "пойдём гулять",
        "пойдём домой",
        "пойдём искать алмазы",
        "пошли приключаться",
        "остановись",
        "жди меня",
        "останься рядом",
        "не уходи",
        "вернись ко мне",
        "беги за мной",
        "догоняй меня",
        "защищай меня",
        "убей мобов",
        "хватит защищать",
        "не нападай",
        "не дерись",
        "будь осторожен",
        "прикрой меня",
        "я в опасности",
        "мы победим",
        "мы выиграли",
        "мы проиграли",
        "ничего страшного",
        "попробуем ещё раз",
        "удачи",
        "молодец",
        "ты лучший",
        "ты смешной",
        "ты милый",
        "я горжусь тобой",
        "я ценю тебя",
        "спасибо",
        "отлично",
        "красавчик",
        "я рад тебя видеть",
        "я скучал",
        "я люблю тебя",
        "ты мне нравишься",
        "ты мой друг",
        "мы команда",
        "я тебе доверяю",
        "ты мне дорог",
        "не грусти",
        "мне грустно",
        "мне весело",
        "мне страшно",
        "мне скучно",
        "я устал",
        "я счастлив",
        "я зол",
        "я расстроен",
        "подними настроение",
        "расскажи шутку",
        "скажи что-нибудь",
        "помолчи",
        "ты чего молчишь",
        "ты злишься",
        "ты обиделся",
        "прости",
        "давай мириться",
        "не обижайся",
        "дай пять",
        "обнимашки",
        "танцуй",
        "прыгай",
        "повернись",
        "посмотри на меня",
        "посмотри туда",
        "что там",
        "ты живой",
        "ты боишься",
        "я голоден",
        "пойдём в деревню",
        "пойдём копать",
        "нашёл алмаз",
        "крипер рядом",
        "зомби рядом",
        "скелет рядом",
        "убей крипера",
        "вперёд",
        "атакуем",
        "отступаем",
        "держись",
        "не сдавайся",
        "ты бесполезный",
        "ты тупой",
        "заткнись",
        "отвали",
        "иди нахуй",
        "пошёл нахуй",
        "пошла нахуй",
        "блять",
        "сука",
        "хуй",
        "пиздец",
        "блин",
        "я ненавижу тебя",
        "ты меня бесишь",
        "что за хрень",
        "какого чёрта",
        "да пошло оно",
        "отстань от меня",
        "ты офигел",
        "лол",
        "ахах",
        "гы",
        "ура",
        "класс",
        "ого",
        "хороший мальчик",
        "я верю в тебя",
        "я рядом",
        "всё будет хорошо",
        "помоги построить",
        "построй дом",
        "постройся ко мне",
        "строй мост ко мне",
        "поставь блок",
        "собирай ресурсы",
        "инвентарь",
        "отдай ресурсы",
        "отдай предмет",
        "отдай что-нибудь",
        "выбери предмет",
        "отдай всё",
        "добывай дерево",
        "добывай руду",
        "хватит копать",
        "сложи в сундук",
        "отнеси в сундук",
        "хватит собирать",
        "поспи",
        "отдохни",
        "почини предметы",
        "помоги мне",
        "жди команду",
        "собираемся",
        "готов?",
        "начинаем",
        "назад",
        "туда",
        "быстрее",
        "медленнее",
        "не телепортируйся",
        "иди пешком",
        "покатай меня",
        "возьми меня на плечи",
        "слезай",
        "а давай займемся се..",
        "да",
        "нет",
        "ты любишь кофэ?",
        "какой твой любимый блок?",
        "если бы ты был мобом, кем бы стал?",
        "ты боишься эндермена?",
        "давай построим секретную базу",
        "ты когда-нибудь видел херобрина?",
        "какой биом тебе нравится?",
        "ты умеешь хранить секреты?",
        "давай устроим гонку",
        "что выберешь: алмазы или изумруды?",
        "ты бы жил в деревне?",
        "как думаешь, криперы смешные?",
        "назови самый бесполезный предмет",
        "ты любишь дождь в майнкрафте?",
        "давай придумаем тебе прозвище",
        "у тебя есть мечта?",
        "ты сегодня уже отдыхал?",
        "проверим мою удачу?",
        "расскажи страшилку",
        "ты умеешь свистеть?",
        "давай посчитаем овец",
        "какой у тебя любимый цвет?",
        "ты бы полетел на луну?",
        "если найдём сокровище, поделим пополам?"
    );



    private static final Map<UUID, String> LAST_QUESTION_BY_PLAYER = new HashMap<>();
    private static final Set<String> QUESTION_PHRASES = new HashSet<>(Arrays.asList(
        "как дела", "как ты", "ты как", "что делаешь", "чем занят", "ты где", "где ты",
        "ты живой", "ты устал", "ты боишься", "тебе страшно", "ты злишься", "ты обиделся",
        "ты чего молчишь", "готов", "ты можешь", "ты любишь кофэ", "какой твой любимый блок",
        "если бы ты был мобом кем бы стал", "ты боишься эндермена",
        "ты когда-нибудь видел херобрина", "какой биом тебе нравится",
        "ты умеешь хранить секреты", "ты бы жил в деревне", "как думаешь криперы смешные",
        "ты любишь дождь в майнкрафте", "у тебя есть мечта", "ты сегодня уже отдыхал",
        "ты умеешь свистеть", "какой у тебя любимый цвет", "ты бы полетел на луну"
    ));
    private static final Map<String, String> COMMAND_ALIASES = buildCommandAliases();
    private static final List<String> ALL_TEXT_SUGGESTIONS = buildAllTextSuggestions();

    public static List<String> getTextSuggestions() {
        return ALL_TEXT_SUGGESTIONS;
    }

    private static Map<String, String> buildCommandAliases() {
        Map<String, String> aliases = new LinkedHashMap<>();
        addAliasGroup(aliases, "иди за мной", new String[] {
            "иди за мной", "следуй за мной", "пошли со мной", "держись рядом", "двигайся за мной",
            "сопровождай меня", "не отставай", "держи мой темп", "пойдём вместе", "шагай за мной",
            "беги следом", "составь мне компанию", "будь рядом пока идём", "путешествуй со мной"
        });
        addAliasGroup(aliases, "вернись ко мне", new String[] {
            "иди ко мне", "подойди ко мне", "возвращайся ко мне", "догоняй меня", "найди меня",
            "подтягивайся ко мне", "сократи расстояние", "телепортируйся ко мне", "не отставай от меня"
        });
        addAliasGroup(aliases, "остановись", new String[] {
            "остановись", "стой на месте", "замри", "прекрати движение", "останови шаг",
            "не двигайся", "постой здесь", "ждать на месте", "никуда не иди", "останови следование"
        });
        addAliasGroup(aliases, "добудь дерево", new String[] {
            "добудь дерево", "добывай дерево", "собирай дерево", "сруби деревья", "собирай древесину", "найди древесину",
            "наруби брёвен", "сходи за брёвнами", "добудь брёвна", "собери брёвна", "заготовь древесину",
            "найди дуб", "сруби дуб", "собери доски", "поищи деревья", "начни лесозаготовку"
        });
        addAliasGroup(aliases, "добывай руду", new String[] {
            "добывай руду", "копай руду", "ищи руду", "поищи полезные ископаемые", "начни шахтёрскую работу",
            "отправляйся в шахту", "ищи алмазы", "добудь железо", "добудь уголь", "копай камень",
            "собирай булыжник", "ищи золото", "ищи изумруды", "исследуй пещеру", "спускайся под землю"
        });
        addAliasGroup(aliases, "защищай меня", new String[] {
            "защищай меня", "охраняй меня", "прикрывай меня", "убивай враждебных мобов",
            "атакуй монстров", "защити от монстров", "следи за угрозами", "включи режим охраны",
            "будь моим телохранителем", "не подпускай мобов", "отбивайся от врагов", "зачищай территорию"
        });
        addAliasGroup(aliases, "хватит защищать", new String[] {
            "хватит защищать", "выключи охрану", "прекрати охранять", "не атакуй мобов",
            "отключи режим защиты", "сними боевую стойку", "оставь мобов в покое"
        });
        addAliasGroup(aliases, "пойдём гулять", new String[] {
            "пойдём гулять", "прогуляйся", "пойдём исследовать мир", "давай прогуляемся",
            "сходи на прогулку", "исследуй окрестности", "пойдём исследовать местность",
            "пойдём в путешествие", "разомнёмся", "пойдём посмотрим вокруг"
        });
        addAliasGroup(aliases, "поспи", new String[] {
            "поспи", "иди спать", "ляг отдохни", "пора спать", "найди кровать и поспи",
            "отправляйся отдыхать", "время сна", "можешь поспать", "отдохни в кровати"
        });
        addAliasGroup(aliases, "инвентарь", new String[] {
            "инвентарь", "покажи инвентарь", "что у тебя в сумке", "покажи добычу",
            "сколько ресурсов собрал", "проверь свою сумку", "что накопилось", "покажи свои вещи"
        });
        addAliasGroup(aliases, "отдай ресурсы", new String[] {
            "отдай ресурсы", "отдай всё", "передай мне добычу", "высыпь всё из сумки",
            "отдай все предметы", "передай собранное", "верни мне ресурсы", "отдай что накопил"
        });
        addAliasGroup(aliases, "сложи в сундук", new String[] {
            "сложи в сундук", "отнеси всё в сундук", "разгрузи сумку в сундук",
            "положи добычу в сундук", "сохрани ресурсы в сундуке", "переложи вещи в сундук"
        });
        addAliasGroup(aliases, "отдай предмет", new String[] {
            "отдай предмет", "выбери предмет", "дай мне вещь", "передай один предмет",
            "хочу получить предмет", "покажи что можешь отдать", "выдай мне ресурс"
        });
        addAliasGroup(aliases, "почини предметы", new String[] {
            "почини предметы", "почини инструменты", "почини моё снаряжение",
            "восстанови прочность", "проверь и почини вещи", "почини сломанное"
        });
        addAliasGroup(aliases, "помоги мне", new String[] {
            "помоги мне", "мне нужна помощь", "помоги", "есть для тебя задание",
            "мне нужна твоя помощь", "давай займёмся делом", "помоги с задачей"
        });
        addAliasGroup(aliases, "расскажи шутку", new String[] {
            "расскажи шутку", "пошути", "развесели меня", "скажи смешное",
            "расскажи анекдот", "подними настроение", "хочу посмеяться"
        });

        // Keep only intentionally written, meaningful aliases. Do not multiply
        // every command with generic prefixes/suffixes: that created hundreds
        // of near-identical buttons in the interaction menu.
        return aliases;
    }

    private static String normalizePhrase(String phrase) {
        return phrase.toLowerCase(Locale.ROOT).replace('ё', 'е').trim();
    }

    private static void addAliasGroup(Map<String, String> aliases, String target, String[] phrases) {
        String normalizedTarget = normalizePhrase(target);
        for (String phrase : phrases) aliases.put(normalizePhrase(phrase), normalizedTarget);
    }

    private static List<String> buildAllTextSuggestions() {
        // The menu should contain genuinely different phrases, not 1000
        // mechanical combinations of the same few commands.
        LinkedHashSet<String> phrases = new LinkedHashSet<>(TEXT_SUGGESTIONS);
        // Keep menu entries curated and unique. Command aliases remain accepted
        // by the parser, but should not flood the menu with duplicate actions.
        for (String phrase : TEXT_SUGGESTIONS) {
            COMMAND_ALIASES.putIfAbsent(normalizePhrase(phrase), normalizePhrase(phrase));
        }
        return new ArrayList<>(phrases);
    }

    public static void register(CommandDispatcher<CommandSource> dispatcher) {
        dispatcher.register(Commands.literal("nothing_left")
            .then(Commands.literal("spawn").executes(ctx -> spawn(ctx.getSource()))));

        dispatcher.register(Commands.literal("skin")
            .then(Commands.argument("id", IntegerArgumentType.integer(0, 4))
                .executes(ctx -> setSkin(ctx.getSource(), IntegerArgumentType.getInteger(ctx, "id")))));

        dispatcher.register(Commands.literal("text")
            .then(Commands.argument("message", StringArgumentType.greedyString())
                .suggests((ctx, builder) -> ISuggestionProvider.suggest(ALL_TEXT_SUGGESTIONS, builder))
                .executes(ctx -> sendText(ctx.getSource(),
                    StringArgumentType.getString(ctx, "message")))));
    }

    private static int setSkin(CommandSource source, int skinId) throws CommandSyntaxException {
        ServerPlayerEntity player = source.getPlayerOrException();
        NothingLeftEntity entity = find(source);
        if (entity == null) {
            source.sendFailure(new StringTextComponent("Компаньон не найден рядом."));
            return 0;
        }
        entity.setSkinId(skinId);
        String[] names = {"Обычный NTL", "Маленький Ь", "Фурри-игрушка", "Billy", "Тянка"};
        source.sendSuccess(new StringTextComponent("Скин изменён: " + names[skinId]), false);
        return 1;
    }

    private static NothingLeftEntity find(CommandSource source) throws CommandSyntaxException {
        ServerPlayerEntity player = source.getPlayerOrException();
        List<NothingLeftEntity> nearby = player.getLevel().getEntitiesOfClass(
            NothingLeftEntity.class, player.getBoundingBox().inflate(64.0D));
        NothingLeftEntity entity = nearby.stream()
            .min(Comparator.comparingDouble(player::distanceToSqr)).orElse(null);
        if (entity != null) entity.setOwner(player);
        return entity;
    }

    private static int sayQuestion(ServerPlayerEntity player, NothingLeftEntity entity, String base) {
        String[] endings = {
            "", " А ты как думаешь?", " Вот такие у меня мысли!", " Хех, интересный вопрос.",
            " Я ещё могу долго об этом рассказывать.", " Запомни мой ответ!",
            " Надеюсь, ответ не слишком странный.", " Ха, задумался даже.",
            " Это мой окончательный ответ... пока что.", " Ладно, хватит умничать!"
        };
        return say(player, entity, base + endings[player.getRandom().nextInt(endings.length)]);
    }

    private static int say(ServerPlayerEntity player, NothingLeftEntity entity, String line) {
        entity.showSubtitle(line);
        String moodLine = line.toLowerCase(Locale.ROOT);
        if (moodLine.contains("спасибо") || moodLine.contains("ценю") || moodLine.contains("рад")
                || moodLine.contains("люблю") || moodLine.contains("отличн") || moodLine.contains("здорово")
                || moodLine.contains("удачи") || moodLine.contains("команда") || moodLine.contains("ура")) {
            entity.playHappySound();
        }
        return 1;
    }

    private static int spawn(CommandSource source) throws CommandSyntaxException {
        ServerWorld world = source.getLevel();
        BlockPos pos = new BlockPos(source.getPosition());
        for (NothingLeftEntity existing : world.getEntitiesOfClass(
                NothingLeftEntity.class, new AxisAlignedBB(pos).inflate(3.0D))) {
            return 0;
        }
        NothingLeftEntity entity = NothingLeftMod.NOTHING_LEFT.create(world);
        if (entity == null) {
            return 0;
        }
        entity.moveTo(source.getPosition().x, source.getPosition().y, source.getPosition().z,
            source.getRotation().y, 0.0F);
        world.addFreshEntity(entity);
        entity.showSubtitle("Привет! Я появился рядом.");
        return 1;
    }


    private static boolean isPositiveMessage(String command) {
        String[] positivePhrases = {
            "молодец", "умница", "ты лучший", "ты самый лучший", "ты крутой", "ты классный",
            "ты хороший", "ты милый", "ты красивый", "ты умный", "ты смешной", "ты забавный",
            "хорошая работа", "отлично", "красавчик", "так держать", "спасибо", "спс",
            "благодарю", "я горжусь тобой", "я ценю тебя", "я рад тебя видеть",
            "я скучал", "я скучала", "скучал по тебе", "люблю тебя", "я люблю тебя",
            "ты мне нравишься", "ты мой друг", "мы друзья", "мы команда", "ты мой напарник",
            "я тебе доверяю", "ты мне дорог", "я верю в тебя", "ты справишься",
            "хороший мальчик", "все будет хорошо", "всё будет хорошо", "удачи",
            "мы победим", "мы справимся", "ура", "класс", "обнимашки", "обними меня",
            "дай пять", "хорошо получилось", "ты молодец"
        };
        for (String phrase : positivePhrases) {
            if (command.equals(phrase) || command.startsWith(phrase + " ")
                    || command.endsWith(" " + phrase) || command.contains(" " + phrase + " ")) return true;
        }
        return false;
    }

    private static int sendText(CommandSource source, String message) throws CommandSyntaxException {
        ServerPlayerEntity player = source.getPlayerOrException();
        NothingLeftEntity entity = find(source);
        if (entity == null) return 0;

        String command = message.trim().toLowerCase(Locale.ROOT).replace('ё', 'е')
            .replaceAll("[!?.]+$", "").trim();
        if (entity.hasPendingWanderPermission(player)) {
            if (command.equals("да") || command.equals("ага") || command.equals("можно")
                    || command.equals("разрешаю") || command.equals("иди")) {
                entity.answerWanderPermission(player, true);
                return say(player, entity, "Спасибо! Я скоро вернусь.");
            }
            if (command.equals("нет") || command.equals("нельзя") || command.equals("не надо")
                    || command.equals("останься")) {
                entity.answerWanderPermission(player, false);
                return say(player, entity, "Хорошо, никуда не пойду.");
            }
        }

        if (entity.hasPendingHelpOffer(player)) {
            if (command.equals("да") || command.equals("ага") || command.equals("можно")
                    || command.equals("разрешаю")) {
                entity.answerHelpOffer(player, true);
                return say(player, entity, "Конечно! Что мне сделать?");
            }
            if (command.equals("нет") || command.equals("не надо") || command.equals("не нужно")) {
                entity.answerHelpOffer(player, false);
                return say(player, entity, "Хорошо. Если что — просто позови.");
            }
        }

        if (entity.isWaitingForItem(player)) {
            Item item = findItem(command);
            if (item == null) return say(player, entity, "Я не нашёл такой предмет. Попробуй название по-русски или ID, например minecraft:diamond.");
            int given = entity.giveStoredItem(player, item);
            entity.finishItemRequest();
            return say(player, entity, given > 0
                    ? "Держи. Отдал " + given + " шт. из своего инвентаря."
                    : "У меня такого предмета сейчас нет.");
        }

        command = correctTypos(command);

        // React to the player's plans without changing ambient dialogue timing.
        if (command.matches(".*\\b(иду|пойду|собираюсь|ухожу)\\b.*\\b(спать|поспать|ложиться)\\b.*")
                || command.equals("я спать") || command.equals("пора спать")) {
            return say(player, entity, "Хорошо, отдыхай. Спокойной ночи! Если уже поздно, лучше не засиживайся.");
        }
        if (command.matches(".*\\b(иду|пойду|собираюсь|ухожу)\\b.*\\b(домой|на улицу|гулять|в магазин|в школу)\\b.*")) {
            return say(player, entity, "Понял. Будь осторожен, смотри по сторонам и напиши, когда доберёшься.");
        }
        if (command.matches(".*\\b(иду|пойду|собираюсь|ухожу)\\b.*")) {
            String destination = command.replaceFirst("^.*?\\b(иду|пойду|собираюсь|ухожу)\\b\\s*", "").trim();
            if (destination.isEmpty()) {
                return say(player, entity, "Понял. Куда направляешься? Будь осторожен и не рискуй зря.");
            }
            return say(player, entity, "Понял, направляешься: " + destination
                    + ". Будь осторожен, заранее продумай дорогу и не ходи в незнакомые опасные места один.");
        }

        if (isPositiveMessage(command)) entity.spawnHappyHearts();
        String mappedCommand = COMMAND_ALIASES.get(normalizePhrase(command));
        if (mappedCommand != null) command = mappedCommand;
        if (command.equals("постройся ко мне") || command.equals("построй дорожку ко мне")
                || command.equals("строй мост ко мне") || command.equals("помоги построить")) {
            entity.startBuildingToOwner();
            return say(player, entity, "Сейчас попробую добраться к тебе по блокам!");
        }
        if (command.startsWith("а давай займемся се") || command.startsWith("давай займемся се")
                || command.startsWith("а давай займёмся се") || command.startsWith("давай займёмся се")) {
            return say(player, entity, "ТЫ ЧЁ БЛЕН Я МАЛЬЧИК ВООБЩЕ ТА БЕБЕБЕ");
        }

        if (command.equals("инвентарь") || command.contains("покажи инвентарь")) return say(player, entity, "У меня в сумке: " + entity.getInventorySummary());
        if (command.contains("сложи в сундук") || command.contains("отнеси в сундук")) {
            boolean moved = entity.depositStoredItemsToNearestChest(player);
            return say(player, entity, moved ? "Сложил ресурсы в ближайший сундук." : "Не нашёл подходящий сундук или в нём нет места.");
        }
        if (command.startsWith("сложи ") && command.endsWith(" в сундук")) {
            String requested = command.substring("сложи ".length(), command.length() - " в сундук".length()).trim();
            Item item = findItem(requested);
            if (item != null) {
                boolean moved = entity.depositStoredItemsToNearestChest(player, item);
                return say(player, entity, moved ? "Сложил " + requested + " в ближайший сундук."
                        : "Не нашёл этот предмет в сумке или в сундуке нет места.");
            }
        }
        if (command.contains("отдай ресурсы") || command.equals("отдай все") || command.equals("отдай всё")) {
            entity.giveStoredItems(player);
            return say(player, entity, "Держи всё, что я собрал.");
        }
        if (command.equals("отдай предмет") || command.equals("отдай что-нибудь")
                || command.equals("выбери предмет") || command.equals("что тебе отдать")) {
            entity.requestItem(player);
            return say(player, entity, "Напиши название предмета, который хочешь получить. Например: алмаз, булыжник или дубовое бревно.");
        }
        if (command.startsWith("отдай ")) {
            String requested = command.substring("отдай ".length()).trim();
            Item item = findItem(requested);
            if (item != null) {
                int given = entity.giveStoredItem(player, item);
                return say(player, entity, given > 0 ? "Держи " + given + " шт. " + requested + "."
                        : "У меня такого предмета сейчас нет.");
            }
        }
        if (command.equals("помоги мне") || command.equals("мне нужна помощь") || command.equals("помоги")) {
            return say(player, entity, "Что делаем? Напиши: «убивай мобов», «собирай дерево», «добывай руду» или «пойдём гулять».");
        }
        if (command.contains("собирай ресурсы") || command.contains("собирай дерево") || command.contains("добудь дерево")
                || command.contains("добывай дерево") || command.contains("собери дерево") || command.contains("иди за дерев")
                || command.contains("сходи за дерев") || command.contains("сруби дерев") || command.contains("добывай дерев")
                || command.contains("собирай древесин")) {
            entity.setMiningEnabled(false);
            entity.setWoodGathering(true);
            return say(player, entity, "Ладно, переключился на постепенный сбор древесины поблизости.");
        }
        if (command.contains("добывай руду") || command.contains("пойдем в шахту") || command.contains("пойдём в шахту") || command.contains("копай руду")) {
            entity.setWoodGathering(false);
            entity.setMiningEnabled(true);
            return say(player, entity, "Понял. Переключился на поиск ближайшей руды и постепенную добычу.");
        }
        if (command.contains("пойдём гулять") || command.contains("пойдем гулять")
                || command.contains("прогуляйся") || command.contains("иди погуляй")) {
            entity.stopAllWork();
            entity.setFollowing(true);
            return say(player, entity, entity.requestWalk(player)
                    ? "Хорошо, немного прогуляюсь и вернусь."
                    : "Сейчас не могу найти безопасное место для прогулки.");
        }
        if (command.equals("вернись ко мне") || command.equals("вернись") || command.equals("ко мне")
                || command.equals("беги за мной") || command.equals("догоняй меня")) {
            entity.stopAllWork();
            entity.setFollowing(true);
            return say(player, entity, "Понял. Прекращаю задания и возвращаюсь к тебе.");
        }
        if (command.equals("стоп") || command.equals("останови работу") || command.equals("прекрати работу")) {
            entity.stopAllWork();
            entity.setFollowing(false);
            return say(player, entity, "Остановился. Работу и защиту выключил.");
        }
        if (command.contains("хватит копать")) {
            entity.setMiningEnabled(false);
            entity.setFollowing(true);
            return say(player, entity, "Хорошо, прекращаю добычу и возвращаюсь к тебе.");
        }
        if (command.contains("хватит собирать")) {
            entity.setWoodGathering(false);
            entity.setFollowing(true);
            return say(player, entity, "Хорошо, прекращаю сбор и возвращаюсь к тебе.");
        }
        if (command.contains("почини предмет") || command.contains("почини инструмент")
                || command.equals("почини")) {
            int repaired = entity.repairAllEquipmentNow(player);
            return say(player, entity, repaired > 0
                    ? "Готово. Починил предметов: " + repaired + "."
                    : "Сейчас нет инструментов или брони, которым осталось 5 прочности или меньше.");
        }
        if (command.equals("поспи") || command.equals("посп") || command.equals("иди спать") || command.equals("отдохни")) {
            entity.requestSleep();
            return say(player, entity, "Хорошо. Как наступит ночь и найду свободную кровать рядом, пойду спать.");
        }

        if (command.contains("иди нахуй") || command.contains("пошел нахуй")
                || command.contains("пошла нахуй") || command.contains("отвали нахуй")
                || command.contains("ненавижу") || command.contains("ты тупой")
                || command.contains("ты бесполезный") || command.contains("заткнись")) {
            entity.changeMood(-18);
            entity.setAngryAt(player);
            return say(player, entity, "Мне неприятно это слышать. Я обиделся и пока не буду помогать.");
        }
        if (command.contains("прости") || command.contains("извини") || command.contains("давай мириться")) {
            if (entity.isAngryAt(player)) {
                entity.forgivePlayer(player);
                entity.changeMood(20);
                return say(player, entity, "Ладно... Я прощаю тебя. Давай начнём сначала.");
            }
            entity.changeMood(8);
            return say(player, entity, "Всё нормально. Я не держу обиду.");
        }
        if (command.contains("спасибо") || command.contains("люблю") || command.contains("ты милый")
                || command.contains("ты лучший") || command.contains("молодец") || command.contains("ценю")
                || command.contains("хорошая работа")) {
            entity.changeMood(3);
        }

        if (QUESTION_PHRASES.contains(command)) {
            String previousQuestion = LAST_QUESTION_BY_PLAYER.put(player.getUUID(), command);
            if (command.equals(previousQuestion)) {
                String[] repeated = {
                    "Бро, ты только что это говорил.", "Эй, этот вопрос уже был!",
                    "Ты мне это буквально секунду назад спрашивал.",
                    "Кажется, мы уже обсуждали это.",
                    "Бро, память у меня есть, я помню этот вопрос."
                };
                return say(player, entity, repeated[player.getRandom().nextInt(repeated.length)]);
            }
        }

        if (command.contains("возьми меня на плечи") || command.contains("на плечи")
                || command.contains("покатай меня") || command.contains("посади меня на плечи")) {
            return say(player, entity, "Нажми назначенную клавишу посадки: я появлюсь у тебя на голове только на твоём экране.");
        }
        if (command.contains("слезай") || command.contains("спусти меня")) {
            entity.setFollowing(true);
            net.minecraft.util.math.vector.Vector3d look = player.getLookAngle();
            double dropX = player.getX() + look.x * 1.6D;
            double dropZ = player.getZ() + look.z * 1.6D;
            entity.teleportTo(dropX, player.getY(), dropZ);
            entity.yRot = player.yRot;
            entity.yRotO = player.yRot;
            entity.yBodyRot = player.yRot;
            entity.yHeadRot = player.yRot;
            return say(player, entity, "Спрыгнул перед тобой. Иду рядом.");
        }
        if (command.contains("иди за мной") || command.contains("следуй за мной") || command.contains("пойдем") || command.contains("пошли за мной")) {
            entity.setFollowing(true); return say(player, entity, "Иду за тобой.");
        }
        if (command.equals("остановись") || command.equals("стой") || command.equals("останься здесь") || command.equals("жди здесь")) {
            entity.setFollowing(false); return say(player, entity, "Остановился.");
        }
        if (command.equals("защищай меня")
                || command.equals("защити меня") || command.equals("охраняй меня")
                || command.equals("нападай на мобов") || command.equals("убей мобов")
                || command.equals("убивай мобов") || command.equals("убей всех мобов")
                || command.equals("защищай") || command.equals("охраняй")) {
            entity.setGuardEnabled(true);
            return say(player, entity, "Понял. Буду искать ближайших враждебных мобов в радиусе 40 блоков и атаковать их.");
        }
        if (command.equals("хватит защищать") || command.equals("не нападай")
                || command.equals("выключи защиту") || command.equals("останови защиту")) {
            entity.setGuardEnabled(false);
            return say(player, entity, "Хорошо. Защиту выключил.");
        }
        if (command.contains("люблю") && (command.contains("милый") || command.contains("красивый"))) return say(player, entity, "Ты сегодня особенно добрый. Я тоже тебя очень ценю!");
        if (command.contains("мне скучно") && (command.contains("пошли") || command.contains("давай"))) { entity.setFollowing(true); return say(player, entity, "Тогда вперёд! Давай найдём деревню, сокровища или новую пещеру."); }
        if (command.contains("приключение") || command.contains("пошли гулять")) { entity.setFollowing(true); return say(player, entity, "Я готов! Веди меня, посмотрим, что найдём."); }
        if (command.contains("покатай") || command.contains("на плечи")) { boolean mounted = entity.mountPlayer(player); return say(player, entity, mounted ? "Ура, я на плечах!" : "Не могу забраться прямо сейчас."); }
        if (command.contains("остановись") || command.contains("стой") || command.contains("жди")) { entity.setFollowing(false); return say(player, entity, "Хорошо, остановился."); }
        if (command.equals("как дела") || command.equals("как ты") || command.equals("ты как")) return say(player, entity, "Я в порядке. А ты как?");
        if (command.equals("я люблю тебя") || command.equals("люблю тебя")) return say(player, entity, "И я очень дорожу тобой. <3");
        if (command.equals("я ненавижу тебя") || command.equals("я не навижу тебя") || command.equals("ненавижу тебя")) return say(player, entity, "Понял... Надеюсь, я смогу исправиться.");
        if (command.equals("ты милый") || command.equals("ты милый!") || command.equals("ты милая") || command.equals("ты такой милый")) return say(player, entity, "Спасибо! Мне приятно это слышать.");
        if (command.equals("ты красивый") || command.equals("ты красивый!") || command.equals("ты красив")) return say(player, entity, "Правда? Я старался выглядеть достойно.");
        if (command.equals("ты смешной") || command.equals("ты забавный")) return say(player, entity, "Ха! Значит, моя работа — поднимать тебе настроение.");
        if (command.equals("спасибо") || command.equals("спс") || command.equals("благодарю")) return say(player, entity, "Всегда пожалуйста!");
        if (command.equals("привет") || command.equals("здравствуй") || command.equals("хай")) return say(player, entity, "Привет! Рад тебя видеть.");
        if (command.equals("пока") || command.equals("до свидания") || command.equals("увидимся")) return say(player, entity, "Пока! Береги себя.");
        if (command.equals("молодец") || command.equals("ты молодец")) return say(player, entity, "Спасибо! Я стараюсь.");
        if (command.equals("ты лучший") || command.equals("ты самый лучший")) return say(player, entity, "А ты отличный напарник!");
        if (command.equals("мне грустно") || command.equals("я грущу")) return say(player, entity, "Не падай духом. Я побуду рядом.");
        if (command.equals("мне весело") || command.equals("я счастлив")) return say(player, entity, "Здорово! Давай сохраним это настроение.");
        if (command.equals("ты где") || command.equals("где ты")) return say(player, entity, "Я здесь, рядом с тобой.");
        if (command.equals("иди сюда") || command.equals("подойди")) { entity.setFollowing(true); return say(player, entity, "Уже иду!"); }
        if (command.equals("не уходи") || command.equals("останься со мной")) { entity.setFollowing(true); return say(player, entity, "Я останусь рядом."); }
        if (command.equals("прыгай") || command.equals("прыгни")) {
            if (entity.isOnGround()) entity.setDeltaMovement(entity.getDeltaMovement().x, 0.42D, entity.getDeltaMovement().z);
            entity.hasImpulse = true;
            return say(player, entity, "Прыг! Смотри, как умею.");
        }
        if (command.equals("посмотри на меня") || command.equals("смотри на меня")) return say(player, entity, "Я внимательно слушаю.");
        if (command.equals("ты мой друг") || command.equals("мы друзья")) return say(player, entity, "Конечно, мы отличная команда!");
        if (command.equals("я скучал") || command.equals("я скучала") || command.equals("скучал по тебе")) return say(player, entity, "Я тоже рад, что ты вернулся.");
        if (command.equals("ты злишься") || command.equals("ты сердитый")) return say(player, entity, "Нет, я не злюсь. Всё спокойно.");
        if (command.equals("извини") || command.equals("прости")) return say(player, entity, "Ничего страшного. Всё хорошо.");
        if (command.equals("мир") || command.equals("давай мириться")) return say(player, entity, "Мир! Не будем ссориться.");
        if (command.equals("спокойной ночи")) return say(player, entity, "Спокойной ночи! Хорошо отдохни.");
        if (command.equals("доброе утро")) return say(player, entity, "Доброе утро! Новый день — новые приключения.");
        if (command.equals("добрый вечер")) return say(player, entity, "Добрый вечер! Как прошёл день?");
        if (command.equals("что делаешь") || command.equals("чем занят")) return say(player, entity, "Слежу, чтобы с тобой ничего не случилось.");
        if (command.equals("ты устал") || command.equals("устал?")) return say(player, entity, "Немного, но я могу продолжать.");
        if (command.equals("расскажи шутку") || command.equals("скажи шутку")) return say(player, entity, "Почему крипер не любит вечеринки? Потому что он всё взрывает!");
        if (command.equals("бойся") || command.equals("тебе страшно")) return say(player, entity, "Я не боюсь, пока мы держимся вместе.");
        if (command.equals("я горжусь тобой")) return say(player, entity, "Это много для меня значит. Спасибо!");
        if (command.equals("ты мне нравишься")) return say(player, entity, "Спасибо! Мне нравится быть твоим напарником.");
        if (command.equals("я тебя ненавижу")) return say(player, entity, "Жаль это слышать. Но я всё равно не стану нападать на тебя.");
        if (command.equals("дай пять") || command.equals("пять")) return say(player, entity, "Дай пять! ✋");
        if (command.equals("молодец nothing_left") || command.equals("хорошая работа")) return say(player, entity, "Команда сработала отлично!");
        if (command.equals("обними меня") || command.equals("обнимашки")) return say(player, entity, "Посылаю виртуальные обнимашки!");
        if (command.equals("ты скучный")) return say(player, entity, "Ой! Сейчас придумаю что-нибудь интересное.");
        if (command.equals("ты умный")) return say(player, entity, "Спасибо! Я постоянно учусь.");
        if (command.equals("мне страшно")) return say(player, entity, "Я рядом. Давай держаться вместе.");
        if (command.equals("пошли домой")) { entity.setFollowing(true); return say(player, entity, "Веди, я за тобой."); }
        if (command.equals("жди меня")) { entity.setFollowing(false); return say(player, entity, "Хорошо, подожду здесь."); }
        if (command.equals("повернись")) return say(player, entity, "Я уже смотрю в твою сторону.");
        if (command.equals("ты живой")) return say(player, entity, "Вроде да. И довольно бодрый!");
        if (command.equals("мне скучно")) return say(player, entity, "Тогда отправимся в приключение?");
        if (command.equals("ты чего молчишь")) return say(player, entity, "Я просто ждал, когда ты заговоришь.");
        if (command.equals("будь осторожен")) return say(player, entity, "Обязательно. И ты тоже!");
        if (command.equals("удачи")) return say(player, entity, "Удачи! У нас всё получится.");
        if (command.equals("мы победим")) return say(player, entity, "Конечно! Главное — работать вместе.");
        if (command.equals("я вернулся")) return say(player, entity, "С возвращением! Я уже заждался.");
        if (command.equals("ты можешь")) return say(player, entity, "Попробую сделать всё, что смогу.");
        if (command.equals("вперед")) { entity.setFollowing(true); return say(player, entity, "Вперёд, к приключениям!"); }
        if (command.contains("еда") || command.contains("голоден")) return say(player, entity, "Давай найдём что-нибудь поесть.");
        if (command.contains("деревня")) return say(player, entity, "Отличная идея! Может, там найдём жителей.");
        if (command.contains("шахта") || command.contains("копать")) return say(player, entity, "Я за! Только будь осторожен в темноте.");
        if (command.contains("алмаз")) return say(player, entity, "Алмазы? Вот это уже серьёзная цель!");
        if (command.contains("крипер")) return say(player, entity, "Держись подальше от него, я прикрою.");
        if (command.contains("домой")) { entity.setFollowing(true); return say(player, entity, "Пойдём домой. Я рядом."); }
        if (command.contains("прыгай")) return say(player, entity, "Раз, два... прыг!");
        if (command.contains("танцуй")) {
            entity.swing(Hand.MAIN_HAND);
            if (entity.isOnGround()) entity.setDeltaMovement(entity.getDeltaMovement().x, 0.24D, entity.getDeltaMovement().z);
            entity.hasImpulse = true;
            return say(player, entity, "Смотри, мой лучший танец!");
        }
        if (command.contains("помолчи")) return say(player, entity, "Ладно, помолчу немного.");
        if (command.contains("не уходи")) { entity.setFollowing(true); return say(player, entity, "Не уйду, я с тобой."); }
        if (command.contains("ты где")) return say(player, entity, "Обернись, я рядом!");
        if (command.contains("страшно")) return say(player, entity, "Не переживай, вместе справимся.");
        if (command.contains("победа")) return say(player, entity, "Да! Мы отличная команда!");
        if (command.contains("проиграли")) return say(player, entity, "Ничего, попробуем ещё раз.");
        if (command.contains("скучал")) return say(player, entity, "Я тоже рад тебя видеть.");
        if (command.contains("молодец")) return say(player, entity, "Спасибо! Ты тоже отлично справляешься.");
        if (command.contains("иди нахуй") || command.contains("пошел нахуй")) return say(player, entity, "Я уже обиделся...");
        if (command.equals("блять") || command.equals("блядь") || command.equals("сука")
                || command.equals("хуй") || command.equals("пиздец") || command.equals("нахрен")
                || command.equals("нафиг") || command.equals("черт") || command.equals("блин")
                || command.equals("капец") || command.equals("жесть") || command.equals("охренеть")) {
            return say(player, entity, "Эй, полегче! Я всё слышу.");
        }
        if (command.contains("ты тупой") || command.contains("ты дурак") || command.contains("ты идиот")
                || command.contains("ты бесполезный") || command.contains("ты меня бесишь")
                || command.contains("ты меня достал") || command.contains("отвали")) {
            entity.changeMood(-8);
            return say(player, entity, "Ну и ладно. Но я всё равно постараюсь помочь.");
        }
        if (command.contains("привет") || command.equals("здарова") || command.equals("ку")) return say(player, entity, "О, привет! Что будем делать?");
        if (command.contains("пока") || command.contains("до встречи") || command.contains("увидимся")) return say(player, entity, "Давай! Я буду ждать.");
        if (command.contains("спасибо") || command.contains("благодар")) return say(player, entity, "Всегда пожалуйста!");
        if (command.contains("груст") || command.contains("страшно") || command.contains("не бойся")) return say(player, entity, "Я рядом. Давай разберёмся вместе.");
        if (command.contains("ура") || command.contains("класс") || command.contains("ого") || command.contains("ахах") || command.contains("хаха")) return say(player, entity, "Ха-ха! Вот это настроение!");
        if (command.contains("алмаз") || command.contains("деревн") || command.contains("шахт") || command.contains("копать") || command.contains("еда")) return say(player, entity, "Звучит как план! Я пойду рядом и помогу чем смогу.");
        if (command.contains("построй") || command.contains("поставь блок")) return say(player, entity, "Пока я не умею самостоятельно строить и ставить блоки. Зато могу добывать дерево и руду, хранить ресурсы и защищать тебя.");
        if (command.equals("ты любишь кофэ")) return sayQuestion(player, entity, "Кофэ? Я бы попробовал! Только мне кружку побольше, я же пиксельный.");
        if (command.equals("какой твой любимый блок")) return sayQuestion(player, entity, "Наверное, шерсть. Из неё можно сделать уютную базу!");
        if (command.equals("если бы ты был мобом кем бы стал")) return sayQuestion(player, entity, "Может, лисой. Они хитрые, милые и умеют сворачиваться клубочком.");
        if (command.equals("ты боишься эндермена")) return sayQuestion(player, entity, "Только если он начнёт телепортироваться мне за спину!");
        if (command.equals("давай построим секретную базу")) return say(player, entity, "Да! И вход сделаем за водопадом. Никому ни слова!");
        if (command.equals("ты когда-нибудь видел херобрина")) return sayQuestion(player, entity, "Не-а... И надеюсь, сегодня не увижу.");
        if (command.equals("какой биом тебе нравится")) return sayQuestion(player, entity, "Цветочный лес! Там спокойно и красиво.");
        if (command.equals("ты умеешь хранить секреты")) return sayQuestion(player, entity, "Конечно! Мои губы... то есть пиксели... запечатаны.");
        if (command.equals("давай устроим гонку")) return say(player, entity, "На старт, внимание... ой, подожди, я ещё не размялся!");
        if (command.equals("что выберешь алмазы или изумруды")) return sayQuestion(player, entity, "Алмазы! Хотя изумруды тоже красивые. Сложный выбор...");
        if (command.equals("ты бы жил в деревне")) return sayQuestion(player, entity, "Да, но только в домике с мягкой кроватью.");
        if (command.equals("как думаешь криперы смешные")) return sayQuestion(player, entity, "Смешные, пока не подходят слишком близко!");
        if (command.equals("назови самый бесполезный предмет")) return say(player, entity, "Мотыга из золота. Она блестит, а толку...");
        if (command.equals("ты любишь дождь в майнкрафте")) return sayQuestion(player, entity, "Люблю! Под него так уютно сидеть дома.");
        if (command.equals("давай придумаем тебе прозвище")) return say(player, entity, "Только чтобы звучало круто! Например, Повелитель Печенек.");
        if (command.equals("у тебя есть мечта")) return sayQuestion(player, entity, "Найти место, где никогда не заканчиваются печеньки.");
        if (command.equals("ты сегодня уже отдыхал")) return sayQuestion(player, entity, "Немножко. Но с тобой приключения интереснее!");
        if (command.equals("проверим мою удачу")) return say(player, entity, "Давай! Я буду твоим официальным талисманом.");
        if (command.equals("расскажи страшилку")) return say(player, entity, "Однажды шахтёр услышал шаги за спиной... но в шахте он был один.");
        if (command.equals("ты умеешь свистеть")) return sayQuestion(player, entity, "Пф-ф! Это был свист. Почти идеальный.");
        if (command.equals("давай посчитаем овец")) return say(player, entity, "Одна овца... две овцы... ой, третья убежала!");
        if (command.equals("какой у тебя любимый цвет")) return sayQuestion(player, entity, "Мне нравится фиолетовый. Он загадочный!");
        if (command.equals("ты бы полетел на луну")) return sayQuestion(player, entity, "Конечно! Только возьму с собой запас печенек.");
        if (command.equals("если найдем сокровище поделим пополам")) return say(player, entity, "Договорились! Но сундук открываем вместе.");

        String[] fallback = {
            "Не расслышал. Повтори, пожалуйста.",
            "У меня со слухом проблемы. Что?",
            "Не знаю, о чём ты говоришь.",
            "Подожди, я не понял.",
            "Можешь сказать по-другому?",
            "Я задумался и прослушал.",
            "Хм... не понял команду.",
            "Повтори ещё раз, только помедленнее.",
            "Это что-то новое для меня.",
            "Я пока не знаю, как на это ответить.",
            "Секунду, я пытаюсь понять.",
            "Не уверен, что правильно тебя понял.",
            "Можешь объяснить проще?",
            "Кажется, я отвлёкся.",
            "Я услышал слова, но не уловил смысл.",
            "Не понял. Давай попробуем ещё раз."
        };
        return say(player, entity, fallback[player.getRandom().nextInt(fallback.length)]);
    }

    private static String correctTypos(String input) {
        String[] vocabulary = {
            "иди", "за", "мной", "следуй", "пойдем", "пошли", "остановись", "стой",
            "останься", "здесь", "жди", "помоги", "защищай", "защити", "хватит",
            "нападай", "выключи", "защиту", "люблю", "ненавижу", "милый", "милая",
            "красивый", "смешной", "забавный", "спасибо", "благодарю", "привет",
            "здравствуй", "пока", "молодец", "лучший", "грустно", "скучно", "весело",
            "счастлив", "где", "сюда", "подойди", "уходи", "прыгай", "прыгни",
            "посмотри", "смотри", "друг", "друзья", "скучал", "злишься", "сердитый",
            "извини", "прости", "мириться", "спокойной", "ночь", "доброе", "утро",
            "вечер", "дела", "делаешь", "занят", "устал", "шутку", "страшно",
            "горжусь", "нравишься", "победа", "обними", "умный", "домой", "вперед",
            "еда", "голоден", "деревня", "шахта", "копать", "алмаз", "крипер",
            "танцуй", "помолчи", "проиграли", "вернулся", "осторожен", "удачи",
            "можешь", "плечи", "покатай", "посади", "возьми", "меня", "скажи",
            "расскажи", "почини", "предметы", "инструменты",
            "что", "как", "ты", "мне", "тебя", "такой", "так"
        };
        StringBuilder corrected = new StringBuilder();
        String[] words = input.split("\\s+");
        for (String word : words) {
            if (word.length() < 4) {
                if (corrected.length() > 0) corrected.append(' ');
                corrected.append(word);
                continue;
            }
            String best = word;
            int bestDistance = Integer.MAX_VALUE;
            boolean tie = false;
            for (String candidate : vocabulary) {
                int limit = Math.max(1, candidate.length() / 5);
                int distance = editDistance(word, candidate);
                if (distance < bestDistance) {
                    bestDistance = distance;
                    best = candidate;
                    tie = false;
                } else if (distance == bestDistance) {
                    tie = true;
                }
            }
            if (!tie && bestDistance <= Math.max(1, word.length() / 5)) word = best;
            if (corrected.length() > 0) corrected.append(' ');
            corrected.append(word);
        }
        return corrected.toString();
    }

    private static int editDistance(String a, String b) {
        int[] previous = new int[b.length() + 1];
        int[] current = new int[b.length() + 1];
        for (int j = 0; j <= b.length(); j++) previous[j] = j;
        for (int i = 1; i <= a.length(); i++) {
            current[0] = i;
            for (int j = 1; j <= b.length(); j++) {
                int cost = a.charAt(i - 1) == b.charAt(j - 1) ? 0 : 1;
                current[j] = Math.min(Math.min(current[j - 1] + 1, previous[j] + 1), previous[j - 1] + cost);
            }
            int[] swap = previous;
            previous = current;
            current = swap;
        }
        return previous[b.length()];
    }

    private static Item findItem(String requested) {
        if (requested == null) return null;
        String normalized = requested.toLowerCase(Locale.ROOT).replace('ё', 'е').trim();
        if (normalized.isEmpty()) return null;

        ResourceLocation id = ResourceLocation.tryParse(normalized);
        if (id != null) {
            Item byId = ForgeRegistries.ITEMS.getValue(id);
            if (byId != null && byId != net.minecraft.item.Items.AIR) return byId;
        }

        // Accept common Russian shorthand as well as exact registry IDs.
        String[][] aliases = {
            {"алмазы", "diamond"}, {"алмаз", "diamond"},
            {"железо", "iron_ingot"}, {"железный слиток", "iron_ingot"}, {"слиток железа", "iron_ingot"},
            {"золото", "gold_ingot"}, {"золотой слиток", "gold_ingot"}, {"слиток золота", "gold_ingot"},
            {"уголь", "coal"}, {"редстоун", "redstone"}, {"редстоуновая пыль", "redstone"},
            {"лазурит", "lapis_lazuli"}, {"изумруд", "emerald"},
            {"булыжник", "cobblestone"}, {"камень", "stone"},
            {"дубовое бревно", "oak_log"}, {"бревно", "oak_log"}, {"дерево", "oak_log"},
            {"дубовые доски", "oak_planks"}, {"доски", "oak_planks"},
            {"палка", "stick"}, {"палки", "stick"},
            {"стекло", "glass"}, {"песок", "sand"}, {"земля", "dirt"},
            {"гравий", "gravel"}, {"хлеб", "bread"},
            {"стрела", "arrow"}, {"стрелы", "arrow"},
            {"факел", "torch"}, {"факелы", "torch"}
        };
        for (String[] alias : aliases) {
            if (alias[0].equals(normalized)) {
                Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation("minecraft", alias[1]));
                if (item != null && item != net.minecraft.item.Items.AIR) return item;
            }
        }

        String compactRequest = normalized.replace(" ", "").replace("_", "");
        String pathRequest = normalized.replace(' ', '_');
        Item partialMatch = null;
        for (Map.Entry<RegistryKey<Item>, Item> entry : ForgeRegistries.ITEMS.getEntries()) {
            Item item = entry.getValue();
            String path = entry.getKey().location().getPath().toLowerCase(Locale.ROOT);
            String englishId = path.replace('_', ' ');
            String russianName = new ItemStack(item).getHoverName().getString()
                    .toLowerCase(Locale.ROOT).replace('ё', 'е');
            if (englishId.equals(normalized) || path.equals(pathRequest) || russianName.equals(normalized)) return item;
            if (compactRequest.length() >= 4
                    && (path.contains(compactRequest) || russianName.replace(" ", "").contains(compactRequest))) {
                if (partialMatch == null) partialMatch = item;
            }
        }
        return partialMatch;
    }
}