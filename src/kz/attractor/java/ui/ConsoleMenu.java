package kz.attractor.java.ui;

import kz.attractor.java.models.TariffRule;
import kz.attractor.java.services.ParkingAnalyticsService;
import kz.attractor.java.services.ParkingSimulator;
import kz.attractor.java.services.TariffCalculator;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class ConsoleMenu {
    private final Scanner scanner;
    private final TariffCalculator tariffCalculator;
    private final ParkingSimulator simulator;
    private final HistogramPrinter histogramPrinter;
    private ParkingAnalyticsService analyticsService;

    public ConsoleMenu() {
        this.scanner = new Scanner(System.in);
        this.tariffCalculator = new TariffCalculator();
        this.simulator = new ParkingSimulator(tariffCalculator);
        this.histogramPrinter = new HistogramPrinter();
    }

    public void start() {
        runNewSimulation();

        while (true) {
            printMenu();
            int choice = readIntInRange("выберите пункт меню: ", 0, 12);

            switch (choice) {
                case 1:
                    handleEarningsForDay();
                    break;
                case 2:
                    handleMinAvgMaxEarnings();
                    break;
                case 3:
                    handleTop10LongestCars();
                    break;
                case 4:
                    handleShortStaysForDay();
                    break;
                case 5:
                    handleOccupancyForDay();
                    break;
                case 6:
                    handleCarsByDayAndHour();
                    break;
                case 7:
                    handleDaysByCarPlate();
                    break;
                case 8:
                    histogramPrinter.printDailyHistogram(
                            "среднее количество занятых мест в день",
                            analyticsService.getDailyOccupiedSlotsSeries(),
                            "мест"
                    );
                    break;
                case 9:
                    histogramPrinter.printDailyHistogram(
                            "ежедневный заработок за период симуляции",
                            analyticsService.getDailyEarningsSeriesDollars(),
                            "$"
                    );
                    break;
                case 10:
                    histogramPrinter.printDailyHistogram(
                            "количество машин со стоянкой менее 30 минут в день",
                            analyticsService.getDailyShortStaysSeries(),
                            "машин"
                    );
                    break;
                case 11:
                    handleConfigureTariffs();
                    break;
                case 12:
                    runNewSimulation();
                    break;
                case 0:
                    System.out.println("завершение работы программы.");
                    scanner.close();
                    return;
                default:
                    System.out.println("неизвестная команда.");
                    break;
            }
        }
    }

    private void runNewSimulation() {
        System.out.println("запуск симуляции парковки на 30 дней...");
        simulator.runSimulation();
        analyticsService = new ParkingAnalyticsService(simulator);
        System.out.printf("симуляция завершена. всего записей в журнале: %d, выдано чеков: %d%n",
                simulator.getCompletedLogs().size(),
                simulator.getReceipts().size());
    }

    private void printMenu() {
        System.out.println();
        System.out.println("=== меню симулятора парковки ===");
        System.out.println("1. общий заработок за конкретный день");
        System.out.println("2. минимальная, средняя и максимальная сумма заработка за месяц");
        System.out.println("3. топ-10 машин, стоявших на парковке дольше всего");
        System.out.println("4. количество машин в день со стоянкой менее 30 минут");
        System.out.println("5. средний процент загруженности парковки в день");
        System.out.println("6. список машин на парковке за выбранный день и час");
        System.out.println("7. дни посещения парковки по номеру машины");
        System.out.println("8. гистограмма: среднее количество занятых мест в день");
        System.out.println("9. гистограмма: ежедневный заработок за месяц");
        System.out.println("10. гистограмма: машины со стоянкой менее 30 минут в день");
        System.out.println("11. настроить диапазоны времени и стоимость оплаты (бонус)");
        System.out.println("12. перезапустить симуляцию");
        System.out.println("0. выход");
    }

    private void handleEarningsForDay() {
        int day = readIntInRange("введите номер дня (1-30): ", 1, 30);
        double earnings = analyticsService.getEarningsForDayDollars(day);
        System.out.printf("общий заработок за день %d: %.2f$%n", day, earnings);
    }

    private void handleMinAvgMaxEarnings() {
        double[] stats = analyticsService.getMinAvgMaxEarningsDollars();
        System.out.printf("заработок за месяц -> мин: %.2f$ | сред: %.2f$ | макс: %.2f$%n",
                stats[0], stats[1], stats[2]);
    }

    private void handleTop10LongestCars() {
        List<Map.Entry<String, Integer>> top10 = analyticsService.getTop10LongestParkedCars();
        System.out.println("топ-10 машин по общему времени на парковке:");
        for (int i = 0; i < top10.size(); i++) {
            Map.Entry<String, Integer> entry = top10.get(i);
            System.out.printf("%d. %s — %d мин%n", i + 1, entry.getKey(), entry.getValue());
        }
    }

    private void handleShortStaysForDay() {
        int day = readIntInRange("введите номер дня (1-30): ", 1, 30);
        int count = analyticsService.getShortStaysCountForDay(day);
        System.out.printf("в день %d менее 30 минут на парковке стояло машин: %d%n", day, count);
    }

    private void handleOccupancyForDay() {
        int day = readIntInRange("введите номер дня (1-30): ", 1, 30);
        double percent = analyticsService.getAverageOccupancyPercentForDay(day);
        double avgOccupied = analyticsService.getAverageOccupiedSlotsForDay(day);
        double avgFree = simulator.getParkingCapacity() - avgOccupied;
        System.out.printf("день %d: средняя загруженность %.2f%% (занято в среднем %.1f из %d мест, свободно %.1f)%n",
                day, percent, avgOccupied, simulator.getParkingCapacity(), avgFree);
    }

    private void handleCarsByDayAndHour() {
        int day = readIntInRange("введите номер дня (1-30): ", 1, 30);
        int hour = readIntInRange("введите час (0-23): ", 0, 23);
        List<String> cars = analyticsService.getCarsByDayAndHour(day, hour);
        if (cars.isEmpty()) {
            System.out.printf("в день %d с %02d:00 до %02d:59 машин на парковке не было.%n", day, hour, hour);
            return;
        }
        System.out.printf("машины на парковке (день %d, %02d:00-%02d:59, всего %d):%n",
                day, hour, hour, cars.size());
        for (String plate : cars) {
            System.out.println("- " + plate);
        }
    }

    private void handleDaysByCarPlate() {
        List<String> samples = analyticsService.getSamplePlates(5);
        if (!samples.isEmpty()) {
            System.out.println("примеры номеров из базы: " + String.join(", ", samples));
        }
        String plate = readNonEmptyString("введите номер машины: ");
        List<Integer> days = analyticsService.getDaysByCarPlate(plate);
        if (days.isEmpty()) {
            System.out.println("машина с таким номером не найдена или не заезжала на парковку.");
            return;
        }
        System.out.println("дни, в которые машина была на парковке: " + days);
    }

    private void handleConfigureTariffs() {
        System.out.println("текущие правила оплаты:");
        for (TariffRule rule : tariffCalculator.getRules()) {
            System.out.println("- " + rule);
        }
        System.out.println("1. задать свои временные диапазоны");
        System.out.println("2. вернуть стандартный тариф (09:00-21:00 по 10 центов, остальное бесплатно)");
        int action = readIntInRange("выберите действие: ", 1, 2);

        if (action == 2) {
            tariffCalculator.resetToDefaultRules();
            System.out.println("стандартный тариф восстановлен. перезапускаем симуляцию...");
            runNewSimulation();
            return;
        }

        int rangesCount = readIntInRange("сколько диапазонов оплаты создать (1-6): ", 1, 6);
        List<TariffRule> newRules = new ArrayList<>();
        for (int i = 0; i < rangesCount; i++) {
            System.out.printf("диапазон %d:%n", i + 1);
            int startHour = readIntInRange("  час начала (0-23): ", 0, 23);
            int endHour = readIntInRange("  час окончания (0-24): ", 0, 24);
            int cents = readIntInRange("  цена в центах за 5 минут (0-1000): ", 0, 1000);
            newRules.add(new TariffRule(startHour, endHour, cents));
        }

        tariffCalculator.setCustomRules(newRules);
        System.out.println("новые тарифы применены. перезапускаем симуляцию...");
        runNewSimulation();
    }

    private int readIntInRange(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().strip();
            if (input.isEmpty()) {
                System.out.println("ошибка: ввод не может быть пустым.");
                continue;
            }
            try {
                int value = Integer.parseInt(input);
                if (value < min || value > max) {
                    System.out.printf("ошибка: введите число от %d до %d.%n", min, max);
                    continue;
                }
                return value;
            } catch (NumberFormatException e) {
                System.out.println("ошибка: введите целое число.");
            }
        }
    }
    private String readNonEmptyString(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().strip();
            if (!input.isEmpty()) {
                return input;
            }
            System.out.println("ошибка: строка не может быть пустой.");
        }
    }
}
