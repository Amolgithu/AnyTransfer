package windowPanels;

import javax.swing.JButton;
import javax.swing.JPanel;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class DefaultPanel extends JPanel {

    public DefaultPanel(MainWindow w) {

        setLayout(new BorderLayout());
        setBackground(Color.red);

        JPanel downpanel = new JPanel();
        downpanel.setLayout(new BorderLayout());
        JButton setDefaultStoreLoc = new JButton("Set Default Store Location");
        downpanel.add(setDefaultStoreLoc, BorderLayout.LINE_END);
        add(downpanel, BorderLayout.PAGE_END);

        JPanel Centerpanel = new JPanel();
        Centerpanel.setLayout(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = 0;
        c.insets = new Insets(0, 0, 40, 0);
        JButton Sender = new JButton("Sender");
        Centerpanel.add(Sender, c);
        Sender.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                w.setpanel(new SenderPanel(w));
            }
        });

        c.gridy = 1;
        JButton Reciever = new JButton("Reciever");
        Centerpanel.add(Reciever, c);

        Reciever.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                w.setpanel(new ReciverPanel());
            }
        });
        add(Centerpanel, BorderLayout.CENTER);
    }

}
