package com.tattoo;

import com.tattoo.service.BusinessQueryService;
import com.tattoo.service.CrudDemoService;
import com.tattoo.util.DataSeeder;
import com.tattoo.util.HibernateUtil;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        System.out.println("  TATTOO SALON HIBERNATE\n");

        try {
            HibernateUtil.getEntityManagerFactory();
            DataSeeder.seed();
            System.out.println("Hibernate инициализирован, данные загружены\n");

            CrudDemoService crud = new CrudDemoService();
            BusinessQueryService queries = new BusinessQueryService();

            Scanner scanner = new Scanner(System.in);
            boolean exit = false;

            while (!exit) {
                System.out.println("\n     ГЛАВНОЕ МЕНЮ");
                System.out.println("1. CRUD операции");
                System.out.println("2. Бизнес-запросы");
                System.out.println("0. Выход");
                System.out.print("Выберите: ");


                String choice = scanner.nextLine();

                switch (choice) {
                    case "1":
                        crud.runAllDemos();
                        break;
                    case "2":
                        queries.runAllQueries();
                        break;
                    case "0":
                        exit = true;
                        break;
                    default:
                        System.out.println("Неверный ввод");
                }
            }

            scanner.close();

        } catch (Exception e) {
            System.err.println("Ошибка: " + e.getMessage());
            e.printStackTrace();
        } finally {
            HibernateUtil.close();
            System.out.println("\nПрограмма завершена");
        }
    }
}