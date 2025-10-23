import javax.swing.*;
import java.awt.event.ActionEvent;
import java.io.*;

public final class VersionSelector extends AbstractAction {
    private Launcher launcher;
    private JComboBox versionSelector;

    public VersionSelector(Launcher launcher, JComboBox versionSelector){
        this.launcher = launcher;
        this.versionSelector = versionSelector;
    }


    @Override
    public void actionPerformed(ActionEvent e) {
        this.launcher.selectedVersion =  new File(this.launcher.versionDirectory.toString() + "/" + this.versionSelector.getSelectedItem() + "/");
        this.launcher.selectedVersionNumber = (String)this.versionSelector.getSelectedItem();
        File file = new File(this.launcher.versionDirectory + "/selectedVersion.txt");
        file.delete();
        try {
            file.createNewFile();
        } catch (IOException ex) {
            throw new RuntimeException(ex);
        }
        try {
            BufferedWriter writer = new BufferedWriter(new FileWriter(file));
            writer.write(this.launcher.selectedVersionNumber);
            writer.close();
        } catch (IOException ex) {
            throw new RuntimeException(ex);
        }
        if(!this.launcher.selectedVersion.exists()){
            this.launcher.selectedVersion.mkdirs();
        }
    }
}
