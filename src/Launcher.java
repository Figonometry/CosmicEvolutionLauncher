import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.image.BufferedImage;
import java.io.*;
import java.net.MalformedURLException;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.concurrent.CountDownLatch;

public final class Launcher extends AbstractAction {
    public Process runningProcess;
    public String operatingSystem;
    public File launcherDirectory;
    public File gameSaveDirectory;
    public File crashReportDirectory;
    public File versionDirectory;
    public File selectedVersion;
    public JFrame window;
    public JFrame consoleWindow;
    public JButton playButton;
    public JPanel mainPanel;
    public JTextArea consoleTextArea;
    public String selectedVersionNumber;
    public boolean keepLauncherOpen = true;
    public boolean openConsole = false;
    public boolean preventStart;
    public String version;
    public boolean useUnstableBranch;
    public Thread outThread;
    public Thread errThread;

    public static void main(String[] args) throws InterruptedException {
        Thread.sleep(500);
        File updaterFile = new File(System.getProperty("user.dir") + "/LauncherUpdater.jar");
        if (updaterFile.exists()) {
            updaterFile.delete();
        }
        new Launcher().start();
    }

    private void start() {
        this.verifyFileStructure();
        this.setupLauncherWindow();
        this.setupButtons();
        this.setupUnstableBranchCheckbox();
        this.setupConsoleCheckbox();
        this.setupBackground();
        this.setupVersionSelectionMenu();
    }

    private void verifyFileStructure() {
        this.operatingSystem = this.verifyOperatingSystem();
        this.launcherDirectory = this.verifyLauncherDirectory("CosmicEvolution");
        this.verifyLauncherSubDirectories();
    }

    private String verifyOperatingSystem() {
        String operatingSystem = System.getProperty("os.name");
        operatingSystem = operatingSystem.toLowerCase();
        this.operatingSystem = operatingSystem;
        if (this.operatingSystem.contains("win")) {
            return "win";
        } else if (this.operatingSystem.contains("mac")) {
            return "mac";
        } else if (this.operatingSystem.contains("linux") || this.operatingSystem.contains("unix")) {
            return "linux";
        } else {
            return "unknown";
        }
    }

    private File verifyLauncherDirectory(String gameName) {
        String userHome = System.getProperty("user.home", ".");
        File launcherDirectory;
        switch (this.operatingSystem) {
            case "win":
                String appdata = System.getenv("APPDATA");
                if (appdata != null) {
                    launcherDirectory = new File(appdata, gameName + '/');
                } else {
                    launcherDirectory = new File(userHome, gameName + '/');
                }
                break;
            case "mac":
                launcherDirectory = new File(userHome, "Library/Application Support/" + gameName);
                break;
            default:
                launcherDirectory = new File(userHome, gameName + '/');
        }

        if (!launcherDirectory.exists() && !launcherDirectory.mkdirs()) {
            throw new RuntimeException("The working directory could not be created: " + launcherDirectory);
        } else {
            return launcherDirectory;
        }
    }

    private void verifyLauncherSubDirectories() {
        File versions = new File(this.launcherDirectory + "/versions");
        File saves = new File(this.launcherDirectory + "/saves");
        File crashReports = new File(this.launcherDirectory + "/crashReports");

        if (!versions.exists() && !versions.mkdirs()) {
            throw new RuntimeException("The versions directory could not be created: " + versions);
        } else {
            this.versionDirectory = versions;
        }

        if (!saves.exists() && !saves.mkdirs()) {
            throw new RuntimeException("The saves directory could not be created: " + saves);
        } else {
            this.gameSaveDirectory = saves;
        }

        if (!crashReports.exists() && !crashReports.mkdirs()) {
            throw new RuntimeException("The crash report directory could not be created: " + crashReports);
        } else {
            this.crashReportDirectory = crashReports;
        }
    }

    private void setupLauncherWindow() {
        JFrame frame = new JFrame("Cosmic Evolution Launcher v1.4");
        this.version = "v1.4";
        this.window = frame;
        this.window.setSize(new Dimension(854, 480));
        this.window.setLocationRelativeTo(null);
        this.window.setResizable(false);
        this.window.setIconImage(this.getIcon());
        this.window.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        JPanel panel = new JPanel();
        panel.setLayout(null); // Disable layout manager
        panel.setBackground(Color.BLACK);
        this.mainPanel = panel;

        JTextArea textArea = new JTextArea();
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        textArea.setEditable(false);
        textArea.setForeground(Color.YELLOW);
        textArea.setFocusable(false);
        textArea.setBackground(new Color(0,0,0,0));
        textArea.setBorder(null);
        textArea.setOpaque(false);
        textArea.setText(this.getChangelogText());

        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setBounds(0, 25, 837, 315);
        scrollPane.setBorder(null);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBackground(new Color(0,0,0,0));
        scrollPane.getViewport().setBackground(new Color(0,0,0,0));
        scrollPane.setViewportBorder(null);

        panel.add(scrollPane);
        frame.add(panel);
        frame.setVisible(true);
    }

    private String getChangelogText(){
        URL changelog;
        InputStream in;
        StringBuilder returnVal = new StringBuilder();
        try {
            changelog = new URL("https://raw.githubusercontent.com/Figonometry/Cosmic-Evolution/refs/heads/main/changelog.txt");
            in = changelog.openStream();
            Files.copy(in, Paths.get(this.launcherDirectory.toString() + "/changelog.txt"), StandardCopyOption.REPLACE_EXISTING);
            in.close();
            try {
                File changeLogFile = new File(this.launcherDirectory + "/changelog.txt");
                BufferedReader reader = new BufferedReader(new FileReader(changeLogFile));
                String line = "";
                while ((line = reader.readLine()) != null) {
                    returnVal.append("\n");
                    returnVal.append(line);
                }
                reader.close();
                return returnVal.toString();
            } catch (IOException f) {
                return "FAILED TO LOAD CHANGELOG TEXT";
            }

        } catch (IOException e) {
            return "FAILED TO LOAD CHANGELOG TEXT";
        }
    }


    private void setupButtons() {
        JButton button = new JButton();
        this.playButton = button;
        int centerX = this.window.getSize().width / 3;
        int centerY = this.window.getSize().height / 3;
        this.playButton.setBounds(centerX, centerY + 200, 256, 64);
        this.playButton.setAction(this);
        this.playButton.setText("Play");
        this.mainPanel.setLayout(null);
        this.mainPanel.add(this.playButton);
        this.verifyIfLauncherShouldUpdate();
        this.setVerifyFilesButton();
        this.setupDirectoryButton();
        this.mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
    }


    private void setupConsoleCheckbox(){
        JCheckBox checkBox = new JCheckBox();
        checkBox.setAction(new ConsoleWindowCheckbox(this));
        checkBox.setName("Open Console Output");
        checkBox.setBounds(50, 370, 200, 25);
        checkBox.setBackground(Color.darkGray);
        checkBox.setText("Open Console");
        checkBox.setForeground(Color.WHITE);
        checkBox.setVisible(true);
        this.mainPanel.add(checkBox);
        this.packFrame();
    }

    private void setupUnstableBranchCheckbox(){
        JCheckBox checkBox = new JCheckBox();
        checkBox.setAction(new UnstableBranchCheckbox(this));
        checkBox.setName("Unstable Version Selector");
        checkBox.setBounds(50, 350, 200, 25);
        checkBox.setBackground(Color.darkGray);
        checkBox.setText("Use Unstable Branch");
        checkBox.setForeground(Color.WHITE);
        checkBox.setVisible(true);
        this.mainPanel.add(checkBox);
        this.packFrame();
    }

    private void setupDirectoryButton(){
        JButton button = new JButton();
        button.setBounds(50,400, 150,25);
        button.setAction(new OpenDirectory(this));
        button.setVisible(true);
        button.setText("Open Directory");
        this.mainPanel.add(button);
        this.packFrame();
    }

    private void activateUpdateButton(String newVersion){
        JButton button = new JButton();
        button.setBounds(650,400, 150,25);
        button.setAction(new LauncherUpdater(newVersion, this.operatingSystem));
        button.setVisible(true);
        button.setText("Update Launcher");
        this.mainPanel.add(button);
        this.packFrame();
    }


    private void setVerifyFilesButton(){
        JButton button = new JButton();
        button.setBounds(650,350, 150,25);
        button.setAction(new VerifyFiles(this));
        button.setVisible(true);
        button.setText("Verify Files");
        this.mainPanel.add(button);
        this.packFrame();
    }

    private void setupVersionSelectionMenu() {
        String[] versions = this.loadSelectableVersions();
        JComboBox<String> menu = new JComboBox<>(versions);
        menu.setName("Version Select");
        menu.setAction(new VersionSelector(this, menu));
        menu.setBounds(0, 0, 75, 25);
        menu.setVisible(true);
        String selectedVersion = this.getSelectedVersion();
        int selectedVersionNumber = 0;
        for(int i = 0; i < versions.length; i++){
            if(selectedVersion.equals(versions[i])){
                selectedVersionNumber = i;
                break;
            }
        }
        menu.setSelectedIndex(selectedVersionNumber);
        this.mainPanel.add(menu);
        this.packFrame();
    }

    private String[] loadSelectableVersions() {
        URL versions = null;
        InputStream in = null;
        try {
            versions = new URL("https://raw.githubusercontent.com/Figonometry/Cosmic-Evolution/refs/heads/main/availableVersions.txt");  //versions = new URL("https://raw.githubusercontent.com/Figonometry/Cosmic-Evolution/refs/heads/main/availableVersions.txt");
            in = versions.openStream();
            Files.copy(in, Paths.get(this.launcherDirectory.toString() + "/versions.txt"), StandardCopyOption.REPLACE_EXISTING);
            in.close();
        } catch (IOException e) {
            e.printStackTrace();
            File versionsFile = new File(this.launcherDirectory + "/versions.txt");

            ArrayList<String> versionList = new ArrayList<>();
            try {
                BufferedReader reader = new BufferedReader(new FileReader(versionsFile));
                String line = "";
                while ((line = reader.readLine()) != null) {
                    versionList.add(line);
                }
                reader.close();

            } catch (IOException f) {
                throw new RuntimeException(f);
            }


            String[] finalVersionList = new String[versionList.size()];
            for (int i = 0; i < finalVersionList.length; i++) {
                finalVersionList[i] = versionList.get(i);
            }

            return finalVersionList;
        }

        File versionsFile = new File(this.launcherDirectory + "/versions.txt");

        ArrayList<String> versionList = new ArrayList<>();
        try {
            BufferedReader reader = new BufferedReader(new FileReader(versionsFile));
            String line = "";
            while ((line = reader.readLine()) != null) {
                versionList.add(line);
            }
            reader.close();

        } catch (IOException e) {
            throw new RuntimeException(e);
        }


        String[] finalVersionList = new String[versionList.size()];
        for (int i = 0; i < finalVersionList.length; i++) {
            finalVersionList[i] = versionList.get(i);
        }

        return finalVersionList;
    }

    private String getSelectedVersion() {
        File file = new File(this.versionDirectory + "/selectedVersion.txt");
        if (!file.exists()) {
            return "";
        } else {
            BufferedReader reader = null;
            try {
                reader = new BufferedReader(new FileReader(file));
            } catch (FileNotFoundException e) {
                throw new RuntimeException(e);
            }
            String line = "";
            try {
                line = reader.readLine();
                reader.close();
                return line;
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }


    private void verifyIfLauncherShouldUpdate(){
        try {
            URL url = new URL("https://raw.githubusercontent.com/Figonometry/Cosmic-Evolution/refs/heads/main/launchers/currentLauncherVersion");
            InputStream in = url.openStream();
            Files.copy(in, Paths.get(this.launcherDirectory.toString() + "/launcherVersion.txt"), StandardCopyOption.REPLACE_EXISTING);
            File launchVer = new File(this.launcherDirectory + "/launcherVersion.txt");
            if(launchVer.exists()){
                BufferedReader reader = new BufferedReader(new FileReader(launchVer));
                String line = "";
                line = reader.readLine();
                if(!this.version.equals(line)){
                    this.activateUpdateButton(line);
                }
                reader.close();
            }
            launchVer.delete();
            in.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void downloadResources() {
       DownloadAndExtractFolder extractor = new DownloadAndExtractFolder(this);
       extractor.extractToLauncherDirectory("https://raw.githubusercontent.com/Figonometry/Cosmic-Evolution/refs/heads/main/" + this.selectedVersionNumber + "/src.zip");
       extractor.extractToLauncherDirectory("https://raw.githubusercontent.com/Figonometry/Cosmic-Evolution/refs/heads/main/" + this.selectedVersionNumber + "/CosmicEvolution.zip");
    }

    public void downloadResourcesUnstable() {
        DownloadAndExtractFolder extractor = new DownloadAndExtractFolder(this);
        extractor.extractToTargetDirectory("https://raw.githubusercontent.com/Figonometry/Cosmic-Evolution/refs/heads/main/Unstable/src.zip", this.versionDirectory.getAbsolutePath() + "/Unstable");
        extractor.extractToTargetDirectory("https://raw.githubusercontent.com/Figonometry/Cosmic-Evolution/refs/heads/main/Unstable/CosmicEvolution.zip", this.versionDirectory.getAbsolutePath() + "/Unstable");
    }

    private void setupBackground(){
        Image earth = this.getImage("/earth.png");
        JLabel label = new JLabel(new ImageIcon(earth));
        label.setBounds(-15, -100, 854, 480);
        this.mainPanel.add(label);
        JLabel label1 = new JLabel();
        label1.setBounds(0, 340, 854, 100);
        label1.setOpaque(true);
        label1.setBackground(Color.darkGray);
        label1.setVisible(true);
        this.mainPanel.add(label1);
    }

    public void actionPerformed(ActionEvent e) {
        try {
            if(!this.preventStart) {
                this.startGame();
            }
        } catch (IOException | URISyntaxException ex) {
            throw new RuntimeException(ex);
        }
    }

    private void startGame() throws IOException, URISyntaxException {

        String jarPath;
        File jarDirectory;

        if (this.useUnstableBranch) {

            // Build unstable directory
            jarDirectory = new File(this.versionDirectory, "Unstable");
            jarDirectory.mkdirs();

            this.downloadResourcesUnstable();

            jarPath = new File(jarDirectory, "CosmicEvolution.jar").getAbsolutePath();

        } else {

            // Build stable directory
            jarDirectory = this.selectedVersion.getAbsoluteFile();

            jarPath = new File(jarDirectory, "CosmicEvolution.jar").getAbsolutePath();

            if (!new File(jarPath).exists() || !new File(jarDirectory, "src").exists()) {
                this.downloadResources();
            }
        }

        // Build process correctly
        ProcessBuilder pb = new ProcessBuilder(
                "java",
                "-jar",
                jarPath,
                this.launcherDirectory.getAbsolutePath()
        );

        // ⭐ CRITICAL FIX: working directory MUST be the jar's directory
        pb.directory(jarDirectory);

        // Keep stdout + stderr separate
        pb.redirectErrorStream(false);

        // Launch game
        this.runningProcess = pb.start();

        // Open console + attach streams
        if (this.openConsole) {
            this.openConsoleWindow();
            this.attachProcessConsole();
        }

        // Optional: close launcher after game starts
        if (!this.keepLauncherOpen) {
            System.exit(0);
        }
    }


    private void packFrame(){
        this.window.pack();
        this.window.setSize(new Dimension(854, 480));
    }

    private BufferedImage getIcon(){
        BufferedImage image;
        try {
            image = ImageIO.read(Launcher.class.getResource("/icon.png"));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return image;
    }


    private BufferedImage getImage(String location){
        BufferedImage image;
        try {
            image = ImageIO.read(Launcher.class.getResource(location));
        } catch (IOException e){
            throw new RuntimeException(e);
        }
        return image;
    }


    private void appendConsoleLine(String line) {
        SwingUtilities.invokeLater(() -> {
            this.consoleTextArea.append(line + "\n");
            this.consoleTextArea.setCaretPosition(this.consoleTextArea.getDocument().getLength());
        });
    }

    private void attachProcessConsole() {

        appendConsoleLine("[Console] attachProcessConsole: runningProcess=" + this.runningProcess);

        Thread outThread = new Thread(() -> {
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(this.runningProcess.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    appendConsoleLine(line);
                }
                appendConsoleLine("[Console] stdout ended");
            } catch (IOException e) {
                appendConsoleLine("[Console Error stdout] " + e.getMessage());
            }
        }, "Console-stdout");

        Thread errThread = new Thread(() -> {
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(this.runningProcess.getErrorStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    appendConsoleLine("[ERR] " + line);
                }
                appendConsoleLine("[Console] stderr ended");
            } catch (IOException e) {
                appendConsoleLine("[Console Error stderr] " + e.getMessage());
            }
        }, "Console-stderr");

        Thread consoleKillThread = new Thread(() -> {
            try {
                appendConsoleLine("[Console] kill thread started, initial alive=" + this.runningProcess.isAlive());

                while (this.runningProcess != null && this.runningProcess.isAlive()) {
                    Thread.sleep(500);
                }

                appendConsoleLine("[Console] process no longer alive, closing window");

                SwingUtilities.invokeLater(() -> {
                    if (this.consoleWindow != null) {
                        this.consoleWindow.dispose();
                        appendConsoleLine("[Console] consoleWindow disposed");
                    } else {
                        appendConsoleLine("[Console] consoleWindow is null, cannot dispose");
                    }
                });
            } catch (InterruptedException e) {
                appendConsoleLine("[Console] kill thread interrupted: " + e.getMessage());
            }
        }, "Console-kill");

        outThread.setDaemon(true);
        errThread.setDaemon(true);
        consoleKillThread.setDaemon(false);

        outThread.start();
        errThread.start();
        consoleKillThread.start();

        this.outThread = outThread;
        this.errThread = errThread;
    }







    private void openConsoleWindow() {
        JFrame frame = new JFrame("Cosmic Evolution Console");
        frame.setSize(Toolkit.getDefaultToolkit().getScreenSize());
        frame.setLocationRelativeTo(null);
        frame.setResizable(true);
        frame.setIconImage(this.getIcon());
        frame.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

        // Root panel with BorderLayout
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Color.BLACK);

        // Text area
        JTextArea textArea = new JTextArea();
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        textArea.setEditable(false);
        textArea.setBackground(Color.BLACK);
        textArea.setForeground(Color.WHITE);
        textArea.setOpaque(true);
        this.consoleTextArea = textArea;

        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.getViewport().setBackground(Color.BLACK);
        scrollPane.setBackground(Color.BLACK);

        // Top bar with button
        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        topBar.setBackground(Color.DARK_GRAY);

        JButton button = new JButton();
        button.setAction(new KillGame(this));
        button.setText("Force Stop Game");
        topBar.add(button);

        // Assemble
        root.add(topBar, BorderLayout.NORTH);
        root.add(scrollPane, BorderLayout.CENTER);

        frame.setContentPane(root);
        frame.setVisible(true);


        this.consoleWindow = frame;
    }



}