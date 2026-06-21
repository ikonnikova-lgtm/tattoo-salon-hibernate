package com.tattoo.service;

import com.tattoo.entity.*;
import com.tattoo.repository.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;

public class BusinessQueryService {

    private final ClientRepository clientRepo = new ClientRepository();
    private final MasterRepository masterRepo = new MasterRepository();
    private final SessionRepository sessionRepo = new SessionRepository();
    private final SketchRepository sketchRepo = new SketchRepository();
    private final SketchChoiceRepository sketchChoiceRepo = new SketchChoiceRepository();
    private final MaterialRepository materialRepo = new MaterialRepository();
    private final StileTattooRepository stileRepo = new StileTattooRepository();
    private final SessionMaterialRepository sessionMaterialRepo = new SessionMaterialRepository();

    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    private final DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
    private final Scanner scanner = new Scanner(System.in);

    public void runAllQueries() {
        System.out.println("\n      БИЗНЕС-ЗАПРОСЫ\n");

        System.out.println("Выберите запрос:");
        System.out.println("1. Клиенты с выполненным тату");
        System.out.println("2. Мастера и количество их стилей");
        System.out.println("3. Сеансы и использованные материалы");
        System.out.println("4. Расход материалов по типам");
        System.out.println("5. Эскизы дороже указанной суммы (ввод с клавиатуры)");
        System.out.println("6. Материалы с остатком менее N (ввод с клавиатуры)");
        System.out.println("7. Мастера, работающие в указанный день (ввод с клавиатуры)");
        System.out.println("8. Самый дорогой эскиз");
        System.out.println("9. Поиск клиента по имени (ввод с клавиатуры)");
        System.out.println("10. Сеансы клиента по ID (ввод с клавиатуры)");
        System.out.println("0. Назад");
        System.out.print("Выберите: ");

        String choice = scanner.nextLine();

        try {
            switch (choice) {
                case "1" -> clientsWithCompletedTattoo();
                case "2" -> mastersWithStyleCount();
                case "3" -> sessionsWithMaterials();
                case "4" -> materialUsage();
                case "5" -> sketchesByCostInteractive();
                case "6" -> materialsByAmountInteractive();
                case "7" -> mastersByDayInteractive();
                case "8" -> mostExpensiveSketch();
                case "9" -> findClientByNameInteractive();
                case "10" -> sessionsByClientInteractive();
                case "0" -> { return; }
                default -> System.out.println("Неверный выбор");
            }
        } catch (Exception e) {
            System.out.println("Ошибка: " + e.getMessage());
            e.printStackTrace();
        }

        System.out.println("\nНажмите Enter для продолжения...");
        scanner.nextLine();
    }

    //СТАТИЧНЫЕ ЗАПРОСЫ

    // 1. Клиенты с выполненным тату
    private void clientsWithCompletedTattoo() {
        System.out.println("\n1. Клиенты с выполненным тату:");
        clientRepo.findByStatus("тату выполнено")
                .forEach(c -> System.out.printf("   %s %s (id=%d)%n",
                        c.getFirstName(), c.getLastName(), c.getId()));
    }

    // 2. Мастера и количество их стилей
    private void mastersWithStyleCount() {
        System.out.println("\n2. Мастера и количество стилей:");
        stileRepo.countStylesPerMaster()
                .forEach(obj -> System.out.printf("   %s — %d стилей%n", obj[0], obj[1]));
    }

    // 3. Сеансы с материалами
    private void sessionsWithMaterials() {
        System.out.println("\n3. Сеансы и использованные материалы:");
        sessionRepo.findSessionsWithMaterials().forEach(s -> {
            System.out.printf("   Сеанс #%d: %s -> %s (%.2f руб.)%n",
                    s.getId(),
                    s.getClient().getFullName(),
                    s.getMaster().getFullName(),
                    s.getTotalCost());
            s.getMaterials().forEach(sm ->
                    System.out.printf("      - %s: %d шт.%n",
                            sm.getMaterial().getName(), sm.getCount()));
        });
    }

    // 4. Расход материалов по типам
    private void materialUsage() {
        System.out.println("\n4. Расход материалов по типам:");
        sessionMaterialRepo.getTotalMaterialUsage()
                .forEach(obj -> System.out.printf("   %s — %d шт.%n", obj[0], obj[1]));
    }

    // 8. Самый дорогой эскиз
    private void mostExpensiveSketch() {
        System.out.println("\n12. Самый дорогой эскиз:");
        sketchRepo.findMostExpensive().ifPresent(s ->
                System.out.printf("   %s — %.2f руб.%n",
                        s.getComplexity(), s.getApproximateCost()));
    }

    //ЗАПРОСЫ С ВВОДОМ С КЛАВИАТУРЫ

    // 5. Эскизы дороже указанной суммы
    private void sketchesByCostInteractive() {
        System.out.print("\nВведите минимальную стоимость (руб): ");
        String input = scanner.nextLine().trim();
        if (input.isEmpty()) {
            System.out.println("Стоимость не введена");
            return;
        }
        try {
            BigDecimal minCost = new BigDecimal(input);
            System.out.printf("\nЭскизы дороже %.2f руб.:%n", minCost);
            sketchRepo.findByCostBetween(minCost, new BigDecimal("99999999"))
                    .forEach(s -> System.out.printf("   %s — %.2f руб.%n",
                            s.getComplexity(), s.getApproximateCost()));
        } catch (NumberFormatException e) {
            System.out.println("Ошибка: введите число");
        }
    }


    // 6. Материалы с остатком менее N
    private void materialsByAmountInteractive() {
        System.out.print("\nВведите пороговое значение остатка: ");
        String input = scanner.nextLine().trim();
        if (input.isEmpty()) {
            System.out.println("Значение не введено");
            return;
        }
        try {
            short threshold = Short.parseShort(input);
            System.out.printf("\nМатериалы с остатком менее %d шт.:%n", threshold);
            materialRepo.findByAmountLessThan(threshold)
                    .forEach(m -> System.out.printf("   %s — %d шт.%n",
                            m.getName(), m.getAmount()));
            if (materialRepo.findByAmountLessThan(threshold).isEmpty()) {
                System.out.println("   Нет материалов с остатком менее " + threshold);
            }
        } catch (NumberFormatException e) {
            System.out.println("Ошибка: введите число");
        }
    }

    // 7. Мастера по дню недели
    private void mastersByDayInteractive() {
        System.out.print("\nВведите день недели (например, Пн, Вт, Ср, Чт, Пт, Сб, Вс): ");
        String day = scanner.nextLine().trim();
        if (day.isEmpty()) {
            System.out.println("День не введён");
            return;
        }
        System.out.printf("\nМастера, работающие в '%s':%n", day);
        masterRepo.findByWorkScheduleContaining(day)
                .forEach(m -> System.out.printf("   %s %s — %s%n",
                        m.getFirstName(), m.getLastName(), m.getWorkSchedule()));
        if (masterRepo.findByWorkScheduleContaining(day).isEmpty()) {
            System.out.println("   Нет мастеров, работающих в " + day);
        }
    }

    // 9. Поиск клиента по имени
    private void findClientByNameInteractive() {
        System.out.print("\nВведите имя клиента: ");
        String firstName = scanner.nextLine().trim();
        if (firstName.isEmpty()) {
            System.out.println("Имя не введено");
            return;
        }
        System.out.print("Введите фамилию клиента: ");
        String lastName = scanner.nextLine().trim();
        if (lastName.isEmpty()) {
            System.out.println("Фамилия не введена");
            return;
        }
        clientRepo.findByFullName(firstName, lastName).ifPresentOrElse(
                c -> System.out.printf("\nНайден: %s %s, статус: %s%n",
                        c.getFirstName(), c.getLastName(), c.getStatusTattoo()),
                () -> System.out.printf("\nКлиент '%s %s' не найден%n", firstName, lastName)
        );
    }

    // 10. Сеансы клиента по ID
    private void sessionsByClientInteractive() {
        System.out.print("\nВведите ID клиента: ");
        String input = scanner.nextLine().trim();
        if (input.isEmpty()) {
            System.out.println("ID не введён");
            return;
        }
        try {
            int clientId = Integer.parseInt(input);
            System.out.printf("\nСеансы клиента #%d:%n", clientId);
            sessionRepo.findByClientId(clientId)
                    .forEach(s -> System.out.printf("   Сеанс #%d: %s -> %s, %.2f руб., %s%n",
                            s.getId(),
                            s.getClient().getFullName(),
                            s.getMaster().getFullName(),
                            s.getTotalCost(),
                            s.getStartTimestamp().format(dateTimeFormatter)));
            if (sessionRepo.findByClientId(clientId).isEmpty()) {
                System.out.println("   У клиента нет сеансов");
            }
        } catch (NumberFormatException e) {
            System.out.println("Ошибка: введите число");
        }
    }
}