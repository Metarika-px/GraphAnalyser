package com.example.logistics;

import java.io.IOException;
import java.util.Scanner;

public class ConsoleApp {
    private final Scanner scanner = new Scanner(System.in);
    private Graph graph;
    private GraphResult lastResult;

    public static void main(String[] args) {
        new ConsoleApp().run();
    }

    private void run() {
        boolean running = true;
        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> graph = inputGraphManual();
                    case "2" -> graph = inputGraphFromJson();
                    case "3" -> graph = chooseSampleGraph();
                    case "4" -> printGraphInfo();
                    case "5" -> runExactAlgorithm();
                    case "6" -> runTreeAlgorithm();
                    case "7" -> compareAlgorithms();
                    case "8" -> saveResult();
                    case "9" -> saveGraph();
                    case "?" -> help();
                    case "0" -> running = false;
                    default -> System.out.println("Неизвестный пункт меню");
                }
            } catch (Exception e) {
                System.out.println("Ошибка: " + e.getMessage());
            }
        }
        System.out.println("До встречи!");
    }

    private void printMenu() {
        System.out.println("\n=== Меню ===");
        System.out.println("1. Ввести граф вручную");
        System.out.println("2. Загрузить граф из JSON");
        System.out.println("3. Выбрать готовый пример графа");
        System.out.println("4. Информация о текущем графе");
        System.out.println("5. Найти центр (полный BFS)");
        System.out.println("6. Найти центр для дерева (двойной BFS)");
        System.out.println("7. Сравнить два алгоритма и время (для дерева)");
        System.out.println("8. Сохранить последний результат в JSON");
        System.out.println("9. Сохранить текущий граф в JSON");
        System.out.println("?. Справка по работе");
        System.out.println("0. Выход");
        System.out.print("Выбор: ");
    }

    private Graph inputGraphManual() {
        System.out.print("Введите количество вершин (нумерация 0..n-1): ");
        int vertices = Integer.parseInt(scanner.nextLine().trim());
        Graph g = new Graph(vertices);

        System.out.print("Введите количество рёбер: ");
        int edges = Integer.parseInt(scanner.nextLine().trim());
        for (int i = 0; i < edges; i++) {
            System.out.print("Ребро " + (i + 1) + " (формат: u v): ");
            String[] parts = scanner.nextLine().trim().split("\\s+");
            if (parts.length != 2) {
                System.out.println("Введите два целых числа через пробел.");
                i--;
                continue;
            }
            int u = parseVertex(parts[0], vertices);
            int v = parseVertex(parts[1], vertices);
            if (u == v) {
                throw new IllegalArgumentException("Петли запрещены: " + u + " " + v);
            }
            g.addEdge(u, v);
        }
        GraphValidator.validateGraph(g);
        System.out.println("Граф успешно создан и проверен.");
        lastResult = null;
        return g;
    }

    private Graph inputGraphFromJson() throws IOException {
        System.out.print("Путь к JSON: ");
        String path = scanner.nextLine().trim();
        Graph g = GraphIO.loadGraphFromJson(path);
        System.out.println("Граф загружен и проверен.");
        lastResult = null;
        return g;
    }

    private void help() {
        System.out.println("""
- Как работать в консоли -
1) Введите или загрузите граф.
2) Можно быстро выбрать готовый тестовый граф (пункт 3).
3) Посмотрите характеристики графа (пункт 4).
4) Запустите точный алгоритм (пункт 5).
5) Если граф — дерево, сравните с быстрым двойным BFS (пункты 6 и 7).
6) Сохраните последний результат в JSON (пункт 8).
7) При необходимости сохраните сам граф (пункт 9).
Пояснение: выводимый "радиус (min ecc)" = минимальный эксцентриситет.
""");
        System.out.println("Нажмите Enter для продолжения...");
        scanner.nextLine();
    }

    private Graph chooseSampleGraph() throws IOException {
        System.out.println("Доступные примеры (JSON):");
        System.out.println("1. Линия из 5 вершин (дерево)");
        System.out.println("2. Чётная линия из 6 вершин (дерево)");
        System.out.println("3. Звезда (идеальный центр)");
        System.out.println("4. Полное бинарное дерево");
        System.out.println("5. Граф с циклом (не дерево)");
        System.out.println("6. Несвязный граф");
        System.out.println("7. Один узел");
        System.out.print("Выберите номер примера: ");
        String opt = scanner.nextLine().trim();
        String resource = "/graphs/" + opt + ".json";
        Graph g = GraphIO.loadGraphFromJsonResource(resource);
        System.out.println("Граф " + opt + " загружен и проверен.");
        lastResult = null;
        return g;
    }

    private void runExactAlgorithm() {
        ensureGraphLoaded();
        var res = GraphAlgorithms.findCentersByBfs(graph);
        GraphResult result = new GraphResult();
        result.setExactCenters(res.centers());
        result.setExactRadius(res.radius());
        lastResult = result;
        System.out.println("Центры (полный BFS): " + res.centers() +
                ", радиус (min ecc) = " + res.radius());
    }

    private void runTreeAlgorithm() {
        ensureGraphLoaded();
        if (!GraphValidator.isTree(graph)) {
            throw new IllegalArgumentException("Граф не дерево, двойной BFS не применим.");
        }
        var res = GraphAlgorithms.findCenterInTree(graph);
        if (lastResult == null) {
            lastResult = new GraphResult();
        }
        lastResult.setTreeModeUsed(true);
        lastResult.setTreeCenters(res.centers());
        lastResult.setTreeRadius(res.radius());
        System.out.println("Центр дерева (двойной BFS): " + res.centers() +
                ", радиус (min ecc) = " + res.radius());
    }

    private void compareAlgorithms() {
        ensureGraphLoaded();
        if (!GraphValidator.isTree(graph)) {
            System.out.println("Сравнение доступно только для дерева (двойной BFS работает на деревьях).");
            return;
        }
        long t1 = System.nanoTime();
        var exact = GraphAlgorithms.findCentersByBfs(graph);
        long t2 = System.nanoTime();
        var tree = GraphAlgorithms.findCenterInTree(graph);
        long t3 = System.nanoTime();

        System.out.println("Exact (полный BFS): центры=" + exact.centers() +
                ", радиус=" + exact.radius() + ", время=" + (t2 - t1) / 1_000_000.0 + " ms");
        System.out.println("Tree (двойной BFS): центры=" + tree.centers() +
                ", радиус=" + tree.radius() + ", время=" + (t3 - t2) / 1_000_000.0 + " ms");
        boolean sameCenters = exact.centers().equals(tree.centers());
        boolean sameRadius = exact.radius() == tree.radius();
        System.out.println("Совпадение центров: " + sameCenters + ", совпадение радиуса: " + sameRadius);
    }

    private void saveResult() throws IOException {
        if (lastResult == null) {
            System.out.println("Сначала выполните алгоритм, чтобы был результат.");
            return;
        }
        System.out.print("Куда сохранить JSON с результатом: ");
        String path = scanner.nextLine().trim();
        GraphIO.saveResultToJson(lastResult, path);
        System.out.println("Результат сохранён в " + path);
    }

    private void saveGraph() throws IOException {
        ensureGraphLoaded();
        System.out.print("Куда сохранить граф (JSON): ");
        String path = scanner.nextLine().trim();
        GraphIO.saveGraphToJson(graph, path);
        System.out.println("Граф сохранён в " + path);
    }

    private void printGraphInfo() {
        ensureGraphLoaded();
        int v = graph.getVertices();
        int e = graph.edgeCount();
        boolean connected = GraphValidator.isConnected(graph);
        boolean tree = GraphValidator.isTree(graph);
        int minDeg = graph.minDegree();
        int maxDeg = graph.maxDegree();
        double density = graph.density();
        System.out.printf("V=%d, E=%d, connected=%b, isTree=%b, minDeg=%d, maxDeg=%d, density=%.3f%n",
                v, e, connected, tree, minDeg, maxDeg, density);
    }

    private int parseVertex(String token, int vertices) {
        try {
            int v = Integer.parseInt(token);
            if (v < 0 || v >= vertices) {
                throw new IllegalArgumentException("Вершина должна быть в диапазоне 0.." + (vertices - 1));
            }
            return v;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Введите целое число вершины, получено: " + token);
        }
    }

    private void ensureGraphLoaded() {
        if (graph == null) {
            throw new IllegalStateException("Сначала введите или загрузите граф.");
        }
    }
}
