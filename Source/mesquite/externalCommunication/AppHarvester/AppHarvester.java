package mesquite.externalCommunication.AppHarvester;

import java.io.File;
import java.util.Vector;

import mesquite.Mesquite;
import mesquite.externalCommunication.lib.AppInformationFile;
import mesquite.externalCommunication.lib.AppUser;
import mesquite.lib.CommandChecker;
import mesquite.lib.Debugg;
import mesquite.lib.ListableVector;
import mesquite.lib.MesquiteFile;
import mesquite.lib.MesquiteModule;
import mesquite.lib.MesquiteString;
import mesquite.lib.MesquiteTrunk;
import mesquite.lib.StringArray;
import mesquite.lib.StringUtil;
import mesquite.lib.duties.MesquiteInit;

public class AppHarvester extends MesquiteInit {
	static public Vector appInformationFileVector;
	static public ListableVector primaryPrefs = new ListableVector();
	StringBuffer details = new StringBuffer();

	public boolean startJob(String arguments, Object condition, boolean hiredByName) {
		loadPreferences();
		StringBuffer incompReport = new StringBuffer();
		details.append("Apps loading from " + MesquiteTrunk.appsDirectory + "\n");
		int countFound = harvestApps(MesquiteTrunk.appsDirectory, incompReport, true);
		if (MesquiteFile.fileExists(MesquiteModule.getRootPath() + MesquiteModule.classpathsFileName)){
			String[] classPathsFileMF = MesquiteFile.getFileContentsAsStrings(MesquiteModule.getRootPath() + MesquiteModule.classpathsFileName);
			if (classPathsFileMF != null){
				for (int i = 0; i<classPathsFileMF.length; i++){
					String line = Mesquite.correctClassPath(classPathsFileMF[i]);
					if (!StringUtil.blank(line) && !line.startsWith("#")){
						String mPath = MesquiteFile.composePath(MesquiteModule.getRootPath(), line) ; //here you pass the ith thing in the list
						String appsPath = 	MesquiteFile.composePath(mPath, "apps");
						if (MesquiteFile.fileOrDirectoryExists(appsPath)){ 
							details.append("Apps loaded from " + appsPath + "\n");
							countFound +=  harvestApps(appsPath, incompReport, false);
						}
						}
				}
		}
		}
		if (countFound>0)
			logln("For more details about apps installed, choose Helper Apps from the Help menu.");

		reviewApps();
		addMenuItem(MesquiteTrunk.helpMenu, "Helper Apps", makeCommand("showDetails", this));
		return true;
	}
	/*
				String[] classPathsFileMF = null; 
				if (MesquiteFile.fileExists(MesquiteModule.getRootPath() + MesquiteModule.classpathsFileName)){
					classPathsFileMF = MesquiteFile.getFileContentsAsStrings(MesquiteModule.getRootPath() + MesquiteModule.classpathsFileName);
					addModulesAtPaths(MesquiteModule.getRootPath(), classPathsFileMF);
				}
	void addModulesAtPaths(String relativeTo, String[] pathsFileContents){
		if (pathsFileContents == null)return;
		for (int i = 0; i<pathsFileContents.length; i++){
			String line = Mesquite.correctClassPath(pathsFileContents[i]);
			if (!StringUtil.blank(line) && !line.startsWith("#")){
				String path = MesquiteFile.composePath(relativeTo, line) ; //here you pass the ith thing in the list
				ClassLoader loader = getClassLoaderForDirectory(path, "");
				mesquite.logln("\n\nAdditional modules loaded from " + path);
				getModules(loader, "mesquite", path+ MesquiteFile.fileSeparator  + "mesquite", "", 0, null, false, true);  //do the directories in config
			}
		}


	}

	 * */

	public void endJob(){
		storePreferences();
		super.endJob();
	}
	/*.................................................................................................................*/
	public Object doCommand(String commandName, String arguments, CommandChecker checker) {
		if (checker.compare(this.getClass(), "Shows details of what apps are loaded.", null, commandName, "showDetails")) {
			logln("\n" + details.toString());
		}
		else
			return  super.doCommand(commandName, arguments, checker);
		return null;
	}

	/*.................................................................................................................*/
	public int harvestApps(String appsDirectoryPath, StringBuffer incompReport, boolean primaryAppsFolder){
		String appsDirPath = MesquiteFile.getPathWithSingleSeparatorAtEnd(appsDirectoryPath);
		File appsDir = new File(appsDirPath);
		StringBuffer sb = new StringBuffer();
		if (appInformationFileVector == null)
			appInformationFileVector = new Vector();
		String[] appsFiles = appsDir.list();
		int countIncomp = 0;

		//====== Harvesting all compatible apps =======
		int countFound = 0;
		for (int i=0; i<appsFiles.length; i++) {
			if (appsFiles[i]!=null && appsFiles[i].endsWith("app")&& !appsFiles[i].startsWith(".")) {
				String appFilePath = appsDirPath + appsFiles[i];
				AppInformationFile appInfoFile = new AppInformationFile(appsDirPath, appsFiles[i]);
				boolean success = appInfoFile.processAppInfoFile();
				if (success) {
					countFound++;
					if (compatible(appInfoFile)) {
						appInformationFileVector.addElement(appInfoFile);
						if (countFound-countIncomp==1){
							if (primaryAppsFolder)
								sb.append("Apps loaded: ");
							else
								sb.append("Apps loaded from " + appsDirectoryPath + ": ");
						}
						sb.append("  "+ appInfoFile.getAppName() + " (" + appInfoFile.getVersion() + ");");
						details.append("Loaded "+ appInfoFile.getAppName() + " from " + appsFiles[i]+", version " + appInfoFile.getVersion() + "\n");
					}
					else {
						incompReport.append("— INCOMPATIBLE: "+ appInfoFile.getAppName() + " from " + appsFiles[i]+", version " + appInfoFile.getVersion() + " (compiledAs: " + appInfoFile.getCompiledAs() + ")\n");
						countIncomp++;
					}

				}
			}
		}


		//====== Adding to report of issues found =======
		if (countFound-countIncomp>0)
			sb.append("\n");
		if (countIncomp>0){
			if (countIncomp>1){
				sb.append("(" + countIncomp + " incompatible apps");
				details.append("\n" + countIncomp + " apps were found that were ");
			}
			else if (countIncomp==1){
				sb.append("(" + countIncomp + " incompatible app");
				details.append("\n" + countIncomp + " app was found that was ");
			};
			sb.append(" found, not loaded.)\n");
			details.append("incompatible with the processor or operating system, and not loaded.\n");
		}
		details.append(incompReport + "\n");
		if (MesquiteTrunk.debugMode)
			logln(incompReport.toString());
		logln(sb.toString());
		return countFound;
	}
public void reviewApps(){
		//========= Filters to remove redundant apps, set primary===========
		int numApps = appInformationFileVector.size();
		AppInformationFile appInfoFile;

		//For macOS or windows on aarch64, delete x86 if aarch64 is available
		if ((MesquiteTrunk.isMacOSX() ||MesquiteTrunk.isWindows()) && MesquiteTrunk.isAarch64()){ 
			for (int iv=numApps-1; iv>=0; iv--) {
				appInfoFile = (AppInformationFile)(appInformationFileVector.elementAt(iv));
				String programName = appInfoFile.getAppName();

				int numAarch64 = getNumAppsForProgram(programName, "aarch64", false);
				int numUniv = getNumAppsForProgram(programName, "univ", false);
				if (numAarch64>0 || numUniv >0) {
					String compiledAs = appInfoFile.getCompiledAs();
					String arch = StringUtil.getLastItem(compiledAs, ".");
					if (MesquiteTrunk.isX86(arch)) { //there is an aarch64 or universal version available, but this is x86; delete it
						appInfoFile.setPrimary(false);
					}
				}

			}
		}

		numApps = appInformationFileVector.size();
		for (int iv=numApps-1; iv>=0; iv--) {
			appInfoFile = (AppInformationFile)(appInformationFileVector.elementAt(iv));
			String programName = appInfoFile.getAppName();
			int numComp = getNumAppsForProgram(programName, true);
			if (numComp>1) {
				appInfoFile.setPrimary(false);
			}

		}


		//now, impose the preferences on the app list
		for (int i =0; i< primaryPrefs.size(); i++){
			MesquiteString ms = (MesquiteString)primaryPrefs.elementAt(i);
			AppInformationFile aIF = getAppInfoFile(ms.getName(), ms.getValue());
			setAsPrimary(ms.getName(), aIF, false);
		}

	}

	private boolean compatible(AppInformationFile appInfoFile) {
		String compiledAs = appInfoFile.getCompiledAs();
		String os = StringUtil.getFirstItem(compiledAs, ".");
		String arch = StringUtil.getLastItem(compiledAs, ".");
		if (StringUtil.blank(os) || StringUtil.blank(arch))
			return false;
		return appCompatibleWithArchitecture(os, arch);
	}

	static boolean appCompatibleWithArchitecture(String appOS, String appArch) {
		//both macos & windows under aarch64 can handle x86 programs
		if ((appOS.equalsIgnoreCase("macos") && MesquiteTrunk.isMacOSX()) || (appOS.equalsIgnoreCase("windows") && MesquiteTrunk.isWindows())) {
			if (appArch.equalsIgnoreCase("univ"))
				return true;
			else if ( MesquiteTrunk.isAarch64())
				return MesquiteTrunk.isAarch64(appArch) || MesquiteTrunk.isX86(appArch);
			else if ( MesquiteTrunk.isX86())
				return MesquiteTrunk.isX86(appArch);
		}
		else if (appOS.equalsIgnoreCase("linux") && MesquiteTrunk.isLinux()) {
			return (MesquiteTrunk.isAarch64(appArch) && MesquiteTrunk.isAarch64()) ||  (MesquiteTrunk.isX86(appArch) && MesquiteTrunk.isX86());
		}
		return false;
	}
	/*.................................................................................................................*/
	public static int getNumAppsForProgram(String officialAppNameInAppInfo) {
		return getNumAppsForProgram(officialAppNameInAppInfo, null, false);
	}
	/*.................................................................................................................*/
	static int getNumAppsForProgram(String officialAppNameInAppInfo, boolean primaryOnly) {
		return getNumAppsForProgram(officialAppNameInAppInfo, null, primaryOnly);
	}
	/*.................................................................................................................*/
	static int getNumAppsForProgram(String officialAppNameInAppInfo, String architecture, boolean primaryOnly) {
		int count =0;
		if (officialAppNameInAppInfo!=null && appInformationFileVector!=null && StringUtil.notEmpty(officialAppNameInAppInfo)) {
			AppInformationFile appInfoFile;
			for (int iv=0; iv<appInformationFileVector.size(); iv++) {
				appInfoFile = (AppInformationFile)(appInformationFileVector.elementAt(iv));
				if (appInfoFile.isPrimary() || !primaryOnly){
					String compiledAs = appInfoFile.getCompiledAs();
					//String os = StringUtil.getFirstItem(compiledAs, ".");
					String arch = StringUtil.getLastItem(compiledAs, ".");
					if (officialAppNameInAppInfo.equalsIgnoreCase(appInfoFile.getAppName()) && (StringUtil.blank(architecture) || ( (MesquiteTrunk.isX86(architecture) && MesquiteTrunk.isX86(arch))|| (MesquiteTrunk.isAarch64(architecture) && MesquiteTrunk.isAarch64(arch)))))
						count++;
				}
			}
		}
		return count;
	}
	/*.................................................................................................................*/
	public static AppInformationFile getAppInfoFile(String officialAppNameInAppInfo, String appBundleName) {
		if (appInformationFileVector!=null && StringUtil.notEmpty(officialAppNameInAppInfo)) {
			AppInformationFile appInfoFile;
			for (int iv=0; iv<appInformationFileVector.size(); iv++) {
				appInfoFile = (AppInformationFile)(appInformationFileVector.elementAt(iv));
				if (officialAppNameInAppInfo.equalsIgnoreCase(appInfoFile.getAppName()) && appBundleName.equals(appInfoFile.getAppNameWithinAppsDirectory())){
					return appInfoFile;
				}
			}
		}
		return null;
	}
	/*.................................................................................................................*/
	public static AppInformationFile getAppInfoFileForProgram(AppUser appUser) {
		if (appUser!= null)
			return getAppInfoFileForProgram(appUser.getAppOfficialName());
		return null;
	}
	/*.................................................................................................................*/
	public static AppInformationFile getAppInfoFileForProgram(String officialAppNameInAppInfo) {
		if (appInformationFileVector!=null && StringUtil.notEmpty(officialAppNameInAppInfo)) {
			AppInformationFile appInfoFile;
			for (int iv=0; iv<appInformationFileVector.size(); iv++) {
				appInfoFile = (AppInformationFile)(appInformationFileVector.elementAt(iv));
				if (appInfoFile.isPrimary() && officialAppNameInAppInfo.equalsIgnoreCase(appInfoFile.getAppName())){  
					return appInfoFile;
				}
			}
		}
		return null;
	}
	/*.................................................................................................................*/
	public static void setAsPrimary(String officialAppNameInAppInfo, AppInformationFile primary, boolean storePreferences) {
		if (primary == null)
			return;
		if (appInformationFileVector!=null && StringUtil.notEmpty(officialAppNameInAppInfo)) {
			AppInformationFile appInfoFile;
			for (int iv=0; iv<appInformationFileVector.size(); iv++) {
				appInfoFile = (AppInformationFile)(appInformationFileVector.elementAt(iv));
				if (officialAppNameInAppInfo.equalsIgnoreCase(appInfoFile.getAppName())){
					appInfoFile.setPrimary(appInfoFile == primary);
				}
			}
			if (storePreferences) {
				AppHarvester harvester = (AppHarvester)MesquiteTrunk.mesquiteTrunk.findEmployeeWithDuty(AppHarvester.class);
				if (harvester != null){
					int current = primaryPrefs.indexOfByNameIgnoreCase(officialAppNameInAppInfo);
					if (current>=0){
						MesquiteString ms = (MesquiteString)primaryPrefs.elementAt(current);
						ms.setValue(primary.getAppNameWithinAppsDirectory());
					}
					else 
						primaryPrefs.addElement(new MesquiteString(officialAppNameInAppInfo, primary.getAppNameWithinAppsDirectory()), false);
					harvester.storePreferences();
				}
			}
		}
	}

	/*.................................................................................................................*/
	public static ListableVector getAppInfoFilesForProgram(AppUser appUser) {
		if (appUser!= null)
			return getAppInfoFilesForProgram(appUser.getAppOfficialName());
		return null;
	}
	/*.................................................................................................................*/
	public static ListableVector getAppInfoFilesForProgram(String officialAppNameInAppInfo) {
		if (appInformationFileVector!=null && StringUtil.notEmpty(officialAppNameInAppInfo)) {
			ListableVector v = new ListableVector();
			AppInformationFile appInfoFile;
			for (int iv=0; iv<appInformationFileVector.size(); iv++) {
				appInfoFile = (AppInformationFile)(appInformationFileVector.elementAt(iv));
				if (appInfoFile.isPrimary() && officialAppNameInAppInfo.equalsIgnoreCase(appInfoFile.getAppName()))
					v.addElement(appInfoFile, false);
			}
			for (int iv=0; iv<appInformationFileVector.size(); iv++) {
				appInfoFile = (AppInformationFile)(appInformationFileVector.elementAt(iv));
				if (!appInfoFile.isPrimary() && officialAppNameInAppInfo.equalsIgnoreCase(appInfoFile.getAppName()))
					v.addElement(appInfoFile, false);
			}
			return v;
		}
		return null;
	}
	/*.................................................................................................................*/
	public static boolean builtinAppExists(String officialAppNameInAppInfo) { 
		int numApps = getNumAppsForProgram(officialAppNameInAppInfo);
		if (numApps>0) {
			return true;

		} /*else if (numApps>1) {
			MesquiteMessage.warnUser("There is more than one compatible app for " + officialAppNameInAppInfo + " in the apps folder; please remove all but one copy, and restart Mesquite.");
		}*/
		return false;
	}

	ListableVector primaryPreferences = new ListableVector();
	/*.................................................................................................................*/
	public String preparePreferencesForXML () {
		StringBuffer buffer = new StringBuffer(200);
		StringUtil.appendXMLTag(buffer, 2, "whatever", " yes");  
		for (int i =0; i< primaryPrefs.size(); i++){
			MesquiteString ms = (MesquiteString)primaryPrefs.elementAt(i);
			StringUtil.appendXMLTag(buffer, 2, "setPrimary", StringUtil.tokenize(ms.getName()) +" " + StringUtil.tokenize(ms.getValue()));  
		}
		return buffer.toString();
	}
	/*.................................................................................................................*/
	public void processSingleXMLPreference (String tag, String content) {
		if ("setPrimary".equalsIgnoreCase(tag)){
			//first find role played & signature of identity
			parser.setString(content);
			String role = parser.getFirstToken(content); //e.g. iq-tree
			String signature = parser.getNextToken(); //e.g., iqtree.3.0.3-macos-univ.app
			primaryPrefs.addElement(new MesquiteString(role, signature), false);
			//then signature to identify
		}

	}

	public String getName() {
		return "App Harvester";
	}

}
