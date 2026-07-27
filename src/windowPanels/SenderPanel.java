package windowPanels;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.util.Random;

import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;

import windowPanels.ConnectionHandle.SenderSide;

public class SenderPanel extends JPanel {

    public JLabel Code;
    public File selectedFile;
    private String code;

    private static final String ALPHANUMERIC_CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
    private static final int LENGTH = 6;

    private Thread Senderthreadp;

    public static String generateRandomString(int length) {
        Random random = new Random();
        StringBuilder sb = new StringBuilder(length);

        for (int i = 0; i < length; i++) {
            int randomIndex = random.nextInt(ALPHANUMERIC_CHARS.length());
            sb.append(ALPHANUMERIC_CHARS.charAt(randomIndex));
        }

        return sb.toString();
    }

    public SenderPanel(MainWindow w) {

        setLayout(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();

        Insets ins = new Insets(0, 0, 50, 0);

        c.gridx = 0;
        c.gridy = 0;
        c.insets = ins;
        Code = new JLabel("Your Code : ");
        add(Code, c);

        c.gridy = 1;
        ins.bottom = 20;
        JLabel fileloc = new JLabel();
        add(fileloc, c);

        c.gridy = 3;
        JLabel message = new JLabel();
        add(message, c);

        c.gridy = 4;
        JProgressBar pb = new JProgressBar(0, 100);
        pb.setPreferredSize(new Dimension(250, 20));
        pb.setStringPainted(true);
        pb.setValue(0);
        add(pb, c);

        c.gridy = 2;
        JButton browsefile = new JButton("BrowseFile");
        browsefile.addActionListener(new ActionListener() {

            @Override
            public void actionPerformed(ActionEvent e) {
                JFileChooser chooser = new JFileChooser();
                int retval = chooser.showOpenDialog(w.ff);
                if (retval == JFileChooser.APPROVE_OPTION) {

                    selectedFile = chooser.getSelectedFile();
                    fileloc.setForeground(Color.green);
                    fileloc.setText("Selected File : " + selectedFile.getAbsolutePath());

                    code = generateRandomString(6);
                    Code.setText(code);

                    Senderthreadp = new Thread(() -> new SenderSide(code, selectedFile, pb));
                    Senderthreadp.start();
                    System.out.println("Thread Started for sender");

                    message.setForeground(Color.green);
                    message.setText("File selected and server is online try to enter code on reciever side !!");

                } else {
                    fileloc.setForeground(Color.red);
                    fileloc.setText("Select a Valid File !!!!");
                }
            }

        });
        add(browsefile, c);

    }

}
