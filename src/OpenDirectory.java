import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.File;
import java.io.IOException;

public final class OpenDirectory extends AbstractAction {
    public Launcher launcher;



    public OpenDirectory(Launcher launcher){
        this.launcher = launcher;
    }
    @Override
    public void actionPerformed(ActionEvent e) {
        try {
            Desktop.getDesktop().open(this.launcher.launcherDirectory);
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }
}
