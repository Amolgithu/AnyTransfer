package windowPanels;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JTextArea;

import windowPanels.ConnectionHandle.ReceiverSide;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class ReciverPanel extends JPanel {

    Thread reciverthread;

    public ReciverPanel(String Defaultloc) {

        Insets ins = new Insets(0, 0, 0, 0);
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = ins;
        setLayout(new GridBagLayout());

        gc.gridx = 0;
        gc.gridy = 0;
        ins.bottom = 20;
        add(new JLabel("Enter Your Code : "), gc);

        ins.bottom = 50;
        gc.gridy = 1;
        JTextArea enterCode = new JTextArea(1, 10);
        add(enterCode, gc);

        gc.gridy = 3;
        JLabel message = new JLabel();
        add(message, gc);

        gc.gridy = 4;
        JProgressBar pb = new JProgressBar(0, 100);
        pb.setPreferredSize(new Dimension(250, 20));
        pb.setStringPainted(true);
        pb.setValue(0);
        add(pb, gc);

        gc.gridy = 2;
        JButton Recieve = new JButton("Recieve");
        Recieve.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {

                if (!enterCode.getText().isEmpty()) {

                    reciverthread = new Thread(() -> new ReceiverSide(enterCode.getText(),
                            Defaultloc + "\\", pb));
                    reciverthread.start();
                    System.out.println("Thread started for reciever side");

                    message.setForeground(Color.green);
                    message.setText("Checking for sender if found file will be in the folder shortly!!");
                } else {
                    message.setForeground(Color.red);
                    message.setText("Enter valid Code !!!");
                }

            }
        });
        add(Recieve, gc);
    }

}
