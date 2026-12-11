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

import java.util.Enumeration;

import mesquite.lib.Bits;
import mesquite.lib.CommandChecker;
import mesquite.lib.Debugg;
import mesquite.lib.FileElement;
import mesquite.lib.ListableVector;
import mesquite.lib.MesquiteFile;
import mesquite.lib.MesquiteInteger;
import mesquite.lib.MesquiteMessage;
import mesquite.lib.MesquiteModule;
import mesquite.lib.MesquiteProject;
import mesquite.lib.MesquiteString;
import mesquite.lib.MesquiteTrunk;
import mesquite.lib.NexusBlock;
import mesquite.lib.ParseUtil;
import mesquite.lib.Snapshot;
import mesquite.lib.SpecsSet;
import mesquite.lib.SpecsSetVector;
import mesquite.lib.StringUtil;
import mesquite.lib.characters.CharSelectionSet;
import mesquite.lib.ObjectSpecsSet;
import mesquite.lib.characters.CharacterData;
import mesquite.lib.characters.CharacterModel;
import mesquite.lib.characters.CharacterStates;
import mesquite.lib.characters.ModelSet;
import mesquite.lib.tree.TreeVector;
import mesquite.lib.ui.ListDialog;
import mesquite.lib.ui.MesquiteWindow;


/* ======================================================================== */
/** Manages spec sets.*/

/* ======================================================================== */
public abstract class TreeSpecsSetManager extends SpecsSetManager {
	//"@TREEGROUP
	public boolean getSearchableAsModule(){
		return false;
	}
	/*.................................................................................................................*/
	public MesquiteModule showElement(FileElement e){
		//TODO:
		if (e != null)
			alert("Sorry, the " + e.getTypeName() + "  cannot be shown by this means yet.");
		return null;
	}

	public NexusBlock elementAdded(FileElement e){
		return null;
	}
	public void elementDisposed(FileElement e){
	}

	public abstract String nexusToken();
	public abstract SpecsSet getNewSpecsSet(String name, TreeVector trees);
	public boolean appropriateBlockForWriting(String blockName){
		return blockName.equalsIgnoreCase("SETS"); //only sets block for now
	}
	public boolean appropriateBlockForReading(String blockName){
		return blockName.equalsIgnoreCase("SETS"); //only sets block for now
	}
	public abstract Object getSpecification(String token);
	public abstract void setSpecification(SpecsSet specsSet, Object specification, int ic);

	/** Returns whether or not the NEXUS command has category tokens before tree lists, e.g. the weight, or the partition name */
	public boolean hasSpecificationTokens(){
		return true;
	}


	/*.................................................................................................................*/

	public boolean isSubstantive(){
		return false;  
	}
	/*.................................................................................................................*/
	public static String nexusCoreStringForSpecsSet(ObjectSpecsSet specsSet, CharacterData data){
		return "";
	}

	/*.................................................................................................................*/
	public abstract String nexusStringForSpecsSet(ObjectSpecsSet specsSet, TreeVector trees, MesquiteFile file, boolean isCurrent);
	/*.................................................................................................................*/
	public String getNexusCommands(MesquiteFile file, String blockName){ 
		if (appropriateBlockForWriting(blockName)) { 
			String s= "";
			ListableVector treeVectors = getProject().getTreeVectors();
			for (int iV = 0; iV<treeVectors.size(); iV++){
				TreeVector trees = (TreeVector)treeVectors.elementAt(iV);
			int numSets = trees.getNumSpecsSets(getElementClass());
			SpecsSetVector ssv = trees.getSpecSetsVector(getElementClass());
			if (ssv!=null){
				SpecsSet ms = (SpecsSet)trees.getCurrentSpecsSet(getElementClass());
				if (ms!=null && (ms.getNexusBlockStored()==null || blockName.equalsIgnoreCase(ms.getNexusBlockStored()))) {
					if (!ms.allDefault()) {
						ms.setNexusBlockStored(blockName);
						ms.setName("UNTITLED");
						
						s += nexusStringForSpecsSet( (ObjectSpecsSet)ms, trees, file, true);
					}
				}


				for (int ims = 0; ims<numSets; ims++) {
					ObjectSpecsSet cs = (ObjectSpecsSet)trees.getSpecsSet(ims, getElementClass());
					if (!cs.allDefault())
						s += nexusStringForSpecsSet(cs, trees, file, false);
				}
			}
			}
			return s;
		}
		return null;
	}
	/*
	public  CharSelectionSet getSpecSetFromName(CharacterData data, String name){
		SpecsSetVector ssv = data.getSpecSetsVector(CharSelectionSet.class);
		if (ssv==null)
			return null;
		return (CharSelectionSet)ssv.getElement(name);
	}


	public  static Bits getCharBitsFromName(String name){
		return null;
	}
	 */

	int referentWarnings = 0;
	/*.................................................................................................................*/
	public boolean readNexusCommand(MesquiteFile file, NexusBlock nBlock, String blockName, String command, MesquiteString comment, String fileReadingArguments){ 
		if (!appropriateBlockForReading(blockName))
			return false; 
		MesquiteInteger startPos = new MesquiteInteger(0);

		String commandName = ParseUtil.getToken(command, startPos);
		if (commandName == null || !commandName.equalsIgnoreCase(nexusToken()))
			return false;
		
		String token = ParseUtil.getToken(command, startPos);
		boolean isDefault = false;
		if ("*".equals(token)) {
			isDefault = true;
			token = ParseUtil.getToken(command, startPos);
		}
		String nameOfSpecsSet = StringUtil.deTokenize(token); // name of specs set 
		token = ParseUtil.getToken(command, startPos);
		if (token == null)
			return false;
		token = ParseUtil.getToken(command, startPos); //TREES
		token = ParseUtil.getToken(command, startPos); //=
		String uniqueID = ParseUtil.getToken(command, startPos); //ID
		token = ParseUtil.getToken(command, startPos); //)
		
		//String paradigmString = null;
		MesquiteProject project = file.getProject();
		TreeVector trees=project.getTreesByUniqueID(uniqueID);
		
		
		int numTreeVectors = trees.size();

		token = ParseUtil.getToken(command, startPos); //)
		if ("=".equals(token))
			token = ParseUtil.getToken(command, startPos);  //getting name of first model

		//CharactersGroup defaultProperty =  new CharactersGroup();

		Object specification = getSpecification(token);

		SpecsSet specsSet= getNewSpecsSet(nameOfSpecsSet, trees);
		specsSet.setNexusBlockStored(blockName);

		//=======================
		int lastTreeVector = -1;
		boolean join = false;
		boolean nextIsTreeVectorList = !hasSpecificationTokens();
		while (token !=null && !token.equals(";") && token.length()>0) {
			if (token.equals("-")) {
				if (lastTreeVector!=-1)
					join = true;
			}
			else {
				if (token != null && token.equals("."))
					token = Integer.toString(numTreeVectors);
				if (token.startsWith("-")) {
					if (lastTreeVector!=-1)
						join = true;
					token = token.substring(1, token.length());
				}
				if (token.equals(":")) {
					nextIsTreeVectorList = true;
				}
				else if (token.equals(","))
					nextIsTreeVectorList=false;
				else if (nextIsTreeVectorList) {
					int whichTreeVector = CharacterStates.toInternal(MesquiteInteger.fromString(token, false));
					if (MesquiteInteger.isCombinable(whichTreeVector) && whichTreeVector>=0) {
						if (whichTreeVector>= numTreeVectors)
							whichTreeVector = numTreeVectors-1;

						if (join) {
							int skip = 1;
							//check here if next char is "\"; if so then need to skip
							int temp = startPos.getValue();
							token = ParseUtil.getToken(command, startPos); 
							if (token.equals("\\")){
								token = ParseUtil.getToken(command, startPos); 
								int tSkip = MesquiteInteger.fromString(token, false);
								if (MesquiteInteger.isCombinable(tSkip))
									skip = tSkip;
							}
							else
								startPos.setValue(temp);
							for (int j = lastTreeVector; j<=whichTreeVector; j += skip) {
								setSpecification(specsSet, specification,j);
							}
							join = false;
							lastTreeVector = -1;
						}
						else {
							lastTreeVector = whichTreeVector;
							setSpecification(specsSet, specification,whichTreeVector);
						}
					} 
				}
				else {
					
					specification =  getSpecification(token);
					nextIsTreeVectorList = true;
				}
			}
			token = ParseUtil.getToken(command, startPos); 
		}

		//=======================

		if (isDefault) {
			if (!"UNTITLED".equals(specsSet.getName())) {
				trees.storeSpecsSet(specsSet, getElementClass());
			}
			specsSet.addToFile(file, getProject(), this);
			SpecsSet ss = specsSet.cloneSpecsSet();
			trees.setCurrentSpecsSet(ss, getElementClass());
		}
		else {
			trees.storeSpecsSet(specsSet, getElementClass());
			specsSet.addToFile(file, getProject(), this);
		}
		return true;
	}


}


