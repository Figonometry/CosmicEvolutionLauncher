import javax.swing.*;
import java.awt.event.ActionEvent;

public final class KillGame extends AbstractAction {
    public Launcher launcher;


    public KillGame(Launcher launcher){
        this.launcher = launcher;
    }
    @Override
    public void actionPerformed(ActionEvent e) {
        this.launcher.runningProcess.destroy();
    }
}
