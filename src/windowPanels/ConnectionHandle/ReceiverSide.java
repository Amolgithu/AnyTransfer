package windowPanels.ConnectionHandle;

import java.io.DataInput;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.InetAddress;
import java.net.Socket;
import java.net.UnknownHostException;
import java.util.List;

public class ReceiverSide {

    private DataInputStream in;
    private DataOutputStream out;

    public ReceiverSide(String code, String defaultLocation) {

        try {
            Socket s = getSenderIP(code);

            if (s == null) {

                return;
            }

            out.writeUTF("Details");
            String details = in.readUTF();

            FileOutputStream fos = new FileOutputStream(defaultLocation + getFileName(details));

            int size;
            byte[] data = new byte[1024];

            if (in.readUTF() == "Starting") {

                while (in.readUTF() != "Stop!") {

                    size = in.readInt();
                    in.readFully(data);

                    if (size >= 1024) {
                        fos.write(data);
                    } else {
                        for (int i = 0; i < size; i++) {
                            fos.write(data[i]);
                        }
                    }
                }
                fos.close();
            }

            out.close();
            in.close();

            s.close();
        } catch (IOException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }

    }

    private String getFileName(String details) {
        String name = details.split(" : ")[1].split(",")[0].split("-")[1];

        return name;
    }

    private int getFileSize(String detials) {
        int size = Integer.parseInt(detials.split(" : ")[1].split(",")[1].split("-")[1]);
        return size;
    }

    private Socket getSenderIP(String code) {

        String subnet = getSubNet();
        int port = 7777;
        String target;
        List<String> serverList = new java.util.ArrayList<>();

        if (subnet.isEmpty()) {
            System.out.println("Error: Unable to determine local subnet.");
            return null;
        }

        try (Socket socket = new Socket()) {
            socket.connect(new java.net.InetSocketAddress("localhost", port), 200);
            out = new DataOutputStream(socket.getOutputStream());
            in = new DataInputStream(socket.getInputStream());

            out.writeUTF("AnyFile!!");
            if (in.readUTF().contains("Yes AnyFile!!")) {
                out.writeUTF(code);
                if (in.readUTF().contains("Okey Valid")) {
                    return socket;
                }
            }
            out.close();
            in.close();
            socket.close();
        } catch (IOException e) {
        }
        System.out.println("subnet: " + subnet);

        for (int i = 1; i < 255; i++) {
            String ip = subnet + i;
            try (Socket socket = new Socket()) {
                socket.connect(new java.net.InetSocketAddress(ip, port), 200);
                out = new DataOutputStream(socket.getOutputStream());
                in = new DataInputStream(socket.getInputStream());

                out.writeUTF("AnyFile!!");
                if (in.readUTF().contains("Yes AnyFile!!")) {
                    out.writeUTF(code);
                    if (in.readUTF().contains("Okey Valid")) {
                        return socket;
                    }
                }

                out.close();
                in.close();
                socket.close();
            } catch (IOException e) {
            }
        }

        System.out.println("Search done");
        return null;

    }

    private static String getSubNet() {
        String subnet = "";
        try {
            InetAddress ip = InetAddress.getLocalHost();
            int index = ip.getHostAddress().indexOf(".", 8);
            subnet = ip.getHostAddress().substring(0, index);
        } catch (Exception e) {
            System.out.println("Error getting local host address: " + e.getMessage());
        }
        return subnet + ".";
    }
}
