
import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Random;

// ==========================================
// 1. SATELLITE CLASS
// ==========================================

class Satellite {

    String name;
    double battery, fuel, temperature, signal, altitude;

    Satellite(String name, double battery, double fuel,
              double temperature, double signal, double altitude) {

        this.name = name;
        this.battery = battery;
        this.fuel = fuel;
        this.temperature = temperature;
        this.signal = signal;
        this.altitude = altitude;
    }

    String checkHealth() {

        if (battery < 20 || fuel < 10 ||
            temperature > 70 || signal < 30) {
            return "CRITICAL";
        }

        if (battery < 40 || fuel < 20 ||
            temperature > 55 || signal < 60) {
            return "WARNING";
        }

        return "NORMAL";
    }
}


// ==========================================
// 2. MAIN APPLICATION
// ==========================================

public class SatelliteWatchGUI extends JFrame {

    Satellite[] satellites = {
        new Satellite("INSAT-01", 85, 72, 28, 95, 36000),
        new Satellite("GSAT-02", 18, 45, 85, 25, 35786),
        new Satellite("NAVIC-03", 55, 15, 60, 75, 20000)
    };

    Color backgroundColor = new Color(5, 14, 32);
    Color cardColor = new Color(13, 27, 50);
    Color cyan = new Color(0, 220, 255);
    Color green = new Color(0, 220, 155);
    Color orange = new Color(255, 175, 40);
    Color red = new Color(255, 65, 75);

    JComboBox<String> satelliteBox;

    JTextField batteryField;
    JTextField fuelField;
    JTextField temperatureField;
    JTextField signalField;
    JTextField altitudeField;

    JLabel healthLabel;
    JLabel alertLabel;
    JLabel selectedLabel;

    JPanel statusPanel;

    JTextArea eventLog;

    MetricCard batteryCard;
    MetricCard fuelCard;
    MetricCard temperatureCard;
    MetricCard signalCard;
    MetricCard altitudeCard;

    OrbitPanel orbitPanel;

    JButton animationButton;

    Timer emergencyTimer;

    boolean emergencyFlash = false;
    boolean animationRunning = true;


    // ==========================================
    // 3. CONSTRUCTOR
    // ==========================================

    public SatelliteWatchGUI() {

        setTitle("SATELLITE WATCH | MISSION CONTROL V4");

        setSize(1280, 850);
        setMinimumSize(new Dimension(1050, 750));

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        SpaceBackground background = new SpaceBackground();

        background.setLayout(new BorderLayout(12, 12));

        background.setBorder(
            BorderFactory.createEmptyBorder(15, 18, 12, 18)
        );

        setContentPane(background);

        createHeader(background);
        createMainDashboard(background);
        createBottomDashboard(background);

        loadSatellite(0);

        satelliteBox.addActionListener(e -> {

            int index = satelliteBox.getSelectedIndex();

            loadSatellite(index);

            addEvent(
                satellites[index].name + " selected"
            );
        });

        setVisible(true);
    }


    // ==========================================
    // 4. HEADER
    // ==========================================

    private void createHeader(JPanel background) {

        JPanel header = new JPanel(new BorderLayout());

        header.setOpaque(false);

        JPanel left = new JPanel();

        left.setLayout(
            new BoxLayout(left, BoxLayout.Y_AXIS)
        );

        left.setOpaque(false);

        JLabel title = new JLabel("SATELLITE WATCH");

        title.setFont(
            new Font("Arial", Font.BOLD, 32)
        );

        title.setForeground(cyan);

        JLabel subtitle = new JLabel(
            "SPACE MISSION CONTROL / ORBITAL MONITORING SYSTEM"
        );

        subtitle.setFont(
            new Font("Arial", Font.PLAIN, 12)
        );

        subtitle.setForeground(
            new Color(155, 195, 230)
        );

        left.add(title);
        left.add(Box.createVerticalStrut(5));
        left.add(subtitle);

        JPanel right = new JPanel();

        right.setLayout(
            new BoxLayout(right, BoxLayout.Y_AXIS)
        );

        right.setOpaque(false);

        JLabel online = new JLabel("● SYSTEM ONLINE");

        online.setFont(
            new Font("Arial", Font.BOLD, 14)
        );

        online.setForeground(green);

        JLabel mode = new JLabel("JAVA SIMULATION");

        mode.setFont(
            new Font("Arial", Font.PLAIN, 11)
        );

        mode.setForeground(Color.LIGHT_GRAY);

        right.add(online);
        right.add(Box.createVerticalStrut(5));
        right.add(mode);

        header.add(left, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);

        background.add(header, BorderLayout.NORTH);
    }


    // ==========================================
    // 5. MAIN DASHBOARD
    // ==========================================

    private void createMainDashboard(JPanel background) {

        JPanel main = new JPanel(new GridLayout(1, 2, 15, 0));

        main.setOpaque(false);

        // Left side: orbital animation

        orbitPanel = new OrbitPanel();

        main.add(orbitPanel);

        // Right side: telemetry cards

        JPanel right = new JPanel(new BorderLayout(8, 8));

        right.setOpaque(false);

        JLabel heading = new JLabel("SATELLITE TELEMETRY");

        heading.setFont(
            new Font("Arial", Font.BOLD, 17)
        );

        heading.setForeground(cyan);

        right.add(heading, BorderLayout.NORTH);

        JPanel cards = new JPanel(new GridLayout(2, 3, 9, 9));

        cards.setOpaque(false);

        batteryCard = new MetricCard("BATTERY LEVEL", "%", true);
        fuelCard = new MetricCard("FUEL CAPACITY", "%", true);
        temperatureCard = new MetricCard("TEMPERATURE", " °C", false);
        signalCard = new MetricCard("SIGNAL STRENGTH", "%", true);
        altitudeCard = new MetricCard("ORBITAL ALTITUDE", " km", false);

        cards.add(batteryCard);
        cards.add(fuelCard);
        cards.add(temperatureCard);
        cards.add(signalCard);
        cards.add(altitudeCard);

        JPanel empty = new JPanel();
        empty.setOpaque(false);

        cards.add(empty);

        right.add(cards, BorderLayout.CENTER);

        // Active satellite information

        JPanel identity = new JPanel(new GridLayout(2, 1, 4, 4));

        identity.setBackground(cardColor);

        identity.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                    new Color(0, 125, 185)
                ),
                BorderFactory.createEmptyBorder(9, 12, 9, 12)
            )
        );

        selectedLabel = new JLabel(
            "ACTIVE SATELLITE: INSAT-01"
        );

        selectedLabel.setForeground(Color.WHITE);

        selectedLabel.setFont(
            new Font("Arial", Font.BOLD, 13)
        );

        JLabel source = new JLabel(
            "TELEMETRY SOURCE: SIMULATED DATA"
        );

        source.setForeground(
            new Color(145, 190, 225)
        );

        source.setFont(
            new Font("Arial", Font.PLAIN, 10)
        );

        identity.add(selectedLabel);
        identity.add(source);

        right.add(identity, BorderLayout.SOUTH);

        main.add(right);

        background.add(main, BorderLayout.CENTER);
    }


    // ==========================================
    // 6. BOTTOM DASHBOARD
    // ==========================================

    private void createBottomDashboard(JPanel background) {

        JPanel bottom = new JPanel();

        bottom.setLayout(
            new BoxLayout(bottom, BoxLayout.Y_AXIS)
        );

        bottom.setOpaque(false);

        // Health status

        statusPanel = new JPanel(new BorderLayout());

        statusPanel.setBackground(cardColor);

        statusPanel.setBorder(
            BorderFactory.createEmptyBorder(10, 14, 10, 14)
        );

        healthLabel = new JLabel("HEALTH: NORMAL");

        healthLabel.setFont(
            new Font("Arial", Font.BOLD, 16)
        );

        healthLabel.setForeground(green);

        alertLabel = new JLabel("ALL SYSTEMS NORMAL");

        alertLabel.setForeground(Color.WHITE);

        alertLabel.setFont(
            new Font("Arial", Font.BOLD, 11)
        );

        statusPanel.add(healthLabel, BorderLayout.WEST);
        statusPanel.add(alertLabel, BorderLayout.EAST);

        bottom.add(statusPanel);
        bottom.add(Box.createVerticalStrut(9));

        // Input fields

        JPanel inputs = new JPanel(new GridLayout(1, 5, 10, 5));

        inputs.setOpaque(false);

        batteryField = createInput(inputs, "BATTERY (%)");
        fuelField = createInput(inputs, "FUEL (%)");
        temperatureField = createInput(inputs, "TEMP (°C)");
        signalField = createInput(inputs, "SIGNAL (%)");
        altitudeField = createInput(inputs, "ALTITUDE (KM)");

        bottom.add(inputs);
        bottom.add(Box.createVerticalStrut(9));

        // Buttons

        JPanel controls = new JPanel(
            new FlowLayout(FlowLayout.CENTER, 10, 3)
        );

        controls.setOpaque(false);

        JLabel selectLabel = new JLabel("SATELLITE:");

        selectLabel.setForeground(Color.WHITE);

        selectLabel.setFont(
            new Font("Arial", Font.BOLD, 11)
        );

        satelliteBox = new JComboBox<>(
            new String[]{
                "INSAT-01",
                "GSAT-02",
                "NAVIC-03"
            }
        );

        satelliteBox.setPreferredSize(
            new Dimension(125, 33)
        );

        JButton updateButton = createButton("UPDATE DATA");

        JButton resetButton = createButton("RESET DATA");

        animationButton = createButton("PAUSE ORBIT");

        updateButton.addActionListener(
            e -> updateSatellite()
        );

        resetButton.addActionListener(
            e -> resetSatellite()
        );

        animationButton.addActionListener(
            e -> toggleAnimation()
        );

        controls.add(selectLabel);
        controls.add(satelliteBox);
        controls.add(updateButton);
        controls.add(resetButton);
        controls.add(animationButton);

        bottom.add(controls);
        bottom.add(Box.createVerticalStrut(6));

        // Mission event log

        JPanel logPanel = new JPanel(new BorderLayout(5, 5));

        logPanel.setOpaque(false);

        JLabel logTitle = new JLabel("MISSION EVENT LOG");

        logTitle.setForeground(cyan);

        logTitle.setFont(
            new Font("Arial", Font.BOLD, 12)
        );

        eventLog = new JTextArea(3, 40);

        eventLog.setEditable(false);
        eventLog.setLineWrap(true);
        eventLog.setWrapStyleWord(true);

        eventLog.setBackground(
            new Color(4, 12, 27)
        );

        eventLog.setForeground(
            new Color(160, 220, 245)
        );

        eventLog.setFont(
            new Font("Consolas", Font.PLAIN, 11)
        );

        JScrollPane scroll = new JScrollPane(eventLog);

        scroll.setPreferredSize(
            new Dimension(500, 75)
        );

        scroll.setBorder(
            BorderFactory.createLineBorder(
                new Color(0, 130, 185)
            )
        );

        logPanel.add(logTitle, BorderLayout.NORTH);
        logPanel.add(scroll, BorderLayout.CENTER);

        bottom.add(logPanel);

        background.add(bottom, BorderLayout.SOUTH);
    }


    // ==========================================
    // 7. INPUT FIELD DESIGN
    // ==========================================

    private JTextField createInput(
        JPanel parent, String title
    ) {

        JPanel panel = new JPanel(new BorderLayout(3, 4));

        panel.setOpaque(false);

        JLabel label = new JLabel(title);

        label.setForeground(
            new Color(165, 205, 235)
        );

        label.setFont(
            new Font("Arial", Font.BOLD, 10)
        );

        JTextField field = new JTextField();

        field.setFont(
            new Font("Arial", Font.BOLD, 12)
        );

        field.setBackground(
            new Color(225, 238, 250)
        );

        field.setForeground(Color.BLACK);

        field.setPreferredSize(
            new Dimension(100, 26)
        );

        panel.add(label, BorderLayout.NORTH);
        panel.add(field, BorderLayout.CENTER);

        parent.add(panel);

        return field;
    }


    // ==========================================
    // 8. BUTTON DESIGN
    // ==========================================

    private JButton createButton(String name) {

        JButton button = new JButton(name);

        button.setBackground(
            new Color(0, 115, 175)
        );

        button.setForeground(Color.WHITE);

        button.setFont(
            new Font("Arial", Font.BOLD, 10)
        );

        button.setFocusPainted(false);

        button.setPreferredSize(
            new Dimension(130, 34)
        );

        return button;
    }


    // ==========================================
    // 9. LOAD SATELLITE
    // ==========================================

    private void loadSatellite(int index) {

        Satellite s = satellites[index];

        batteryField.setText(
            String.valueOf(s.battery)
        );

        fuelField.setText(
            String.valueOf(s.fuel)
        );

        temperatureField.setText(
            String.valueOf(s.temperature)
        );

        signalField.setText(
            String.valueOf(s.signal)
        );

        altitudeField.setText(
            String.valueOf(s.altitude)
        );

        selectedLabel.setText(
            "ACTIVE SATELLITE: " + s.name
        );

        orbitPanel.setSatelliteName(s.name);

        updateDashboard(s);
    }


    // ==========================================
    // 10. UPDATE TELEMETRY DISPLAY
    // ==========================================

    private void updateDashboard(Satellite s) {

        batteryCard.setMetric(s.battery);
        fuelCard.setMetric(s.fuel);
        temperatureCard.setMetric(s.temperature);
        signalCard.setMetric(s.signal);
        altitudeCard.setMetric(s.altitude);

        String health = s.checkHealth();

        healthLabel.setText(
            "HEALTH: " + health
        );

        if (health.equals("NORMAL")) {

            healthLabel.setForeground(green);

            alertLabel.setText(
                "ALL SYSTEMS NORMAL"
            );

        } else if (health.equals("WARNING")) {

            healthLabel.setForeground(orange);

            alertLabel.setText(
                "WARNING: CHECK SATELLITE READINGS"
            );

        } else {

            healthLabel.setForeground(red);

            alertLabel.setText(
                "EMERGENCY: IMMEDIATE ATTENTION REQUIRED"
            );
        }

        setEmergencyMode(
            health.equals("CRITICAL")
        );

        orbitPanel.repaint();
    }


    // ==========================================
    // 11. EMERGENCY ANIMATION
    // ==========================================

    private void setEmergencyMode(boolean active) {

        orbitPanel.setEmergency(active);

        if (active) {

            if (emergencyTimer == null) {

                emergencyTimer = new Timer(450, e -> {

                    emergencyFlash = !emergencyFlash;

                    if (emergencyFlash) {

                        statusPanel.setBackground(
                            new Color(100, 15, 25)
                        );

                    } else {

                        statusPanel.setBackground(
                            new Color(35, 12, 25)
                        );
                    }

                    statusPanel.repaint();
                    orbitPanel.repaint();
                });
            }

            if (!emergencyTimer.isRunning()) {
                emergencyTimer.start();
            }

        } else {

            if (emergencyTimer != null) {
                emergencyTimer.stop();
            }

            emergencyFlash = false;

            statusPanel.setBackground(cardColor);
        }
    }


    // ==========================================
    // 12. EVENT LOG
    // ==========================================

    private void addEvent(String message) {

        String time = new SimpleDateFormat(
            "HH:mm:ss"
        ).format(new Date());

        eventLog.append(
            "[" + time + "] " + message + "\n"
        );

        eventLog.setCaretPosition(
            eventLog.getDocument().getLength()
        );
    }


    // ==========================================
    // 13. UPDATE SATELLITE DATA
    // ==========================================

    private void updateSatellite() {

        try {

            int index = satelliteBox.getSelectedIndex();

            double battery = Double.parseDouble(
                batteryField.getText()
            );

            double fuel = Double.parseDouble(
                fuelField.getText()
            );

            double temperature = Double.parseDouble(
                temperatureField.getText()
            );

            double signal = Double.parseDouble(
                signalField.getText()
            );

            double altitude = Double.parseDouble(
                altitudeField.getText()
            );

            // Validate entered values

            if (!Double.isFinite(battery) ||
                !Double.isFinite(fuel) ||
                !Double.isFinite(temperature) ||
                !Double.isFinite(signal) ||
                !Double.isFinite(altitude) ||
                battery < 0 || battery > 100 ||
                fuel < 0 || fuel > 100 ||
                signal < 0 || signal > 100 ||
                temperature < -100 || temperature > 150 ||
                altitude <= 0) {

                addEvent("Invalid telemetry data rejected");

                JOptionPane.showMessageDialog(
                    this,
                    "Battery, Fuel and Signal: 0-100\n" +
                    "Temperature: -100 to 150\n" +
                    "Altitude: Greater than 0",
                    "INVALID DATA",
                    JOptionPane.WARNING_MESSAGE
                );

                return;
            }

            // Store new readings

            Satellite s = satellites[index];

            s.battery = battery;
            s.fuel = fuel;
            s.temperature = temperature;
            s.signal = signal;
            s.altitude = altitude;

            updateDashboard(s);

            String health = s.checkHealth();

            addEvent(
                s.name + " telemetry updated. Health: " + health
            );

            if (health.equals("CRITICAL")) {

                addEvent(
                    "EMERGENCY: " + s.name +
                    " requires immediate attention"
                );

                JOptionPane.showMessageDialog(
                    this,
                    "EMERGENCY ALERT!\n\n" +
                    s.name + " is in CRITICAL condition!\n" +
                    "Immediate attention required.",
                    "SATELLITE EMERGENCY",
                    JOptionPane.ERROR_MESSAGE
                );

            } else {

                JOptionPane.showMessageDialog(
                    this,
                    "Satellite data updated!\nHealth: " + health,
                    "UPDATE SUCCESSFUL",
                    JOptionPane.INFORMATION_MESSAGE
                );
            }

        } catch (NumberFormatException ex) {

            addEvent("Invalid input: numbers required");

            JOptionPane.showMessageDialog(
                this,
                "Please enter valid numbers in all fields!",
                "INPUT ERROR",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }


    // ==========================================
    // 14. RESET SATELLITE
    // ==========================================

    private void resetSatellite() {

        int index = satelliteBox.getSelectedIndex();

        if (index == 0) {

            satellites[index] =
                new Satellite("INSAT-01", 85, 72, 28, 95, 36000);

        } else if (index == 1) {

            satellites[index] =
                new Satellite("GSAT-02", 18, 45, 85, 25, 35786);

        } else {

            satellites[index] =
                new Satellite("NAVIC-03", 55, 15, 60, 75, 20000);
        }

        loadSatellite(index);

        addEvent(
            satellites[index].name + " data restored to default"
        );

        JOptionPane.showMessageDialog(
            this,
            "Original satellite readings restored!"
        );
    }


    // ==========================================
    // 15. PAUSE AND RESUME ORBIT
    // ==========================================

    private void toggleAnimation() {

        animationRunning = !animationRunning;

        orbitPanel.setAnimationRunning(animationRunning);

        if (animationRunning) {

            animationButton.setText("PAUSE ORBIT");

            addEvent("Orbital animation resumed");

        } else {

            animationButton.setText("RESUME ORBIT");

            addEvent("Orbital animation paused");
        }
    }


    // ==========================================
    // 16. SPACE BACKGROUND
    // ==========================================

    class SpaceBackground extends JPanel {

        int[] starX = new int[150];
        int[] starY = new int[150];

        Random random = new Random();

        SpaceBackground() {

            for (int i = 0; i < starX.length; i++) {

                starX[i] = random.nextInt(1300);
                starY[i] = random.nextInt(900);
            }

            Timer starTimer = new Timer(100, e -> {

                for (int i = 0; i < starY.length; i++) {

                    starY[i]++;

                    if (starY[i] > getHeight()) {

                        starY[i] = 0;

                        starX[i] = random.nextInt(
                            Math.max(1, getWidth())
                        );
                    }
                }

                repaint();
            });

            starTimer.start();
        }


        @Override
        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g;

            GradientPaint gradient = new GradientPaint(
                0, 0, new Color(2, 5, 20),
                getWidth(), getHeight(),
                new Color(10, 27, 55)
            );

            g2.setPaint(gradient);

            g2.fillRect(
                0, 0, getWidth(), getHeight()
            );

            for (int i = 0; i < starX.length; i++) {

                g2.setColor(
                    new Color(190, 220, 255, 180)
                );

                g2.fillOval(
                    starX[i],
                    starY[i],
                    2,
                    2
                );
            }
        }
    }


    // ==========================================
    // 17. ORBITAL ANIMATION
    // ==========================================

    class OrbitPanel extends JPanel {

        double angle = 0;

        String satelliteName = "INSAT-01";

        boolean emergency = false;

        Timer orbitTimer;

        OrbitPanel() {

            setBackground(
                new Color(7, 17, 38)
            );

            setBorder(
                BorderFactory.createLineBorder(
                    new Color(0, 160, 220), 2
                )
            );

            orbitTimer = new Timer(35, e -> {

                angle += 0.025;

                if (angle >= 2 * Math.PI) {
                    angle = 0;
                }

                repaint();
            });

            orbitTimer.start();
        }


        void setSatelliteName(String name) {

            satelliteName = name;

            repaint();
        }


        void setEmergency(boolean active) {

            emergency = active;

            repaint();
        }


        void setAnimationRunning(boolean running) {

            if (running) {
                orbitTimer.start();
            } else {
                orbitTimer.stop();
            }
        }


        @Override
        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g;

            g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
            );

            int cx = getWidth() / 2;
            int cy = getHeight() / 2;

            // Heading

            g2.setFont(
                new Font("Arial", Font.BOLD, 17)
            );

            g2.setColor(cyan);

            g2.drawString(
                "ORBITAL VIEW", 18, 28
            );

            g2.setFont(
                new Font("Arial", Font.PLAIN, 10)
            );

            g2.setColor(Color.LIGHT_GRAY);

            g2.drawString(
                "SATELLITE TRACKING SIMULATION",
                18, 47
            );

            // Orbit rings

            if (emergency && emergencyFlash) {

                g2.setColor(red);

            } else {

                g2.setColor(
                    new Color(0, 150, 220, 180)
                );
            }

            g2.setStroke(
                new BasicStroke(2)
            );

            int orbitWidth = Math.min(
                getWidth() - 70,
                330
            );

            int orbitHeight = Math.min(
                getHeight() - 100,
                390
            );

            orbitWidth = Math.max(180, orbitWidth);
            orbitHeight = Math.max(210, orbitHeight);

            g2.drawOval(
                cx - orbitWidth / 2,
                cy - orbitHeight / 2,
                orbitWidth,
                orbitHeight
            );

            g2.setColor(
                new Color(0, 110, 190, 100)
            );

            g2.drawOval(
                cx - orbitWidth / 2 - 12,
                cy - orbitHeight / 2 - 12,
                orbitWidth + 24,
                orbitHeight + 24
            );

            // Earth glow

            for (int i = 4; i >= 1; i--) {

                g2.setColor(
                    new Color(0, 120, 255, 12)
                );

                int size = 145 + i * 18;

                g2.fillOval(
                    cx - size / 2,
                    cy - size / 2,
                    size,
                    size
                );
            }

            // Earth

            GradientPaint earth = new GradientPaint(
                cx - 60, cy - 60,
                new Color(80, 190, 255),
                cx + 65, cy + 65,
                new Color(0, 25, 100)
            );

            g2.setPaint(earth);

            g2.fillOval(
                cx - 70, cy - 70,
                140, 140
            );

            // Continents

            g2.setColor(
                new Color(55, 175, 115)
            );

            Path2D land = new Path2D.Double();

            land.moveTo(cx - 45, cy - 38);

            land.curveTo(
                cx - 65, cy - 10,
                cx - 30, cy + 5,
                cx - 30, cy + 20
            );

            land.curveTo(
                cx - 10, cy + 35,
                cx + 5, cy + 5,
                cx - 5, cy - 15
            );

            land.curveTo(
                cx - 10, cy - 40,
                cx - 25, cy - 45,
                cx - 45, cy - 38
            );

            land.closePath();

            g2.fill(land);

            g2.fillOval(
                cx + 12, cy - 40, 45, 55
            );

            // Earth outline

            g2.setColor(
                new Color(90, 215, 255)
            );

            g2.drawOval(
                cx - 70, cy - 70,
                140, 140
            );

            // Satellite position

            int sx = cx +
                (int)((orbitWidth / 2) * Math.cos(angle));

            int sy = cy +
                (int)((orbitHeight / 2) * Math.sin(angle));

            // Emergency glow

            if (emergency) {

                g2.setColor(
                    new Color(255, 30, 45, 75)
                );

                g2.fillOval(
                    sx - 32, sy - 32, 64, 64
                );
            }

            // Solar panels

            g2.setColor(cyan);

            g2.fillRect(
                sx - 26, sy - 5, 13, 10
            );

            g2.fillRect(
                sx + 13, sy - 5, 13, 10
            );

            // Satellite body

            if (emergency && emergencyFlash) {

                g2.setColor(Color.RED);

            } else {

                g2.setColor(
                    new Color(235, 240, 250)
                );
            }

            g2.fillRect(
                sx - 12, sy - 10, 24, 20
            );

            // Antenna

            g2.setColor(Color.YELLOW);

            g2.drawLine(
                sx, sy - 10,
                sx, sy - 23
            );

            g2.fillOval(
                sx - 4, sy - 27, 8, 8
            );

            // Satellite label

            g2.setFont(
                new Font("Arial", Font.BOLD, 10)
            );

            g2.setColor(Color.WHITE);

            FontMetrics fm = g2.getFontMetrics();

            int labelWidth = fm.stringWidth(
                satelliteName
            );

            g2.drawString(
                satelliteName,
                sx - labelWidth / 2,
                sy + 30
            );

            // Earth label

            g2.setFont(
                new Font("Arial", Font.BOLD, 12)
            );

            g2.drawString(
                "EARTH",
                cx - 20,
                cy + 95
            );

            // Emergency message

            if (emergency) {

                g2.setColor(red);

                g2.setFont(
                    new Font("Arial", Font.BOLD, 11)
                );

                g2.drawString(
                    "!! CRITICAL SATELLITE ALERT !!",
                    18, 70
                );
            }

            // Bottom label

            g2.setColor(
                new Color(150, 205, 235)
            );

            g2.setFont(
                new Font("Arial", Font.PLAIN, 10)
            );

            g2.drawString(
                "ORBITAL TRACKING SYSTEM",
                18,
                getHeight() - 16
            );
        }
    }


    // ==========================================
    // 18. TELEMETRY CARD
    // ==========================================

    class MetricCard extends JPanel {

        JLabel valueLabel;

        JProgressBar bar;

        String unit;

        MetricCard(String title, String unit, boolean showBar) {

            this.unit = unit;

            setLayout(
                new BoxLayout(this, BoxLayout.Y_AXIS)
            );

            setBackground(cardColor);

            setBorder(
                BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(
                        new Color(0, 125, 180)
                    ),
                    BorderFactory.createEmptyBorder(
                        12, 12, 12, 12
                    )
                )
            );

            JLabel heading = new JLabel(title);

            heading.setForeground(
                new Color(155, 200, 235)
            );

            heading.setFont(
                new Font("Arial", Font.BOLD, 10)
            );

            heading.setAlignmentX(Component.LEFT_ALIGNMENT);

            valueLabel = new JLabel("--" + unit);

            valueLabel.setForeground(Color.WHITE);

            valueLabel.setFont(
                new Font("Arial", Font.BOLD, 23)
            );

            valueLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

            add(heading);
            add(Box.createVerticalStrut(12));
            add(valueLabel);

            if (showBar) {

                add(Box.createVerticalStrut(10));

                bar = new JProgressBar(0, 100);

                bar.setStringPainted(true);

                bar.setString("0%");

                bar.setBackground(
                    new Color(35, 48, 70)
                );

                bar.setForeground(cyan);

                bar.setMaximumSize(
                    new Dimension(Integer.MAX_VALUE, 19)
                );

                bar.setAlignmentX(Component.LEFT_ALIGNMENT);

                add(bar);
            }

            add(Box.createVerticalGlue());
        }


        void setMetric(double value) {

            valueLabel.setText(
                String.format("%.1f%s", value, unit)
            );

            if (bar != null) {

                int percentage = (int)Math.round(value);

                bar.setValue(percentage);

                bar.setString(
                    percentage + "%"
                );

                if (value < 30) {

                    bar.setForeground(red);

                } else if (value < 60) {

                    bar.setForeground(orange);

                } else {

                    bar.setForeground(green);
                }
            }

            if (unit.equals(" °C")) {

                if (value > 70) {

                    valueLabel.setForeground(red);

                } else if (value > 55) {

                    valueLabel.setForeground(orange);

                } else {

                    valueLabel.setForeground(Color.WHITE);
                }
            }
        }
    }


    // ==========================================
    // 19. MAIN METHOD
    // ==========================================

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new SatelliteWatchGUI();
        });
    }
}
