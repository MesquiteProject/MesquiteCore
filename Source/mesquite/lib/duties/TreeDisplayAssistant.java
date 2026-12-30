/* Mesquite source code.  Copyright 1997 and onward, W. Maddison and D. Maddison. 


Disclaimer:  The Mesquite source code is lengthy and we are few.  There are no doubt inefficiencies and goofs in this code. 
The commenting leaves much to be desired. Please approach this source code with the spirit of helping out.
Perhaps with your help we can be more than a few, and make Mesquite better.

Mesquite is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY.
Mesquite's web site is http://mesquiteproject.org

This source code and its compiled class files are free and modifiable under the terms of 
GNU Lesser General Public License.  (http://www.gnu.org/copyleft/lesser.html)
*/
package mesquite.lib.duties;

import mesquite.lib.MesquiteModule;
import mesquite.lib.taxa.Taxa;
import mesquite.lib.tree.TreeDisplay;
import mesquite.lib.tree.TreeDisplayExtra;


/* ======================================================================== */
/*A superclass for the various subclasses of TreeDisplayAssistants (I, D and A). 
 * If a module subclasses this directly, it won't appear in UI's, but it can be used by commanding the tree window via newAssistant*/

public abstract class TreeDisplayAssistant extends TreeWDIAssistant  {
	
   	 public Class getDutyClass() {
   	 	return TreeDisplayAssistant.class;
   	 }
 	 public String getFunctionIconPath(){
   		 return getRootImageDirectoryPath() + "functionIcons/treeWindow.gif";
   	 }
	public String getDutyName() {
 		return "Assistant for Tree Display";
   	 }
	public  abstract TreeDisplayExtra createTreeDisplayExtra(TreeDisplay treeDisplay);
	public  Taxa getTaxa(){
		MesquiteModule mb = findEmployerWithDuty(TreeWindowMaker.class);
		if (mb != null)
			return ((TreeWindowMaker)mb).getTaxa();
		return null;
	}

}


