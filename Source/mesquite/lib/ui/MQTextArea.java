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

import java.awt.AWTEvent;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.TextArea;
import java.awt.Toolkit;
import java.awt.event.PaintEvent;

import mesquite.lib.Debugg;
import mesquite.lib.Listable;
import mesquite.lib.MesquiteCommand;
import mesquite.lib.Nameable;

/* �������������������� */
/* [Search for MQLINUX] -- Intermediary class for workaround of StackOverflowError in Linux JDK 11 - 23 (at least!). 
 * These classes intercept validate and resize components on another thread in hopes of avoiding stack overflow error */
/* ======================================================================== */
public class MQTextArea extends TextArea implements MQComponent, Listable, Nameable {

	public MQTextArea () {
		super();
		helper = new MQComponentHelper(this);
		Toolkit.getDefaultToolkit().addAWTEventListener(event -> {
		    reportEvent(event);
		}, AWTEvent.PAINT_EVENT_MASK);
	}
	public MQTextArea (String s) {
		super(s);
		helper = new MQComponentHelper(this);
		Toolkit.getDefaultToolkit().addAWTEventListener(event -> {
		    reportEvent(event);
		}, AWTEvent.PAINT_EVENT_MASK);
	}
	public MQTextArea (String s, int a, int b, int c) {
		super(s, a, b, c);
		helper = new MQComponentHelper(this);
		Toolkit.getDefaultToolkit().addAWTEventListener(event -> {
		    reportEvent(event);
		}, AWTEvent.PAINT_EVENT_MASK);
	}

	void reportEvent(AWTEvent event){
	    if (event instanceof PaintEvent && event.getSource() instanceof MQTextArea) {
	        PaintEvent pe = (PaintEvent) event;
	        String name =((MQTextArea)event.getSource()).getName();
	        if (false && name != null && name.startsWith("LOG")) {
	       // System.err.println("PaintEvent ID: " + pe.getID() + " | textArea: " + ((MQTextArea)event.getSource()).getName());
	        System.err.printf("ID=%d | Rect=%s | QueuePeek=%s%n",
	                pe.getID(),
	                pe.getUpdateRect(),
	                Toolkit.getDefaultToolkit().getSystemEventQueue().peekEvent(PaintEvent.PAINT) != null
	            );
	        }
	        }
	}
	String name;
	public void setName(String s){
		name = s;
	}
	public String getName(){
		return name;
	}

	//###########################################################
	/*################################################################
	 *  The following overrides were built to avoid the frequent StackOverflowErrors on Linux Java post-1.8, 
	 *  but were extended in part to other OSs. See also others satisfying MQComponent interface.
	 */		

	void debugNotify(int loc){
		if (verbose){
			if (loc != 21)
				return;
			MesquiteWindow w = MesquiteWindow.mesquiteWindowOfComponent(this);
			if (w == null)
				Debugg.errln("mqt (no window) " + getName() + " " + loc + " count " + nCount++ + " " + MesquiteWindow.ancestryOfComponent(this));
			else 
				Debugg.errln("mqt " + w.getTitle() + " " + getName() + " " + loc + " count " + nCount++ + " " + MesquiteWindow.ancestryOfComponent(this));
		

		}
	}

	int nCount = 0;
	public boolean verbose = false;

	MQComponentHelper helper = new MQComponentHelper(this);
	public MQComponentHelper getHelper(){
		return helper;
	}
	public void repaint(){
		debugNotify(20);
		super.repaint();
	}

	public boolean repaintDelayed = false;
	public boolean delayJustLifted = false;
	long lastRepaintTime = 0;
	long stormDelay = 0;
	public void setStormDelay(int sD){
		stormDelay = sD;
	}
	public void paint(Graphics g){
		if (repaintDelayed)
			return;
		if (!delayJustLifted && stormDelay>0){
			if (lastRepaintTime == 0 || System.currentTimeMillis() - lastRepaintTime < stormDelay){
				MesquiteWindow w = MesquiteWindow.mesquiteWindowOfComponent(this);
				if (w != null){
					//lastRepaintTime = System.currentTimeMillis();
					repaintDelayed = true;
					w.addToDelayedRepaintQueue(200);
					
					if (verbose) Debugg.errln("ON DELAYED REPAINT QUEUE " + (System.currentTimeMillis() - (lastRepaintTime) + lastRepaintTime) + " lrt " + lastRepaintTime);
					return;
				}
			}
		}
		if (verbose) Debugg.errln("   >> diff " + (System.currentTimeMillis() - lastRepaintTime) + " lrt " + lastRepaintTime);
		lastRepaintTime = System.currentTimeMillis();
		debugNotify(21);
		super.paint(g);
		delayJustLifted = false;
	}
	public void update(Graphics g){
		debugNotify(22);
		super.update(g);
	}
	
	public void superValidate(){
		debugNotify(0);
		super.validate();
	}
	public void superSetBounds(int x, int y, int w, int h){
		debugNotify(1);
		super.setBounds(x,y,w,h);
	}
	public void superSetFont (Font f){
		debugNotify(2);
		super.setFont(f);
	}
	public void superSetSize (int w, int h){

		debugNotify(3);

		super.setSize(w,h);
	}
	public void superSetLocation (int x, int y){
		debugNotify(4);
		super.setLocation(x,y);
	}
	public Dimension superGetPreferredSize(){
		debugNotify(5);
		return super.getPreferredSize();
	}
	public void superLayout(){
		debugNotify(6);
		super.layout();
	}
	public void superInvalidate(){
		debugNotify(7);
		super.invalidate();
	}
	/* - - - - - - */
	public void invalidate (){
		debugNotify(8);
		if (helper == null)
			superInvalidate();
		else
			helper.invalidate();
	}

	public void setFont (Font f){
		debugNotify(9);
		if (helper == null)
			superSetFont(f);
		else
			helper.setFont(f);
	}
	public void setSize (int w, int h){
		debugNotify(10);
		if (helper == null)
			superSetSize(w,h);
		else
			helper.setSize(w, h);
	}
	public void setLocation (int x, int y){
		debugNotify(11);
		if (helper == null)
			superSetLocation(x, y);
		else
			helper.setLocation(x,y);
	}
	public Dimension getPreferredSize() {
		debugNotify(12);
		if (helper == null)
			return superGetPreferredSize();
		else
			return helper.getPreferredSize();
	}
	public void setText(String s){
		debugNotify(13);
		super.setText(s);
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
