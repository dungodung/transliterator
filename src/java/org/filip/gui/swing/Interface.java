package org.filip.gui.swing;

import org.filip.core.Parser;

/**
 * TODO comment me
 */
public class Interface
{
	static String[] array;
	static {
		array = new String[]
			{Transliterator.trans, Transliterator.input.getText(), Transliterator.output.getText(),
			Transliterator.convert1.getText(), Transliterator.convert2.getText(),
			Transliterator.kat.getText(), Transliterator.kopi1.getText(),
			Transliterator.kopi2.getText(), Transliterator.pejst.getText(),
			Transliterator.convert1.getToolTipText(), Transliterator.convert2.getToolTipText(),
			Transliterator.file.getText(), Transliterator.edit.getText(),
			Transliterator.helpmenu.getText(), Transliterator.options.getText(),
			Transliterator.exit.getText(), Transliterator.clear.getText(),
			Transliterator.cut.getText(), Transliterator.copy.getText(),
			Transliterator.paste.getText(), Transliterator.versionmenu.getText(),
			Transliterator.contactmenu.getText(), Transliterator.aboutmenu.getText(),  //23
			Transliterator.helpi.getText(), About.title, About.lab1.getText(),
			About.lab2.getText(), About.lab3.getText(), About.lab4.getText(), About.lab5.getText(),
			About.cancel.getText(), About.cancel.getToolTipText(), Contact.title,
			Contact.psajt.getText(), Contact.cancel.getText(), Contact.cancel.getToolTipText(),
			Version.ver, Version.ime.getText(), Version.devel.getText(), //38
			Version.hvala2.getText(), Version.cancel.getText(), Version.cancel.getToolTipText(),
			Help.title, Help.pomoc.getText(), Help.cancel.getText(), Help.cancel.getToolTipText(),
			Options.rimlabel.getText(), Options.iflabel.getText(), Options.ifopt1.getText(),
			Options.ifopt2.getText(), Options.ok.getText(), Options.cancel.getText(),  //51
			Options.ok.getToolTipText(), Options.cancel.getToolTipText(), Options.title,
			Options.xqwylabel.getText(), Options.nedirati.getText(),
			Transliterator.mopen.getText(), Transliterator.msave.getText(),
			Transliterator.filter.getDescription(), Options.notoucheck.getText(), //60
			Options.silabel.getText()
		};
	}
	public static void work(boolean script)
	{
		if (script)
		{
			for (int i=0; i<array.length; i++)
				array[i] = Parser.lat2cir(array[i], true, 0);
		} else
		{
			for (int i=0; i<array.length; i++)
				array[i] = Parser.cir2lat(array[i], false);
		}
		//Transliterator.trans.equals(array[0]);
		Transliterator.input.setText(array[1]);
		Transliterator.output.setText(array[2]);
		Transliterator.convert1.setText(array[3]);
		Transliterator.convert2.setText(array[4]);
		Transliterator.kat.setText(array[5]);
		Transliterator.kopi1.setText(array[6]);
		Transliterator.kopi2.setText(array[7]);
		Transliterator.pejst.setText(array[8]);
		Transliterator.convert1.setToolTipText(array[9]);
		Transliterator.convert2.setToolTipText(array[10]);
		Transliterator.file.setText(array[11]);
		Transliterator.edit.setText(array[12]);
		Transliterator.helpmenu.setText(array[13]);
		Transliterator.options.setText(array[14]);
		Transliterator.exit.setText(array[15]);
		Transliterator.clear.setText(array[16]);
		Transliterator.cut.setText(array[17]);
		Transliterator.copy.setText(array[18]);
		Transliterator.paste.setText(array[19]);
		Transliterator.versionmenu.setText(array[20]);
		Transliterator.contactmenu.setText(array[21]);
		Transliterator.aboutmenu.setText(array[22]);
		Transliterator.helpi.setText(array[23]);
		Transliterator.about.setTitle(array[24]);
		About.lab1.setText(array[25]);
		About.lab2.setText(array[26]);
		About.lab3.setText(array[27]);
		About.lab4.setText(array[28]);
		About.lab5.setText(array[29]);
		About.cancel.setText(array[30]);
		About.cancel.setToolTipText(array[31]);
		Transliterator.contact.setTitle(array[32]);
		Contact.psajt.setText(array[33]);
		Contact.cancel.setText(array[34]);
		Contact.cancel.setToolTipText(array[35]);
		Transliterator.version.setTitle(array[36]);
		Version.ime.setText(array[37]);
		Version.devel.setText(array[38]);
		Version.hvala2.setText(array[39]);
		Version.cancel.setText(array[40]);
		Version.cancel.setToolTipText(array[41]);
		Transliterator.help.setTitle(array[42]);
		Help.pomoc.setText(array[43]);
		Help.cancel.setText(array[44]);
		Help.cancel.setToolTipText(array[45]);
		Options.rimlabel.setText(array[46]);
		Options.iflabel.setText(array[47]);
		Options.ifopt1.setText(array[48]);
		Options.ifopt2.setText(array[49]);
		Options.ok.setText(array[50]);
		Options.cancel.setText(array[51]);
		Options.ok.setToolTipText(array[52]);
		Options.cancel.setToolTipText(array[53]);
		Transliterator.option.setTitle(array[54]);
		Options.xqwylabel.setText(array[55]);
		Options.nedirati.setText(array[56]);
		Transliterator.mopen.setText(array[57]);
		Transliterator.msave.setText(array[58]);
		Transliterator.filter.setDescription(array[59]);
		Options.notoucheck.setText(array[60]);
		Options.silabel.setText(array[61]);
		About.Interface();
		Contact.Interface();
		Version.Interface();
		Help.Interface();
		Options.Interface();
		Transliterator.Interface();
	}
}
