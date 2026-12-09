/* Mesquite source code.  Copyright 1997 and onward, W. Maddison and D. Maddison. 


Disclaimer:  The Mesquite source code is lengthy and we are few.  There are no doubt inefficiencies and goofs in this code. 
The commenting leaves much to be desired. Please approach this source code with the spirit of helping out.
Perhaps with your help we can be more than a few, and make Mesquite better.

Mesquite is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY.
Mesquite's web site is http://mesquiteproject.org

This source code and its compiled class files are free and modifiable under the terms of 
GNU Lesser General Public License.  (http://www.gnu.org/copyleft/lesser.html)
 */
package mesquite.trees.ManageTreePartitions;
/*~~  */

import java.awt.Color;

import mesquite.lib.AssociableWithSpecs;
import mesquite.lib.CommandChecker;
import mesquite.lib.Debugg;
import mesquite.lib.FileElement;
import mesquite.lib.Listable;
import mesquite.lib.ListableVector;
import mesquite.lib.MesquiteDouble;
import mesquite.lib.MesquiteFile;
import mesquite.lib.MesquiteListener;
import mesquite.lib.MesquiteModule;
import mesquite.lib.MesquiteProject;
import mesquite.lib.MesquiteString;
import mesquite.lib.MesquiteThread;
import mesquite.lib.MesquiteTrunk;
import mesquite.lib.NexusBlock;
import mesquite.lib.NexusCommandTest;
import mesquite.lib.Notification;
import mesquite.lib.ObjectArray;
import mesquite.lib.ObjectSpecsSet;
import mesquite.lib.ParseUtil;
import mesquite.lib.Parser;
import mesquite.lib.Snapshot;
import mesquite.lib.SpecsSet;
import mesquite.lib.SpecsSetVector;
import mesquite.lib.StringUtil;
import mesquite.lib.tree.TreeGroup;
import mesquite.lib.tree.TreeGroupVector;
import mesquite.lib.tree.TreePartition;
import mesquite.lib.tree.TreeVector;
import mesquite.lib.duties.ManagerAssistant;
import mesquite.lib.duties.TreeSpecsSetManager;
import mesquite.lib.duties.NexusFileInterpreter;
import mesquite.lib.duties.TaxaManager;
import mesquite.lib.duties.TreeSpecsSetManager;
import mesquite.lib.taxa.Taxa;
import mesquite.lib.taxa.TaxaGroup;
import mesquite.lib.taxa.TaxaGroupVector;
import mesquite.lib.taxa.TaxaPartition;
import mesquite.lists.lib.GroupDialog;

/** Manages specifications of tree partitions, including reading and writing from NEXUS files */
public class ManageTreePartitions extends TreeSpecsSetManager {
	//"@TREEGROUP

	final static String listOfTreeGroupsName = "List of Tree Group Labels";


	/*	public void getEmployeeNeeds(){  //This gets called on startup to harvest information; override this and inside, call registerEmployeeNeed
		EmployeeNeed e = registerEmployeeNeed(mesquite.lists.TreePartitionList.TreePartitionList.class, getName() + "  uses an assistant to display a list window.",
				"The assistant is arranged automatically");
	}
	 */
	TreeGroupVector groups; 
	/*.................................................................................................................*/
	public boolean startJob(String arguments, Object condition, boolean hiredByName) {
		groups = new TreeGroupVector();
		getProject().addFileElement(groups);
		return true;
	}
	public void elementsReordered(ListableVector v){
	}
	public NexusBlock elementAdded(FileElement e){
		if (e instanceof TreeGroup){
			if (groups.indexOf(e)<0) {
				groups.addElement(e, true);
				e.addListener(groups);
			}
			e.setManager(this);
			return null;
		}
		else
			return super.elementAdded(e);
	}
	public MesquiteModule showElement(FileElement e){
		if (e instanceof TreeGroup){
			TreeGroup group = (TreeGroup)e;
			GroupDialog d = new GroupDialog(getProject(),getProject().getCoordinatorModule().containerOfModule(), "Edit Tree Group", group.getName(), group.getColor(), group.getSymbol(), group.supportsSymbols());
			d.completeAndShowDialog();
			String name = d.getName();
			boolean ok = d.query()==0;
			Color c = d.getColor();
			d.dispose();
			if (!ok)
				return null;


			if (!StringUtil.blank(name)) {
				group.setName(name);
			}
			group.setColor(c);
			notifyOfGroupChange(group);
			return null;
		}
		//TODO:
		if (e != null)
			alert("Sorry, the " + e.getTypeName() + "  cannot be shown by this means yet.");
		return null;
	}
	public void notifyOfGroupChange(TreeGroup e){
		if (e instanceof TreeGroup){
			e.notifyListeners(this, new Notification(MesquiteListener.DATA_CHANGED));
			ListableVector treeVectors = getProject().getTreeVectors();
			for (int iV = 0; iV<treeVectors.size(); iV++){
				TreeVector trees = (TreeVector)treeVectors.elementAt(iV);
				SpecsSetVector ssv = trees.getSpecSetsVector(TreePartition.class);
				TreePartition cp = (TreePartition)ssv.getCurrentSpecsSet();
				boolean done = false;
				if (cp != null)
					for (int ic = 0; ic< trees.size() && ! done; ic++){
						if (cp.getTreeGroup(ic) == e) {
							trees.notifyListeners(this, new Notification(AssociableWithSpecs.SPECSSET_CHANGED));  
							done = true;
						}
					}
				for (int is = 0; is< ssv.size() && !done; is++){
					cp = (TreePartition)ssv.elementAt(is);
					for (int ic = 0; ic< trees.size() && !done; ic++){
						if (cp.getTreeGroup(ic) == e) {
							trees.notifyListeners(this, new Notification(AssociableWithSpecs.SPECSSET_CHANGED));  
							done = true;
						}
					}
				}
			}
		}
	}

	public void deleteElement(FileElement e){
		if (e instanceof TreeGroup){
			ListableVector treeVectors = getProject().getTreeVectors();
			for (int iV = 0; iV<treeVectors.size(); iV++){
				boolean changed = false;
				TreeVector trees = (TreeVector)treeVectors.elementAt(iV);
				SpecsSetVector ssv = trees.getSpecSetsVector(TreePartition.class);
				TreePartition cp = (TreePartition)ssv.getCurrentSpecsSet();
				if (cp != null)
					for (int ic = 0; ic< trees.size(); ic++){
						if (cp.getTreeGroup(ic) == e) {
							cp.setProperty(cp.getDefaultProperty(ic), ic);
							changed = true;
						}
					}
				for (int is = 0; is< ssv.size(); is++){
					cp = (TreePartition)ssv.elementAt(is);
					for (int ic = 0; ic< trees.size(); ic++){
						if (cp.getTreeGroup(ic) == e) {
							cp.setProperty(cp.getDefaultProperty(ic), ic);
							changed = true;
						}
					}
				}
				if (changed)
					trees.notifyListeners(this, new Notification(MesquiteListener.DATA_CHANGED));
			}
			getProject().removeFileElement(e);//must remove first, before disposing
			groups.removeElement(e, true);
			e.dispose();
		}
	}
	public void elementDisposed(FileElement e){
		if (groups!=null)
			groups.removeElement(e, true);
	}
	public void projectEstablished(){
		getFileCoordinator().addMenuItem(MesquiteTrunk.treesMenu, listOfTreeGroupsName, makeCommand("showTreeGroups",  this));
		//		MesquiteSubmenuSpec mmis2 = getFileCoordinator().addSubmenu(MesquiteTrunk.charactersMenu,"List of Character Groups", makeCommand("showCharacterGroups",  this),  (ListableVector)getProject().taxas);
		//		mmis2.setOwnerModuleID(getID());
		//		mmis2.setBehaviorIfNoChoice(MesquiteSubmenuSpec.ONEMENUITEM_ZERODISABLE);
		groups.addToFile(getProject().getHomeFile(), getProject(), this);
		super.projectEstablished();
	}
	/*.................................................................................................................*/
	public Snapshot getSnapshot(MesquiteFile file) { 
		Snapshot temp = new Snapshot();
		for (int i = 0; i<getNumberOfEmployees(); i++) {
			MesquiteModule e=(MesquiteModule)getEmployeeVector().elementAt(i);
			if (e instanceof ManagerAssistant && (e.getModuleWindow()!=null) && e.getModuleWindow().isVisible() && e.getName().equals(listOfTreeGroupsName)) {
				temp.addLine("showTreeGroups ", e); 
			}
		}
		return temp;
	}
	ManagerAssistant lister = null;
	/*.................................................................................................................*/
	public ManagerAssistant showTreeGroupList(Object obj, String listerName){

		if (lister == null)
			lister= (ManagerAssistant)hireNamedEmployee(ManagerAssistant.class, StringUtil.tokenize(listerName));
		if (lister!=null) {
			lister.showListWindow(obj);
			if (!MesquiteThread.isScripting() && lister.getModuleWindow()!=null)
				lister.getModuleWindow().setVisible(true);
		}
		return lister;

	}
	/*.................................................................................................................*/
	public Object doCommand(String commandName, String arguments, CommandChecker checker) {
		if (checker.compare(this.getClass(), "Shows list of the tree groups", null, commandName, "showTreeGroups")) {
			return showTreeGroupList(null, listOfTreeGroupsName);
		}
		else if (checker.compare(this.getClass(), "Exports group labels/colors to a NEXUS file for later import.", "[]", commandName, "exportLabels")) {
			TreeGroupVector groups = (TreeGroupVector)getProject().getFileElement(TreeGroupVector.class, 0);
			if (groups == null)
				return null;
			String s = "#NEXUS\nBEGIN LABELS;\n\n";
			for (int ig = 0; ig<groups.size(); ig++){
				TreeGroup group = (TreeGroup)groups.elementAt(ig);
				s += getGroupLabelNexusCommand(group) + "\n";
			}
			s += "END;";
			if (!StringUtil.blank(s)){
				MesquiteFile.putFileContentsQuery("Exported NEXUS file of group labels/colors, for later import into other files", s, true);
			}
		}
		/*		else if (checker.compare(this.getClass(), "Imports group labels from a NEXUS file.", null, commandName, "importLabels")) {
			MesquiteProject proj = getProject();
			TreeGroupVector groupsVector = (TreeGroupVector)proj.getFileElement(TreeGroupVector.class, 0);
			Listable[] oldGroups = groupsVector.getElementArray();
			MesquiteString directoryName = new MesquiteString();
			MesquiteString fileName = new MesquiteString();
			MesquiteFile.openFileDialog("Please select a NEXUS file that has character group labels to import.", directoryName, fileName);
			if (!fileName.isBlank()){
				MesquiteFile fileToRead = new MesquiteFile(directoryName.getValue(), fileName.getValue());
				proj.addFile(fileToRead);
				fileToRead.setProject(proj);
				fileToRead.setReadCategory(MesquiteFile.INCLUDED);
				NexusFileInterpreter mb = (NexusFileInterpreter)findNearestColleagueWithDuty(NexusFileInterpreter.class);
				proj.setNotificationsOnOff(false);
				mb.readFile(getProject(), fileToRead, " @noWarnMissingReferent  @noWarnUnrecognized @justTheseBlocks.LABELS  @justTheseCommands.TREEGROUPLABEL"); 

				Listable[] combinedGroups = groupsVector.getElementArray();
				for (int i = 0; i<combinedGroups.length; i++){
					TreeGroup group = (TreeGroup)combinedGroups[i];
					if (ObjectArray.indexOf(oldGroups, group)<0){//a new object, though may have same name as old
						int whichCurrentByName = ListableVector.indexOfByName(oldGroups, group.getName());
						if (whichCurrentByName>=0){
							TreeGroup oldGroup = (TreeGroup)oldGroups[whichCurrentByName];
							oldGroup.equalizeAs(group);
						}
						else { //just move it over
							TreeGroup newGroup = new TreeGroup();
							newGroup.equalizeAs(group);
							newGroup.addToFile(getProject().getHomeFile(), proj, null);
						}
					}
				}

				//***************
				proj.getCoordinatorModule().closeFile(fileToRead, true);
				proj.setNotificationsOnOff(true);
				groupsVector.notifyListeners(this, new Notification(AssociableWithSpecs.SPECSSET_CHANGED));
			}
		}
		else if (checker.compare(this.getClass(), "Imports groups and their labels from a NEXUS file.", "[]", commandName, "importPartitions")) {
			MesquiteProject proj = getProject();
			TreeGroupVector groupsVector = (TreeGroupVector)proj.getFileElement(TreeGroupVector.class, 0);
			Listable[] previousGroups = groupsVector.getElementArray();
			ListableVector treeVectors = getProject().getTreeVectors();
			if (treeVectors != null){
				MesquiteString directoryName = new MesquiteString();
				MesquiteString fileName = new MesquiteString();
				MesquiteFile.openFileDialog("Please select the NEXUS file with a partition (groups) of matrices.", directoryName, fileName);
				if (!fileName.isBlank()){
					MesquiteFile fileToRead = new MesquiteFile(directoryName.getValue(), fileName.getValue());
					proj.addFile(fileToRead);
					fileToRead.setProject(proj);
					fileToRead.setReadCategory(MesquiteFile.INCLUDED);
					NexusFileInterpreter mb = (NexusFileInterpreter)findNearestColleagueWithDuty(NexusFileInterpreter.class);
					proj.setNotificationsOnOff(false);
					mb.readFile(getProject(), fileToRead, " @noWarnUnrecognized @justTheseBlocks.SETS.LABELS  @justTheseCommands.MATRIXGROUPLABEL.TreePartition");

					//***************
					TreePartition partition = (TreePartition)datas.getCurrentSpecsSet(TreePartition.class);
					for (int im = 0; im<datas.size(); im++){
						TreeGroup group = (TreeGroup)partition.getProperty(im);
						TreeGroup useGroup;
						if (group.getFile() == fileToRead){
							int previousI = ListableVector.indexOf(previousGroups, group.getName());
							if (previousI>=0){
								useGroup = (TreeGroup)previousGroups[previousI];
								useGroup.equalizeAs(group);
							}
							else {
								useGroup = new TreeGroup();
								useGroup.equalizeAs(group);
								useGroup.addToFile(getProject().getHomeFile(), proj, null);
							}
							for (int imK= im; imK<datas.size(); imK++){
								TreeGroup currgroup = (TreeGroup)partition.getProperty(imK);
								if (currgroup.getName().equals(useGroup.getName()))
									partition.setProperty(useGroup, imK);
							}
						}
					}
					partition.addToFile(proj.getHomeFile(), proj, null);

					proj.getCoordinatorModule().closeFile(fileToRead, true);
					proj.setNotificationsOnOff(true);

				}
				datas.notifyListeners(this, new Notification(AssociableWithSpecs.SPECSSET_CHANGED));  
				groupsVector.notifyListeners(this, new Notification(AssociableWithSpecs.SPECSSET_CHANGED));
			}
		}
		else if (checker.compare(this.getClass(), "Exports current groups and group labels/colors to a NEXUS file for later import.", "[]", commandName, "exportPartitionAndLabels")) {
			ListableVector datas = getProject().getCharacterMatrices();
			TreePartition partition = (TreePartition)datas.getCurrentSpecsSet(TreePartition.class);
			if (partition == null){
				discreetAlert("Sorry, there isn't a current partition to export");
				return null;
			}
			TreeGroupVector groups = (TreeGroupVector)getProject().getFileElement(TreeGroupVector.class, 0);

			String s = "#NEXUS\n";

			if (groups != null){
				s+= "BEGIN LABELS;\n\n";
				for (int ig = 0; ig<groups.size(); ig++){
					TreeGroup group = (TreeGroup)groups.elementAt(ig);
					s += getGroupLabelNexusCommand(group) + "\n";
				}
				s += "END;";
			}
			s += "\nBEGIN SETS;\n";
			s += nexusStringForSpecsSet(partition, checker.getFile(), true);
			s += "\nEND;";
			if (!StringUtil.blank(s)){
				MesquiteFile.putFileContentsQuery("Exported NEXUS file of current partition and group labels/colors, for later import into other files", s, true);
			}
		}		
		 */
		else
			return  super.doCommand(commandName, arguments, checker);
		return null;
	}


	public Class getElementClass(){
		return TreePartition.class;
	}
	public String upperCaseTypeName(){
		return "Tree Partition";
	}
	public String lowerCaseTypeName(){
		return "tree partition";
	}
	public String nexusToken(){
		return "TREEPARTITION";
	}

	private TreeGroup makeGroup(String name, Parser subcommands, MesquiteFile file){
		TreeGroup group = groups.findGroup(name);
		if (group==null) {
			group = new TreeGroup();
			group.setName(name);
			group.addToFile(file, getProject(), this);
			if (groups.indexOf(group)<0) 
				groups.addElement(group, false);
		}
		if (subcommands !=null){ //this should be passed into group to handle?
			String token = null;
			while ((token = subcommands.getNextToken())!=null){
				if (token.equalsIgnoreCase("COLOR")){
					token = subcommands.getNextToken(); //=
					token = subcommands.getNextToken(); // (
					token = subcommands.getNextToken(); // 
					if (token!=null && token.equalsIgnoreCase("RGB")) {
						double red = MesquiteDouble.fromString(subcommands.getNextToken()); //Red
						double green = MesquiteDouble.fromString(subcommands.getNextToken()); //green
						double blue = MesquiteDouble.fromString(subcommands.getNextToken()); //blue
						if (MesquiteDouble.isCombinable(red) && MesquiteDouble.isCombinable(green) && MesquiteDouble.isCombinable(blue)){
							Color c = new Color((float)red, (float)green, (float)blue);
							group.setColor(c);
						}
					}
					token = subcommands.getNextToken(); // )
				}
			}
		}
		return group;
	}
	public Object getSpecification(String token){ //NEED TO PASS FILE
		return makeGroup(token, null, getProject().getHomeFile());
	}
	public void setSpecification(SpecsSet specsSet, Object specification, int ic){
		if (specsSet==null || !(specsSet instanceof TreePartition) || !(specification instanceof TreeGroup))
			return;
		TreePartition TreePartition = (TreePartition)specsSet;
		TreePartition.setProperty(specification,ic);
	}
	public SpecsSet getNewSpecsSet(String name, TreeVector trees){
		return new TreePartition(name, null, trees);
	}
	public boolean appropriateBlockForWriting(String blockName){
		if (blockName == null)
			return false;
		return blockName.equalsIgnoreCase("SETS");
	}
	public boolean appropriateBlockForReading(String blockName){
		if (blockName == null)
			return false;
		return blockName.equalsIgnoreCase("SETS") || blockName.equalsIgnoreCase("ASSUMPTIONS");
	}

	/*.................................................................................................................*/
	public String nexusStringForSpecsSet(ObjectSpecsSet specsSet, TreeVector trees, MesquiteFile file, boolean isCurrent){
		if (specsSet ==null || !(specsSet instanceof TreePartition))
			return null;
		TreePartition treePartition = (TreePartition)specsSet;
		String s= "";
		if (treePartition !=null && (treePartition.getFile()==file || (treePartition.getFile()==null))) {
			String sT = " ";
			TreeGroup[] parts = treePartition.getGroups();
			boolean firstTime = true;

			if (parts!=null)
				for (int i=0; i<parts.length; i++) {
					String q = ListableVector.getListOfMatches((Listable[])treePartition.getProperties(), parts[i], 1);
					if (q != null) {
						if (!firstTime)
							sT += ", ";
						firstTime = false;
						sT += StringUtil.tokenize(parts[i].getName()) + " : " + q;
					}
				}

			if (!StringUtil.blank(sT)) {
				s+= "\tTREEPARTITION " ;
				if (isCurrent)
					s += "* ";
				s+= StringUtil.tokenize(treePartition.getName()) + " (TREES = " + trees.getUniqueID() + ") ";
				s+= " = "+  sT + ";" + StringUtil.lineEnding();
			}
		}
		return s;
	}
	/*.................................................................................................................*/
	public boolean readNexusCommand(MesquiteFile file, NexusBlock nBlock, String blockName, String command, MesquiteString comment, String fileReadingArguments){ 
		if (blockName.equalsIgnoreCase("LABELS")) {
			String commandName = parser.getFirstToken(command);
			if ("TREEGROUPLABEL".equalsIgnoreCase(commandName)) {
				String name = parser.getNextToken();
				makeGroup(name, parser, file); //pass whole command
				return true;
			}
			return false;
		}
		else 
			return super.readNexusCommand(file, nBlock, blockName, command, comment,  fileReadingArguments);
	}

	public String getGroupLabelNexusCommand(TreeGroup cg){
		String s = "";
		s += "\tTREEGROUPLABEL " + ParseUtil.tokenize(cg.getName());
		if (cg.colorSet()){
			Color c = cg.getColor();
			s += " COLOR = (RGB " + MesquiteDouble.toString(c.getRed()/255.0) + " " + MesquiteDouble.toString(c.getGreen()/255.0) + " " + MesquiteDouble.toString(c.getBlue()/255.0) + ") ";
		}
		s += ";" + StringUtil.lineEnding();
		return s;
	}

	/*.................................................................................................................*/
	public String getNexusCommands(MesquiteFile file, String blockName){ 
		if (blockName.equalsIgnoreCase("LABELS")) {
			String s = "";
			for (int i = 0; i< groups.size(); i++){
				TreeGroup cg = (TreeGroup)groups.elementAt(i);
				if (cg.getFile() == file){
					s += getGroupLabelNexusCommand(cg);
				}
			}
			if (StringUtil.blank(s))
				return null;
			else
				return s;
		}
		else  {
			return super.getNexusCommands(file, blockName);
		}
	}
	/*.................................................................................................................*/
	public NexusCommandTest getNexusCommandTest(){ 
		return new PartitionNexusCommandTest();
	}
	/*.................................................................................................................*/
	public boolean isPrerelease(){
		return true;
	}
	/*.................................................................................................................*/
	public String getName() {
		return "Manage tree partititions";
	}
	/*.................................................................................................................*/
	/** returns an explanation of what the module does.*/
	public String getExplanation() {
		return "Manages (including NEXUS read/write) tree partitions." ;
	}

	/*.................................................................................................................*/
	/** returns the version number at which this module was first released.  If 0, then no version number is claimed.  If a POSITIVE integer
	 * then the number refers to the Mesquite version.  This should be used only by modules part of the core release of Mesquite.
	 * If a NEGATIVE integer, then the number refers to the local version of the package, e.g. a third party package*/
	public int getVersionOfFirstRelease(){
		return  NEXTRELEASE;  
	}


}

/* ======================================================================== */
class PartitionNexusCommandTest  extends NexusCommandTest{
	public boolean readsWritesCommand(String blockName, String commandName, String command){  //returns whether or not can deal with command
		if ((blockName.equalsIgnoreCase("SETS")) && commandName.equalsIgnoreCase("TreePartition"))
			return true;

		if ((blockName.equalsIgnoreCase("LABELS")) && commandName.equalsIgnoreCase("TREEGROUPLABEL"))
			return true;

		return false;
	}
}


