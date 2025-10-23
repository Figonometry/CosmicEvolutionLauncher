import javax.swing.*;
import java.awt.event.ActionEvent;
import java.io.*;

public class UnstableBranchCheckbox extends AbstractAction {
    private Launcher launcher;
    public UnstableBranchCheckbox(Launcher launcher){
        this.launcher = launcher;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        this.launcher.useUnstableBranch = !this.launcher.useUnstableBranch;
    }
}
