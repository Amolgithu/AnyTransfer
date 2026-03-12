package windowPanels;

import java.awt.BorderLayout;

import javax.swing.JFrame;
import javax.swing.JPanel;

public class MainWindow {
    public JFrame ff;

    public MainWindow() {

        ff = new JFrame("File Share ");

        ff.setLayout(new BorderLayout());
        // ff.add(new SenderPanel(this));
        setpanel(new DefaultPanel(this));

        ff.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        ff.setSize(500, 500);
        ff.setVisible(true);

    }

    public void setpanel(JPanel panel) {
        System.out.println("switched ui");
        ff.getContentPane().removeAll();
        ff.add(panel, BorderLayout.CENTER);
        ff.revalidate();
        ff.repaint();
    }

}