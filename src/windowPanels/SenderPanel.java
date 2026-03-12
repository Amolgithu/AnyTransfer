package windowPanels;

import java.awt.Color;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;

import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class SenderPanel extends JPanel {

    public JLabel Code;
    public File selectedFile;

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
                } else {
                    fileloc.setForeground(Color.red);
                    fileloc.setText("Select a Valid File !!!!");
                }
            }

        });
        add(browsefile, c);

    }

}
