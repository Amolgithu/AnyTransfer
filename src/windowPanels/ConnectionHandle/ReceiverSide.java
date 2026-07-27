package windowPanels.ConnectionHandle;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.InetAddress;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import javax.swing.JProgressBar;

public class ReceiverSide {

    private DataInputStream in;
    private DataOutputStream out;

    public ReceiverSide(String code, String defaultLocation, JProgressBar pb) {
        // 1. Establish socket connection first
        try (Socket s = getSenderIP(code)) {
            if (s == null) {
                System.out.println("Socket is empty/not found");
                return;
            }
            System.out.println("found Socket !!");

            out.writeUTF("Details");
            String details = in.readUTF();
            System.out.println("Details received !!!");

            // 2. Safe Filename Parsing (Handles edge cases with dots)
            String fName = getFileName(details);
            long fsize = getFilePer(details);
            String baseName = fName;
            String extension = "";
            int lastDot = fName.lastIndexOf(".");
            if (lastDot != -1) {
                baseName = fName.substring(0, lastDot);
                extension = fName.substring(lastDot);
            }

            // 3. Safe Path Resolution & Dynamic Multi-File Collision Handling
            Path targetPath = Paths.get(defaultLocation, fName);
            int counter = 1;
            while (Files.exists(targetPath)) {
                fName = baseName + "(" + counter + ")" + extension;
                targetPath = Paths.get(defaultLocation, fName);
                counter++;
            }

            // 4. Try-With-Resources guarantees file closure on network failure
            try (FileOutputStream fos = new FileOutputStream(targetPath.toFile())) {
                byte[] data = new byte[524288];
                out.writeUTF("ready");

                if (in.readUTF().equals("Starting")) {
                    System.out.println("starting the receive");

                    long received = 0;
                    double per = 0;
                    while (true) {
                        String header = in.readUTF();
                        if (header.equals("Stop!"))
                            break;
                        int size = in.readInt();

                        // Security check: prevent memory allocation exploits
                        if (size < 0 || size > data.length) {
                            throw new IOException("Invalid data chunk size received: " + size);
                        }

                        in.readFully(data, 0, size);
                        fos.write(data, 0, size);

                        received += size;
                        per = (received * 100.0) / fsize;
                        pb.setValue((int) per);
                    }
                    System.out.println("File received successfully");
                }
            } // FileOutputStream automatically closes here safely

        } catch (IOException e) {
            e.printStackTrace();
        }
        // Streams and Socket automatically close here safely
    }

    private String getFileName(String details) {
        return details.split(" : ")[1].split(",")[0].split("-")[1];
    }

    private long getFilePer(String d) {
        return Long.parseLong(d.split(" : ")[1].split(",")[1].split("-")[1]);
    }

    private Socket getSenderIP(String code) {
        String subnet = getSubNet();
        int port = 7777;

        // Try localhost first
        try {
            Socket socket = new Socket();
            socket.connect(new java.net.InetSocketAddress("localhost", port), 200);
            if (validateConnection(socket, code)) {
                return socket;
            }
            socket.close(); // Close if validation failed
        } catch (IOException ignored) {
        }

        // Scan subnet
        for (int i = 1; i < 255; i++) {
            String ip = subnet + i;
            Socket socket = null;
            try {
                socket = new Socket();
                socket.connect(new java.net.InetSocketAddress(ip, port), 200);

                // Inner try-finally ensures the socket closes if validation errors out
                try {
                    if (validateConnection(socket, code)) {
                        return socket; // Keep open and return if valid
                    }
                } finally {
                    // Close the socket if it was NOT the valid one we intended to return
                    if (socket != null && !socket.isClosed() && out == null) {
                        socket.close();
                    }
                }

                // Cleanup socket if validation returned false normally
                socket.close();
            } catch (IOException ignored) {
                // Safeguard against stray open connection failures
                if (socket != null && !socket.isClosed()) {
                    try {
                        socket.close();
                    } catch (IOException ignored2) {
                    }
                }
            }
        }

        System.out.println("Search done");
        return null;
    }

    private boolean validateConnection(Socket socket, String code) throws IOException {
        out = new DataOutputStream(socket.getOutputStream());
        in = new DataInputStream(socket.getInputStream());

        out.writeUTF("AnyFile!!");
        if (in.readUTF().contains("Yes AnyFile!!")) {
            out.writeUTF(code);
            if (in.readUTF().contains("Okey Valid")) {
                return true;
            }
        }
        // Reset global fields so the subnet loop knows validation failed
        out = null;
        in = null;
        return false;
    }

    private static String getSubNet() {
        String subnet = "";
        try {
            InetAddress ip = InetAddress.getLocalHost();
            String hostAddr = ip.getHostAddress();
            int index = hostAddr.lastIndexOf(".");
            subnet = hostAddr.substring(0, index);
        } catch (Exception e) {
            System.out.println("Error getting local host address: " + e.getMessage());
        }
        return subnet + ".";
    }
}
