package windowPanels.ConnectionHandle;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.InetAddress;
import java.net.Socket;

public class ReceiverSide {

    private DataInputStream in;
    private DataOutputStream out;

    public ReceiverSide(String code, String defaultLocation) {
        try {
            Socket s = getSenderIP(code);
            System.out.println("found Socket !!");

            if (s == null) {
                System.out.println("Socket is empty/not found");
                return;
            }

            out.writeUTF("Details");
            String details = in.readUTF();
            System.out.println("Details received !!!");

            FileOutputStream fos = new FileOutputStream(defaultLocation + getFileName(details));

            byte[] data = new byte[1024];
            out.writeUTF("ready");

            if (in.readUTF().equals("Starting")) {
                System.out.println("starting the receive");

                while (true) {
                    String header = in.readUTF();
                    if (header.equals("Stop!"))
                        break;
                    int size = in.readInt();
                    in.readFully(data, 0, size);
                    fos.write(data, 0, size);
                }

                System.out.println("File received successfully");
                fos.close();
            }

            out.close();
            in.close();
            s.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private String getFileName(String details) {
        return details.split(" : ")[1].split(",")[0].split("-")[1];
    }

    private Socket getSenderIP(String code) {
        String subnet = getSubNet();
        int port = 7777;

        try {
            Socket socket = new Socket();
            socket.connect(new java.net.InetSocketAddress("localhost", port), 200);
            if (validateConnection(socket, code))
                return socket;
        } catch (IOException ignored) {
        }

        for (int i = 1; i < 255; i++) {
            String ip = subnet + i;
            try {
                Socket socket = new Socket();
                socket.connect(new java.net.InetSocketAddress(ip, port), 200);
                if (validateConnection(socket, code))
                    return socket;
                socket.close();
            } catch (IOException ignored) {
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