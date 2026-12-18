
# MesquiteCore <img src="./Resources/images/openMesquite.png" alt = "Mesquite sun logo" width ="64">
***
 
Mesquite is a modular system for data management and analysis in phylogenetics and evolutionary biology. This is the repository for its core modules. Mesquite's general documentation is at [www.mesquiteproject.org](https://www.mesquiteproject.org).

### Installation: Release version
To install the pre-compiled stable current release of Mesquite, use the [Releases](https://github.com/MesquiteProject/MesquiteCore/releases) link at right.

### Installation: Development version
Here are instructions to download and use the active development version of Mesquite. 

**Warning:** The development version ("development branch") is our active copy. You'll get the very latest features, but some of those will not be ready for regular use or for published results. On any given day it might be broken while we are fixing something. Therefore, proceed with caution. Do not assume it's safe to publish results from it.

These instructions assume you will be using the Eclipse development system and Oracle's Java, which are what we use. The instructions are current as of December 2026. The Java installation process will likely not change much with new versions, but the processes for installing Eclipse and then downloading the Mesquite source code from within Eclipse are likely to change occasionally as Eclipse is updated.

#### Gather your courage
Our assumption is that you aren't a developer and have never used Eclipse before.  Using Eclipse and GitHub are a bit like going through a haunted house at a fair. It's going to be scary, but there's nothing that can hurt you. After it's done, you'll think, "that wasn't so bad after all". Prepare a tea or coffee, sit down, and take a deep breath. 

#### Make sure a recent Java is installed
Install Java SE Development Kit (JDK), the latest long term support release, which is currently JDK 25
[https://www.oracle.com/java/technologies/downloads/](https://www.oracle.com/java/technologies/downloads/)

#### Install Eclipse
Go to [https://www.eclipse.org/downloads/packages/](https://www.eclipse.org/downloads/packages/)
Your goal is to install the **_Eclipse IDE for Java Developers_**. You could either
·      Download the Eclipse installer appropriate for OS
·      Start the installer, then select Eclipse IDE for java Developers, install
Or
·      directly download the Eclipse IDE.

#### Preparing the workspace in Eclipse
You might have Launched Eclipse straight from the installation process. Or, you might have launched the app itself. 
Either way, you will see a dialog "Select directory as workspace". Default name is "eclipse-workspace", but you may want to rename, e.g. "Mesquite-workspace".

You will likely have to click away the plea to donate money. "Later"?

1.     **Set up a Git perspective**. Eclipse has many perspectives, which are like workrooms in which you can do things. To set up the Git perspective, choose Window>Perspective>Open Perspective>Git.  
  
2.     Ask to **clone the MesquiteCore repository**. When the Git perspective first opens, it will offer (toward upper left) to Clone a Git Repository. To get to the next step, you can do that. If you don't, you can always clone a repository using this icon: ![[05CloneZ.png|28]]

3.     **Find the MesquiteCore repository on GitHub**. Do that by selecting GitHub in the dialog that comes up (a), then type MesquiteCore and hit Search. You should see it having found the MesquiteProject/MesquiteCore (b).  
  (a) <img src="./MDImages/01clone1GitHub.png" width = "510">
  
  (b) <img src="./MDImages/01clone2MesquiteCore.png" width = "510">

4.     The next dialog is Branch Selection. touch Deselect All and then choose "development":  
<img src="./MDImages/01clone3development.png" width = "510">

5.     The next dialog is **setting up the project**. Here, you can indicate in which directory you download the source:  
<img src="./MDImages/01clone4projectSetup.png" width = "510"> 
By default, at least on macOS, the download directory is set to a **_git_** directory in your your user directory. If you want it to be in the workspace, choose that folder instead. Note: if you leave the source in git, the workspace will look empty, but it's not. There are hidden files.

6.     This will download the source! However, you are still in the Git perspective. It's easier to work in the Java perspective. At upper right, you will see two little icons:  
<img src="./MDImages/02perspectives.png" width = "64">  Touch the one with the J to go to the Java perspective, which will look approximate like this:  
<img src="./MDImages/03JavaPerspective.png" width = "610"> 
There are many things you might want to do now, like rearrange this view by dragging parts, changing the source view to Hierarchical, etc., but we won't deal with this now.

7.     Make a new **Run or Debug Configuration**. This is key to get Mesquite ready to run. Select Run>Run Configuration or Run>Debug Configuration. Select Java Application:<img src="./MDImages/04RunConfigA.png" width = "510">   
And then touch on the icon ![](MDImages/04RunConfig2.png)at upper left that is a blank page with a +, "New launch configuration".

8.     Change the name of the configuration to Mesquite (this is optional, but why not?). <img src="./MDImages/04RunConfigB.png" width = "510"> 

9.     **Set the Main class**. With the Main tab still selected, touch Search under Main class. <img src="./MDImages/04RunConfigB2.png" width = "510">   
You will see Select Main Type. Choose "Mesquite - mesquite".
<img src="./MDImages/04RunConfigE.png" width = "280"> 

10.  If you are running Windows: In order to make file opening function properly, go to the Arguments tab, and add the following text into the VM arguments textbox:  
     `-Dmesquite.lib.noconsoleinput=true`

11.  Go to the Arguments tab and under **Working Directory** touch Other:<img src="./MDImages/04RunConfigD.png" width = "510"> 

12.  Touch the Workspace button, and you will see this. Select Mesquite_Folder:<img src="./MDImages/04RunConfigE.png" width = "310"> 

13.  The button at lower right of the configuration dialog will have changed to either Run or Debug (depending on which configuration you are building). Touch it, and Mesquite will start!!!  
<img src="./MDImages/04RunConfigF.png" width = "510"> 

14.  You can also start Mesquite in Eclipse by hitting the little bug icon at upper left.

#### Find Mesquite_Folder, and check that its copy of Mesquite runs without Eclipse
Go to the MesquiteCore folder. It might be in yourUserDirectory/git, or you might have put it somewhere else, e.g. the workspace. Inside MesquiteCore is Mesquite_Folder, which contains the executable Mesquite_Starter. Try making it run. Mesquite should start!

You may want to put the alias to Mesquite_Starter on your desktop or dock or taskbar or whatever you have. On macOS, it's a good idea to change memory allocation in RunningOptions.

#### Memory and other optional things
To give Mesquite more memory when you are running it within Eclipse, paste this text into the VM arguments box of the Arguments tab of the Run or Debug Configurations dialog box:
  `-Xmx6G -XX:+EnableDynamicAgentLoading`
The first part of that gives Mesquite 6GB of memory; edit this to whatever number you want. For phylogenomic work, if your computer can handle it, we'd suggest 16, 32, 64 or more GB. The second part of that is to prevent Java from complaining.

Given the number of classes in Mesquite, you will probably want to switch the Layout to "Hierarchical". You can do this by touching on the little triangle at the upper right of the Package Explorer panel, and choosing Layout>Hierarchical in the popup menu.

#### Downloading and using extra packages
Zephyr and other special-purpose packages are not in the MesquiteCore repository. Instead they are other repositories.

To install them, you need to do the same cloning process as before, steps 2, 3, 4, 5 above. The repositories can be found by searching GitHub in the dialog using these terms:
•	**Zephyr package**: search for **Mesquite-Zephyr**. Use the development branch.
•	**Chromaseq package**: search for **MesquiteProject/Chromaseq**. Use the development branch.
•	**Cartographer package**: search for **MesquiteProject/Cartographer**.
•	**Soga and Secateur packages** (for introgression and pruning of paralogies etc., respectively): search for **Mesquite_On_Deck**. Use the development branch.

After you've done the cloning, you will see in the Java perspective that there are new projects for each of these packages.

##### Adding classpaths.txt to link in the other packages
However, this alone won't allow them to be used when Mesquite runs, because Mesquite is running from the MesquiteCore folder, and the other packages are in other folders. To help Mesquite find the other packages, you need to put a text file called classpaths.txt within MesquiteCore/Mesquite_Folder. 

The file classpaths.txt needs to contain a line for each other package to be linked. Each line contains the relative path. Thus, if this is the arrangement:

  - git
    - **MesquiteCore**
      - Mesquite_Folder
        - classpaths.txt
        - Mesquite_Starter
    - **Mesquite-Zephyr**
      - Mesquite_Folder 
    - **Mesquite_On_Deck**
      - Mesquite_Folder 

then the classpaths.txt file should contain these two lines:
  `../../Mesquite-Zephyr/Mesquite_Folder`
  `../../Mesquite_On_Deck/Mesquite_Folder`

The Eclipse copy of Mesquite sees the word from within MesquiteCore/Mesquite_Folder. The first line tells Mesquite to go up one directory (into MesquiteCore), then again (into git), then dive into Mesquite-Zephyr, and then into Mesquite_Folder, in order to find more modules. The second says the same for Mesquite_On_Deck. The next time Mesquite starts, it should be able to find Zephyr and On Deck.

If something goes wrong and the extra package can't find libraries when you try to run Mesquite, you may have to go into the Run or Debug configuration and go to the Dependencies tab.

#### Installing the helper apps
For some Mesquite packages, helper apps are used. In a bundle for users, they would be in Mesquite_Folder/apps. However, they do not automatically get installed when you do the above cloning/downloading with Eclipse. At the moment, you can copy the apps folder from a regular Mesquite release into the Mesquite_Folder in MesquiteCore. However, if apps have changed since the last release, not all functions may be supported.

#### Updating as needed
To keep current with the latest changes in the development copy of Mesquite and the other packages, go to the Java perspective, Package Explorer tab (upper left). Right click on MesquiteCore. A dropdown menu should appear, in which there is a submenu Team. That's the important submenu. In it, choose Pull to pull new code from GitHub.
<img src="./MDImages/06Pull.png" width = "510"> 
Likewise, go to the project folders for the other packages (Zephyr, etc.) you have installed, and choose Pull to update them.

Whenever you update one of the projects, update all. Dependencies may make them not talk to each other well when their versions are not synchronized.
