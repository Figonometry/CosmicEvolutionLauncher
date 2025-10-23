import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

public class DownloadAndExtractFolder {
    private Launcher launcher;

    public DownloadAndExtractFolder(Launcher launcher){
        this.launcher = launcher;
    }

    public DownloadAndExtractFolder(){

    }

    public  void downloadAndExtract(String urlString, String destinationFolder) throws IOException {
        URL url = new URL(urlString);
        try (InputStream in = url.openStream();
             ZipInputStream zipIn = new ZipInputStream(in)) {

            ZipEntry entry;
            while ((entry = zipIn.getNextEntry()) != null) {
                String filePath = destinationFolder + File.separator + entry.getName();
                if (!entry.isDirectory()) {
                    extractFile(zipIn, filePath);
                } else {
                    File dir = new File(filePath);
                    dir.mkdirs();
                }
                zipIn.closeEntry();
            }
        }
    }

    private  void extractFile(ZipInputStream zipIn, String filePath) throws IOException {
        try (FileOutputStream out = new FileOutputStream(filePath)) {
            byte[] buffer = new byte[1024];
            int bytesRead;
            while ((bytesRead = zipIn.read(buffer)) != -1) {
                out.write(buffer, 0, bytesRead);
            }
        }
    }

    public void extractToLauncherDirectory(String url) {
        String destination = this.launcher.selectedVersion.toString();
        try {
            Files.createDirectories(Paths.get(destination));
            downloadAndExtract(url, destination);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void extractToCurrentDirectory(String url) {
        String destination = System.getProperty("user.dir");
        try {
            Files.createDirectories(Paths.get(destination));
            downloadAndExtract(url, destination);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    public void extractToTargetDirectory(String url, String filepath) {
        try {
            Files.createDirectories(Paths.get(filepath));
            downloadAndExtract(url, filepath);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
