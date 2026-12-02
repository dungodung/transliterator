package org.filip.gui.swing;

import javax.swing.*;
import javax.swing.border.*;

import org.filip.core.Parser;


import java.awt.*;
import java.awt.event.*;

/**
 * TODO comment me
 */
public class Help extends JDialog implements ActionListener
{
	private static final long serialVersionUID = 1L;
	JPanel main = new JPanel(new BorderLayout());
	static JPanel mane = new JPanel(new GridBagLayout());
	static String title="Pomo\u0107";
	static JLabel pomoc=new JLabel("Za sada nema pomo\u0107i!");
	static JButton cancel=new JButton("Zatvori");
	public Help(JFrame fra, boolean boo)
	{
		super(fra, boo);
		cancel.setActionCommand("Zatvori");
		cancel.setToolTipText("Zatvori prozor");
		cancel.setMnemonic('Z');
		main.add("Center", mane);
		mane.setBorder(new CompoundBorder(new TitledBorder(null, title, TitledBorder.LEFT, TitledBorder.TOP), new EmptyBorder(2,2,2,2)));
		mane.add(pomoc, new GridBagConstraints(0,0,1,1,0,0,GridBagConstraints.CENTER, GridBagConstraints.NONE, new Insets(5,5,5,3),0,0));
		mane.add(cancel, new GridBagConstraints(0,1,1,1,0,0,GridBagConstraints.CENTER, GridBagConstraints.NONE, new Insets(5,5,5,3),0,0));
		cancel.addActionListener(this);
		this.setTitle(title);
		this.setResizable(false);
		setContentPane(main);
	}
	public static void Interface()
	{
		if (Transliterator.ifon)
			title = Parser.lat2cir(title, true, 0);
		else title = Parser.cir2lat(title, false);
		mane.setBorder(new CompoundBorder(new TitledBorder(null, title, TitledBorder.LEFT, TitledBorder.TOP), new EmptyBorder(2,2,2,2)));
	}
	public void actionPerformed(ActionEvent ae)
	{
		if(ae.getActionCommand().equals("Zatvori"))
			this.setVisible(false);
	}
}
