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
			if (name == null || !name.startsWith("LOG"))
				return;
			MesquiteWindow w = MesquiteWindow.mesquiteWindowOfComponent(this);
			if (w == null)
				Debugg.errln("mqt (no window) " + getName() + " " + loc + " count " + nCount++ + " " + MesquiteWindow.ancestryOfComponent(this));
			else 
				Debugg.errln("mqt " + w.getTitle() + " " + getName() + " " + loc + " count " + nCount++ + " " + MesquiteWindow.ancestryOfComponent(this));


		}
	}

	int nCount = 0;
	public boolean verbose = true;

	MQComponentHelper helper = new MQComponentHelper(this);
	public MQComponentHelper getHelper(){
		return helper;
	}
	public void repaint(){
		debugNotify(20);
		super.repaint();
	}

	/* Because of repaint storm in macOS 26+ during live resizing, a storm delay can be set to delay painting
	 * until after a pause in paint requests.
	 */
	boolean repaintPending = false;
	boolean pleaseDraw = true;
	//boolean clockCheckAfterDelay = false;
	long lastRepaintRequestTime = 0;
	long stormDelay = 0;
	
	public void clockWatcherCheck(){
		//if (verbose) Debugg.errln("  diff "  + (System.currentTimeMillis() - lastRepaintRequestTime));
		if (!repaintPending){
		}
		else if (System.currentTimeMillis() - lastRepaintRequestTime > stormDelay){
			if (verbose) Debugg.errln("  enabling drawing CWR "  );
			pleaseDraw = true;
			repaint();
		}
	}
	public void setStormDelay(int sD){
		stormDelay = sD;
	}
	
	public void update(Graphics g){
		if (stormDelay>0){ //don't draw at first request, but wait for a pause
			if (pleaseDraw){
				repaintPending = false;
				pleaseDraw = false;
				lastRepaintRequestTime = 0;
				if (verbose) Debugg.errln("  updating "  + nCount++);
				debugNotify(24);
				super.update(g);
			}
			else { //this is a first request of this batch
				repaintPending = true;
				lastRepaintRequestTime = System.currentTimeMillis();
				if (verbose) Debugg.errln("  DELAYED "  + nCount++);
			}
		}
		else { //no storm delay -- just paint
			//if (verbose) Debugg.errln("   >> diff " + (System.currentTimeMillis() - lastRepaintRequestTime) + " lrt " + lastRepaintRequestTime);
			debugNotify(22);
			lastRepaintRequestTime = 0;
			repaintPending = false;
			super.update(g);
		}
	}
	/*-----------------------*/
	public void paint(Graphics g){
		super.paint(g);
		/*
		if (stormDelay>0){ //don't draw at first request, but wait for a pause
			if (pleaseDraw){
				repaintPending = false;
				pleaseDraw = false;
				lastRepaintRequestTime = 0;
				if (verbose) Debugg.errln("  painting "  + nCount++);
				debugNotify(23);
				super.paint(g);
			}
			else { //this is a first request of this batch
				repaintPending = true;
				lastRepaintRequestTime = System.currentTimeMillis();
				if (verbose) Debugg.errln("  DELAYED "  + nCount++);
			}
		}
		else { //no storm delay -- just paint
			//if (verbose) Debugg.errln("   >> diff " + (System.currentTimeMillis() - lastRepaintRequestTime) + " lrt " + lastRepaintRequestTime);
			//lastRepaintRequestTime = System.currentTimeMillis();
			debugNotify(21);
			lastRepaintRequestTime = 0;
			repaintPending = false;
			super.paint(g);
		}
		*/
	}
	/*
	 * public void paint(Graphics g){
		if (stormDelay>0){ //don't draw at first request, but wait for a pause
			if (verbose) Debugg.errln("  storm delay " + stormDelay + " lrrt " + lastRepaintRequestTime + " ccad " + clockCheckAfterDelay);
			if (lastRepaintRequestTime == 0){ //this is a first request of this batch
				if (verbose) Debugg.errln("  first delay ");
				if (!delayFurther()){ //attempt to delay; if unsuccessful then just draw
					lastRepaintRequestTime = 0;
					repaintDelayed = false;
					super.paint(g);
				}
			}
			else if (clockCheckAfterDelay){ //This is the ClockWatcherThread checking in
				if (System.currentTimeMillis() - lastRepaintRequestTime > stormDelay){ //paint, because there has been a sufficient pause
					if (verbose) Debugg.errln("  enough time ");
					lastRepaintRequestTime = 0;
					repaintDelayed = false;
					super.paint(g);
				}
				else {
					if (verbose) Debugg.errln("  NOT enough time ");
					if (!delayFurther()){ //pause not long enough; attempt to delay again
					repaintDelayed = false;
					lastRepaintRequestTime = 0;
					super.paint(g);
				}
				}

			}
			else if (!repaintDelayed) { //no delay, just proceed
				if (verbose) Debugg.errln("  just paint ");
				repaintDelayed = false;
				lastRepaintRequestTime = 0;
				super.paint(g);
			}
		}
		else { //no storm delay -- just paint
			//if (verbose) Debugg.errln("   >> diff " + (System.currentTimeMillis() - lastRepaintRequestTime) + " lrt " + lastRepaintRequestTime);
			//lastRepaintRequestTime = System.currentTimeMillis();
			//debugNotify(21);
			lastRepaintRequestTime = 0;
			super.paint(g);
		}
		clockCheckAfterDelay = false;
	}
	 * 
	 */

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
