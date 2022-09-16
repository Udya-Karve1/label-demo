package com.label.form;

import javax.swing.JFrame;
import javax.swing.JOptionPane;

public class PopupFrame
{
	public static void show() {
		System.setProperty("java.awt.headless", "false");
		String str = "The part number is not found in the approved parts list. Please take the parts to the Trouble Table. This job will be cancelled";
        JFrame jFrame = new JFrame();
        JOptionPane.showMessageDialog(jFrame,str);
    }
}