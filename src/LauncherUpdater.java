import javax.swing.*;
import java.awt.event.ActionEvent;
import java.io.IOException;

public class LauncherUpdater extends AbstractAction {
    public String newVersionNumber;
    public String os;
    public LauncherUpdater(String newVersionNumber, String os){
        this.newVersionNumber = newVersionNumber;
        this.os = os;
    }


    @Override
    public void actionPerformed(ActionEvent e) {
        try {
            DownloadAndExtractFolder extractFolder = new DownloadAndExtractFolder();
            extractFolder.extractToCurrentDirectory("https://raw.githubusercontent.com/Figonometry/Cosmic-Evolution/refs/heads/main/launchers/LauncherUpdater.zip");
            ProcessBuilder processBuilder = new ProcessBuilder("java", "-jar", System.getProperty("user.dir") + "/LauncherUpdater.jar", newVersionNumber, os);
            Process process = processBuilder.start();
            System.exit(0);
        } catch (IOException ex) {
            throw new RuntimeException(ex);
        }
    }
}
