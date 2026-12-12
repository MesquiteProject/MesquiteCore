/* Mesquite source code.  Copyright 1997 and onward, W. Maddison and D. Maddison. 


Disclaimer:  The Mesquite source code is lengthy and we are few.  There are no doubt inefficiencies and goofs in this code. 
The commenting leaves much to be desired. Please approach this source code with the spirit of helping out.
Perhaps with your help we can be more than a few, and make Mesquite better.

Mesquite is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY.
Mesquite's web site is http://mesquiteproject.org

This source code and its compiled class files are free and modifiable under the terms of 
GNU Lesser General Public License.  (http://www.gnu.org/copyleft/lesser.html)
 */
package mesquite.trees.TerminalBranchLengthOfTaxon;

import java.awt.Color;

import mesquite.lib.CommandChecker;
import mesquite.lib.MesquiteDouble;
import mesquite.lib.MesquiteFile;
import mesquite.lib.MesquiteInteger;
import mesquite.lib.MesquiteNumber;
import mesquite.lib.MesquiteString;
import mesquite.lib.MesquiteThread;
import mesquite.lib.Snapshot;
import mesquite.lib.StringUtil;
import mesquite.lib.duties.BranchLengthStatistic;
import mesquite.lib.duties.DependsOnlyOnTreeForm;
import mesquite.lib.duties.NumberForTree;
import mesquite.lib.taxa.Taxa;
import mesquite.lib.tree.Tree;
import mesquite.lib.ui.ColorDistribution;
import mesquite.lib.taxa.Taxon;


public class TerminalBranchLengthOfTaxon extends NumberForTree implements BranchLengthStatistic, DependsOnlyOnTreeForm {
	MesquiteNumber nt;
	int taxonNumber = MesquiteInteger.unassigned;
	/*.................................................................................................................*/
	public boolean startJob(String arguments, Object condition, boolean hiredByName) {
		nt= new MesquiteNumber();
		return true;
	}
	/*.................................................................................................................*/
	public boolean isSubstantive(){
		return true;
	}
	/*.................................................................................................................*/
	public boolean requestPrimaryChoice(){
		return false;
	}
	/*.................................................................................................................*/
	public boolean isPrerelease(){
		return true;
	}
	/*.................................................................................................................*/
	/** returns the version number at which this module was first released.  If 0, then no version number is claimed.  If a POSITIVE integer
	 * then the number refers to the Mesquite version.  This should be used only by modules part of the core release of Mesquite.
	 * If a NEGATIVE integer, then the number refers to the local version of the package, e.g. a third party package*/
	public int getVersionOfFirstRelease(){
		return NEXTRELEASE;  
	}
	/*.................................................................................................................*/
	public Snapshot getSnapshot(MesquiteFile file) {
		Snapshot temp = new Snapshot();
		temp.addLine("taxonNumber " + taxonNumber);
		return temp;
	}


	/*.................................................................................................................*/
	public Object doCommand(String commandName, String arguments, CommandChecker checker) {
		 if (checker.compare(this.getClass(), "specifies taxon number", null, commandName, "taxonNumber")) {
			int it = MesquiteInteger.fromString(arguments);
			if (MesquiteInteger.isCombinable(it)){
				taxonNumber = it;
				parametersChanged();
			}
		} 
		else
			return  super.doCommand(commandName, arguments, checker);
		return null;
	}
	/*.................................................................................................................*/
	public void calculateNumber(Tree tree, MesquiteNumber result, MesquiteString resultString) {
		if (result==null || tree==null)
			return;
		Taxa taxa = tree.getTaxa();
		if (!MesquiteInteger.isCombinable(taxonNumber)) {
			Taxon taxon =taxa.userChooseTaxon(containerOfModule(), "Choose taxon");
			taxonNumber = taxa.whichTaxonNumber(taxon);
		}
		if (!MesquiteInteger.isCombinable(taxonNumber))
			taxonNumber=0;
		clearResultAndLastResult(result);
		int node = tree.nodeOfTaxonNumber(taxonNumber);
		if (node>=0) {
			double length = tree.getBranchLength(node);
			result.setValue(length);
			if (resultString!=null)
				resultString.setValue("Branch Length: "+ length);
		}
		saveLastResult(result);
		saveLastResultString(resultString);
	}
	/*.................................................................................................................*/
	/*.................................................................................................................*/
	public String getName() {
		return "Terminal Branch Length of Taxon";
	}
	public String getNameForMenuItem() {
		return "Terminal Branch Length of Taxon...";
	}
	/*.................................................................................................................*/
	/*.................................................................................................................*/
	/*.................................................................................................................*/
	/** returns an explanation of what the module does.*/
	public String getExplanation() {
		return "Gets the branch length in a tree of the chosen taxon." ;
	}

}

