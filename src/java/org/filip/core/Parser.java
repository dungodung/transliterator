package org.filip.core;

import java.awt.*;

/**
 * TODO comment me
 */
public class Parser
{
	static String cyrillic="\u0430\u0431\u0446\u0434\u0435\u0444\u0433\u0445\u0438\u0458\u043A\u043B\u043C\u043D\u043E\u043F\u0440\u0441\u0442\u0443\u0432\u0437\u045B\u0447\u0452\u0448\u0436\u045F\u0459\u045A\u040F"/**/+"\u0410\u0411\u0426\u0414\u0415\u0424\u0413\u0425\u0418\u0408\u041A\u041B\u041C\u041D\u041E\u041F\u0420\u0421\u0422\u0423\u0412\u0417\u040B\u0427\u0402\u0428\u0416\u040F\u0409\u040A";
	static String domaca="a-zA-Z\u0107\u010D\u0111\u0161\u017E\u0106\u010C\u0110\u0160\u017D";
	static String strana="XxQqWwYy\u00C4\u00E4\u00DC\u00FC\u00D6\u00F6\u00C7\u00E7\u00C5\u00E5\u00C6\u00E6\u00D1\u00F1\u00CB\u00EB\u00CF\u00EF\u0158\u0159\u0104\u0105\u0118\u0119\u0141\u0142\u0143\u0144\u00D3\u00F3\u015A\u015B\u0179\u017A\u017B\u017C";
	static String cirilicnaostaju="\u0403\u040C\u0419\u0429\u042A\u042B\u042C\u042D\u042E\u042F\u0439\u0449\u044A\u044B\u044C\u044D\u044E\u044F\u0453\u045C"; // ЃЙЪЬЮйъьюѓ ЌЩЫЭЯщы�?�?ќ
	static String regex="["+cyrillic+domaca+strana+cirilicnaostaju+"0-9.,|\"'<*~`>\\s:;/&$%^#!?+=(@)\\\\_\\[\\]-]{0,}";
	static String interp=".,\\\\/+:!?;&()\\[\\]\"'<*>-";
	static String punct="[-.,\\[\\]|!?:*/(+)\\\\;\"\\s\\}\\{]";
	public static String parse1="{";
	public static String parse2="}";
	static String rimre="[IVXCDLM]{1,}";
	static boolean imatackunakraju;   // ukoliko rec na kraju ima tacku
	static boolean pocetak;   // ukoliko je rec o pocektu transliteracije
	static boolean jebroj;   // ukoliko je data rec broj
	static boolean brisi;    // ukoliko je data rec broj koji na kraju sadrzi SI jedinicu
	/**
	 * Transliteracija datog niza slova.
	 * @param got Dati niz slova za transliteraciju.
	 * @param script
	 * @param mods
	 * @param rimint
	 * @param siint
	 * @return
	 */
	public static String work(String got, boolean script, boolean mods[], int rimint, int siint)
	{
		String exit="", parse3;
		pocetak=true;
		imatackunakraju=false;
		if (parse1.equals("\\["))
			parse3="[";
		else parse3=parse1;
		if (!mods[3] && got.indexOf(parse3+parse3) != -1)
		{
			String niz3[], niz4[] = got.split("["+parse1+"]{2}");
			List list4 = new List(), list3 = new List();
			String temp="";
			if (!niz4[0].equals(""))
			{
				if (niz4[0].substring(niz4[0].length()-1, niz4[0].length()).equals("\n"))
					temp+=doing(niz4[0], script, mods, rimint, siint)+"\n";
				else if (niz4[0].substring(niz4[0].length()-1, niz4[0].length()).equals(" ") && !niz4[0].equals(""))
					temp+=doing(niz4[0], script, mods, rimint, siint)+" ";
				else temp+=doing(niz4[0], script, mods, rimint, siint);
			} else temp+=doing(niz4[0], script, mods, rimint, siint);
			for (int j=1; j<niz4.length; j++)
			{
				list4.add(niz4[j], j);
				niz3 = niz4[j].split("["+parse2+"]{2}");
				for (int i=0; i<niz3.length; i++)
				{
					list3.add(niz3[i], i);
					if (i==1)
					{
						if (list3.getItem(1).substring(list3.getItem(1).length()-1, list3.getItem(1).length()).equals("\n"))
							list3.add(doing(list3.getItem(1), script, mods, rimint, siint)+"\n", 1);
						else if (list3.getItem(1).substring(list3.getItem(1).length()-1, list3.getItem(1).length()).equals(" "))
							list3.add(doing(list3.getItem(1), script, mods, rimint, siint)+" ", 1);
						else list3.add(doing(list3.getItem(1), script, mods, rimint, siint), 1);
					}
					temp+=list3.getItem(i);
				}
				list4.add(temp, j);
				temp="";
				exit+=list4.getItem(j);
			}
		} else exit=doing(got, script, mods, rimint, siint);
		return exit;
	}
	/**
	 * TODO comment me
	 * @param got
	 * @param script
	 * @param mods
	 * @param rimint
	 * @param siint
	 * @return
	 */
	private static String doing(String got, boolean script, boolean mods[], int rimint, int siint)
	{
		String niz1[], niz2[] = got.split("\n");
		List list1 = new List(), list2=new List();
		String temp = "", exit = "";
		for (int j=0; j<niz2.length; j++)
		{
			list2.add(niz2[j], j);
			niz1 = niz2[j].split("\\s");
			for (int i=0; i<niz1.length; i++)
			{
				list1.add(niz1[i], i);
				if (niz1.length==i+1)
					list1.add(dispatch(list1.getItem(i), script, mods, imatackunakraju, pocetak, rimint, siint), i);      //replaceItem
				else list1.add(dispatch(list1.getItem(i), script, mods, imatackunakraju, pocetak, rimint, siint)+" ", i);
				temp+=list1.getItem(i);
				pocetak=false;
			}
			if (niz2.length==j+1)
				list2.add(temp, j);
			else list2.add(temp+"\n", j);
			temp="";
			exit += list2.getItem(j);
		}
		return exit;
	}
	/**
	 * TODO comment me
	 * @param got
	 * @param script
	 * @param mods
	 * @param tacka
	 * @param pocetak
	 * @param rimint
	 * @param siint
	 * @return
	 */
	private static String dispatch(String got, boolean script, boolean mods[], boolean tacka, boolean pocetak, int rimint, int siint)
	{   // mods[]={djon, asc, xqwy, touchex};  rimint: 0-da; 1-da, profesionalno, 2-ne; siint: 0-da; 1-samo posle brojeva; 2-ne
		String exit;//="";
		String SIprefix="[yzafpnmcdhkMGTPEZY]{0,1}";
		String SI1 = SIprefix+"[gmAKJWVCHSFNT]";
		String SI2 = SIprefix+"l[mx]";
		String SI3 = SIprefix+"Pa";
		String SI4 = SIprefix+"Hz";
		String SI5 = SIprefix+"Bq";
		String SI6 = SIprefix+"Gy";
		String SI7 = SIprefix+"Sv";
		String brojje = "[0-9]{1,}[.,]{0,1}[0-9]{0,}";
		String brojDatum="[0-9]{1,4}";
		String celz="°C";
		if (script)  // latinica
		{
			if (got.matches("[I][,]{0,1}") && rimint==0 && (tacka || pocetak))
				exit=lat2cir(got, mods[0], 0);
			else if (rimint==0 && got.matches(regex+"{0,}"+brojDatum+"[/.]"+rimre+"[/.]"+regex))
				exit = rimskiTacka(got, mods[0]);   // za rimske brojeve u datumima
			else if ((got.matches("[\\[\\](\"']{0,1}[Hh][Tt]{2}[Pp][Ss]{0,1}://"+regex+"[\"')]{0,1}")  //http
				|| got.matches("[\\[\\](\"']{0,1}[Ff][Tt][Pp][Ss]{0,1}://"+regex+"[\"')]{0,1}")   //ftp
				|| got.matches("[\\[\\](\"']{0,1}[Ii][Rr][Cc]://"+regex+"[\"')]{0,1}"))   //irc
				|| (!mods[2] && got.matches(regex+"{0,}["+strana+"]{1,}"+regex+"{0,}"))
				|| (rimint==0 && got.matches(punct+"{0,}"+rimre+punct+"{0,}") ) )
				exit=got;
			else if ((siint==0 || siint==1) && (got.matches(brojje+SI1) || got.matches(brojje+SI2)
				|| got.matches(brojje+SI3) || got.matches(brojje+SI4) || got.matches(brojje+SI5)
				|| got.matches(brojje+SI6) || got.matches(brojje+SI7) || got.matches(brojje+celz)
				|| got.matches(brojje+"t")))
				exit=got;
			else if ((siint==0 || jebroj)
				&& (got.matches(SI1) || got.matches(SI2) || got.matches(SI3)
				|| got.matches(SI4) || got.matches(SI5) || got.matches(SI6)
				|| got.matches(SI7) || got.equals("t") //tona
				/*|| got.matches("da[gmAKJWVCHSFNT]")
				|| got.matches("dal[mx]") || got.equals("daPa") || got.equals("daHz")
				|| got.equals("daBq") || got.equals("daGy")	|| got.equals("daSv")*/
				|| got.matches(celz) || got.equals("kat")
				|| got.equals("rad") || got.matches("[m]{0,1}mol")
				|| got.equals("cd") || got.equals("sr")))
				exit=got;
			else if ((mods[0] && got.indexOf("dj") != -1) || (got.indexOf("d\u017E") != -1
				|| got.indexOf("nj") != -1 || got.indexOf("NJ") != -1))
				exit=izuzeci(got, mods[0]);
			else
				exit=lat2cir(got, mods[0], 0);
			if (rimint==0 && (got.length()>1 || got.equals(".")))
				imatackunakraju = got.substring(got.length() - 1, got.length()).equals(".");
			jebroj = siint == 1 && got.matches("[0-9]{1,}[.,]{0,1}[0-9]{0,}");
		}
		else
		{
			if (!mods[2] && got.matches(regex+"{0,}["+cirilicnaostaju+"]{1,}"+regex+"{0,}"))
				exit=got;
			else exit=cir2lat(got, mods[1]);
		}
		return exit;
	}
	/**
	 * TODO comment me
	 * @param got
	 * @param dj
	 * @return
	 */
	private static String izuzeci(String got, boolean dj)
	{
		String exit;
		if (got.matches("[aA]njon["+domaca+interp+"]{0,}")
			|| got.matches("[kK]onjug["+domaca+interp+"]{0,}")
			|| got.matches("[kK]onju[n]{0,1}k["+domaca+interp+"]{0,}")
			|| got.matches("[vV]anjezi�?[" +domaca+interp+"]{0,}")
			|| got.matches("[iI]njek[ct]i[" +domaca+interp+"]{0,}")
			|| got.matches("[iI]njust[" +domaca+interp+"]{0,}")
			|| got.matches("[tT]anjug[au]{0,1}[" +interp+"]{0,}")
			|| got.matches("TANJUG[" +interp+"]{0,}"))
			exit=lat2cir(got, true, 2);
		else if (got.matches("[pP]odžupa[" +domaca+interp+"]{0,}")
			|| got.matches("[pP]odžeć[" +domaca+interp+"]{0,}")
			|| got.matches("[pP]odžež[" +domaca+interp+"]{0,}")
			|| got.matches("[pP]odžeg[" +domaca+interp+"]{0,}")
			|| got.matches("[pP]odžu�?[" +domaca+interp+"]{0,}")
			|| got.matches("[pP]redživot[" +domaca+interp+"]{0,}")
			|| got.matches("[pP]redženi[" +domaca+interp+"]{0,}")
			|| got.matches("[oO]dživ[j]{0,1}eti[" +interp+"]{0,}")
			|| got.matches("[oO]dživ[ie][" +domaca+interp+"]{0,}")
			|| got.matches("[oO]džal[" +domaca+interp+"]{0,}")
			|| got.matches("[oO]džmur[" +domaca+interp+"]{0,}")
			|| got.matches("[oO]džmirk[" +domaca+interp+"]{0,}")
			|| got.matches("[oO]džvak[" +domaca+interp+"]{0,}")
			|| got.matches("[oO]džubor[" +domaca+interp+"]{0,}")
			|| got.matches("[oO]džamor[" +domaca+interp+"]{0,}")
			|| got.matches("[oO]džvrlj[" +domaca+interp+"]{0,}")
			|| got.matches("[oO]džar[" +domaca+interp+"]{0,}")
			|| got.matches("[oO]džuri[" +domaca+interp+"]{0,}")
			|| got.matches("[oO]džu[td][" +domaca+interp+"]{0,}")
			|| got.matches("[oO]džel[ie][" +domaca+interp+"]{0,}")
			|| got.matches("[oO]džignu[" +domaca+interp+"]{0,}")
			|| got.matches("[oO]džulj[" +domaca+interp+"]{0,}")
			|| got.matches("[oO]džonglir[" +domaca+interp+"]{0,}")
			|| got.matches("[oO]dž[a]{0,1}nje[" +domaca+interp+"]{0,}")
			|| got.matches("[oO]dže[ot][" +domaca+interp+"]{0,}")
			|| got.matches("[nN]adže[ot][" +domaca+interp+"]{0,}")
			|| got.matches("[nN]adživ[" +domaca+interp+"]{0,}")
			|| got.matches("[nN]adžnje[" +domaca+interp+"]{0,}")
			|| got.matches("[nN]adžvrlj[" +domaca+interp+"]{0,}")
			|| got.matches("[nN]adžmur[" +domaca+interp+"]{0,}")
			|| got.matches("[nN]adžedn[" +domaca+interp+"]{0,}")
			|| got.matches("[nN]adžvak[" +domaca+interp+"]{0,}")
			|| got.matches("[nN]adžubor[" +domaca+interp+"]{0,}")
			|| got.matches("[nN]adžu[rd�?][" +domaca+interp+"]{0,}")
			|| got.matches("[nN]adžust[a]{0,1}r[" +domaca+interp+"]{0,}")
			|| got.matches("[nN]adžamor[" +domaca+interp+"]{0,}")
			|| got.matches("[nN]adžonglir[" +domaca+interp+"]{0,}")
			|| got.matches("[nN]adžal[" +domaca+interp+"]{0,}"))
			exit =lat2cir(got, true, 1);
		else if(got.matches("[aA]djek[a]{0,1}t["+domaca+interp+"]{0,}")
			|| got.matches("[aA]djudi[kc]["+domaca+interp+"]{0,}")
			|| got.matches("[aA]dju[kcr]["+domaca+interp+"]{0,}")
			|| got.matches("[aA]djust["+domaca+interp+"]{0,}")
			|| got.matches("[pP]odjednak["+domaca+interp+"]{0,}")
			|| got.matches("[pP]odjarm["+domaca+interp+"]{0,}")
			|| got.matches("[pP]odjak[a]{0,1}n["+domaca+interp+"]{0,}")
			|| got.matches("[pP]{0,1}[oO]djah["+domaca+interp+"]{0,}")
			|| got.matches("[Pp]{0,1}[oO]dje[bzž][" +domaca+interp+"]{0,}")
			|| got.matches("[pP]redjoniz["+domaca+interp+"]{0,}")
			|| got.matches("[pP]redjubil["+domaca+interp+"]{0,}")
			|| got.matches("[nN]adje[cz]["+domaca+interp+"]{0,}")
			|| got.matches("[nN]adja[h�?š][" +domaca+interp+"]{0,}")
			|| got.matches("[nN]adjur["+domaca+interp+"]{0,}")
			|| got.matches("[nN]adjauk["+domaca+interp+"]{0,}")
			|| got.matches("[nN]adjuna[k�?][" +domaca+interp+"]{0,}")
			|| got.matches("[nN]adjeb["+domaca+interp+"]{0,}")
			|| got.matches("[oO]djednom["+interp+"]{0,}")
			|| got.matches("[oO]djeda[nm]put["+interp+"]{0,}")
			|| got.matches("[oO]djedared["+interp+"]{0,}")
			|| got.matches("[oO]dja[vš�?][" +domaca+interp+"]{0,}")
			|| got.matches("[oO]dju[rž][" +domaca+interp+"]{0,}")
			|| got.matches("[oO]dje[ck�?][" +domaca+interp+"]{0,}")
			|| got.matches("[oO]djauk["+domaca+interp+"]{0,}")
			|| got.matches("[oO]djod["+domaca+interp+"]{0,}")
			|| got.matches("[oO]djoniz["+domaca+interp+"]{0,}")
			|| got.matches("[oO]djad[ao]["+domaca+interp+"]{0,}")
			|| got.matches("[oO]djuna�?[" +domaca+interp+"]{0,}"))
			exit=lat2cir(got, true, 3);
		else exit=lat2cir(got, dj, 0);
		return exit;
	}
	/**
	 * TODO comment me 
	 * @param got
	 * @param dj
	 * @param izuz
	 * @return
	 */
	public static String lat2cir(String got, boolean dj, int izuz)
	{   // izuz -> 3 - dj => d!j; 2 - nj => n!j; 1 - dzh => d!zh; 0 - ne diraju se
		String returning="", gott=got+" ", staroslovo1, staroslovo2, novoslovo;
		int i, j;
		for(i=0, j=0; i<gott.toCharArray().length && j<gott.toCharArray().length-1; i++, j++)
		{
			staroslovo1 =gott.substring(i,i+1);
			staroslovo2 =gott.substring(j,j+2);
			if(staroslovo1.equals("a"))
				novoslovo ="\u0430";
			else if(staroslovo1.equals("b"))
				novoslovo ="\u0431";
			else if(staroslovo1.equals("c"))
				novoslovo ="\u0446";
			else if(staroslovo1.equals("d"))
			{
				if(staroslovo2.equals("d\u017E"))
				{
					if (izuz==1)
						novoslovo ="\u0434\u0436";
					else novoslovo ="\u045F";
					i++; j++;
				}
				else if(staroslovo2.equals("dj"))
				{
					if (dj && izuz!=3)
					{
						novoslovo ="\u0452";
						i++; j++;
					} else novoslovo ="\u0434";
				} else novoslovo ="\u0434";
			}
			else if(staroslovo1.equals("e"))
				novoslovo ="\u0435";
			else if(staroslovo1.equals("f"))
				novoslovo ="\u0444";
			else if(staroslovo1.equals("g"))
				novoslovo ="\u0433";
			else if(staroslovo1.equals("h"))
				novoslovo ="\u0445";
			else if(staroslovo1.equals("i"))
				novoslovo ="\u0438";
			else if(staroslovo1.equals("j"))
				novoslovo ="\u0458";
			else if(staroslovo1.equals("k"))
				novoslovo ="\u043A";
			else if(staroslovo1.equals("l"))
			{
				if(staroslovo2.equals("lj"))
				{
					novoslovo ="\u0459";
					i++; j++;
				} else novoslovo ="\u043B";
			}
			else if(staroslovo1.equals("m"))
				novoslovo ="\u043C";
			else if(staroslovo1.equals("n"))
			{
				if(staroslovo2.equals("nj"))
				{
					if (izuz==2)
						novoslovo ="\u043D\u0458";
					else novoslovo ="\u045A";
					i++; j++;
				} else novoslovo ="\u043D";
			}
			else if(staroslovo1.equals("o"))
				novoslovo ="\u043E";
			else if(staroslovo1.equals("p"))
				novoslovo ="\u043F";
			else if(staroslovo1.equals("r"))
				novoslovo ="\u0440";
			else if(staroslovo1.equals("s"))
				novoslovo ="\u0441";
			else if(staroslovo1.equals("t"))
				novoslovo ="\u0442";
			else if(staroslovo1.equals("u"))
				novoslovo ="\u0443";
			else if(staroslovo1.equals("v"))
				novoslovo ="\u0432";
			else if(staroslovo1.equals("z"))
				novoslovo ="\u0437";
			else if(staroslovo1.equals("A"))
				novoslovo ="\u0410";
			else if(staroslovo1.equals("B"))
				novoslovo ="\u0411";
			else if(staroslovo1.equals("C"))
				novoslovo ="\u0426";
			else if(staroslovo1.equals("D"))
			{
				if(staroslovo2.equals("D\u017E") || staroslovo2.equals("D\u017D"))
				{
					novoslovo ="\u040F";
					i++; j++;
				}
				else if(staroslovo2.equals("Dj") || staroslovo2.equals("DJ"))
				{
					if (dj)
					{
						novoslovo ="\u0402";
						i++; j++;
					} else novoslovo ="\u0414";
				} else novoslovo ="\u0414";
			}
			else if(staroslovo1.equals("E"))
				novoslovo ="\u0415";
			else if(staroslovo1.equals("F"))
				novoslovo ="\u0424";
			else if(staroslovo1.equals("G"))
				novoslovo ="\u0413";
			else if(staroslovo1.equals("H"))
				novoslovo ="\u0425";
			else if(staroslovo1.equals("I"))
				novoslovo ="\u0418";
			else if(staroslovo1.equals("J"))
				novoslovo ="\u0408";
			else if(staroslovo1.equals("K"))
				novoslovo ="\u041A";
			else if(staroslovo1.equals("L"))
			{
				if(staroslovo2.equals("Lj") || staroslovo2.equals("LJ"))
				{
					novoslovo ="\u0409";
					i++; j++;
				} else novoslovo ="\u041B";
			}
			else if(staroslovo1.equals("M"))
				novoslovo ="\u041C";
			else if(staroslovo1.equals("N"))
			{
				if (staroslovo2.equals("Nj") || staroslovo2.equals("NJ"))
				{
					if (izuz==2)
						novoslovo ="\u041D\u0408";
					else novoslovo ="\u040A";
					i++; j++;
				} else novoslovo ="\u041D";
			}
			else if(staroslovo1.equals("O"))
				novoslovo ="\u041E";
			else if(staroslovo1.equals("P"))
				novoslovo ="\u041F";
			else if(staroslovo1.equals("R"))
				novoslovo ="\u0420";
			else if(staroslovo1.equals("S"))
				novoslovo ="\u0421";
			else if(staroslovo1.equals("T"))
				novoslovo ="\u0422";
			else if(staroslovo1.equals("U"))
				novoslovo ="\u0423";
			else if(staroslovo1.equals("V"))
				novoslovo ="\u0412";
			else if(staroslovo1.equals("Z"))
				novoslovo ="\u0417";
			else if(staroslovo1.equals("\u0107"))       //cj
				novoslovo ="\u045B";
			else if(staroslovo1.equals("\u010D"))       //ch
				novoslovo ="\u0447";
			else if(staroslovo1.equals("\u0111"))       //dj
				novoslovo ="\u0452";
			else if(staroslovo1.equals("\u0161"))       //sh
				novoslovo ="\u0448";
			else if(staroslovo1.equals("\u017E"))       //zh
				novoslovo ="\u0436";
			else if(staroslovo1.equals("\u0106"))       //Cj
				novoslovo ="\u040B";
			else if(staroslovo1.equals("\u010C"))       //Ch
				novoslovo ="\u0427";
			else if(staroslovo1.equals("\u0110"))       //Dj
				novoslovo ="\u0402";
			else if(staroslovo1.equals("\u0160"))       //Sh
				novoslovo ="\u0428";
			else if(staroslovo1.equals("\u017D"))       //Zh
				novoslovo ="\u0416";
			else novoslovo =staroslovo1;
			if (gott.toCharArray().length==i+1) // brisanje razmaka
				novoslovo =null;               //    na kraju
			returning += novoslovo;
		}
		return returning;
	}
	/**
	 * TODO comment me
	 * @param got
	 * @param ascii
	 * @return
	 */
	public static String cir2lat(String got, boolean ascii)
	{
		String returning="", gott=got+" ", staroslovo1, staroslovo2, novoslovo;
		for(int i=0, j=0; i<gott.toCharArray().length && j<gott.toCharArray().length-1; i++, j++)
		{
			staroslovo1 =gott.substring(i,i+1);
			staroslovo2 =gott.substring(j,j+2);
			if(staroslovo2.matches("[\u040A\u0409\u040F][-\\s.,!:;()A-Z\u0410\u0411\u0426\u0414\u0415\u0424\u0413\u0425\u0418\u0408\u041A\u041B\u041C\u041D\u041E\u041F\u0420\u0421\u0422\u0423\u0412\u0417\u040B\u0427\u0402\u0428\u0416\u040F\u0409\u040A]"))
				novoslovo =cir2latcaps(staroslovo1, ascii);  //nema i++; j++; jer ne sme da se pomera unapred, jer nece onda konvertovati naredni karakter (iz ovog glomaznog regexa)
			else if(staroslovo1.equals("\u0430"))
				novoslovo ="a";
			else if(staroslovo1.equals("\u0431"))
				novoslovo ="b";
			else if(staroslovo1.equals("\u0446"))
				novoslovo ="c";
			else if(staroslovo1.equals("\u0434"))
				novoslovo ="d";
			else if(staroslovo1.equals("\u0435"))
				novoslovo ="e";
			else if(staroslovo1.equals("\u0444"))
				novoslovo ="f";
			else if(staroslovo1.equals("\u0433"))
				novoslovo ="g";
			else if(staroslovo1.equals("\u0445"))
				novoslovo ="h";
			else if(staroslovo1.equals("\u0438"))
				novoslovo ="i";
			else if(staroslovo1.equals("\u0458"))
				novoslovo ="j";
			else if(staroslovo1.equals("\u043A"))
				novoslovo ="k";
			else if(staroslovo1.equals("\u043B"))
				 novoslovo ="l";
			else if(staroslovo1.equals("\u043C"))
				novoslovo ="m";
			else if(staroslovo1.equals("\u043D"))
				novoslovo ="n";
			else if(staroslovo1.equals("\u043E"))
				novoslovo ="o";
			else if(staroslovo1.equals("\u043F"))
				novoslovo ="p";
			else if(staroslovo1.equals("\u0440"))
				novoslovo ="r";
			else if(staroslovo1.equals("\u0441"))
				novoslovo ="s";
			else if(staroslovo1.equals("\u0442"))
				novoslovo ="t";
			else if(staroslovo1.equals("\u0443"))
				novoslovo ="u";
			else if(staroslovo1.equals("\u0432"))
				novoslovo ="v";
			else if(staroslovo1.equals("\u0437"))
				novoslovo ="z";
			else if(staroslovo1.equals("\u0410"))
				novoslovo ="A";
			else if(staroslovo1.equals("\u0411"))
				novoslovo ="B";
			else if(staroslovo1.equals("\u0426"))
				novoslovo ="C";
			else if(staroslovo1.equals("\u0414"))
				novoslovo ="D";
			else if(staroslovo1.equals("\u0415"))
				novoslovo ="E";
			else if(staroslovo1.equals("\u0424"))
				novoslovo ="F";
			else if(staroslovo1.equals("\u0413"))
				novoslovo ="G";
			else if(staroslovo1.equals("\u0425"))
				novoslovo ="H";
			else if(staroslovo1.equals("\u0418"))
				novoslovo ="I";
			else if(staroslovo1.equals("\u0408"))
				novoslovo ="J";
			else if(staroslovo1.equals("\u041A"))
				novoslovo ="K";
			else if(staroslovo1.equals("\u041B"))
				novoslovo ="L";
			else if(staroslovo1.equals("\u041C"))
				novoslovo ="M";
			else if(staroslovo1.equals("\u041D"))
				novoslovo ="N";
			else if(staroslovo1.equals("\u041E"))
				novoslovo ="O";
			else if(staroslovo1.equals("\u041F"))
				novoslovo ="P";
			else if(staroslovo1.equals("\u0420"))
				novoslovo ="R";
			else if(staroslovo1.equals("\u0421"))
				novoslovo ="S";
			else if(staroslovo1.equals("\u0422"))
				novoslovo ="T";
			else if(staroslovo1.equals("\u0423"))
				novoslovo ="U";
			else if(staroslovo1.equals("\u0412"))
				novoslovo ="V";
			else if(staroslovo1.equals("\u0417"))
				novoslovo ="Z";
			else if(staroslovo1.equals("\u045B"))       //cj
			{
				if (!ascii)
					novoslovo ="\u0107";
				else novoslovo ="c";
			}
			else if(staroslovo1.equals("\u0447"))       //ch
			{
				if (!ascii)
					novoslovo ="\u010D";
				else novoslovo ="c";
			}
			else if(staroslovo1.equals("\u0452"))       //dj
			{
				if (!ascii)
					novoslovo ="\u0111";
				else novoslovo ="dj";
			}
			else if(staroslovo1.equals("\u0448"))       //sh
			{
				if (!ascii)
					novoslovo ="\u0161";
				else novoslovo ="s";
			}
			else if(staroslovo1.equals("\u0436"))       //zh
			{
				if (!ascii)
					novoslovo ="\u017E";
				else novoslovo ="z";
			}
			else if(staroslovo1.equals("\u040B"))       //Cj
			{
				if (!ascii)
					novoslovo ="\u0106";
				else novoslovo ="C";
			}
			else if(staroslovo1.equals("\u0427"))       //Ch
			{
				if (!ascii)
					novoslovo ="\u010C";
				else novoslovo ="C";
			}
			else if(staroslovo1.equals("\u0402"))       //Dj
			{
				if (!ascii)
					novoslovo ="\u0110";
				else
				{
					if(staroslovo2.matches("\u0402[-\\s.,!:;()A-Z\u0410\u0411\u0426\u0414\u0415\u0424\u0413\u0425\u0418\u0408\u041A\u041B\u041C\u041D\u041E\u041F\u0420\u0421\u0422\u0423\u0412\u0417\u040B\u0427\u0402\u0428\u0416\u040F\u0409\u040A]"))
						novoslovo ="DJ";
					else novoslovo ="Dj";
				}
			}
			else if(staroslovo1.equals("\u0428"))       //Sh
			{
				if (!ascii)
					novoslovo ="\u0160";
				else novoslovo ="S";
			}
			else if(staroslovo1.equals("\u0416"))       //Zh
			{
				if (!ascii)
					novoslovo ="\u017D";
				else novoslovo ="Z";
			}
			else if(staroslovo1.equals("\u045F"))       //dzh
			{
				if (!ascii)
					novoslovo ="d\u017E";
				else novoslovo ="dz";
			}
			else if(staroslovo1.equals("\u0459"))
				novoslovo ="lj";
			else if(staroslovo1.equals("\u045A"))
				novoslovo ="nj";
			else if(staroslovo1.equals("\u040F"))
			{
				if (!ascii)
					novoslovo ="D\u017E";
				else novoslovo ="Dz";
			}
			else if(staroslovo1.equals("\u0409"))
				novoslovo ="Lj";
			else if(staroslovo1.equals("\u040A"))
				novoslovo ="Nj";
			else
				 novoslovo =staroslovo1;
			if (gott.toCharArray().length==i+1) // brisanje razmaka
				novoslovo =null;               //    na kraju
			returning += novoslovo;
		}
		if (ascii)
			return lat2ascii(returning);
		else return returning;
	}
	/**
	 * TODO comment me
	 * @param got
	 * @param ascii
	 * @return
	 */
	private static String cir2latcaps(String got, boolean ascii)
	{
		String returning="", staroslovo, novoslovo;
		for(int i=0; i<got.toCharArray().length; i++)
		{
			staroslovo =got.substring(i,i+1);
			if(staroslovo.equals("\u040A"))
				novoslovo ="NJ";
			else if(staroslovo.equals("\u0409"))
				novoslovo ="LJ";
			else if(staroslovo.equals("\u040F"))
			{
				if (!ascii)
					novoslovo ="D\u017D";
				else novoslovo ="DZ";
			}
			else novoslovo ="";
			returning+=novoslovo;
		} return returning;
	}
	/**
	 * TODO comment me
	 * @param got
	 * @return
	 */
	private static String lat2ascii(String got)
	{
		String returning="", gott=got+" ", staroslovo1, staroslovo2, novoslovo;
		for(int i=0, j=0; i<gott.toCharArray().length && j<gott.toCharArray().length-1; i++, j++)
		{
			staroslovo1 =gott.substring(i,i+1);
			staroslovo2 =gott.substring(j,j+2);
			/*if(staroslovo2.matches("[\u040A\u0409\u040F][-\\s.,!:;()A-Z\u0410\u0411\u0426\u0414\u0415\u0424\u0413\u0425\u0418\u0408\u041A\u041B\u041C\u041D\u041E\u041F\u0420\u0421\u0422\u0423\u0412\u0417\u040B\u0427\u0402\u0428\u0416\u040F\u0409\u040A]"))
				novoslovo=cir2latcaps(staroslovo1, ascii);  //nema i++; j++; jer ne sme da se pomera unapred, jer nece onda konvertovati naredni karakter (iz ovog glomaznog regexa)
			else*/ if(staroslovo1.equals("\u010D")||staroslovo1.equals("\u0107"))
				novoslovo ="c";
			else if(staroslovo1.equals("\u0161"))
				novoslovo ="s";
			else if(staroslovo1.equals("\u017E"))
				novoslovo ="z";
			else if(staroslovo1.equals("\u0111"))
				novoslovo ="dj";
			else if(staroslovo1.equals("\u0106")||staroslovo1.equals("\u010C"))
				novoslovo ="C";
			else if(staroslovo1.equals("\u0160"))
				novoslovo ="S";
			else if(staroslovo1.equals("\u017D"))
				novoslovo ="Z";
			else if(staroslovo1.equals("\u0110"))
				novoslovo ="Dj";
			else if(staroslovo2.equals("d\u017E"))
				novoslovo ="dz";
			else if(staroslovo2.equals("D\u017E"))
				novoslovo ="Dz";
			else if(staroslovo2.equals("D\u017D"))
				novoslovo ="DZ";
			else
				 novoslovo =staroslovo1;
			if (gott.toCharArray().length==i+1) // brisanje razmaka
				novoslovo =null;               //    na kraju
			returning+=novoslovo;
		}
		return returning;
	}
	/**
	 * TODO comment me
	 * @param pane2text
	 * @return
	 */
	public static String rimski(final String pane2text)
	{
		String returning="", got=pane2text+"            "; // 12 razmaka
		int gotclear=pane2text.toCharArray().length;         // broj karaktera u pejnu
		//Transliterator.pane2.setText("");                       //praznjenje pejna
		String staroslovo1, staroslovo2, staroslovo3, staroslovo4, staroslovo5, staroslovo6,
		staroslovo7, staroslovo8, staroslovo9, staroslovo10, staroslovo11, staroslovo12;   //novi stringovi za "iteraciju" kroz petlju
		String novoslovo, ripit="[\u0418\u041C\u0414\u0412\u041B\u0426X]";
		for(int i=0, j=0, k=0, l=0, m=0, n=0, o=0, p=0, r=0, s=0, t=0, u=0;
			i<got.toCharArray().length && j<got.toCharArray().length-1 &&
			k<got.toCharArray().length-2 && l<got.toCharArray().length-3 &&
			m<got.toCharArray().length-4 && n<got.toCharArray().length-5 &&
			o<got.toCharArray().length-6 && p<got.toCharArray().length-7 &&
			r<got.toCharArray().length-8 && s<got.toCharArray().length-9 &&
			t<got.toCharArray().length-10 && u<got.toCharArray().length-11;
			i++, j++, k++, l++, m++, n++, o++, p++, r++, s++, t++, u++){
			staroslovo1 =got.substring(i,i+1);  staroslovo2 =got.substring(j,j+2);
			staroslovo3 =got.substring(k,k+3);  staroslovo4 =got.substring(l,l+4);
			staroslovo5 =got.substring(m,m+5);  staroslovo6 =got.substring(n,n+6);
			staroslovo7 =got.substring(o,o+7);  staroslovo8 =got.substring(p,p+8);
			staroslovo9 =got.substring(r,r+9);  staroslovo10 =got.substring(s,s+10);
			staroslovo11 =got.substring(t,t+11);  staroslovo12 =got.substring(u,u+12);
			if(staroslovo1.matches(ripit)&&gotclear==1)
				novoslovo =staroslovo1;
			else if(staroslovo3.equals(" \u0418 "))
			{
				novoslovo =cir2rim(staroslovo3);
				i=i+2; j=j+2; k=k+2; l=l+2; m=m+2; n=n+2; o=o+2; p=p+2; r=r+2; s=s+2; t=t+2; u=u+2;
			}
			/*else if(staroslovo12.matches("[a-zA-Z.,!?:/*();\\s-]{0,2}"+ripit+"{0,4}[-\\s]"+ripit+"{0,4}[a-zA-Z.,!?:/*();\\s-]{0,2}"))
			{
				novoslovo=cir2rim(staroslovo12);
				i=i+11; j=j+11; k=k+11; l=l+11; m=m+11; n=n+11; o=o+11; p=p+11; r=r+11; s=s+11; t=t+11; u=u+11;
			}*/          // ne radi, treba popraviti... ne znam kako

			else if((staroslovo12.matches("[-|\\s]"+ripit+"{11}")&&gotclear==u+12)||
					(staroslovo12.matches(ripit+"{12}")&&gotclear==12)||
					staroslovo12.matches("[{\\[(]"+ripit+"{10}[-)\\]}\\s]"))
			{
				novoslovo =cir2rim(staroslovo12);
				i=i+11; j=j+11; k=k+11; l=l+11; m=m+11; n=n+11; o=o+11; p=p+11; r=r+11; s=s+11; t=t+11; u=u+11;
			}
			else if((staroslovo11.matches("[-|\\s]"+ripit+"{10}")&&gotclear==t+11)||
					(staroslovo11.matches(ripit+"{11}")&&gotclear==11)||
					staroslovo11.matches("[{\\[(]"+ripit+"{9}[-)\\]}\\s]"))
			{
				novoslovo =cir2rim(staroslovo11);
				i=i+10; j=j+10; k=k+10; l=l+10; m=m+10; n=n+10; o=o+10; p=p+10; r=r+10; s=s+10; t=t+10; u=u+10;
			}
			else if((staroslovo10.matches("[-|\\s]"+ripit+"{9}")&&gotclear==s+10)||
					(staroslovo10.matches(ripit+"{10}")&&gotclear==10)||
					staroslovo10.matches("[{\\[(]"+ripit+"{8}[-)\\]}\\s]"))
			{
				novoslovo =cir2rim(staroslovo10);
				i=i+9; j=j+9; k=k+9; l=l+9; m=m+9; n=n+9; o=o+9; p=p+9; r=r+9; s=s+9; t=t+9; u=u+9;
			}
			else if((staroslovo9.matches("[-|\\s]"+ripit+"{8}")&&gotclear==r+9)||
					(staroslovo9.matches(ripit+"{9}")&&gotclear==9)||
					staroslovo9.matches("[{\\[(]"+ripit+"{8}[-)\\]}\\s]"))
			{
				novoslovo =cir2rim(staroslovo9);
				i=i+8; j=j+8; k=k+8; l=l+8; m=m+8; n=n+8; o=o+8; p=p+8; r=r+8; s=s+8; t=t+8; u=u+8;
			}
			else if((staroslovo8.matches("[-|\\s]"+ripit+"{7}")&&gotclear==p+8)||
					(staroslovo8.matches(ripit+"{8}")&&gotclear==8)||
					staroslovo8.matches("[{\\[(]"+ripit+"{6}[-)\\]}\\s]"))
			{
				novoslovo =cir2rim(staroslovo8);
				i=i+7; j=j+7; k=k+7; l=l+7; m=m+7; n=n+7; o=o+7; p=p+7; r=r+7; s=s+7; t=t+7; u=u+7;
			}
			else if((staroslovo7.matches("[-|\\s]"+ripit+"{6}")&&gotclear==o+7)||
					(staroslovo7.matches(ripit+"{7}")&&gotclear==7)||
					staroslovo7.matches("[{\\[(]"+ripit+"{5}[-)\\]}\\s]"))
			{
				novoslovo =cir2rim(staroslovo7);
				i=i+6; j=j+6; k=k+6; l=l+6; m=m+6; n=n+6; o=o+6; p=p+6; r=r+6; s=s+6; t=t+6; u=u+6;
			}
			else if((staroslovo6.matches("[-|\\s]"+ripit+"{5}")&&gotclear==n+6)||
					(staroslovo6.matches(ripit+"{6}")&&gotclear==6)||
					staroslovo6.matches("[{\\[(]"+ripit+"{4}[-)\\]}\\s]"))
			{
				novoslovo =cir2rim(staroslovo6);
				i=i+5; j=j+5; k=k+5; l=l+5; m=m+5; n=n+5; o=o+5; p=p+5; r=r+5; s=s+5; t=t+5; u=u+5;
			}
			else if((staroslovo5.matches("[-|\\s]"+ripit+"{4}")&&gotclear==m+5)||
					(staroslovo5.matches(ripit+"{5}")&&gotclear==5)||
					staroslovo5.matches("[{\\[(]"+ripit+"{3}[-)\\]}\\s]"))
			{
				novoslovo =cir2rim(staroslovo5);
				i=i+4; j=j+4; k=k+4; l=l+4; m=m+4; n=n+4; o=o+4; p=p+4; r=r+4; s=s+4; t=t+4; u=u+4;
			}
			else if((staroslovo4.matches("[-|\\s]"+ripit+"{3}")&&gotclear==l+4)||
					(staroslovo4.matches(ripit+"{4}")&&gotclear==4)||
					staroslovo4.matches("[{\\[(]"+ripit+"{2}[-)\\]}\\s]"))
			{
				novoslovo =cir2rim(staroslovo4);
				i=i+3; j=j+3; k=k+3; l=l+3; m=m+3; n=n+3; o=o+3; p=p+3; r=r+3; s=s+3; t=t+3; u=u+3;
			}
			else if((staroslovo3.matches("[-|\\s]"+ripit+"{2}")&&gotclear==k+3)||
					(staroslovo3.matches(ripit+"{3}")&&gotclear==3)||
					staroslovo3.matches("[{\\[(]"+ripit+"[-)\\]}\\s]"))
			{
				novoslovo =cir2rim(staroslovo3);
				i=i+2; j=j+2; k=k+2; l=l+2; m=m+2; n=n+2; o=o+2; p=p+2; r=r+2; s=s+2; t=t+2; u=u+2;
			}
			else if((staroslovo2.matches("[-|\\s]"+ripit)&&gotclear==j+2)||
				(staroslovo2.matches(ripit+"{2}")&&gotclear==2))
			{
				novoslovo =cir2rim(staroslovo2);
				i++; j++; k++; l++; m++; n++; o++; p++; r++; s++; t++; u++;
			}

			else if(staroslovo12.matches("[-|\\s]"+ripit+"{10}"+punct))
			{
				novoslovo =cir2rim(staroslovo12);
				i=i+11; j=j+11; k=k+11; l=l+11; m=m+11; n=n+11; o=o+11; p=p+11; r=r+11; s=s+11; t=t+11; u=u+11;
			}
			else if(staroslovo11.matches("[-|\\s]"+ripit+"{9}"+punct)||
					(staroslovo11.matches(ripit+"{10}"+punct)&&i==0))
			{
				novoslovo =cir2rim(staroslovo11);
				i=i+10; j=j+10; k=k+10; l=l+10; m=m+10; n=n+10; o=o+10; p=p+10; r=r+10; s=s+10; t=t+10; u=u+10;
			}
			else if(staroslovo10.matches("[-|\\s]"+ripit+"{8}"+punct)||
					(staroslovo10.matches(ripit+"{9}"+punct)&&i==0)||
					(staroslovo10.matches(ripit+"{10}")&&gotclear==10))
			{
				novoslovo =cir2rim(staroslovo10);
				i=i+9; j=j+9; k=k+9; l=l+9; m=m+9; n=n+9; o=o+9; p=p+9; r=r+9; s=s+9; t=t+9; u=u+9;
			}
			else if(staroslovo9.matches("[-|\\s]"+ripit+"{7}"+punct)||
					(staroslovo9.matches(ripit+"{8}"+punct)&&i==0)||
					(staroslovo9.matches(ripit+"{9}")&&gotclear==9))
			{
				novoslovo =cir2rim(staroslovo9);
				i=i+8; j=j+8; k=k+8; l=l+8; m=m+8; n=n+8; o=o+8; p=p+8; r=r+8; s=s+8; t=t+8; u=u+8;
			}
			else if(staroslovo8.matches("[-|\\s]"+ripit+"{6}"+punct)||
					(staroslovo8.matches(ripit+"{7}"+punct)&&i==0)||
					(staroslovo8.matches(ripit+"{8}")&&gotclear==8))
			{
				novoslovo =cir2rim(staroslovo8);
				i=i+7; j=j+7; k=k+7; l=l+7; m=m+7; n=n+7; o=o+7; p=p+7; r=r+7; s=s+7; t=t+7; u=u+7;
			}
			else if(staroslovo7.matches("[-|\\s]"+ripit+"{5}"+punct)||
					(staroslovo7.matches(ripit+"{6}"+punct)&&i==0)||
					(staroslovo7.matches(ripit+"{7}")&&gotclear==7))
			{
				novoslovo =cir2rim(staroslovo7);
				i=i+6; j=j+6; k=k+6; l=l+6; m=m+6; n=n+6; o=o+6; p=p+6; r=r+6; s=s+6; t=t+6; u=u+6;
			}
			else if(staroslovo6.matches("[-|\\s]"+ripit+"{4}"+punct)||
					(staroslovo6.matches(ripit+"{5}"+punct)&&i==0)||
					(staroslovo6.matches(ripit+"{6}")&&gotclear==6))
			{
				novoslovo =cir2rim(staroslovo6);
				i=i+5; j=j+5; k=k+5; l=l+5; m=m+5; n=n+5; o=o+5; p=p+5; r=r+5; s=s+5; t=t+5; u=u+5;
			}
			else if(staroslovo5.matches("[-|\\s]"+ripit+"{3}"+punct)||
					(staroslovo5.matches(ripit+"{4}"+punct)&&i==0)||
					(staroslovo5.matches(ripit+"{5}")&&gotclear==5))
			{
				novoslovo =cir2rim(staroslovo5);
				i=i+4; j=j+4; k=k+4; l=l+4; m=m+4; n=n+4; o=o+4; p=p+4; r=r+4; s=s+4; t=t+4; u=u+4;
			}
			else if(staroslovo4.matches("[-|\\s]"+ripit+"{2}"+punct)||
					(staroslovo4.matches(ripit+"{3}"+punct)&&i==0)||
					(staroslovo4.matches(ripit+"{4}")&&gotclear==4))
			{
				novoslovo =cir2rim(staroslovo4);
				i=i+3; j=j+3; k=k+3; l=l+3; m=m+3; n=n+3; o=o+3; p=p+3; r=r+3; s=s+3; t=t+3; u=u+3;
			}
			else if(staroslovo3.matches("[-|\\s]"+ripit+punct)||
				(staroslovo3.matches(ripit+"{2}"+punct)&&i==0))
			{
				novoslovo =cir2rim(staroslovo3);
				i=i+2; j=j+2; k=k+2; l=l+2; m=m+2; n=n+2; o=o+2; p=p+2; r=r+2; s=s+2; t=t+2; u=u+2;
			}

			else if(staroslovo3.matches("[.][\\s]\u0418")&&k==0)
			{
				novoslovo =staroslovo3;
				i=i+2; j=j+2; k=k+2; l=l+2; m=m+2; n=n+2; o=o+2; p=p+2; r=r+2; s=s+2; t=t+2; u=u+2;
			}
			else if(staroslovo4.matches("[.][\\s]\u0418[\\s,]"))                     //". I " ne dira "I"
			{
				novoslovo =staroslovo4;
				i=i+3; j=j+3; k=k+3; l=l+3; m=m+3; n=n+3; o=o+3; p=p+3; r=r+3; s=s+3; t=t+3; u=u+3;
			}
			else if((staroslovo2.matches("[\u041C\u0414\u0412\u041B\u0426X]"+punct) && i==0)||
				(staroslovo2.matches(ripit+"{2}")&&gotclear==2))
			{
				novoslovo =cir2rim(staroslovo2);
				i++; j++; k++; l++; m++; n++; o++; p++; r++; s++; t++; u++;
			}
			else if(staroslovo2.matches("\u0418[\\s,]") && i==0)
			{
				novoslovo =staroslovo2;
				i++; j++; k++; l++; m++; n++; o++; p++; r++; s++; t++; u++;
			}
			else if(staroslovo2.matches("\u0418[-.|!?:*/(+);]") && i==0)
			{
				novoslovo =cir2rim(staroslovo2);
				i++; j++; k++; l++; m++; n++; o++; p++; r++; s++; t++; u++;
			}
			else
				novoslovo =staroslovo1;
			if (got.toCharArray().length==i+12) // brisanje razmaka
				novoslovo ="";               //    na kraju
			returning+=novoslovo;
		}
		return returning;
	}
	/**
	 * TODO comment me
	 * @param got
	 * @return
	 */
	private static String cir2rim(String got)
	{
		String returning ="", staroslovo, novoslovo;
		for(int i=0; i<got.toCharArray().length; i++)
		{
			staroslovo =got.substring(i,i+1);
			if(staroslovo.equals("\u0426"))
				novoslovo ="C";
			else if(staroslovo.equals("\u0414"))
				novoslovo ="D";
			else if(staroslovo.equals("\u0418"))
				novoslovo ="I";
			else if(staroslovo.equals("\u041B"))
				novoslovo ="L";
			else if(staroslovo.equals("\u041C"))
				novoslovo ="M";
			else if(staroslovo.equals("\u0412"))
				novoslovo ="V";
			else if(staroslovo.equals("X"))
				novoslovo ="X";
			else if(staroslovo.equals(" "))
				novoslovo =" ";
			else novoslovo =staroslovo;
			returning +=novoslovo;
		}
		System.out.println(returning);
		return returning;
	}
	/**
	 * TODO comment me
	 * @param got
	 * @param djon
	 * @return
	 */
	private static String rimskiTacka(String got, boolean djon)
	{
		String exit="";
		String li[]=got.split("[.]");
		for (int i=0; i<li.length; i++)
		{
			if (i==li.length-1)
			{
				if (li[i].matches(rimre))
					exit+=li[i];
				else exit+=lat2cir(li[i], djon, 0);
			}else
			{
				if (li[i].matches(rimre))
					exit+=li[i]+".";
				else exit+=lat2cir(li[i], djon, 0)+".";
			}
		}
		return exit;
	}
}
