import javax.swing.*;
import java.awt.event.ActionEvent;

public class ConsoleWindowCheckbox  extends AbstractAction {
    public Launcher launcher;

    public ConsoleWindowCheckbox(Launcher launcher){
        this.launcher = launcher;
    }
    @Override
    public void actionPerformed(ActionEvent e) {
        this.launcher.openConsole = !this.launcher.openConsole;
    }
}
