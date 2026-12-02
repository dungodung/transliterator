package org.filip.gui.swing;

import javax.swing.*;
import javax.swing.border.*;

import org.filip.core.Parser;

import java.awt.*;
import java.awt.event.*;

/**
 * TODO comment me
 */
public class Version extends JDialog implements ActionListener
{
	private static final long serialVersionUID = 1L;
	JPanel main = new JPanel(new BorderLayout());
	static final String verzija = "1.3.7alpha";
	static JPanel mane = new JPanel(new GridBagLayout());
	static String ver="Verzija: ";
	static JLabel ime=new JLabel("Transliterator");
	static JLabel verz=new JLabel("<html><b><font color=\"red\">"+ver+verzija+"</font></b></html>");
	static JLabel devel=new JLabel("Glavni programer: Filip Maljkovi\u0107");
	static String ost="Hvala: Jomu (RzBrzotrz), ";
	static JLabel ostali=new JLabel(ost+"SpeedyGonsales");
	static String hva="Ka\u0161ter, \u0110or\u0111e Staki\u0107, Goran Obradovi\u0107, ";
	static JLabel hvala1=new JLabel(hva+"Elephantus");
	static JLabel hvala2=new JLabel("Sa\u0161a Stefanovi\u0107, Brane Jovanovi\u0107, Jovan Vukovi\u0107...");
	static JButton cancel=new JButton("Zatvori");
	public Version(JFrame fra, boolean boo)
	{
		super(fra, boo);
		cancel.setActionCommand("Zatvori");
		cancel.setToolTipText("Zatvori prozor");
		cancel.setMnemonic('Z');
		main.add("Center", mane);
		mane.setBorder(new CompoundBorder(new TitledBorder(null, ver, TitledBorder.LEFT, TitledBorder.TOP), new EmptyBorder(2,2,2,2)));
		mane.add(ime, new GridBagConstraints(0,0,1,1,0,0,GridBagConstraints.CENTER, GridBagConstraints.NONE, new Insets(5,5,5,3),0,0));
		mane.add(verz,new GridBagConstraints(0,1,1,1,0,0,GridBagConstraints.CENTER,GridBagConstraints.NONE, new Insets(5,5,5,3),0,0));
		mane.add(devel,new GridBagConstraints(0,2,1,1,0,0,GridBagConstraints.CENTER,GridBagConstraints.NONE, new Insets(5,5,5,3),0,0));
		mane.add(ostali,new GridBagConstraints(0,3,1,1,0,0,GridBagConstraints.CENTER,GridBagConstraints.NONE, new Insets(5,5,5,3),0,0));
		mane.add(hvala1,new GridBagConstraints(0,4,1,1,0,0,GridBagConstraints.CENTER,GridBagConstraints.NONE, new Insets(5,5,5,3),0,0));
		mane.add(hvala2,new GridBagConstraints(0,5,1,1,0,0,GridBagConstraints.CENTER,GridBagConstraints.NONE, new Insets(5,5,5,3),0,0));
		mane.add(cancel, new GridBagConstraints(0,6,1,1,0,0,GridBagConstraints.CENTER, GridBagConstraints.NONE, new Insets(5,5,5,3),0,0));
		cancel.addActionListener(this);
		this.setTitle(ver);
		this.setResizable(false);
		setContentPane(main);
	}
	public static void Interface()
	{
		if (Transliterator.ifon)
		{
			ver=Parser.lat2cir(ver, true, 0);
			ost=Parser.lat2cir(ost, true, 0);
			hva=Parser.lat2cir(hva, true, 0);
		} else
		{
			ver=Parser.cir2lat(ver, false);
			ost=Parser.cir2lat(ost, false);
			hva=Parser.cir2lat(hva, false);
		}
		verz.setText("<html><b><font color=\"red\">"+ver+verzija+"</font></b></html>");
		ostali.setText(ost+"SpeedyGonsales");
		hvala1.setText(hva+"Elephantus");
		mane.setBorder(new CompoundBorder(new TitledBorder(null, ver, TitledBorder.LEFT, TitledBorder.TOP), new EmptyBorder(2,2,2,2)));
	}
	public void actionPerformed(ActionEvent ae)
	{
		if(ae.getActionCommand().equals("Zatvori"))
			this.setVisible(false);
	}
}
