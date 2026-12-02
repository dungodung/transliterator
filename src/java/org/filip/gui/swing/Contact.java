package org.filip.gui.swing;

import javax.swing.*;
import javax.swing.border.*;

import org.filip.core.Parser;


import java.awt.*;
import java.awt.event.*;
import java.io.IOException;

/**
 * TODO comment me
 */
public class Contact extends JDialog implements ActionListener, MouseListener
{
	private static final long serialVersionUID = 1L;
	JPanel main = new JPanel(new BorderLayout());
	static JPanel mane = new JPanel(new GridBagLayout());
	static String url1="mailto:dungodung@vikimedija.org?subject=O Transliteratoru";
	String url2="http://filip.zbrka.net/java/";
	String url3="https://www.hosted-projects.com/trac/vikimedijasr/razno/timeline";
	static String title="Kontakt";
	static JLabel pemail=new JLabel("e-mail:");
	static JLabel psajt=new JLabel("sajt:");
	static JLabel ptrac=new JLabel("trac:");
	JLabel email=new JLabel("<html><font size=3><a href=\""+url1+"\">dungodung@vikimedija.org</a></font></html>");
	JLabel sajt=new JLabel("<html><font size=3><a href=\""+url2+"\">"+url2+"</a></font></html>");
	JLabel trac=new JLabel("<html><font size=3><a href=\""+url3+"\">"+url3+"</a></font></html>");
	static JButton cancel=new JButton("Zatvori");
	public Contact(JFrame fra, boolean boo)
	{
		super(fra, boo);
		cancel.setActionCommand("Zatvori");
		cancel.setToolTipText("Zatvori prozor");
		cancel.setMnemonic('Z');
		email.setCursor (new Cursor (Cursor.HAND_CURSOR));
		sajt.setCursor (new Cursor (Cursor.HAND_CURSOR));
		trac.setCursor (new Cursor (Cursor.HAND_CURSOR));
		main.add("Center", mane);
		mane.setBorder(new CompoundBorder(new TitledBorder(null, title, TitledBorder.LEFT, TitledBorder.TOP), new EmptyBorder(2,2,2,2)));
		mane.add(pemail,new GridBagConstraints(0,0,1,1,0,0,GridBagConstraints.EAST,GridBagConstraints.NONE, new Insets(5,5,5,3),0,0));
		mane.add(psajt,new GridBagConstraints(0,1,1,1,0,0,GridBagConstraints.EAST,GridBagConstraints.NONE, new Insets(5,5,5,3),0,0));
		mane.add(ptrac,new GridBagConstraints(0,2,1,1,0,0,GridBagConstraints.EAST,GridBagConstraints.NONE, new Insets(5,5,5,3),0,0));
		mane.add(email,new GridBagConstraints(1,0,1,1,0,0,GridBagConstraints.WEST,GridBagConstraints.NONE, new Insets(5,5,5,3),0,0));
		mane.add(sajt,new GridBagConstraints(1,1,1,1,0,0,GridBagConstraints.WEST,GridBagConstraints.NONE, new Insets(5,5,5,3),0,0));
		mane.add(trac,new GridBagConstraints(1,2,1,1,0,0,GridBagConstraints.WEST,GridBagConstraints.NONE, new Insets(5,5,5,3),0,0));
		mane.add(cancel, new GridBagConstraints(1,3,1,1,0,0,GridBagConstraints.CENTER, GridBagConstraints.NONE, new Insets(5,5,5,3),0,0));
		cancel.addActionListener(this);
		email.addMouseListener(new openbrowser1());
		sajt.addMouseListener(new openbrowser2());
		trac.addMouseListener(new openbrowser3());
		this.setTitle(title);
		this.setResizable(false);
		setContentPane(main);
	}
	public static void Interface()
	{
		if (Transliterator.ifon)
			title=Parser.lat2cir(title, true, 0);
		else title=Parser.cir2lat(title, false);
		mane.setBorder(new CompoundBorder(new TitledBorder(null, title, TitledBorder.LEFT, TitledBorder.TOP), new EmptyBorder(2,2,2,2)));
	}
	public void actionPerformed(ActionEvent ae)
	{
		if(ae.getActionCommand().equals("Zatvori"))
			this.setVisible(false);
	}
	public void mouseClicked(MouseEvent e) {}
	public void mousePressed(MouseEvent e) {}
	public void mouseReleased(MouseEvent e) {}
	public void mouseEntered(MouseEvent e) {}
	public void mouseExited(MouseEvent e) {}
	class openbrowser1 extends MouseAdapter
	{
		public void mouseClicked(MouseEvent e){OpenBrowser();}
		private void OpenBrowser()
		{
			try {Browser.openURL(url1);}
			catch (IOException ex) {ex.printStackTrace();}
		}
	}
	class openbrowser2 extends MouseAdapter
	{
		public void mouseClicked(MouseEvent e){OpenBrowser();}
		private void OpenBrowser()
		{
			try {Browser.openURL(url2);}
			catch (IOException ex) {ex.printStackTrace();}
		}
	}
	class openbrowser3 extends MouseAdapter
	{
		public void mouseClicked(MouseEvent e){OpenBrowser();}
		private void OpenBrowser()
		{
			try {Browser.openURL(url3);}
			catch (IOException ex) {ex.printStackTrace();}
		}
	}
}
