package windowPanels.ConnectionHandle;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Paths;

public class SenderSide {
    public int port = 7777;
    public ServerSocket ss;
    public Socket s;
    public DataInputStream in;
    public DataOutputStream out;
    private String code;

    public SenderSide(String code, File f) {
        this.code = code;

        try {
            ss = new ServerSocket(port);

            while (true) {
                s = ss.accept();
                System.out.println("Client Connected");

                if (!isValid(s)) {
                    continue;
                }
                System.out.println("Valid client verification done");

                boolean sessionActive = true;

                while (sessionActive) {
                    String request = in.readUTF();
                    System.out.println("Received request: " + request);

                    if (request.equals("Details")) {
                        String str = "Details : "
                                + "FileName-" + f.getName() + "," + "FileSize-"
                                + Files.size(Paths.get(f.getAbsolutePath()));

                        out.writeUTF(str);
                        System.out.println("Details Sent");
                    } else if (request.equals("ready")) {
                        InputStream fileReadIs = new FileInputStream(f);
                        out.writeUTF("Starting");
                        System.out.println("Starting transfer");

                        byte[] data = new byte[1024];
                        int bytesRead;

                        while ((bytesRead = fileReadIs.read(data)) != -1) {
                            out.writeUTF("Data");
                            out.writeInt(bytesRead);
                            out.write(data, 0, bytesRead);
                        }

                        out.writeUTF("Stop!");
                        System.out.println("File ended transfer done !!");
                        fileReadIs.close();
                        sessionActive = false;
                    }
                }

                in.close();
                out.close();
                s.close();
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private boolean isValid(Socket rec) {
        try {
            in = new DataInputStream(rec.getInputStream());
            out = new DataOutputStream(rec.getOutputStream());

            String msg = in.readUTF();
            if (msg.contains("AnyFile!!")) {
                out.writeUTF("Yes AnyFile!!");
                if (in.readUTF().equals(code)) {
                    out.writeUTF("Okey Valid");
                    return true;
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return false;
    }
}