package org.filip.gui.swing;

import javax.swing.*;
import javax.swing.border.*;

import org.filip.core.Parser;


import java.awt.*;
import java.awt.event.*;

/**
 * TODO comment me
 */
public class Options extends JDialog implements ActionListener
{
	private static final long serialVersionUID = 1L;
	JPanel main = new JPanel(new BorderLayout());
	JPanel setting = new JPanel(new GridLayout());
	static JPanel settings = new JPanel(new GridBagLayout());
	JPanel buttons = new JPanel(new GridBagLayout());
	JRadioButton[] rb1= new JRadioButton[2];
	JRadioButton[] rb2 = new JRadioButton[2];
	JRadioButton[] rb3 = new JRadioButton[2];
	JRadioButton[] rb4 = new JRadioButton[2];
	ButtonGroup bg1 = new ButtonGroup();
	ButtonGroup bg2 = new ButtonGroup();
	ButtonGroup bg3 = new ButtonGroup();
	ButtonGroup bg4 = new ButtonGroup();
	ButtonGroup bgch = new ButtonGroup();
	static String da = "da";
	static String ne = "ne";
	static String prof=", profesionalna (sporo)";
	static String poslebr=", ali samo posle brojeva";
	static String[] cblist1 ={"{{ }}","[[ ]]","(( ))","<< >>"};
	static String[] cblist2 ={da,da+prof,ne};
	static String[] cblist3 ={da,da+poslebr,ne};
	JComboBox cb1=new JComboBox(cblist1);
	static JComboBox cb2=new JComboBox(cblist2);
	static JComboBox cb3=new JComboBox(cblist3);
	JCheckBox[] chbox = new JCheckBox[1];
	static String title = "Pode\u0161avanja";
	static String dj1="Pretvaraj ";
	static String dj2=" kao:";
	static JLabel djlabel=new JLabel(dj1+"dj"+dj2);
	JLabel djopt1=new JLabel("\u0434\u0458");
	JLabel djopt2=new JLabel("\u0452");
	static JLabel rimlabel=new JLabel("Podr\u0161ka za rimske brojeve:");
	static JLabel daopt1 =new JLabel(da);
	static JLabel neopt1 =new JLabel(ne);
	static JLabel daopt2 =new JLabel(da);
	static JLabel neopt2 =new JLabel(ne);
	static String ascii1="Pretvaraj u ";
	static String ascii2=" latinicu:";
	static JLabel asciilabel=new JLabel(ascii1+"ASCII"+ascii2);
	static JLabel iflabel=new JLabel("Pismo interfejsa:");
	static JLabel ifopt1=new JLabel("latinica");
	static JLabel ifopt2=new JLabel("\u0107irilica");
	static JLabel xqwylabel=new JLabel("Konvertuj re\u010Di sa stranim slovima:");
	static JLabel nedirati=new JLabel("Transliteracija se ne vr\u0161i izme\u0111u karaktera :");
	static JLabel notoucheck=new JLabel("Vr\u0161i se");
	static JLabel silabel=new JLabel("Podr\u0161ka za SI jedinice:");
	static JButton ok=new JButton("Podesi");
	static JButton cancel=new JButton("Zatvori");
	Timer tim;
	Options(JFrame fra, boolean boo)
	{
		super(fra, boo);
		ok.setActionCommand("Prihvati");
		cancel.setActionCommand("Zatvori");
		ok.setToolTipText("Sa\u010Duvaj promene");
		cancel.setToolTipText("Zatvori bez sa\u010Duvavanja");
		ok.setMnemonic('P');
		cancel.setMnemonic('Z');
		setting.add("North", settings);
		main.add("Center", setting);
		main.add("South", buttons);
		chbox[0] = new JCheckBox();
		/*chbox[0].setActionCommand("Ne vrsi se");
		chbox[0].addActionListener(this);*/
		chbox[0].setMnemonic('N');
		chbox[0].setSelected(false);
		tim=new Timer(10, new ActionListener()
		{
			public void actionPerformed(ActionEvent ae)
			{
				if (chbox[0].isSelected())
					cb1.setEnabled(false);
				else cb1.setEnabled(true);
				repaint();
			}
		});
		tim.start();
		settings.setBorder(new CompoundBorder(new TitledBorder(null, title, TitledBorder.LEFT, TitledBorder.TOP), new EmptyBorder(2,2,2,2)));
		for(int i=0; i<2; i++)
		{
			rb1[i] = new JRadioButton(); rb2[i] = new JRadioButton();
			rb3[i] = new JRadioButton(); rb4[i] = new JRadioButton();
			bg1.add(rb1[i]);  bg2.add(rb2[i]);  bg3.add(rb3[i]);  bg4.add(rb4[i]);
			settings.add(rb1[i], new GridBagConstraints(2*(i+1),0,1,1,0,0,GridBagConstraints.WEST, GridBagConstraints.NONE, new Insets(5,5,5,3),0,0));
			settings.add(rb2[i], new GridBagConstraints(2*(i+1),2,1,1,0,0,GridBagConstraints.WEST, GridBagConstraints.NONE, new Insets(5,5,5,3),0,0));
			settings.add(rb3[i], new GridBagConstraints(2*(i+1),3,1,1,0,0,GridBagConstraints.WEST, GridBagConstraints.NONE, new Insets(5,5,5,3),0,0));
			settings.add(rb4[i], new GridBagConstraints(2*(i+1),4,1,1,0,0,GridBagConstraints.WEST, GridBagConstraints.NONE, new Insets(5,5,5,3),0,0));
		}
		rb1[0].setSelected(true);  rb2[1].setSelected(true);
		rb3[0].setSelected(true);  rb4[1].setSelected(true);
		settings.add(djlabel, new GridBagConstraints(0,0,2,1,0,0,GridBagConstraints.EAST, GridBagConstraints.NONE, new Insets(5,5,5,3),0,0));
		settings.add(djopt1,new GridBagConstraints(3,0,1,1,0,0,GridBagConstraints.WEST,GridBagConstraints.NONE, new Insets(5,5,5,3),0,0));
		settings.add(djopt2,new GridBagConstraints(5,0,1,1,0,0,GridBagConstraints.WEST,GridBagConstraints.NONE, new Insets(5,5,5,3),0,0));
		settings.add(rimlabel,new GridBagConstraints(0,1,2,1,0,0,GridBagConstraints.EAST,GridBagConstraints.NONE, new Insets(5,5,5,3),0,0));
		settings.add(cb2,new GridBagConstraints(2,1,4,1,0,0,GridBagConstraints.WEST,GridBagConstraints.NONE, new Insets(5,5,5,3),0,0));
		settings.add(asciilabel,new GridBagConstraints(0,2,2,1,0,0,GridBagConstraints.EAST,GridBagConstraints.NONE, new Insets(5,5,5,3),0,0));
		settings.add(daopt1,new GridBagConstraints(3,2,1,1,0,0,GridBagConstraints.WEST,GridBagConstraints.NONE, new Insets(5,5,5,3),0,0));
		settings.add(neopt1,new GridBagConstraints(5,2,1,1,0,0,GridBagConstraints.WEST,GridBagConstraints.NONE, new Insets(5,5,5,3),0,0));
		settings.add(iflabel,new GridBagConstraints(0,3,2,1,0,0,GridBagConstraints.EAST,GridBagConstraints.NONE, new Insets(5,5,5,3),0,0));
		settings.add(ifopt1,new GridBagConstraints(3,3,1,1,0,0,GridBagConstraints.WEST,GridBagConstraints.NONE, new Insets(5,5,5,3),0,0));
		settings.add(ifopt2,new GridBagConstraints(5,3,1,1,0,0,GridBagConstraints.WEST,GridBagConstraints.NONE, new Insets(5,5,5,3),0,0));
		settings.add(xqwylabel,new GridBagConstraints(0,4,2,1,0,0,GridBagConstraints.EAST,GridBagConstraints.NONE, new Insets(5,5,5,3),0,0));
		settings.add(daopt2,new GridBagConstraints(3,4,1,1,0,0,GridBagConstraints.WEST,GridBagConstraints.NONE, new Insets(5,5,5,3),0,0));
		settings.add(neopt2,new GridBagConstraints(5,4,1,1,0,0,GridBagConstraints.WEST,GridBagConstraints.NONE, new Insets(5,5,5,3),0,0));
		settings.add(nedirati,new GridBagConstraints(0,5,2,1,0,0,GridBagConstraints.EAST,GridBagConstraints.NONE, new Insets(5,5,5,3),0,0));
		settings.add(cb1,new GridBagConstraints(2,5,2,1,0,0,GridBagConstraints.WEST,GridBagConstraints.NONE, new Insets(5,5,5,3),0,0));
		settings.add(chbox[0],new GridBagConstraints(4,5,1,1,0,0,GridBagConstraints.WEST,GridBagConstraints.NONE, new Insets(5,5,5,3),0,0));
		settings.add(notoucheck,new GridBagConstraints(5,5,1,1,0,0,GridBagConstraints.WEST,GridBagConstraints.NONE, new Insets(5,5,5,3),0,0));
		settings.add(silabel,new GridBagConstraints(0,6,2,1,0,0,GridBagConstraints.EAST,GridBagConstraints.NONE, new Insets(5,5,5,3),0,0));
		settings.add(cb3,new GridBagConstraints(2,6,4,1,0,0,GridBagConstraints.WEST,GridBagConstraints.NONE, new Insets(5,5,5,3),0,0));
		buttons.add(ok, new GridBagConstraints(0,0,1,1,0,0,GridBagConstraints.EAST, GridBagConstraints.NONE, new Insets(5,5,5,3),0,0));
		buttons.add(cancel, new GridBagConstraints(1,0,1,1,0,0,GridBagConstraints.WEST, GridBagConstraints.NONE, new Insets(5,5,5,3),0,0));
		ok.addActionListener(this);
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
			dj1=Parser.lat2cir(dj1, true, 0);
			dj2=Parser.lat2cir(dj2, true, 0);
			ascii1=Parser.lat2cir(ascii1, true, 0);
			ascii2=Parser.lat2cir(ascii2, true, 0);
			da=Parser.lat2cir(da, true, 0);
			ne=Parser.lat2cir(ne, true, 0);
			prof=Parser.lat2cir(prof, true, 0);
			poslebr=Parser.lat2cir(poslebr, true, 0);
		} else
		{
			title=Parser.cir2lat(title, false);
			dj1=Parser.cir2lat(dj1, false);
			dj2=Parser.cir2lat(dj2, false);
			ascii1=Parser.cir2lat(ascii1, false);
			ascii2=Parser.cir2lat(ascii2, false);
			da=Parser.cir2lat(da, false);
			ne=Parser.cir2lat(ne, false);
			prof=Parser.cir2lat(prof, false);
			poslebr=Parser.cir2lat(poslebr, false);
		}
		djlabel.setText(dj1+"dj"+dj2);
		asciilabel.setText(ascii1+"ASCII"+ascii2);
		settings.setBorder(new CompoundBorder(new TitledBorder(null, title, TitledBorder.LEFT, TitledBorder.TOP), new EmptyBorder(2,2,2,2)));
		daopt1.setText(da);  neopt1.setText(ne); daopt2.setText(da); neopt2.setText(ne);
		cb2.removeAllItems();
		String[] lista1 = new String[3];
		lista1[0] = da;
		lista1[1] = da + prof;
		lista1[2] = ne;
		for (int i=0;i < lista1.length; i++) {
			cb2.addItem(lista1[i]);
		}
		cb3.removeAllItems();
		String[] lista2 = new String[3];
		lista2[0] = da;
		lista2[1] = da + poslebr;
		lista2[2] = ne;
		for (int i=0;i < lista2.length; i++) {
			cb3.addItem(lista2[i]);
		}
	}
	public void actionPerformed(ActionEvent ae)
	{
		if(ae.getActionCommand().equals("Prihvati"))
		{
			if (rb1[1].isSelected())
				Transliterator.djon=true;
			else if (rb1[0].isSelected())
				Transliterator.djon=false;
			if(cb2.getSelectedIndex()==0)
				Transliterator.rimint=0;
			else if (cb2.getSelectedIndex()==1)
				Transliterator.rimint=1;
			else if (cb2.getSelectedIndex()==2)
				Transliterator.rimint=2;
			if(cb3.getSelectedIndex()==0)
				Transliterator.siint=0;
			else if (cb3.getSelectedIndex()==1)
				Transliterator.siint=1;
			else if (cb3.getSelectedIndex()==2)
				Transliterator.siint=2;
			if (rb2[0].isSelected())
				Transliterator.asc=true;
			else if (rb2[1].isSelected())
				Transliterator.asc=false;
			if (rb4[0].isSelected())
				Transliterator.xqwy=true;
			else if (rb4[1].isSelected())
				Transliterator.xqwy=false;
			if (chbox[0].isSelected())
				Transliterator.touchex=true;
			else
			{
				Transliterator.touchex=false;
				if(cb1.getSelectedIndex()==0)
				{
					Parser.parse1 = "{";
					Parser.parse2 = "}";
				} else if(cb1.getSelectedIndex()==1)
				{
					Parser.parse1 = "\\[";
					Parser.parse2 = "\\]";
				} else if(cb1.getSelectedIndex()==2)
				{
					Parser.parse1 = "(";
					Parser.parse2 = ")";
				} else if(cb1.getSelectedIndex()==3)
				{
					Parser.parse1 = "<";
					Parser.parse2 = ">";
				}
			}
			this.setVisible(false);
			if (rb3[1].isSelected())
			{
				Transliterator.ifon=true;
				Interface.work(true);
			}
			else if (rb3[0].isSelected())
			{
				Transliterator.ifon=false;
				Interface.work(false);
			}
		}
		if(ae.getActionCommand().equals("Zatvori"))
			this.setVisible(false);
	}
}