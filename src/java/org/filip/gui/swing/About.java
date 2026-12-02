package org.filip.gui.swing;

import javax.swing.*;
import javax.swing.border.*;

import org.filip.core.Parser;

import java.awt.*;
import java.awt.event.*;

/**
 * TODO comment me
 */
public class About extends JDialog implements ActionListener
{
	private static final long serialVersionUID = 1L;
	JPanel main = new JPanel(new BorderLayout());
	static JPanel mane = new JPanel(new GridBagLayout());
	static String title="O programu";
	static String str1="Objavljen je pod ";
	static String str2=" licencom.";
	static JLabel lab1=new JLabel("Ovo je program koji slu\u017Ei za transliteraciju");
	static JLabel lab2=new JLabel("iz latinice u \u0107irilicu i obrnuto.");
	static JLabel lab3=new JLabel("Program je po\u010Deo kao prost alat za konverziju iz");
	static JLabel lab4=new JLabel("latinice u \u0107irilicu za potrebe Vikipedije,");
	static JLabel lab5=new JLabel("ali se ubrzo razvio u znatno ve\u0107i projekat!");
	static JLabel lab6=new JLabel(str1+"GNU General Public License"+str2);
	static JButton cancel=new JButton("Zatvori");
	About(JFrame fra, boolean boo)
	{
		super(fra, boo);
		cancel.setActionCommand("Zatvori");
		cancel.setToolTipText("Zatvori prozor");
		cancel.setMnemonic('Z');
		main.add("Center", mane);
		mane.setBorder(new CompoundBorder(new TitledBorder(null, title, TitledBorder.LEFT, TitledBorder.TOP), new EmptyBorder(2,2,2,2)));
		mane.add(lab1, new GridBagConstraints(0,0,1,1,0,0,GridBagConstraints.CENTER, GridBagConstraints.NONE, new Insets(5,5,5,3),0,0));
		mane.add(lab2,new GridBagConstraints(0,1,1,1,0,0,GridBagConstraints.CENTER,GridBagConstraints.NONE, new Insets(5,5,5,3),0,0));
		mane.add(lab3,new GridBagConstraints(0,2,1,1,0,0,GridBagConstraints.CENTER,GridBagConstraints.NONE, new Insets(5,5,5,3),0,0));
		mane.add(lab4,new GridBagConstraints(0,3,1,1,0,0,GridBagConstraints.CENTER,GridBagConstraints.NONE, new Insets(5,5,5,3),0,0));
		mane.add(lab5,new GridBagConstraints(0,4,1,1,0,0,GridBagConstraints.CENTER,GridBagConstraints.NONE, new Insets(5,5,5,3),0,0));
		mane.add(lab6,new GridBagConstraints(0,5,1,1,0,0,GridBagConstraints.CENTER,GridBagConstraints.NONE, new Insets(5,5,5,3),0,0));
		mane.add(cancel, new GridBagConstraints(0,6,1,1,0,0,GridBagConstraints.CENTER, GridBagConstraints.NONE, new Insets(5,5,5,3),0,0));
		cancel.addActionListener(this);
		this.setTitle(title);
		this.setResizable(false);
		setContentPane(main);
	}
	public static void Interface()
	{
		if (Transliterator.ifon)
		{
			title=Parser.lat2cir(title, true, 0);
			str1=Parser.lat2cir(str1, true, 0);
			str2=Parser.lat2cir(str2, true, 0);
		} else
		{
			title=Parser.cir2lat(title, false);
			str1=Parser.cir2lat(str1, false);
			str2=Parser.cir2lat(str2, false);
		}
		lab6.setText(str1+"GNU General Public License"+str2);
		mane.setBorder(new CompoundBorder(new TitledBorder(null, title, TitledBorder.LEFT, TitledBorder.TOP), new EmptyBorder(2,2,2,2)));
	}
	public void actionPerformed(ActionEvent ae)
	{
		if(ae.getActionCommand().equals("Zatvori"))
			this.setVisible(false);
	}
}
