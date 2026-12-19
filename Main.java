import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import javax.imageio.ImageIO;
import java.util.ArrayList;
import java.util.Random;

public class Main {
    public static void main(String[] args) {
        showOopExamples();
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Практическая работа № 3");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            JTabbedPane tabs = new JTabbedPane();
            tabs.addTab("Матч", new ScorePanel());
            tabs.addTab("Фигуры", new ShapesPanel());
            tabs.addTab("Картинка", new PicturePanel(args));
            tabs.addTab("Анимация", new AnimationPanel());
            tabs.addTab("Калькулятор", new CalculatorPanel());
            tabs.addTab("Страны", new CountriesPanel());
            tabs.addTab("Меню и текст", new MenuPanel(frame));
            frame.add(tabs);
            frame.setSize(650, 430);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }

    private static void showOopExamples() {
        Circle first = new Circle(3);
        Circle second = new Circle(5);
        System.out.println("Создано окружностей: " + Circle.getCount());
        System.out.println("Площадь первой окружности: " + first.area());
        System.out.println("Вторая окружность: " + second);

        Student[] students = {
                new Student("Иванов", 4.5), new Student("Петрова", 5.0),
                new Student("Сидоров", 3.8)
        };
        for (Student student : students) System.out.println(student);

        Stopwatch watch = new Stopwatch();
        int sum = 0;
        for (int i = 0; i < 100_000; i++) sum += i;
        watch.stop();
        System.out.println("Время простого цикла: " + watch.elapsedMillis() + " мс (сумма " + sum + ")");
    }
}

class ScorePanel extends JPanel {
    private int milan;
    private int madrid;
    private String scorer = "нет";
    private final JLabel score = new JLabel();
    private final JLabel lastScorer = new JLabel();
    private final JLabel winner = new JLabel();

    ScorePanel() {
        setLayout(new FlowLayout());
        JButton milanButton = new JButton("AC Milan");
        JButton madridButton = new JButton("Real Madrid");
        milanButton.addActionListener(e -> goal(true));
        madridButton.addActionListener(e -> goal(false));
        add(milanButton);
        add(madridButton);
        add(score);
        add(lastScorer);
        add(winner);
        updateLabels();
    }

    private void goal(boolean isMilan) {
        if (isMilan) { milan++; scorer = "AC Milan"; }
        else { madrid++; scorer = "Real Madrid"; }
        updateLabels();
    }

    private void updateLabels() {
        score.setText("Счёт: " + milan + " : " + madrid);
        lastScorer.setText("Последний гол: " + scorer);
        winner.setText("Лидер: " + (milan == madrid ? "ничья" : milan > madrid ? "AC Milan" : "Real Madrid"));
    }
}

abstract class SimpleShape {
    protected final Color color;
    protected final int x;
    protected final int y;
    SimpleShape(Color color, int x, int y) { this.color = color; this.x = x; this.y = y; }
    abstract void draw(Graphics graphics);
}

class CircleShape extends SimpleShape {
    CircleShape(Color color, int x, int y) { super(color, x, y); }
    void draw(Graphics g) { g.setColor(color); g.fillOval(x, y, 55, 55); }
}

class RectangleShape extends SimpleShape {
    RectangleShape(Color color, int x, int y) { super(color, x, y); }
    void draw(Graphics g) { g.setColor(color); g.fillRect(x, y, 65, 45); }
}

class ShapesPanel extends JPanel {
    private final ArrayList<SimpleShape> shapes = new ArrayList<>();
    ShapesPanel() {
        setBackground(Color.WHITE);
        Random random = new Random();
        for (int i = 0; i < 20; i++) {
            Color color = new Color(random.nextInt(256), random.nextInt(256), random.nextInt(256));
            int x = random.nextInt(520);
            int y = random.nextInt(300);
            shapes.add(random.nextBoolean() ? new CircleShape(color, x, y) : new RectangleShape(color, x, y));
        }
    }
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        for (SimpleShape shape : shapes) shape.draw(g);
    }
}

class PicturePanel extends JPanel {
    private BufferedImage picture;
    private final String message;
    PicturePanel(String[] args) {
        BufferedImage loaded = null;
        String result = "Передайте путь к картинке в параметрах запуска программы.";
        if (args.length > 0) {
            try {
                loaded = ImageIO.read(new File(args[0]));
                result = loaded == null ? "Не удалось прочитать файл как изображение." : "";
            } catch (Exception exception) {
                result = "Картинка не найдена: " + args[0];
            }
        }
        picture = loaded;
        message = result;
    }
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (picture == null) { g.drawString(message, 20, 35); return; }
        int width = Math.min(picture.getWidth(), getWidth() - 30);
        int height = Math.min(picture.getHeight(), getHeight() - 30);
        g.drawImage(picture, 15, 15, width, height, this);
    }
}

class AnimationPanel extends JPanel {
    private int x = 20;
    private int y = 40;
    private int dx = 3;
    private int dy = 2;
    AnimationPanel() {
        setBackground(Color.WHITE);
        Timer timer = new Timer(25, (ActionEvent event) -> {
            x += dx;
            y += dy;
            if (x < 0 || x + 40 > getWidth()) dx = -dx;
            if (y < 0 || y + 40 > getHeight()) dy = -dy;
            repaint();
        });
        timer.start();
    }
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.setColor(new Color(40, 120, 220));
        g.fillOval(x, y, 40, 40);
    }
}

class Circle {
    private static int count;
    private final double radius;
    Circle(double radius) { this.radius = radius; count++; }
    double area() { return Math.PI * radius * radius; }
    static int getCount() { return count; }
    public String toString() { return "радиус " + radius + ", площадь " + area(); }
}

class Student {
    private final String name;
    private final double grade;
    Student(String name, double grade) { this.name = name; this.grade = grade; }
    public String toString() { return name + ": средний балл " + grade; }
}

class Stopwatch {
    private final long startTime = System.currentTimeMillis();
    private long endTime;
    void stop() { endTime = System.currentTimeMillis(); }
    long elapsedMillis() { return (endTime == 0 ? System.currentTimeMillis() : endTime) - startTime; }
}

class CalculatorPanel extends JPanel {
    private final JTextField first = new JTextField("0", 8);
    private final JTextField second = new JTextField("0", 8);
    private final JLabel result = new JLabel("Результат: ");

    CalculatorPanel() {
        setLayout(new BorderLayout(8, 8));
        JPanel numbers = new JPanel();
        numbers.add(new JLabel("Первое число:"));
        numbers.add(first);
        numbers.add(new JLabel("Второе число:"));
        numbers.add(second);
        add(numbers, BorderLayout.NORTH);

        JPanel buttons = new JPanel();
        for (String operation : new String[]{"+", "-", "*", "/"}) {
            JButton button = new JButton(operation);
            button.addActionListener(event -> calculate(operation));
            buttons.add(button);
        }
        add(buttons, BorderLayout.CENTER);
        add(result, BorderLayout.SOUTH);
    }

    private void calculate(String operation) {
        try {
            double a = Double.parseDouble(first.getText());
            double b = Double.parseDouble(second.getText());
            double answer;
            if (operation.equals("+")) answer = a + b;
            else if (operation.equals("-")) answer = a - b;
            else if (operation.equals("*")) answer = a * b;
            else {
                if (b == 0) { result.setText("На ноль делить нельзя"); return; }
                answer = a / b;
            }
            result.setText("Результат: " + answer);
        } catch (NumberFormatException exception) {
            result.setText("Введите два числа");
        }
    }
}

class CountriesPanel extends JPanel {
    private final JComboBox<String> countries = new JComboBox<>(new String[]{"Италия", "Испания", "Франция"});
    private final JLabel information = new JLabel();

    CountriesPanel() {
        setLayout(new FlowLayout());
        add(new JLabel("Выберите страну:"));
        add(countries);
        add(information);
        countries.addActionListener(event -> showCountry());
        showCountry();
    }

    private void showCountry() {
        String country = (String) countries.getSelectedItem();
        if ("Италия".equals(country)) information.setText("Италия — столица Рим.");
        else if ("Испания".equals(country)) information.setText("Испания — столица Мадрид.");
        else information.setText("Франция — столица Париж.");
    }
}

class MenuPanel extends JPanel {
    private final JTextArea text = new JTextArea(12, 35);
    private final JTextField input = new JTextField(22);

    MenuPanel(JFrame frame) {
        setLayout(new BorderLayout(6, 6));
        JMenuBar bar = new JMenuBar();
        JMenu file = new JMenu("Файл");
        JMenuItem save = new JMenuItem("Сохранить");
        save.addActionListener(event -> {
            try (FileWriter writer = new FileWriter("menu.txt")) {
                writer.write(text.getText());
                JOptionPane.showMessageDialog(this, "Текст сохранён в menu.txt");
            } catch (IOException exception) {
                JOptionPane.showMessageDialog(this, "Не получилось сохранить файл");
            }
        });
        JMenuItem exit = new JMenuItem("Выйти");
        exit.addActionListener(event -> frame.dispose());
        file.add(save);
        file.add(exit);

        JMenu edit = new JMenu("Правка");
        JMenuItem copy = new JMenuItem("Копировать");
        copy.addActionListener(event -> text.copy());
        JMenuItem cut = new JMenuItem("Вырезать");
        cut.addActionListener(event -> text.cut());
        JMenuItem paste = new JMenuItem("Вставить");
        paste.addActionListener(event -> text.paste());
        edit.add(copy);
        edit.add(cut);
        edit.add(paste);
        JMenu help = new JMenu("Справка");
        JMenuItem about = new JMenuItem("О программе");
        about.addActionListener(event -> JOptionPane.showMessageDialog(this, "Учебное меню Java Swing"));
        help.add(about);
        bar.add(file);
        bar.add(edit);
        bar.add(help);
        add(bar, BorderLayout.NORTH);
        add(new JScrollPane(text), BorderLayout.CENTER);

        JPanel controls = new JPanel();
        JButton addText = new JButton("Добавить текст");
        addText.addActionListener(event -> { text.append(input.getText() + System.lineSeparator()); input.setText(""); });
        JButton clear = new JButton("Очистить");
        clear.addActionListener(event -> text.setText(""));
        controls.add(input);
        controls.add(addText);
        controls.add(clear);
        add(controls, BorderLayout.SOUTH);
    }
}
