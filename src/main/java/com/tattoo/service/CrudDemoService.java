package com.tattoo.service;

import com.tattoo.entity.*;
import com.tattoo.repository.*;
import com.tattoo.util.HibernateUtil;
import jakarta.persistence.EntityManager;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.stream.Collectors;

public class CrudDemoService {

    private final ClientRepository clientRepo = new ClientRepository();
    private final MasterRepository masterRepo = new MasterRepository();
    private final SketchRepository sketchRepo = new SketchRepository();
    private final MaterialRepository materialRepo = new MaterialRepository();
    private final SessionRepository sessionRepo = new SessionRepository();
    private final SessionMaterialRepository sessionMaterialRepo = new SessionMaterialRepository();
    private final StileTattooRepository stileRepo = new StileTattooRepository();
    private final SketchChoiceRepository sketchChoiceRepo = new SketchChoiceRepository();

    private final Scanner scanner = new Scanner(System.in);
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private final DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public void runAllDemos() {
        System.out.println("\n     CRUD ОПЕРАЦИИ\n");

        System.out.println("Выберите операцию:");
        System.out.println("1. CREATE: Добавить клиента");
        System.out.println("2. READ: Найти клиента по ID");
        System.out.println("3. UPDATE: Изменить статус клиента");
        System.out.println("4. DELETE: Удалить клиента");
        System.out.println("5. READ: Показать всех клиентов");
        System.out.println("6. CREATE: Добавить сеанс");
        System.out.println("7. UPDATE: Изменить стоимость сеанса");
        System.out.println("8. DELETE: Удалить сеанс");
        System.out.println("9. CREATE: Добавить материал");
        System.out.println("10. READ: Показать все материалы");
        System.out.println("11. UPDATE: Изменить количество материала");
        System.out.println("12. DELETE: Удалить материал");
        System.out.println("13. CREATE: Добавить мастера");
        System.out.println("14. DELETE: Удалить мастера");
        System.out.println("15. READ: Показать всех мастеров");
        System.out.println("16. CREATE: Добавить эскиз");
        System.out.println("17. DELETE: Удалить эскиз");
        System.out.println("18. READ: Показать все эскизы");
        System.out.println("0. Назад");
        System.out.print("Выберите: ");

        String choice = scanner.nextLine();

        try {
            switch (choice) {
                case "1" -> createClient();
                case "2" -> readClient();
                case "3" -> updateClientStatus();
                case "4" -> deleteClient();
                case "5" -> readAllClients();
                case "6" -> createSessionWithMaterials();
                case "7" -> updateSessionCost();
                case "8" -> deleteSession();
                case "9" -> createMaterial();
                case "10" -> readAllMaterials();
                case "11" -> updateMaterialAmount();
                case "12" -> deleteMaterial();
                case "13" -> createMaster();
                case "14" -> deleteMaster();
                case "15" -> readAllMasters();
                case "16" -> createSketch();
                case "17" -> deleteSketch();
                case "18" -> readAllSketches();
                case "0" -> { return; }
                default -> System.out.println("Неверный выбор");
            }
        } catch (Exception e) {
            System.out.println("Ошибка: " + e.getMessage());
            e.printStackTrace();
        }

        System.out.println("\nНажмите Enter для продолжения");
        scanner.nextLine();
    }

    private void createClient() {
        System.out.println("\nДобавление нового клиента");

        System.out.print("Введите имя: ");
        String firstName = scanner.nextLine().trim();
        if (firstName.isEmpty()) {
            System.out.println("Имя не может быть пустым");
            return;
        }

        System.out.print("Введите фамилию: ");
        String lastName = scanner.nextLine().trim();
        if (lastName.isEmpty()) {
            System.out.println("Фамилия не может быть пустой");
            return;
        }

        System.out.print("Введите дату рождения (ГГГГ-ММ-ДД): ");
        String birthDateStr = scanner.nextLine().trim();
        LocalDate birthDate;
        try {
            birthDate = LocalDate.parse(birthDateStr, dateFormatter);
        } catch (Exception e) {
            System.out.println("Неверный формат даты. Используйте ГГГГ-ММ-ДД");
            return;
        }

        System.out.print("Введите статус тату (тату не готово/тату в процессе/тату выполнено): ");
        String status = scanner.nextLine().trim();
        if (!status.matches("тату не готово|тату в процессе|тату выполнено")) {
            System.out.println("Неверный статус. Допустимые значения: тату не готово, тату в процессе, тату выполнено");
            return;
        }

        System.out.print("Введите противопоказания (или оставьте пустым): ");
        String contraindications = scanner.nextLine().trim();

        Client client = new Client(firstName, lastName, birthDate, status);
        if (!contraindications.isEmpty()) {
            client.setContraindications(contraindications);
        }

        clientRepo.save(client);
        System.out.printf("Клиент добавлен: %s %s (id=%d)%n", firstName, lastName, client.getId());
    }

    private void readClient() {
        System.out.println("\nПоиск клиента по ID");
        System.out.print("Введите ID клиента: ");
        String input = scanner.nextLine().trim();
        if (input.isEmpty()) {
            System.out.println("ID не введён");
            return;
        }

        try {
            int id = Integer.parseInt(input);
            clientRepo.findById(id).ifPresentOrElse(
                    c -> System.out.printf("Найден: %s %s, статус: %s, дата рождения: %s%n",
                            c.getFirstName(), c.getLastName(),
                            c.getStatusTattoo(),
                            c.getBirthDate().format(dateFormatter)),
                    () -> System.out.printf("Клиент с ID %d не найден%n", id)
            );
        } catch (NumberFormatException e) {
            System.out.println("Ошибка: введите число");
        }
    }

    private void updateClientStatus() {
        System.out.println("\nИзменение статуса клиента");
        System.out.print("Введите ID клиента: ");
        String input = scanner.nextLine().trim();
        if (input.isEmpty()) {
            System.out.println("ID не введён");
            return;
        }

        try {
            int id = Integer.parseInt(input);
            clientRepo.findById(id).ifPresentOrElse(
                    c -> {
                        System.out.printf("Текущий статус: %s%n", c.getStatusTattoo());
                        System.out.print("Введите новый статус (тату не готово/тату в процессе/тату выполнено): ");
                        String newStatus = scanner.nextLine().trim();
                        if (!newStatus.matches("тату не готово|тату в процессе|тату выполнено")) {
                            System.out.println("Неверный статус");
                            return;
                        }
                        c.setStatusTattoo(newStatus);
                        clientRepo.update(c);
                        System.out.printf("Статус клиента %s %s обновлён на '%s'%n",
                                c.getFirstName(), c.getLastName(), newStatus);
                    },
                    () -> System.out.printf("Клиент с ID %d не найден%n", id)
            );
        } catch (NumberFormatException e) {
            System.out.println("Ошибка: введите число");
        }
    }

    private void deleteClient() {
        System.out.println("\nУдаление клиента");
        System.out.print("Введите ID клиента: ");
        String input = scanner.nextLine().trim();
        if (input.isEmpty()) {
            System.out.println("ID не введён");
            return;
        }

        try {
            int id = Integer.parseInt(input);
            clientRepo.findById(id).ifPresentOrElse(
                    c -> {
                        System.out.printf("Вы уверены, что хотите удалить клиента %s %s? (да/нет): ",
                                c.getFirstName(), c.getLastName());
                        String confirm = scanner.nextLine().trim().toLowerCase();
                        if (confirm.equals("да")) {
                            clientRepo.deleteById(id);
                            System.out.printf("Клиент %s %s удалён%n", c.getFirstName(), c.getLastName());
                        } else {
                            System.out.println("Удаление отменено");
                        }
                    },
                    () -> System.out.printf("Клиент с ID %d не найден%n", id)
            );
        } catch (NumberFormatException e) {
            System.out.println("Ошибка: введите число");
        }
    }

    private void readAllClients() {
        System.out.println("\nВсе клиенты");
        List<Client> clients = clientRepo.findAll();
        if (clients.isEmpty()) {
            System.out.println("Нет клиентов");
            return;
        }

        System.out.printf("%-5s | %-25s | %-12s | %-20s | %s%n",
                "ID", "ФИО", "Дата рождения", "Статус тату", "Противопоказания");
        System.out.println("-".repeat(85));

        for (Client c : clients) {
            String fullName = c.getFullName();
            String birthDate = c.getBirthDate().format(DateTimeFormatter.ofPattern("dd.MM.yyyy"));
            String status = c.getStatusTattoo();
            String contraindications = c.getContraindications() != null ? c.getContraindications() : "—";

            System.out.printf("%-5d | %-25s | %-12s | %-20s | %s%n",
                    c.getId(),
                    fullName,
                    birthDate,
                    status,
                    contraindications);
        }

        System.out.println("\nВсего клиентов: " + clients.size());
    }

    private void createMaterial() {
        System.out.println("\nДобавление нового материала");
        System.out.print("Введите название материала: ");
        String name = scanner.nextLine().trim();
        if (name.isEmpty()) {
            System.out.println("Название не может быть пустым");
            return;
        }

        System.out.print("Введите количество: ");
        String amountStr = scanner.nextLine().trim();
        try {
            short amount = Short.parseShort(amountStr);
            if (amount < 0) {
                System.out.println("Количество не может быть отрицательным");
                return;
            }
            Material material = new Material(name, amount);
            materialRepo.save(material);
            System.out.printf("Материал добавлен: %s (id=%d, количество: %d)%n", name, material.getId(), amount);
        } catch (NumberFormatException e) {
            System.out.println("Ошибка: введите число");
        }
    }

    private void readAllMaterials() {
        System.out.println("\nВсе материалы");
        List<Material> materials = materialRepo.findAll();
        if (materials.isEmpty()) {
            System.out.println("   Нет материалов");
            return;
        }
        System.out.printf("%-5s | %-25s | %s%n", "ID", "Название", "Количество");
        System.out.println("-".repeat(50));
        materials.forEach(m -> System.out.printf("%-5d | %-25s | %d%n",
                m.getId(), m.getName(), m.getAmount()));
    }

    private void updateMaterialAmount() {
        System.out.println("\nИзменение количества материала");
        readAllMaterials();
        System.out.print("Введите ID материала: ");
        String input = scanner.nextLine().trim();
        if (input.isEmpty()) {
            System.out.println("ID не введён");
            return;
        }

        try {
            int id = Integer.parseInt(input);
            materialRepo.findById(id).ifPresentOrElse(
                    m -> {
                        System.out.printf("Текущее количество: %d%n", m.getAmount());
                        System.out.print("Введите новое количество: ");
                        String amountStr = scanner.nextLine().trim();
                        try {
                            short newAmount = Short.parseShort(amountStr);
                            if (newAmount < 0) {
                                System.out.println("Количество не может быть отрицательным");
                                return;
                            }
                            m.setAmount(newAmount);
                            materialRepo.update(m);
                            System.out.printf("Количество материала '%s' обновлено до %d%n",
                                    m.getName(), newAmount);
                        } catch (NumberFormatException e) {
                            System.out.println("Ошибка: введите число");
                        }
                    },
                    () -> System.out.printf("Материал с ID %d не найден%n", id)
            );
        } catch (NumberFormatException e) {
            System.out.println("Ошибка: введите число");
        }
    }

    private void deleteMaterial() {
        System.out.println("\nУдаление материала");
        readAllMaterials();
        System.out.print("Введите ID материала: ");
        String input = scanner.nextLine().trim();
        if (input.isEmpty()) {
            System.out.println("ID не введён");
            return;
        }

        try {
            int id = Integer.parseInt(input);
            materialRepo.findById(id).ifPresentOrElse(
                    m -> {
                        System.out.printf("Вы уверены, что хотите удалить материал '%s'? (да/нет): ",
                                m.getName());
                        String confirm = scanner.nextLine().trim().toLowerCase();
                        if (confirm.equals("да")) {
                            materialRepo.deleteById(id);
                            System.out.printf("Материал '%s' удалён%n", m.getName());
                        } else {
                            System.out.println("Удаление отменено");
                        }
                    },
                    () -> System.out.printf("Материал с ID %d не найден%n", id)
            );
        } catch (NumberFormatException e) {
            System.out.println("Ошибка: введите число");
        }
    }


    private void createMaster() {
        System.out.println("\nДобавление нового мастера");
        System.out.print("Введите имя: ");
        String firstName = scanner.nextLine().trim();
        if (firstName.isEmpty()) {
            System.out.println("Имя не может быть пустым");
            return;
        }

        System.out.print("Введите фамилию: ");
        String lastName = scanner.nextLine().trim();
        if (lastName.isEmpty()) {
            System.out.println("Фамилия не может быть пустой");
            return;
        }

        System.out.print("Введите график работы (например, 'Пн, Ср - с 9:00 до 18:00'): ");
        String schedule = scanner.nextLine().trim();
        if (schedule.isEmpty()) {
            System.out.println("График работы не может быть пустым");
            return;
        }

        Master master = new Master(firstName, lastName, schedule);
        masterRepo.save(master);
        System.out.printf("Мастер добавлен: %s %s (id=%d)%n", firstName, lastName, master.getId());
    }

    private void readAllMasters() {
        System.out.println("\nВсе мастера");
        List<Master> masters = masterRepo.findAll();
        if (masters.isEmpty()) {
            System.out.println("Нет мастеров");
            return;
        }
        System.out.printf("%-5s | %-20s | %s%n", "ID", "Имя", "График работы");
        System.out.println("-".repeat(60));
        masters.forEach(m -> System.out.printf("%-5d | %-20s | %s%n",
                m.getId(), m.getFullName(), m.getWorkSchedule()));
    }

    private void deleteMaster() {
        System.out.println("\nУдаление мастера");

        // Показываем всех мастеров
        List<Master> masters = masterRepo.findAll();
        if (masters.isEmpty()) {
            System.out.println("Нет мастеров для удаления");
            return;
        }

        System.out.println("\nСписок мастеров:");
        System.out.printf("%-5s | %-25s | %s%n", "ID", "ФИО", "График работы");
        System.out.println("-".repeat(60));
        for (Master m : masters) {
            System.out.printf("%-5d | %-25s | %s%n",
                    m.getId(),
                    m.getFullName(),
                    m.getWorkSchedule());
        }

        System.out.print("\nВведите ID мастера для удаления: ");
        String input = scanner.nextLine().trim();
        if (input.isEmpty()) {
            System.out.println("ID не введён");
            return;
        }

        try {
            int id = Integer.parseInt(input);
            Master master = masterRepo.findById(id).orElse(null);
            if (master == null) {
                System.out.printf("Мастер с ID %d не найден%n", id);
                return;
            }

            List<Session> sessions;
            try (EntityManager em = HibernateUtil.createEntityManager()) {
                sessions = em.createQuery(
                                "SELECT s FROM Session s WHERE s.master.id = :masterId",
                                Session.class)
                        .setParameter("masterId", id)
                        .getResultList();
            }

            if (!sessions.isEmpty()) {
                System.out.println("У мастера есть сеансы. Их необходимо сначала удалить.");
                System.out.println("Количество сеансов: " + sessions.size());
                System.out.print("Удалить все сеансы мастера и самого мастера? (да/нет): ");
                String confirm = scanner.nextLine().trim().toLowerCase();
                if (confirm.equals("да")) {
                    for (Session s : sessions) {
                        sessionMaterialRepo.deleteBySessionId(s.getId());
                        sessionRepo.deleteById(s.getId());
                    }
                    System.out.println("Сеансы мастера удалены");
                } else {
                    System.out.println("Удаление отменено");
                    return;
                }
            }

            List<StileTattoo> styles = stileRepo.findByMasterId(id);
            if (!styles.isEmpty()) {
                System.out.println("У мастера есть стили, они будут удалены автоматически (CASCADE)");
            }

            masterRepo.deleteById(id);
            System.out.printf("Мастер %s %s удалён%n", master.getFirstName(), master.getLastName());

        } catch (NumberFormatException e) {
            System.out.println("Ошибка: введите число");
        }
    }


    private void createSketch() {
        System.out.println("\nДобавление нового эскиза");
        System.out.print("Введите сложность эскиза (Легкая/Средняя/Сложная): ");
        String complexity = scanner.nextLine().trim();
        if (complexity.isEmpty()) {
            System.out.println("Сложность не может быть пустой");
            return;
        }

        System.out.print("Введите примерную стоимость (руб): ");
        String costStr = scanner.nextLine().trim();
        try {
            BigDecimal cost = new BigDecimal(costStr);
            if (cost.compareTo(BigDecimal.ZERO) < 0) {
                System.out.println("Стоимость не может быть отрицательной");
                return;
            }
            Sketch sketch = new Sketch(complexity, cost);
            sketchRepo.save(sketch);
            System.out.printf("Эскиз добавлен: сложность='%s', стоимость=%.2f руб. (id=%d)%n",
                    complexity, cost, sketch.getId());
        } catch (NumberFormatException e) {
            System.out.println("Ошибка: введите число");
        }
    }

    private void deleteSketch() {
        System.out.println("\nУдаление эскиза");

        List<Sketch> sketches = sketchRepo.findAll();
        if (sketches.isEmpty()) {
            System.out.println("Нет эскизов для удаления");
            return;
        }

        System.out.println("\nСписок эскизов:");
        System.out.printf("%-5s | %-20s | %s%n", "ID", "Сложность", "Стоимость");
        System.out.println("-".repeat(45));
        for (Sketch s : sketches) {
            System.out.printf("%-5d | %-20s | %.2f руб.%n",
                    s.getId(),
                    s.getComplexity(),
                    s.getApproximateCost());
        }

        System.out.print("\nВведите ID эскиза для удаления: ");
        String input = scanner.nextLine().trim();
        if (input.isEmpty()) {
            System.out.println("ID не введён");
            return;
        }

        try {
            int id = Integer.parseInt(input);
            Sketch sketch = sketchRepo.findById(id).orElse(null);
            if (sketch == null) {
                System.out.printf("Эскиз с ID %d не найден%n", id);
                return;
            }

            List<SketchChoice> choices = sketchChoiceRepo.findBySketchId(id);
            if (!choices.isEmpty()) {
                System.out.println("Эскиз выбран клиентами:");
                for (SketchChoice sc : choices) {
                    System.out.printf("   - Клиент: %s%n", sc.getClient().getFullName());
                }
                System.out.print("   Удалить эскиз? (связи будут обнулены, SET NULL): ");
                String confirm = scanner.nextLine().trim().toLowerCase();
                if (!confirm.equals("да") && !confirm.equals("д")) {
                    System.out.println("Удаление отменено");
                    return;
                }
            }

            sketchRepo.deleteById(id);
            System.out.printf("Эскиз '%s' (сложность: %s) удалён%n",
                    sketch.getId(), sketch.getComplexity());

        } catch (NumberFormatException e) {
            System.out.println("Ошибка: введите число");
        }
    }

    private void readAllSketches() {
        System.out.println("\nВсе эскизы");
        List<Sketch> sketches = sketchRepo.findAll();
        if (sketches.isEmpty()) {
            System.out.println("   Нет эскизов");
            return;
        }
        System.out.printf("%-5s | %-15s | %s%n", "ID", "Сложность", "Стоимость");
        System.out.println("-".repeat(40));
        sketches.forEach(s -> System.out.printf("%-5d | %-15s | %.2f руб.%n",
                s.getId(), s.getComplexity(), s.getApproximateCost()));
    }


    private void createSessionWithMaterials() {
        System.out.println("\nДобавление нового сеанса");

        List<Client> clients = clientRepo.findAll();
        if (clients.isEmpty()) {
            System.out.println("Нет клиентов. Сначала добавьте клиента.");
            return;
        }
        System.out.println("\nСписок клиентов:");
        clients.forEach(c -> System.out.printf("   %d. %s %s%n", c.getId(), c.getFirstName(), c.getLastName()));
        System.out.print("Введите ID клиента: ");
        int clientId = Integer.parseInt(scanner.nextLine().trim());

        List<Master> masters = masterRepo.findAll();
        if (masters.isEmpty()) {
            System.out.println("Нет мастеров. Сначала добавьте мастера.");
            return;
        }
        System.out.println("\nСписок мастеров:");
        masters.forEach(m -> System.out.printf("   %d. %s %s%n", m.getId(), m.getFirstName(), m.getLastName()));
        System.out.print("Введите ID мастера: ");
        int masterId = Integer.parseInt(scanner.nextLine().trim());

        System.out.print("Введите дату и время начала (ГГГГ-ММ-ДД ЧЧ:ММ): ");
        String startStr = scanner.nextLine().trim();
        System.out.print("Введите дату и время окончания (ГГГГ-ММ-ДД ЧЧ:ММ): ");
        String endStr = scanner.nextLine().trim();

        try {
            LocalDateTime startLocal = LocalDateTime.parse(startStr, dateTimeFormatter);
            LocalDateTime endLocal = LocalDateTime.parse(endStr, dateTimeFormatter);
            OffsetDateTime start = startLocal.atOffset(ZoneOffset.ofHours(3));
            OffsetDateTime end = endLocal.atOffset(ZoneOffset.ofHours(3));

            System.out.print("Введите стоимость сеанса (руб): ");
            BigDecimal cost = new BigDecimal(scanner.nextLine().trim());

            Client client = clientRepo.findById(clientId).orElseThrow(() ->
                    new RuntimeException("Клиент не найден"));
            Master master = masterRepo.findById(masterId).orElseThrow(() ->
                    new RuntimeException("Мастер не найден"));

            Session session = new Session(client, master, start, end, cost);
            sessionRepo.save(session);
            System.out.printf("Сеанс #%d добавлен%n", session.getId());

            System.out.println("\nДобавление материалов к сеансу:");
            boolean addMore = true;
            while (addMore) {
                readAllMaterials();
                System.out.print("Введите ID материала (или 0 для завершения): ");
                int materialId = Integer.parseInt(scanner.nextLine().trim());
                if (materialId == 0) break;

                System.out.print("Введите количество: ");
                int count = Integer.parseInt(scanner.nextLine().trim());

                Material material = materialRepo.findById(materialId).orElseThrow(() ->
                        new RuntimeException("Материал не найден"));

                SessionMaterial sm = new SessionMaterial(session, material, count);
                sessionMaterialRepo.save(sm);
                System.out.printf("Добавлен материал: %s (%d шт.)%n", material.getName(), count);
            }

            System.out.printf("Сеанс #%d добавлен с материалами%n", session.getId());

        } catch (Exception e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    private void updateSessionCost() {
        System.out.println("\nИзменение стоимости сеанса");

        List<Session> sessions;
        try (EntityManager em = HibernateUtil.createEntityManager()) {
            sessions = em.createQuery(
                            "SELECT s FROM Session s " +
                                    "JOIN FETCH s.client " +
                                    "JOIN FETCH s.master " +
                                    "ORDER BY s.id",
                            Session.class)
                    .getResultList();
        }

        if (sessions.isEmpty()) {
            System.out.println("Нет сеансов");
            return;
        }

        System.out.println("\nСписок сеансов:");
        for (Session s : sessions) {
            System.out.printf("   #%d: %s -> %s, %.2f руб.%n",
                    s.getId(),
                    s.getClient().getFullName(),
                    s.getMaster().getFullName(),
                    s.getTotalCost());
        }

        System.out.print("Введите ID сеанса: ");
        String input = scanner.nextLine().trim();
        if (input.isEmpty()) {
            System.out.println("ID не введён");
            return;
        }

        try {
            int id = Integer.parseInt(input);
            Session session = sessionRepo.findById(id).orElse(null);
            if (session == null) {
                System.out.printf("Сеанс с ID %d не найден%n", id);
                return;
            }

            System.out.printf("Текущая стоимость: %.2f руб.%n", session.getTotalCost());
            System.out.print("Введите новую стоимость: ");
            String costStr = scanner.nextLine().trim();
            try {
                BigDecimal newCost = new BigDecimal(costStr);
                if (newCost.compareTo(BigDecimal.ZERO) < 0) {
                    System.out.println("Стоимость не может быть отрицательной");
                    return;
                }
                session.setTotalCost(newCost);
                sessionRepo.update(session);
                System.out.printf("Стоимость сеанса #%d обновлена до %.2f руб.%n",
                        session.getId(), newCost);
            } catch (NumberFormatException e) {
                System.out.println("Ошибка: введите число");
            }
        } catch (NumberFormatException e) {
            System.out.println("Ошибка: введите число");
        }
    }

    private void deleteSession() {
        System.out.println("\nУдаление сеанса");

        List<Session> sessions;
        try (EntityManager em = HibernateUtil.createEntityManager()) {
            sessions = em.createQuery(
                            "SELECT s FROM Session s " +
                                    "JOIN FETCH s.client " +
                                    "JOIN FETCH s.master " +
                                    "ORDER BY s.id",
                            Session.class)
                    .getResultList();
        }

        if (sessions.isEmpty()) {
            System.out.println("Нет сеансов");
            return;
        }

        System.out.println("\nСписок сеансов:");
        for (Session s : sessions) {
            System.out.printf("   #%d: %s -> %s, %.2f руб.%n",
                    s.getId(),
                    s.getClient().getFullName(),
                    s.getMaster().getFullName(),
                    s.getTotalCost());
        }

        System.out.print("Введите ID сеанса: ");
        String input = scanner.nextLine().trim();
        if (input.isEmpty()) {
            System.out.println("ID не введён");
            return;
        }

        try {
            int id = Integer.parseInt(input);
            Session session = sessionRepo.findById(id).orElse(null);
            if (session == null) {
                System.out.printf("Сеанс с ID %d не найден%n", id);
                return;
            }

            System.out.printf("Вы уверены, что хотите удалить сеанс #%d? (да/нет): ", id);
            String confirm = scanner.nextLine().trim().toLowerCase();
            if (confirm.equals("да")) {
                sessionMaterialRepo.deleteBySessionId(id);
                sessionRepo.deleteById(id);
                System.out.printf("Сеанс #%d удалён%n", id);
            } else {
                System.out.println("Удаление отменено");
            }
        } catch (NumberFormatException e) {
            System.out.println("Ошибка: введите число");
        }
    }

}