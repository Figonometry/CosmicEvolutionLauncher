import javax.swing.*;
import java.awt.event.ActionEvent;

public final class VerifyFiles extends AbstractAction {
    private Launcher launcher;

    public VerifyFiles(Launcher launcher){
        this.launcher = launcher;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        this.launcher.downloadResources();
    }
}
