package org.example;

import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.nio.*;
import java.nio.channels.FileChannel;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

public class MyFrame extends Frame {
    public static void main(String[] args) {
        new MyFrame();
    }

    private int[] circles;
    private int circlesCount;

    public MyFrame() {
        this.circles = new int[1000];
        this.circlesCount = 0;

        Panel drawPanel = new Panel() {
            public void paint(Graphics graphics) {
                for (int i = 0; i < circles.length; i++) {
                    int[] decoded = PositionAndColor.decode(
                            MyFrame.this.circles[i]);
                    graphics.setColor(PositionAndColor.byteToColor(decoded[2]));
                    graphics.fillOval(decoded[0] - 5, decoded[1] - 5, 10, 10);
                }
            }
        };

        drawPanel.addMouseListener(
                new MouseAdapter() {
                    public void mouseClicked(MouseEvent event) {
                        MyFrame.this.circles[circlesCount++] = PositionAndColor.encode(
                                event.getX(),
                                event.getY(),
                                new Color(
                                        (int) (Math.random() * 255),
                                        (int) (Math.random() * 255),
                                        (int) (Math.random() * 255)));
                        drawPanel.repaint();
                    }
                });

        Panel actionPanel = new Panel();

        Button loadButton = new Button("Load");
        Button saveButton = new Button("Save");

        actionPanel.setLayout(new FlowLayout());
        actionPanel.add(loadButton);
        actionPanel.add(saveButton);

        this.setLayout(new BorderLayout());
        this.add(actionPanel, BorderLayout.SOUTH);
        this.add(drawPanel, BorderLayout.CENTER);

        this.setSize(500, 500);
        this.setVisible(true);

        this.addWindowListener(
                new WindowAdapter() {
                    @Override
                    public void windowClosing(WindowEvent event) {
                        System.exit(0);
                    }
                });

        loadButton.addActionListener(
                new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent event) {
                        drawPanel.repaint();
                        try (FileChannel fileChannel = FileChannel.open(
                                Path.of("circles.bin"),
                                StandardOpenOption.READ)) {
                            long size = fileChannel.size();
                            ByteBuffer byteBuffer = ByteBuffer.allocate((int) size);
                            fileChannel.read(byteBuffer);
                            byteBuffer.flip();
                            MyFrame.this.circlesCount = byteBuffer.getInt();
                            MyFrame.this.circles = new int[MyFrame.this.circlesCount];
                            for (int i = 0; i < MyFrame.this.circlesCount; i++) {
                                MyFrame.this.circles[i] = byteBuffer.getInt();
                            }
                        } catch (IOException e) {
                            e.printStackTrace();
                        }
                    }
                });

        saveButton.addActionListener(
                new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent event) {
                        try (FileChannel fileChannel = FileChannel.open(
                                Path.of("circles.bin"),
                                StandardOpenOption.CREATE,
                                StandardOpenOption.WRITE)) {
                            ByteBuffer byteBuffer = ByteBuffer.allocate(
                                    Integer.BYTES * (1 + MyFrame.this.circles.length));
                            byteBuffer.putInt(MyFrame.this.circlesCount);
                            for (int element : MyFrame.this.circles) {
                                byteBuffer.putInt(element);
                            }
                            byteBuffer.flip();
                            fileChannel.write(byteBuffer);
                        } catch (IOException e) {
                            e.printStackTrace();
                        }
                    }
                });
    }
}