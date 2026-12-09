/* Mesquite source code.  Copyright 1997 and onward, W. Maddison and D. Maddison. 


Disclaimer:  The Mesquite source code is lengthy and we are few.  There are no doubt inefficiencies and goofs in this code. 
The commenting leaves much to be desired. Please approach this source code with the spirit of helping out.
Perhaps with your help we can be more than a few, and make Mesquite better.

Mesquite is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY.
Mesquite's web site is http://mesquiteproject.org

This source code and its compiled class files are free and modifiable under the terms of 
GNU Lesser General Public License.  (http://www.gnu.org/copyleft/lesser.html)
 */
package mesquite.basic.TreePartitionHelper;
/*~~  */

import java.awt.Color;

import mesquite.categ.lib.DNAData;
import mesquite.trees.ManageTreePartitions.ManageTreePartitions;
import mesquite.lib.AssociableWithSpecs;
import mesquite.lib.CommandChecker;
import mesquite.lib.Debugg;
import mesquite.lib.ListableVector;
import mesquite.lib.MesquiteCommand;
import mesquite.lib.MesquiteFile;
import mesquite.lib.MesquiteInteger;
import mesquite.lib.MesquiteListener;
import mesquite.lib.MesquiteMessage;
import mesquite.lib.MesquiteModule;
import mesquite.lib.MesquiteString;
import mesquite.lib.Notification;
import mesquite.lib.SelectionInformer;
import mesquite.lib.SpecsSet;
import mesquite.lib.SpecsSetVector;
import mesquite.lib.StringLister;
import mesquite.lib.StringUtil;
import mesquite.lib.tree.TreeGroup;
import mesquite.lib.tree.TreeGroupVector;
import mesquite.lib.tree.TreePartition;
import mesquite.lib.tree.TreeVector;
import mesquite.lib.duties.TreesSelectedUtility;
import mesquite.lib.ui.ListDialog;
import mesquite.lib.ui.MesquiteSubmenuSpec;
import mesquite.lib.ui.MesquiteWindow;
import mesquite.lists.lib.GroupDialog;
import mesquite.lists.lib.TreeListPartitionUtil;

/* ======================================================================== */
public class TreePartitionHelper extends TreesSelectedUtility {
	//"@TREEGROUP
	TreeVector trees;
	/*.................................................................................................................*/
	public String getName() {
		return "Tree Partition Helper";
	}
	public String getExplanation() {
		return "Controls adjustments to tree partitions (e.g., in List of Trees, Groups column)." ;
	}
	/*.................................................................................................................*/
	TreeGroupVector groups;
	SelectionInformer selectionInformer;
	/*.................................................................................................................*/
	public boolean startJob(String arguments, Object condition, boolean hiredByName) {
		groups = (TreeGroupVector)getProject().getFileElement(TreeGroupVector.class, 0);
		return true;
	}

	int touchedTree = -1;
	public void treeTouched(int it){  //an additional possibility for setting
		touchedTree = it;
	}
	MesquiteInteger pos = new MesquiteInteger(0);
 	public void setTreesBlock(TreeVector trees){
 		this.trees = trees;
 	}
	/*.................................................................................................................*/
	private void setPartition(TreeGroup group, String arguments){
		if (selectionInformer !=null && trees!=null) {
			boolean changed=false;
			String name = parser.getFirstToken(arguments);
			if (group == null && StringUtil.blank(name))
				return;
			TreePartition partition = (TreePartition) trees.getCurrentSpecsSet(TreePartition.class);
			if (partition==null){
				partition= new TreePartition("Partition", null, trees);
				partition.addToFile(trees.getFile(), getProject(), findElementManager(TreePartition.class));
				trees.setCurrentSpecsSet(partition, TreePartition.class);
			}
			if (group == null){
				TreeGroupVector groups = (TreeGroupVector)getProject().getFileElement(TreeGroupVector.class, 0);
				Object obj = groups.getElement(name);
				group = (TreeGroup)obj;
			}
			if (group != null) {
				if (partition != null) {
					for (int i=0; i<trees.size(); i++) {
						if (selectionInformer.isItemSelected(i, this)) {
							partition.setProperty(group, i);
							if (!changed)
								outputInvalid();
							changed = true;
						}
					}
					if (!changed && touchedTree>=0){
						partition.setProperty(group, touchedTree);
						treeTouched(-1);
						outputInvalid();
						changed = true;
					}
				}
				if (changed)
					trees.notifyListeners(this, new Notification(MesquiteListener.NAMES_CHANGED)); //TODO: bogus! should notify via specs not data???
				outputInvalid();
				parametersChanged();
			}
		}
	}

	private void removePartition(){
		if ( selectionInformer !=null && trees!=null) {
			boolean changed=false;
			TreePartition partition = (TreePartition) trees.getCurrentSpecsSet(TreePartition.class);
			if (partition!=null){
				for (int i=0; i<trees.size(); i++) {
					if (selectionInformer.isItemSelected(i, this)) {
						partition.setProperty(null, i);
						if (!changed)
							outputInvalid();
						changed = true;
					}
				}
				if (!changed && touchedTree>=0){
					partition.setProperty(null, touchedTree);
					treeTouched(-1);
					outputInvalid();
					changed = true;
				}


				if (changed)
					trees.notifyListeners(this, new Notification(MesquiteListener.NAMES_CHANGED)); //TODO: bogus! should notify via specs not data???
				outputInvalid();
				parametersChanged();

			}
		}
	}
	/*.................................................................................................................*/
	public Object doCommand(String commandName, String arguments, CommandChecker checker) {
		if (checker.compare(this.getClass(), "Sets the tree group of the selected trees", "[name of group]", commandName, "setPartition")) {
			setPartition(null, arguments);
		}
		else if (checker.compare(this.getClass(), "Edits the name and color of a tree group label", "[name of group]", commandName, "editGroup")) {
			String name = parser.getFirstToken(arguments);
			if (StringUtil.blank(name))
				return null;
			String num = parser.getNextToken();
			Object obj = TreeListPartitionUtil.editGroup(trees, this, containerOfModule(),name, num);
			if (obj!=null) {
				outputInvalid();
				parametersChanged();
			}
		}
		else if (checker.compare(this.getClass(), "Deletes a tree group label", "[name of group]", commandName, "deleteGroup")) {
			String name = parser.getFirstToken(arguments);
			if (StringUtil.blank(name))
				return null;
			String num = parser.getNextToken();
			boolean b = TreeListPartitionUtil.deleteGroup(this, containerOfModule(),name, num);
			if (b) {
				outputInvalid();
				parametersChanged();
			}
		}
		else if (checker.compare(this.getClass(), "Creates a new group for use in tree partitions", null, commandName, "newGroup")) {
			MesquiteString ms = new MesquiteString("");
			TreeGroup group = TreeListPartitionUtil.makeGroup(this,containerOfModule(), ms);
			Debugg.errln("@group " + group);
			if (group==null) return null;
			setPartition(group, ms.getValue());
		}
		else if (checker.compare(this.getClass(), "Stores the current tree partition set", null, commandName, "storeCurrent")) {
			if (trees!=null){
				SpecsSetVector ssv = trees.getSpecSetsVector(TreePartition.class);
				if (ssv == null || ssv.getCurrentSpecsSet() == null) {
					TreePartition partition= new TreePartition("Partition", null, trees);
					partition.addToFile(trees.getFile(), getProject(), findElementManager(TreePartition.class));
					trees.setCurrentSpecsSet(partition, TreePartition.class);
					ssv = trees.getSpecSetsVector(TreePartition.class);
				}
				if (ssv!=null) {
					SpecsSet s = ssv.storeCurrentSpecsSet();
					if (s.getFile() == null)
						s.addToFile(trees.getFile(), getProject(), findElementManager(TreePartition.class));
					s.setName(ssv.getUniqueName("Partition"));
					String name = MesquiteString.queryString(containerOfModule(), "Name", "Name of tree partition to be stored", s.getName());
					if (!StringUtil.blank(name))
						s.setName(name);
					ssv.notifyListeners(this, new Notification(MesquiteListener.NAMES_CHANGED));  
				}
				else MesquiteMessage.warnProgrammer("sorry, can't store because no specssetvector");
			}
			//return ((ListWindow)getModuleWindow()).getCurrentObject();
		}
		else if (checker.compare(this.getClass(), "Replaces a stored tree partition set by the current one", null, commandName, "replaceWithCurrent")) {
			if (trees!=null){
				SpecsSetVector ssv = trees.getSpecSetsVector(TreePartition.class);
				if (ssv!=null) {
					SpecsSet chosen = (SpecsSet)ListDialog.queryList(containerOfModule(), "Replace stored set", "Choose stored partition to replace by current set",MesquiteString.helpString, ssv, 0);
					if (chosen!=null){
						SpecsSet current = ssv.getCurrentSpecsSet();
						ssv.replaceStoredSpecsSet(chosen, current);
					}
				}

				outputInvalid();
				parametersChanged();
			}
		}
		else if (checker.compare(this.getClass(), "Loads the stored tree partition to be the current one", "[number of partition to load]", commandName, "loadToCurrent")) {
			if (trees !=null) {
				int which = MesquiteInteger.fromFirstToken(arguments, pos);
				if (MesquiteInteger.isCombinable(which)){
					SpecsSetVector ssv = trees.getSpecSetsVector(TreePartition.class);
					if (ssv!=null) {
						SpecsSet chosen = ssv.getSpecsSet(which);
						if (chosen!=null){
							ssv.setCurrentSpecsSet(chosen.cloneSpecsSet()); 
							trees.notifyListeners(this, new Notification(AssociableWithSpecs.SPECSSET_CHANGED)); //TODO: bogus! should notify via specs not data???
							return chosen;
						}
					}
				}
				outputInvalid();
				parametersChanged();
			}
		}
		else if (checker.compare(this.getClass(), "Removes the group designation from the selected trees", null, commandName, "removeGroup")) {
			removePartition();
		}
		else
			return  super.doCommand(commandName, arguments, checker);
		return null;
	}

	/*.................................................................................................................*/
	/*.................................................................................................................*/
	public void setSelectionInformer(SelectionInformer informer){
		deleteAllMenuItems();
		MesquiteSubmenuSpec mss = addSubmenu(null, "Set Group", makeCommand("setPartition", this));
		mss.setList((StringLister)getProject().getFileElement(TreeGroupVector.class, 0));

		addMenuItem("Remove Group Designation", makeCommand("removeGroup", this));
		addMenuSeparator();
		addMenuItem("New Group...", makeCommand("newGroup",  this));
		MesquiteSubmenuSpec mEGC = addSubmenu(null, "Edit Group...", makeCommand("editGroup", this));
		mEGC.setList((StringLister)getProject().getFileElement(TreeGroupVector.class, 0));
		MesquiteSubmenuSpec mDGC = addSubmenu(null, "Delete Group...", makeCommand("deleteGroup", this));
		mDGC.setList((StringLister)getProject().getFileElement(TreeGroupVector.class, 0));
		addMenuSeparator();
		addMenuItem("Store current partition...", makeCommand("storeCurrent",  this));
		addMenuItem("Replace stored partition by current", makeCommand("replaceWithCurrent",  this));
		if (trees !=null)
			addSubmenu(null, "Load set", makeCommand("loadToCurrent",  this), trees.getSpecSetsVector(TreePartition.class));
		ManageTreePartitions manageTreePart = (ManageTreePartitions)findElementManager(TreePartition.class);
	//	addMenuItem("Import Partition (Groups) from File...", new MesquiteCommand("importPartitions",  null, manageTreePart));
	//	addMenuItem("Export Current Partition and Group Labels/Colors to File...", new MesquiteCommand("exportPartitionAndLabels", null, manageTreePart));
	//	addMenuItem("Import Group Labels & Colors Only from File...", MesquiteModule.makeCommand("importLabels",  manageTreePart));
	//	addMenuItem("Export Group Labels & Colors to File...", MesquiteModule.makeCommand("exportLabels",  manageTreePart));
		//mScsPF = addMenuItem("Create Partition Based upon RAxML Format...", makeCommand("createByRAxML",  this));
		this.selectionInformer = informer;
	}

	/*.................................................................................................................*/
	/** returns whether this module is requesting to appear as a primary choice */
	public boolean requestPrimaryChoice(){
		return true;  
	}

	/*.................................................................................................................*/
	public boolean isPrerelease(){
		return false;  
	}
	
	/*.................................................................................................................*/
	/** returns the version number at which this module was first released.  If 0, then no version number is claimed.  If a POSITIVE integer
	 * then the number refers to the Mesquite version.  This should be used only by modules part of the core release of Mesquite.
	 * If a NEGATIVE integer, then the number refers to the local version of the package, e.g. a third party package*/
	public int getVersionOfFirstRelease(){
		return  NEXTRELEASE;  
	}

}

