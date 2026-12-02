package org.filip.gui.swing;

import org.filip.core.Parser;

import java.awt.*;
import java.awt.event.*;
import java.io.*;

import javax.swing.JButton;
import javax.swing.JEditorPane;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.KeyStroke;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;

/**
 * TODO comment me
 */
public class Transliterator extends JFrame implements ActionListener, MouseListener
{
	private static final long serialVersionUID = 1L;
	static Options option;
	static Version version;
	static Contact contact;
	static Help help;
	static About about;
	static int siint=0;             // varijanta podrske za SI jedinice
	static int rimint=0;            // varijanta podrske za rimske brojeve
	static boolean djon=false;      // za razlikovanje toga kako se dj konvertuje
	static boolean asc=false;       // da li cirilicu u aski ili ne
	static boolean ifon=false;      // regulise konverziju samog interfejsa
	static boolean xqwy=false;      // da li konvertovati reci sa stranim slovima
	static boolean touchex=false;   // da li ima podrske za obelezene izuzetke ({{ }})
	static JLabel input = new JLabel("Unos:"), output = new JLabel("Rezultat:");
	//static JTextArea pane1 = new JTextArea(80,60), pane2 = new JTextArea(80,60);
	static JEditorPane pane1=new JEditorPane();
	static JEditorPane pane2=new JEditorPane();
	JScrollPane sc1=new JScrollPane(pane1), sc2=new JScrollPane(pane2);
	static JButton convert1 = new JButton("Latinica \u2192 \u0106irilica");
	static JButton convert2 = new JButton("\u0106irilica \u2192 Latinica");
	static JPanel mane = new JPanel();
	static String trans="Transliterator";
	static Filefilter filter=new Filefilter();
	final JFileChooser fcopen = new JFileChooser(), fcsave = new JFileChooser();
	JPopupMenu popup1 = new JPopupMenu(), popup2 = new JPopupMenu();
	static JMenuItem kat = new JMenuItem("Iseci"), kopi1 = new JMenuItem("Kopiraj");
	static JMenuItem kopi2 = new JMenuItem("Kopiraj"), pejst = new JMenuItem("Prenesi");
	static JMenu file=new JMenu(), edit=new JMenu(), helpmenu=new JMenu();
	static JMenuItem msave=new JMenuItem(), mopen=new JMenuItem(), options=new JMenuItem();
	static JMenuItem exit=new JMenuItem(), clear=new JMenuItem(), cut=new JMenuItem();
	static JMenuItem copy=new JMenuItem(), paste=new JMenuItem(), versionmenu=new JMenuItem();
	static JMenuItem contactmenu=new JMenuItem(), aboutmenu=new JMenuItem(), helpi=new JMenuItem();
	MouseListener p1 = new PopupListener1(), p2 = new PopupListener2();
	public Transliterator()
	{
		convert1.setActionCommand("Lat->Cir");
		convert2.setActionCommand("Cir->Lat");
		convert1.setToolTipText("Pretvori iz latinice u \u0107irilicu!");
		convert2.setToolTipText("Pretvori iz \u0107irilice u latinicu!");
		convert1.setMnemonic('a');
		convert2.setMnemonic('i');
		pane2.setEditable(false);
		/*pane2.setWrapStyleWord(true);  pane2.setLineWrap(true);
		pane1.setWrapStyleWord(true);  pane1.setLineWrap(true);*/
		pane1.setCaretColor(new Color(0x0000ff));
		pane1.setDragEnabled(true);
		pane1.setFocusable(true);
		filter.addExtension("txt");
		filter.setDescription("Tekstualni dokumekti");
		fcsave.setFileFilter(filter);
		popup();
		menu();
		setContentPane(mane);
		this.setTitle(trans);
		setIconImage(Toolkit.getDefaultToolkit().createImage(Transliterator.class.getResource("icon.gif")));
		mane.setLayout(new GridBagLayout());
		mane.setBorder(new CompoundBorder(new TitledBorder(null, trans, TitledBorder.LEFT, TitledBorder.TOP), new EmptyBorder(2,2,2,2))); //5,5,5,5
		mane.add(input,new GridBagConstraints(0,0,1,1,30,0,GridBagConstraints.EAST, GridBagConstraints.NONE, new Insets(5,0,0,5),0,0));
		mane.add(sc1,new GridBagConstraints(1,0,2,3,80,60,GridBagConstraints.WEST, GridBagConstraints.BOTH, new Insets(5,5,5,3),0,0));
		mane.add(convert1,new GridBagConstraints(1,3,1,1,30,0,GridBagConstraints.CENTER, GridBagConstraints.NONE, new Insets(5,0,0,5),0,0));
		mane.add(convert2,new GridBagConstraints(2,3,1,1,30,0,GridBagConstraints.CENTER, GridBagConstraints.NONE, new Insets(5,0,0,5),0,0));
		mane.add(output,new GridBagConstraints(0,4,1,1,30,0,GridBagConstraints.EAST, GridBagConstraints.NONE, new Insets(5,0,0,5),0,0));
		mane.add(sc2,new GridBagConstraints(1,4,2,3,80,60,GridBagConstraints.WEST, GridBagConstraints.BOTH, new Insets(5,5,5,3),0,0));
		convert1.addActionListener(this);
		convert2.addActionListener(this);
		dialogs();
	}
	public static void main (String[] arg)
	{
		JFrame win = new Transliterator();
		win.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		win.setSize(450,500);
		Dimension VelPrograma = win.getSize();
		Dimension EkranKorisnika = Toolkit.getDefaultToolkit().getScreenSize();
		win.setLocation((EkranKorisnika.width - VelPrograma.width)/2, (EkranKorisnika.height - VelPrograma.height)/2);
		win.setVisible(true);
	}
	public void mouseClicked(MouseEvent e){}
	public void mousePressed(MouseEvent e){}
	public void mouseReleased(MouseEvent e){}
	public void mouseEntered(MouseEvent e){}
	public void mouseExited(MouseEvent e){}
	class PopupListener1 extends MouseAdapter
	{
		public void mouseClicked(MouseEvent e){}
		public void mousePressed(MouseEvent e)
		{maybeShowPopup(e);}
		public void mouseReleased(MouseEvent e)
		{maybeShowPopup(e);}
		private void maybeShowPopup(MouseEvent e)
		{
			if (e.isPopupTrigger())
				popup1.show(e.getComponent(), e.getX(), e.getY());
		}
	}
	class PopupListener2 extends MouseAdapter
	{
		public void mouseClicked(MouseEvent e){}
		public void mousePressed(MouseEvent e)
		{maybeShowPopup(e);}
		public void mouseReleased(MouseEvent e)
		{maybeShowPopup(e);}
		private void maybeShowPopup(MouseEvent e)
		{
			if (e.isPopupTrigger())
				popup2.show(e.getComponent(), e.getX(), e.getY());
		}
	}
	public static void Interface()
	{
		if (!ifon)
			trans=Parser.cir2lat(trans, false);
		else trans=Parser.lat2cir(trans, true, 0);
		mane.setBorder(new CompoundBorder(new TitledBorder(null, trans, TitledBorder.LEFT, TitledBorder.TOP), new EmptyBorder(2,2,2,2)));
	}
	public void popup()
	{
		popup1.add(kat);
		popup1.add(kopi1);
		popup1.add(pejst);
		popup2.add(kopi2);
		kat.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_X,ActionEvent.CTRL_MASK));
		kat.setText("Iseci");
		kat.addActionListener(this);
		kat.setActionCommand("Cut");
		kopi1.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_C,ActionEvent.CTRL_MASK));
		kopi1.setText("Kopiraj");
		kopi1.addActionListener(this);
		kopi1.setActionCommand("Copy1");
		kopi2.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Y,ActionEvent.CTRL_MASK));
		kopi2.setText("Kopiraj");
		kopi2.addActionListener(this);
		kopi2.setActionCommand("Copy2");
		pejst.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_V,ActionEvent.CTRL_MASK));
		pejst.setText("Prenesi");
		pejst.addActionListener(this);
		pejst.setActionCommand("Paste");
		pane1.addMouseListener(p1);
		pane2.addMouseListener(p2);
	}
	public void menu()
	{
		JMenuBar meni=new JMenuBar();
		file.setMnemonic('P');
		file.setText("Program");
		mopen.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_O,ActionEvent.CTRL_MASK));
		mopen.setText("Otvori");
		mopen.addActionListener(this);
		mopen.setActionCommand("Browse");
		msave.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S,ActionEvent.CTRL_MASK));
		msave.setText("Sa\u010Duvaj");
		msave.addActionListener(this);
		msave.setActionCommand("Save");
		options.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_P,ActionEvent.CTRL_MASK));
		options.setText("Pode\u0161avanja");
		options.addActionListener(this);
		options.setActionCommand("Options");
		exit.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_I,ActionEvent.CTRL_MASK));
		exit.setText("Iza\u0111i");
		exit.addActionListener(this);
		exit.setActionCommand("Exit");
		edit.setMnemonic('U');
		edit.setText("Uredi");
		clear.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_W,ActionEvent.CTRL_MASK));
		clear.setText("Isprazni polja");
		clear.addActionListener(this);
		clear.setActionCommand("Clear");
		cut.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_X,ActionEvent.CTRL_MASK));
		cut.setText("Iseci");
		cut.addActionListener(this);
		cut.setActionCommand("Cut");
		copy.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_C,ActionEvent.CTRL_MASK));
		copy.setText("Kopiraj");
		copy.addActionListener(this);
		copy.setActionCommand("Copy1");
		paste.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_V,ActionEvent.CTRL_MASK));
		paste.setText("Prenesi");
		paste.addActionListener(this);
		paste.setActionCommand("Paste");
		helpmenu.setMnemonic('o');
		helpmenu.setText("Pomo\u0107");
		versionmenu.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_E,ActionEvent.CTRL_MASK));
		versionmenu.setText("Verzija");
		versionmenu.addActionListener(this);
		versionmenu.setActionCommand("Version");
		contactmenu.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_N,ActionEvent.CTRL_MASK));
		contactmenu.setText("Kontakt");
		contactmenu.addActionListener(this);
		contactmenu.setActionCommand("Contact");
		aboutmenu.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_A,ActionEvent.CTRL_MASK));
		aboutmenu.setText("O programu");
		aboutmenu.addActionListener(this);
		aboutmenu.setActionCommand("About");
		helpi.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_M,ActionEvent.CTRL_MASK));
		helpi.setText("Pomo\u0107");
		helpi.addActionListener(this);
		helpi.setActionCommand("Help");
		file.add(mopen);
		file.add(msave);
		file.insertSeparator(2);
		file.add(options);
		file.add(exit);
		edit.add(clear);
		edit.insertSeparator(1);
		edit.add(cut);
		edit.add(copy);
		edit.add(paste);
		helpmenu.add(versionmenu);
		helpmenu.insertSeparator(1);
		helpmenu.add(contactmenu);
		helpmenu.add(aboutmenu);
		helpmenu.add(helpi);
		meni.add(file);
		meni.add(edit);
		meni.add(helpmenu);
		this.setJMenuBar(meni);
	}
	public void dialogs()
	{
		option=new Options(this, true);
		option.setSize(550,320);
		Dimension Vel1 = option.getSize();
		Dimension Ekran1 = Toolkit.getDefaultToolkit().getScreenSize();
		option.setLocation((Ekran1.width - Vel1.width)/2, (Ekran1.height - Vel1.height)/2);
		version=new Version(this, true);
		version.setSize(370,260);
		Dimension Vel2 = version.getSize();
		Dimension Ekran2 = Toolkit.getDefaultToolkit().getScreenSize();
		version.setLocation((Ekran2.width - Vel2.width)/2, (Ekran2.height - Vel2.height)/2);
		about=new About(this, true);
		about.setSize(360,285);
		Dimension Vel3 = about.getSize();
		Dimension Ekran3 = Toolkit.getDefaultToolkit().getScreenSize();
		about.setLocation((Ekran3.width - Vel3.width)/2, (Ekran3.height - Vel3.height)/2);
		help=new Help(this, true);
		help.setSize(200,150);
		Dimension Vel4 = help.getSize();
		Dimension Ekran4 = Toolkit.getDefaultToolkit().getScreenSize();
		help.setLocation((Ekran4.width - Vel4.width)/2, (Ekran4.height - Vel4.height)/2);
		contact=new Contact(this, true);
		contact.setSize(350,220);
		Dimension Vel5 = contact.getSize();
		Dimension Ekran5 = Toolkit.getDefaultToolkit().getScreenSize();
		contact.setLocation((Ekran5.width - Vel5.width)/2, (Ekran5.height - Vel5.height)/2);
	}
	public void open()
	{
		int returnVal = fcopen.showOpenDialog(this);
		int kraj;
		String ceo="";
		if (returnVal == JFileChooser.APPROVE_OPTION)
		{
			File osource = fcopen.getSelectedFile();
			BufferedReader in;
			try
			{
				in = new BufferedReader(new InputStreamReader(new FileInputStream(osource), "UTF-8")); //ISO-8859-1
				do
				{
					kraj=in.read();
					ceo+=(char)kraj;
				} while(kraj!=-1);
				in.close();
			}
			catch (Exception e)
			{
				System.err.println("Greshka " + e.getMessage());
				e.printStackTrace();
			}
			pane1.setText(ceo.substring(0, ceo.length()-1));
		}
	}
	public void save()
	{
		String str=pane2.getText();
		String fil;
		int returnVal = fcsave.showSaveDialog(this);
		if(returnVal == JFileChooser.APPROVE_OPTION)
		{
			File soe=new File("");
			fil=fcsave.getSelectedFile().toString();
			if(fcsave.getFileFilter()==filter)
			{
				if (fil.substring(fil.length()-4,fil.length()).equals(".txt"))
				{
					int i=JOptionPane.showConfirmDialog(null, "Da li zaista \u017Eelite da presnimite preko fajla \n"+fil+"?", "Presnimi preko fajla?", JOptionPane.YES_NO_OPTION);
					if(i==JOptionPane.YES_OPTION)
						soe=new File(fil);
					else
					{
						save();      // rekurzija za ponovno pozivanje istog metoda
						fcsave.setVisible(false);
					}
				}
				else
					soe=new File(fil+".txt");
			} else
				soe=new File(fil);
			BufferedWriter out;
			try
			{
				out = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(soe), "UTF-8")); //ISO-8859-1
				out.write(str,0,str.length());
				out.close();
			}
			catch(IOException se) {System.err.println("Greshka: " + se.getMessage());}
			fcsave.setVisible(true);
		}
	}
	public void convert(boolean script)
	{
		boolean mods[]={djon, asc, xqwy, touchex};
		this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
		pane2.setText(Parser.work(pane1.getText(), script, mods, rimint, siint));
		if(script && rimint==1) {
			String pane2Text = Transliterator.pane2.getText();
			Transliterator.pane2.setText("");
			String result = Parser.rimski(pane2Text);
			Transliterator.pane2.setText(result);
		}
		this.setCursor(Cursor.getPredefinedCursor(Cursor.DEFAULT_CURSOR));
	}
	public void options()
	{
		if(djon)
			option.rb1[1].setSelected(true);
		else option.rb1[0].setSelected(true);
		if(rimint==0)
			Options.cb2.setSelectedIndex(0);
		else if(rimint==1)
			Options.cb2.setSelectedIndex(1);
		else if(rimint==2)
			Options.cb2.setSelectedIndex(2);
		if(siint==0)
			Options.cb3.setSelectedIndex(0);
		else if(siint==1)
			Options.cb3.setSelectedIndex(1);
		else if(siint==2)
			Options.cb3.setSelectedIndex(2);
		if(asc)
			option.rb2[0].setSelected(true);
		else option.rb2[1].setSelected(true);
		if(ifon)
			option.rb3[1].setSelected(true);
		else option.rb3[0].setSelected(true);
		if(xqwy)
			option.rb4[0].setSelected(true);
		else option.rb4[1].setSelected(true);
		if(Parser.parse1.equals("{") && Parser.parse2.equals("}"))
			option.cb1.setSelectedIndex(0);
		else if(Parser.parse1.equals("\\[") && Parser.parse2.equals("\\]"))
			option.cb1.setSelectedIndex(1);
		else if(Parser.parse1.equals("(") && Parser.parse2.equals(")"))
			option.cb1.setSelectedIndex(2);
		else if(Parser.parse1.equals("<") && Parser.parse2.equals(">"))
			option.cb1.setSelectedIndex(3);
		option.cb1.setSelectedIndex(option.cb1.getSelectedIndex());
		if (!touchex)
		{
			option.chbox[0].setSelected(false);
			option.cb1.setEnabled(true);
		} else
		{
			option.chbox[0].setSelected(true);
			option.cb1.setEnabled(false);
		}
		option.setVisible(true);
	}
	public void actionPerformed(ActionEvent ae)
	{
		if(ae.getActionCommand().equals("Lat->Cir"))
			convert(true);
		if(ae.getActionCommand().equals("Cir->Lat"))
			convert(false);
		if (ae.getActionCommand().equals("Cut"))
			pane1.cut();
		if (ae.getActionCommand().equals("Copy1"))
			pane1.copy();
		if (ae.getActionCommand().equals("Copy2"))
			pane2.copy();
		if (ae.getActionCommand().equals("Paste"))
			pane1.paste();
		if (ae.getActionCommand().equals("Options"))
			options();
		if (ae.getActionCommand().equals("Clear"))
		{ 	pane1.setText("");  pane2.setText("");	}
		if (ae.getActionCommand().equals("Browse"))
			open();
		if (ae.getActionCommand().equals("Save"))
			save();
		if (ae.getActionCommand().equals("Exit"))
			System.exit(0);
		if (ae.getActionCommand().equals("Version"))
			version.setVisible(true);
		if (ae.getActionCommand().equals("Contact"))
			contact.setVisible(true);
		if (ae.getActionCommand().equals("About"))
			about.setVisible(true);
		if (ae.getActionCommand().equals("Help"))
			help.setVisible(true);
	}
}
