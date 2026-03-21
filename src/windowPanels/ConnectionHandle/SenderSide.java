package windowPanels.ConnectionHandle;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.BufferedReader;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class SenderSide {
    public int port = 7777;
    public ServerSocket ss;
    public Socket s;
    public BufferedReader in;
    public DataOutputStream out;
    private String code;

    public SenderSide(String code, File f) {

        this.code = code;

        try {
            ss = new ServerSocket(port);

            while (true) {

                s = ss.accept();

                if (!isValid(s)) {
                    continue;
                }

                InputStream FileReadIs;
                // in = new BufferedReader(new InputStreamReader(s.getInputStream()));
                // out = new PrintWriter(s.getOutputStream(), true);
                switch (in.readLine()) {
                    case "Details":
                        String str = "Details : "
                                + "FileName-" + f.getName() + "," + "FileSize-"
                                + Files.size(Paths.get(f.getAbsolutePath()));

                        out.writeUTF(str.hashCode() + "");
                        break;

                    case "ready":

                        FileReadIs = new FileInputStream(f);

                        out.writeUTF("Starting : ");

                        byte[] data = new byte[1024];
                        int indicator;

                        indicator = FileReadIs.read(data);

                        while (indicator != -1) {

                            out.writeUTF("Data");

                            // send length
                            out.writeInt(indicator);

                            // send actual data
                            out.write(data);

                            out.flush();

                            indicator = FileReadIs.read(data);

                        }

                        out.writeUTF("Stop!");

                        out.close();
                        in.close();
                        break;

                    default:
                        break;
                }

            }

        } catch (IOException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }

    }

    private boolean isValid(Socket rec) {

        // DataInputStream in;
        try {
            in = new BufferedReader(new InputStreamReader(rec.getInputStream()));
            String msg = in.readLine();
            out = new DataOutputStream(rec.getOutputStream());

            if (msg.contains("AnyFile!!")) {

                out.writeUTF("Yes AnyFile!!");

                if (in.readLine().contains(code)) {

                    out.writeUTF("Okey Valid");
                    return true;
                }

            }
            in.close();
            out.close();

        } catch (IOException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }

        return false;
    }
}
