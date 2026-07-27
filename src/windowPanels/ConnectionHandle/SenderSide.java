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

import javax.swing.JProgressBar;

public class SenderSide {
    public int port = 7777;
    public ServerSocket ss;
    public Socket s;
    public DataInputStream in;
    public DataOutputStream out;
    private String code;

    public SenderSide(String code, File f, JProgressBar pb) {
        this.code = code;

        // Try-with-resources handles opening and safe closing of the ServerSocket
        // automatically
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            this.ss = serverSocket;
            System.out.println("Server started on port " + port);

            while (true) {
                s = ss.accept();
                System.out.println("Client Connected");

                // SECURITY FIX: If validation fails, safely close the socket before continuing
                if (!isValid(s)) {
                    System.out.println("Invalid client validation. Closing connection.");
                    try {
                        s.close();
                    } catch (IOException ignored) {
                    }
                    continue;
                }
                System.out.println("Valid client verification done");

                boolean sessionActive = true;

                // Wrap interaction in a try block to handle accidental mid-session client drops
                try {
                    while (sessionActive) {
                        String request = in.readUTF();
                        System.out.println("Received request: " + request);

                        if (request.equals("Details")) {
                            String str = "Details : "
                                    + "FileName-" + f.getName() + "," + "FileSize-"
                                    + f.length();

                            out.writeUTF(str);
                            System.out.println("Details Sent");
                        } else if (request.equals("ready")) {

                            long last = System.currentTimeMillis();
                            // Sending File to the receiver
                            try (InputStream fileReadIs = new FileInputStream(f)) {
                                out.writeUTF("Starting");
                                System.out.println("Starting transfer");
                                long size = f.length();
                                System.out.println("length : " + size);

                                long sent = 0;
                                double per = 0;
                                byte[] data = new byte[524288];
                                int bytesRead;

                                while ((bytesRead = fileReadIs.read(data)) != -1) {
                                    out.writeUTF("Data");
                                    out.writeInt(bytesRead);
                                    out.write(data, 0, bytesRead);

                                    sent += bytesRead;

                                    per = (sent * 100.0) / size;
                                    // System.out.printf("sent : %.2f%%\n", per);
                                    pb.setValue((int) per);
                                }

                                out.writeUTF("Stop!");
                                System.out.println("File ended transfer done !!");
                                sessionActive = false;

                                System.out.println((System.currentTimeMillis() - last));
                            }
                        }
                    }
                } catch (IOException sessionEx) {
                    System.out.println("Client disconnected abruptly or connection lost.");
                } finally {
                    // Clean shutdown of connection streams for the active loop session
                    try {
                        if (in != null)
                            in.close();
                    } catch (IOException ignored) {
                    }
                    try {
                        if (out != null)
                            out.close();
                    } catch (IOException ignored) {
                    }
                    try {
                        if (s != null && !s.isClosed())
                            s.close();
                    } catch (IOException ignored) {
                    }
                }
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
            // Validation step failed or timed out
            System.out.println("Validation exception: " + e.getMessage());
        }
        return false;
    }
}
