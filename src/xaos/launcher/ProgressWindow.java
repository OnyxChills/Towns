package xaos.launcher;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GraphicsEnvironment;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.SwingUtilities;

/** Shows how far the upscaling is, with a button to play without it. */
final class ProgressWindow implements Upscaler.Progress {

    private JFrame frame;
    private JProgressBar bar;
    private volatile boolean skipped;

    ProgressWindow(String title) {
        if (GraphicsEnvironment.isHeadless()) {
            return;
        }
        SwingUtilities.invokeLater(() -> show(title));
    }

    private void show(String title) {
        bar = new JProgressBar();
        bar.setIndeterminate(true);
        bar.setPreferredSize(new Dimension(400, 20));
        JButton skip = new JButton("Skip for now");
        skip.addActionListener(e -> skipped = true);
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(skip, BorderLayout.EAST);

        JPanel panel = new JPanel(new BorderLayout(0, 14));
        panel.setBorder(BorderFactory.createEmptyBorder(18, 20, 16, 20));
        panel.add(new JLabel("<html>Making the original art sharper for large screens.<br>"
                + "This takes a few minutes and is only needed once.</html>"), BorderLayout.NORTH);
        panel.add(bar, BorderLayout.CENTER);
        panel.add(bottom, BorderLayout.SOUTH);

        frame = new JFrame(title);
        frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                skipped = true;
            }
        });
        frame.add(panel);
        frame.pack();
        frame.setSize(Math.max(frame.getWidth(), 440), frame.getHeight());
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    @Override
    public boolean update(int done, int total) {
        SwingUtilities.invokeLater(() -> {
            if (bar != null) {
                bar.setIndeterminate(false);
                bar.setMaximum(total);
                bar.setValue(done);
            }
        });
        return !skipped;
    }

    void close() {
        SwingUtilities.invokeLater(() -> {
            if (frame != null) {
                frame.dispose();
            }
        });
    }
}
