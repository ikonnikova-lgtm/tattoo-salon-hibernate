package com.tattoo.util;

import com.tattoo.entity.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

public class DataSeeder {

    private static final Logger LOGGER = LoggerFactory.getLogger(DataSeeder.class);

    public static void seed() {
        EntityManager em = HibernateUtil.createEntityManager();
        EntityTransaction tx = em.getTransaction();

        try {
            // Проверяем, есть ли уже данные
            long clientCount = em.createQuery("SELECT COUNT(c) FROM Client c", Long.class).getSingleResult();

            if (clientCount > 0) {
                LOGGER.info("Данные уже существуют в БД. Пропускаем заполнение.");
                return;
            }

            tx.begin();

            // ========== 1. КЛИЕНТЫ ==========
            Client alisa = new Client("Алиса", "Пушилина", LocalDate.of(2006, 10, 29), "тату не готово");
            Client petr = new Client("Пётр", "Воробьев", LocalDate.of(1998, 12, 5), "тату выполнено");
            Client yana = new Client("Яна", "Куликова", LocalDate.of(2001, 6, 21), "тату выполнено");
            Client evgenia = new Client("Евгения", "Дроздова", LocalDate.of(1999, 11, 19), "тату не готово");
            Client maria = new Client("Мария", "Плехова", LocalDate.of(2006, 10, 24), "тату выполнено");
            Client mikhail = new Client("Михаил", "Минаев", LocalDate.of(1980, 3, 12), "тату не готово");
            Client igor = new Client("Игорь", "Милонов", LocalDate.of(1978, 3, 14), "тату выполнено");
            Client irina = new Client("Ирина", "Донцова", LocalDate.of(1989, 4, 30), "тату не готово");
            Client semen = new Client("Семен", "Плотников", LocalDate.of(2003, 7, 13), "тату не готово");
            Client ruslana = new Client("Руслана", "Атлягузова", LocalDate.of(2002, 7, 25), "тату не готово");

            em.persist(alisa);
            em.persist(petr);
            em.persist(yana);
            em.persist(evgenia);
            em.persist(maria);
            em.persist(mikhail);
            em.persist(igor);
            em.persist(irina);
            em.persist(semen);
            em.persist(ruslana);

            // ========== 2. ЭСКИЗЫ ==========
            Sketch sketch1 = new Sketch("Легкая", new BigDecimal("5000.00"));
            Sketch sketch2 = new Sketch("Средняя", new BigDecimal("10000.00"));
            Sketch sketch3 = new Sketch("Сложная", new BigDecimal("25000.00"));

            em.persist(sketch1);
            em.persist(sketch2);
            em.persist(sketch3);

            // ========== 3. ВЫБОР ЭСКИЗОВ ==========
            em.persist(new SketchChoice(petr, sketch1));
            em.persist(new SketchChoice(yana, sketch2));
            em.persist(new SketchChoice(maria, sketch3));
            em.persist(new SketchChoice(mikhail, sketch1));
            em.persist(new SketchChoice(igor, sketch1));
            em.persist(new SketchChoice(irina, sketch3));
            em.persist(new SketchChoice(semen, sketch2));

            // ========== 4. МАСТЕРА ==========
            Master roman = new Master("Роман", "Ситников", "Пн, Ср - с 9:00 до 18:00");
            Master polina = new Master("Полина", "Зельцева", "Пн, Ср - с 9:00 до 18:00");
            Master aleksandr = new Master("Александр", "Рожков", "Пн, Ср - с 9:00 до 18:00");
            Master sergey = new Master("Сергей", "Пирожков", "Вт, Чт - с 9:00 до 18:00");
            Master diana = new Master("Диана", "Злобина", "Вт, Чт - с 9:00 до 18:00");
            Master alena = new Master("Алена", "Боганова", "Вт, Чт - с 9:00 до 18:00");
            Master dmitriy = new Master("Дмитрий", "Дворников", "Пт, Сб - с 9:00 до 18:00");
            Master pantiley = new Master("Пантилей", "Линдт", "Пт, Сб - с 9:00 до 18:00");
            Master olga = new Master("Ольга", "Семенищева", "Пт, Сб - с 9:00 до 18:00");

            em.persist(roman);
            em.persist(polina);
            em.persist(aleksandr);
            em.persist(sergey);
            em.persist(diana);
            em.persist(alena);
            em.persist(dmitriy);
            em.persist(pantiley);
            em.persist(olga);

            // ========== 5. СТИЛИ ==========
            em.persist(new StileTattoo(roman, "Олд скул", true));
            em.persist(new StileTattoo(roman, "Реализм", false));
            em.persist(new StileTattoo(polina, "Нью-скул", true));
            em.persist(new StileTattoo(polina, "Леттеринг", true));
            em.persist(new StileTattoo(polina, "Блэкворк", false));
            em.persist(new StileTattoo(aleksandr, "Графика", false));

            // ========== 6. МАТЕРИАЛЫ ==========
            Material black = new Material("Краска черная", (short) 20);
            Material white = new Material("Краска белая", (short) 6);
            Material red = new Material("Краска красная", (short) 8);
            Material blue = new Material("Краска синяя", (short) 5);
            Material green = new Material("Краска зеленая", (short) 7);
            Material purple = new Material("Краска фиолетовая", (short) 9);
            Material napkinsDry = new Material("Салфетки (сухие)", (short) 1000);
            Material napkinsAlcohol = new Material("Салфетки (спиртовые)", (short) 1000);
            Material cartridge = new Material("Картридж", (short) 20);
            Material needle = new Material("Игла", (short) 9);

            em.persist(black);
            em.persist(white);
            em.persist(red);
            em.persist(blue);
            em.persist(green);
            em.persist(purple);
            em.persist(napkinsDry);
            em.persist(napkinsAlcohol);
            em.persist(cartridge);
            em.persist(needle);

            // ========== 7. СЕАНСЫ ==========
            Session session1 = new Session(
                    petr, roman,
                    OffsetDateTime.of(2026, 4, 6, 14, 0, 0, 0, ZoneOffset.ofHours(3)),
                    OffsetDateTime.of(2026, 4, 6, 18, 0, 0, 0, ZoneOffset.ofHours(3)),
                    new BigDecimal("10000.00")
            );

            Session session2 = new Session(
                    yana, polina,
                    OffsetDateTime.of(2026, 4, 8, 9, 0, 0, 0, ZoneOffset.ofHours(3)),
                    OffsetDateTime.of(2026, 4, 8, 15, 0, 0, 0, ZoneOffset.ofHours(3)),
                    new BigDecimal("25000.00")
            );

            Session session3 = new Session(
                    maria, diana,
                    OffsetDateTime.of(2026, 4, 14, 12, 0, 0, 0, ZoneOffset.ofHours(3)),
                    OffsetDateTime.of(2026, 4, 14, 16, 0, 0, 0, ZoneOffset.ofHours(3)),
                    new BigDecimal("10000.00")
            );

            Session session4 = new Session(
                    igor, sergey,
                    OffsetDateTime.of(2026, 4, 16, 12, 0, 0, 0, ZoneOffset.ofHours(3)),
                    OffsetDateTime.of(2026, 4, 16, 14, 0, 0, 0, ZoneOffset.ofHours(3)),
                    new BigDecimal("5000.00")
            );

            Session session5 = new Session(
                    mikhail, alena,
                    OffsetDateTime.of(2026, 4, 23, 14, 0, 0, 0, ZoneOffset.ofHours(3)),
                    OffsetDateTime.of(2026, 4, 23, 15, 0, 0, 0, ZoneOffset.ofHours(3)),
                    new BigDecimal("5000.00")
            );

            em.persist(session1);
            em.persist(session2);
            em.persist(session3);
            em.persist(session4);
            em.persist(session5);

            // ========== 8. ИСПОЛЬЗОВАННЫЕ МАТЕРИАЛЫ ==========
            em.persist(new SessionMaterial(session1, napkinsDry, 70));
            em.persist(new SessionMaterial(session1, black, 2));

            em.persist(new SessionMaterial(session2, black, 80));
            em.persist(new SessionMaterial(session2, napkinsDry, 3));

            em.persist(new SessionMaterial(session3, black, 70));
            em.persist(new SessionMaterial(session3, napkinsDry, 2));

            em.persist(new SessionMaterial(session4, black, 50));
            em.persist(new SessionMaterial(session4, napkinsDry, 1));

            em.persist(new SessionMaterial(session5, black, 40));
            em.persist(new SessionMaterial(session5, napkinsDry, 1));
            em.persist(new SessionMaterial(session5, white, 1));

            tx.commit();
            LOGGER.info("Тестовые данные успешно добавлены");

        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            LOGGER.error("Ошибка заполнения данных", e);
        } finally {
            em.close();
        }
    }
}