import java.awt.*;
import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.event.*;
import javax.swing.text.DefaultHighlighter;

public class TypingApp extends JFrame {
    static final Color BLUE = new Color(37, 99, 235), GREEN = new Color(22, 163, 74), PINK = new Color(219, 39, 119);
    static final Font BIG = new Font("Segoe UI", Font.BOLD, 28), NORMAL = new Font("Segoe UI", Font.PLAIN, 18);
    static final Path FILE = Path.of("typing_data.txt");
    static final String[] SENTENCES = {
        "The sun rises in the east and sets in the west.", "Practice every day to become a better programmer.",
        "A good book can take you to a new world.", "She sells fresh mangoes near the railway station.",
        "Java is a popular language used to build many apps.", "The monsoon brings cool winds and heavy rain.",
        "Small steps taken daily lead to big results.", "My friend plays cricket every Sunday morning.",
        "Please save your work before you close the laptop.", "The library is quiet and perfect for study.",
        "Clean code is easy to read and simple to fix.", "We watched the stars shine brightly last night.",
        "A healthy breakfast gives you energy for the day.", "The train arrived ten minutes before time.",
        "Learning from mistakes makes you stronger.", "Computers follow instructions exactly as written.",
        "The garden was full of red and yellow flowers.", "Good teamwork can solve very hard problems.",
        "He drank a cup of hot tea while reading the news.", "Always test your program with different inputs.",
        "The children ran happily across the green field.", "Honesty and patience are valuable habits.",
        "An algorithm is a step by step way to solve a problem.", "Turn off the lights when you leave the room."};

    final CardLayout cards = new CardLayout();
    final JPanel root = new JPanel(cards);
    final List<String> data = new ArrayList<>(), pool = new ArrayList<>(List.of(SENTENCES));
    final JComboBox<String> users = new JComboBox<>(), gender = new JComboBox<>(new String[]{"Male", "Female", "Other", "Prefer not to say"});
    final JComboBox<Integer> minutes = new JComboBox<>(new Integer[]{1, 2, 4, 5, 10});
    final JTextField name = new JTextField(15);
    final JSpinner age = new JSpinner(new SpinnerNumberModel(18, 5, 100, 1));
    final JLabel welcome = label("", BIG), status = label("", BIG);
    final JTextArea history = area(8), target = area(5), input = area(5);
    final javax.swing.Timer timer = new javax.swing.Timer(200, e -> tick());
    String user;
    long start;
    int next, correct, wrong, wpm, accuracy;

    TypingApp() {
        super("Typing Speed Detector");
        load();
        root.add(screen(label("Typing Speed Detector", BIG), label("Select your profile", NORMAL), users,
                button("Open Profile", GREEN, () -> open((String) users.getSelectedItem())),
                label("Or create a new one: Name, Gender, Age", NORMAL), name, gender, age,
                button("Create Profile", PINK, this::create)), "login");
        history.setEditable(false);
        root.add(screen(welcome, label("Choose time (minutes)", NORMAL), minutes,
                button("Start Test", GREEN, this::prepare), new JScrollPane(history),
                button("Switch User", PINK, () -> cards.show(root, "login"))), "home");
        target.setEditable(false);
        target.setBackground(new Color(254, 249, 195));
        input.setTransferHandler(null); // blocks copy-paste cheating
        input.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { typed(); }
            public void removeUpdate(DocumentEvent e) { typed(); }
            public void changedUpdate(DocumentEvent e) { }
        });
        root.add(screen(status, new JScrollPane(target), label("Type below. Timer starts with your first letter.", NORMAL),
                new JScrollPane(input), button("Cancel", PINK, () -> { timer.stop(); home(); })), "test");
        add(root);
        setSize(850, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
    }

    void load() {
        try
        {
            if (Files.exists(FILE))
            {
                data.addAll(Files.readAllLines(FILE));
            }
        }
        catch (IOException e)
        {
            JOptionPane.showMessageDialog(this, "Could not read saved data.");
        }
        data.stream().filter(s -> s.startsWith("U|")).forEach(s -> users.addItem(s.split("\\|")[1]));
    }

    void save(String line) {
        data.add(line);
        try
        {
            Files.write(FILE, data);
        }
        catch (IOException e)
        {
            JOptionPane.showMessageDialog(this, "Could not save data.");
        }
    }

    void create() {
        String n = name.getText().trim().replace("|", "");
        if (n.isEmpty() || data.stream().anyMatch(s -> s.toLowerCase().startsWith("u|" + n.toLowerCase() + "|")))
        {
            JOptionPane.showMessageDialog(this, "Enter a new, unused name.");
            return;
        }
        save("U|" + n + "|" + gender.getSelectedItem() + "|" + age.getValue());
        users.addItem(n);
        users.setSelectedItem(n);
        name.setText("");
        open(n);
    }

    void open(String n) {
        if (n != null)
        {
            user = n;
            home();
        }
    }

    // Shows profile, average speed of each day and whether it is improving
    void home() {
        String[] p = data.stream().filter(s -> s.startsWith("U|" + user + "|")).findFirst().orElseThrow().split("\\|");
        welcome.setText("Hi " + user + "! (" + p[2] + ", " + p[3] + ")");
        Map<String, List<Integer>> days = new TreeMap<>();
        data.stream().filter(s -> s.startsWith("R|" + user + "|")).map(s -> s.split("\\|"))
                .forEach(r -> days.computeIfAbsent(r[2], k -> new ArrayList<>()).add(Integer.parseInt(r[4])));
        StringBuilder text = new StringBuilder("Date : Average WPM (tests)\n");
        List<Double> avg = new ArrayList<>();
        days.forEach((date, list) -> {
            avg.add(list.stream().mapToInt(i -> i).average().orElse(0));
            text.append(String.format("%s : %.1f (%d)%n", date, avg.get(avg.size() - 1), list.size()));
        });
        if (avg.size() < 2)
        {
            text.append("\nPractice on 2 different days to see your progress.");
        }
        else
        {
            double change = avg.get(avg.size() - 1) - avg.get(0);
            text.append(String.format("%nImproving over %d practice days? %s (%+.1f WPM)", avg.size(), change > 0 ? "YES" : "NO", change));
        }
        history.setText(text.toString());
        cards.show(root, "home");
    }

    void prepare() {
        timer.stop();
        start = 0;
        next = 0;
        target.setText("");
        addSentences();
        input.setText("");
        input.setEditable(true);
        status.setText("Time: " + minutes.getSelectedItem() + " min");
        cards.show(root, "test");
        input.requestFocusInWindow();
    }

    void addSentences() {
        for (int i = 0; i < 4; i++, next++)
        {
            if (next % pool.size() == 0)
            {
                Collections.shuffle(pool);
            }
            target.append(pool.get(next % pool.size()) + " ");
        }
    }

    void typed() {
        if (input.getText().isEmpty() && start == 0)
        {
            return;
        }
        if (start == 0)
        {
            start = System.nanoTime();
            timer.start();
        }
        if (input.getText().length() > target.getText().length() - 150)
        {
            addSentences();
        }
        target.setCaretPosition(Math.min(input.getText().length() + 80, target.getText().length()));
    }

    // Compares word by word and colors the words green (correct) or red (wrong)
    void evaluate(double seconds) {
        String text = input.getText();
        String[] typed = text.trim().split("\\s+"), words = target.getText().split(" ");
        int position = 0, chars = 0;
        correct = 0;
        wrong = 0;
        target.getHighlighter().removeAllHighlights();
        for (int i = 0; i < typed.length && i < words.length && !typed[i].isEmpty(); i++)
        {
            boolean unfinished = i == typed.length - 1 && !text.endsWith(" ") && words[i].startsWith(typed[i]) && !words[i].equals(typed[i]);
            if (!unfinished)
            {
                boolean ok = typed[i].equals(words[i]);
                correct += ok ? 1 : 0;
                wrong += ok ? 0 : 1;
                chars += ok ? words[i].length() + 1 : 0;
                try
                {
                    target.getHighlighter().addHighlight(position, position + words[i].length(),
                            new DefaultHighlighter.DefaultHighlightPainter(ok ? new Color(134, 239, 172) : new Color(252, 165, 165)));
                }
                catch (javax.swing.text.BadLocationException e)
                {
                    throw new IllegalStateException(e);
                }
            }
            position += words[i].length() + 1;
        }
        wpm = (int) Math.round((chars / 5.0) / (seconds / 60));
        accuracy = correct + wrong == 0 ? 0 : (int) Math.round(correct * 100.0 / (correct + wrong));
    }

    void tick() {
        int total = (int) minutes.getSelectedItem() * 60;
        double passed = Math.min((System.nanoTime() - start) / 1e9, total);
        int left = (int) Math.ceil(total - passed);
        evaluate(Math.max(passed, 1));
        status.setText(String.format("Time %02d:%02d    WPM: %d    Accuracy: %d%%", left / 60, left % 60, wpm, accuracy));
        if (passed >= total)
        {
            timer.stop();
            input.setEditable(false);
            save(String.join("|", "R", user, LocalDate.now().toString(), "" + total / 60, "" + wpm, "" + accuracy, "" + correct, "" + wrong));
            JOptionPane.showMessageDialog(this, "Speed: " + wpm + " WPM\nAccuracy: " + accuracy + "%\nCorrect words: " + correct + "\nWrong words: " + wrong, "Your Result", JOptionPane.INFORMATION_MESSAGE);
            home();
        }
    }

    static JLabel label(String text, Font font) {
        JLabel l = new JLabel(text, SwingConstants.CENTER);
        l.setFont(font);
        l.setForeground(Color.WHITE);
        return l;
    }

    static JTextArea area(int rows) {
        JTextArea a = new JTextArea(rows, 50);
        a.setFont(NORMAL);
        a.setLineWrap(true);
        a.setWrapStyleWord(true);
        a.setMargin(new Insets(10, 10, 10, 10));
        return a;
    }

    static JButton button(String text, Color color, Runnable action) {
        JButton b = new JButton(text);
        b.setFont(NORMAL);
        b.setBackground(color);
        b.setForeground(Color.WHITE);
        b.setOpaque(true);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.addActionListener(e -> action.run());
        return b;
    }

    // Stacks components vertically on a gradient background
    static JPanel screen(Component... items) {
        JPanel panel = new JPanel(new GridBagLayout()) {
            protected void paintComponent(Graphics g) {
                ((Graphics2D) g).setPaint(new GradientPaint(0, 0, new Color(79, 70, 229), getWidth(), getHeight(), new Color(236, 72, 153)));
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(7, 20, 7, 20);
        for (Component item : items)
        {
            if (item instanceof JScrollPane)
            {
                item.setMinimumSize(item.getPreferredSize());
            }
            panel.add(item, c);
        }
        return panel;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TypingApp().setVisible(true));
    }
}
