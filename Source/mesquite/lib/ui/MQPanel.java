/* Mesquite source code.  Copyright 1997 and onward, W. Maddison and D. Maddison. 


Disclaimer:  The Mesquite source code is lengthy and we are few.  There are no doubt inefficiencies and goofs in this code. 
The commenting leaves much to be desired. Please approach this source code with the spirit of helping out.
Perhaps with your help we can be more than a few, and make Mesquite better.

Mesquite is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY.
Mesquite's web site is http://mesquiteproject.org

This source code and its compiled class files are free and modifiable under the terms of 
GNU Lesser General Public License.  (http://www.gnu.org/copyleft/lesser.html)
 */
package mesquite.lib.ui;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.Panel;

import mesquite.lib.Debugg;
import mesquite.lib.MesquiteTrunk;

/* �������������������� */
/*  [Search for MQLINUX] -- Intermediary class for workaround of StackOverflowError in Linux JDK 11 - 23 (at least!). 
 * These classes intercept validate and resize components on another thread in hopes of avoiding stack overflow error */
/* ======================================================================== */
public class MQPanel extends Panel implements MQComponent {
	public static long repaintRequestsTotal =0;

	public MQPanel () {
		super();
		helper = new MQComponentHelper(this);
	}
	public void repaint(){
		super.repaint();
		repaintRequestsTotal++;
	}
	void debugNotify(int loc){
		if (verbose){
			MesquiteWindow w = MesquiteWindow.mesquiteWindowOfComponent(this);
			if (w == null)
				Debugg.errln("mqp (no window) " + loc + " count " + nCount++ + " " + MesquiteWindow.ancestryOfComponent(this));
			else 
				Debugg.errln("mqp " + w.getTitle() + " " + loc + " count " + nCount++);

		}
	}

	int nCount = 0;
	boolean verbose = false;
	//###########################################################
	/*################################################################
	 *  The following overrides were built to avoid the frequent StackOverflowErrors on Linux Java post-1.8, 
	 *  but were extended in part to other OSs. See also others satisfying MQComponent interface.
	 */		
	MQComponentHelper helper = new MQComponentHelper(this);
	public MQComponentHelper getHelper(){
		return helper;
	}
	public void validateTree(){
		debugNotify(0);
		//if (!MesquiteWindow.itemIsShown(this))
		//	return;
		if (MesquiteTrunk.quitting)
			return;
		super.validateTree();
	}
	public void superValidate(){
		debugNotify(1);
		//if (!MesquiteWindow.itemIsShown(this))
		//	return;
		if (MesquiteTrunk.quitting)
			return;
		super.validate();
	}
	public void superSetBounds(int x, int y, int w, int h){
		debugNotify(2);
		super.setBounds(x,y,w,h);
	}
	public void superSetFont (Font f){
		debugNotify(3);
	super.setFont(f);
	}
	public void superSetSize (int w, int h){
		debugNotify(4);
		super.setSize(w,h);
	}
	public void superSetLocation (int x, int y){
		debugNotify(5);
		super.setLocation(x,y);
	}
	public Dimension superGetPreferredSize(){
		debugNotify(6);
		return super.getPreferredSize();
	}
	public void superLayout(){
		debugNotify(7);
		super.layout();
	}
	public void superInvalidate(){
		debugNotify(8);
		super.invalidate();
	}
	/* - - - - - - */
	public void invalidate (){
		debugNotify(9);
		if (helper == null)
			superInvalidate();
		else
			helper.invalidate();
	}

	public void setFont (Font f){
		debugNotify(10);
		if (helper == null)
			superSetFont(f);
		else
			helper.setFont(f);
	}
	public void setSize (int w, int h){
		debugNotify(11);
		if (helper == null)
			superSetSize(w,h);
		else
			helper.setSize(w, h);
	}
	public void setLocation (int x, int y){
		debugNotify(12);
		if (helper == null)
			superSetLocation(x, y);
		else
			helper.setLocation(x,y);
	}
	public Dimension getPreferredSize() {
		debugNotify(13);
		if (helper == null)
			return superGetPreferredSize();
		else
			return helper.getPreferredSize();
	}
	public void layout(){
		debugNotify(14);
		if (helper == null)
			superLayout();
		else
			helper.layout();
	}
	public void validate(){
		debugNotify(15);
		if (helper == null)
			superValidate();
		else
			helper.validate();
	}
	public void setBounds(int x, int y, int w, int h){
		debugNotify(16);
		if (helper == null)
			superSetBounds(x,y,w,h);
		else
			helper.setBounds(x,y,w,h);
	}
	/*###########################################################*/
	//###########################################################


}
