
# MesquiteCore <img src="./Resources/images/openMesquite.png" alt = "Mesquite sun logo" width ="64">
***
 
Mesquite is a modular system for data management, data curation and analysis in phylogenetics and evolutionary biology. This is the repository for its core modules. Mesquite's general documentation is at [www.mesquiteproject.org](https://www.mesquiteproject.org).

## Installation: Release version
To install the pre-compiled stable current release of Mesquite, use the [Releases](https://github.com/MesquiteProject/MesquiteCore/releases) link at right.

***
## Installation: Development version
Here are instructions to download and use the active development version of Mesquite. 

**Warning:** The development version ("development branch") is our active copy. You'll get the very latest features, but some of those will not be ready for regular use or for published results. On any given day it might be broken while we are fixing something. Therefore, proceed with caution. Do not assume it's safe to publish results from it. On the other hand, it may contain important bug fixes not present in the release version.

These instructions assume you will be using the Eclipse development system and Oracle's Java, which are what we use. The instructions are current as of December 2026. The Java installation process will likely not change much with new versions, but the processes for installing Eclipse and then downloading the Mesquite source code from within Eclipse are likely to change occasionally as Eclipse is updated.

#### Gather your courage
Our assumption is that you aren't a developer and have never used Eclipse before.  Using Eclipse and GitHub are a bit like going through a haunted house at a fair. It's going to be scary, but there's nothing that can hurt you. After it's done, you'll think, "that wasn't so bad after all". Prepare a tea or coffee, sit down, and take a deep breath. 

***
### Make sure a recent Java is installed
Install Java SE Development Kit (JDK), the latest long term support release, which is currently JDK 25
[https://www.oracle.com/java/technologies/downloads/](https://www.oracle.com/java/technologies/downloads/)

### Install Eclipse
Your goal is to install the **_Eclipse IDE for Java Developers_**. Go to [https://www.eclipse.org/downloads/packages/](https://www.eclipse.org/downloads/packages/)  On that page, you could either
- Download the Eclipse installer appropriate for OS, start the installer, then select Eclipse IDE for Java Developers, then install, *or*
- Directly download the Eclipse IDE for Java Developers.

***
### Prepare the workspace in Eclipse
When you first launch Eclipse, you will see a dialog "Select directory as workspace". Default name is "eclipse-workspace", but you may want to rename it, e.g. "Mesquite-workspace".

You may have to click away a plea to donate money to the Eclipse Foundation. You could donate, or click "Later" or "Freeload".

1.     **Set up a Git perspective**. Eclipse has many perspectives, which are like workrooms in which you can do things. To set up the Git perspective, choose Window>Perspective>Open Perspective>Git.  
  
2.     Ask to **clone the MesquiteCore repository**. When the Git perspective first opens, it will offer (toward upper left) to Clone a Git Repository. To get to the next step, you can do that. If you don't, you can always clone a repository using this icon: <img src="./MDImages/05CloneZ.png">

3.     **Find the MesquiteCore repository on GitHub**. Do that by selecting GitHub in the dialog that comes up (a), then type MesquiteCore and hit Search. You should see it having found the MesquiteProject/MesquiteCore (b).  
  (a) <img src="./MDImages/01clone1GitHub.png" width = "510">
  
  (b) <img src="./MDImages/01clone2MesquiteCore.png" width = "510">

4.     The next dialog is Branch Selection. touch Deselect All and then choose "**development**":  
<img src="./MDImages/01clone3development.png" width = "510">

5.     The next dialog is **setting up the project**. Here, you can indicate in which directory you download the source:  
<img src="./MDImages/01clone4projectSetup.png" width = "510"> 
By default, at least on macOS, the download directory is set to a *git* directory in your user directory. We **recommend** that you reset the directory to that of the **workspace**, using the Browse button. We recommend this so that your workspace contains everything you need, including Mesquite code, so that you can move it around if needed. Note: if you leave the source in git, the workspace will look empty, but it's not. There are hidden files.

6.     After you hit **Finish**, the source code will be downloaded to your computer! However, you are still in the Git perspective. It's easier to work in the Java perspective. At upper right, you will see two little icons:  
<img src="./MDImages/02perspectives.png" width = "64">  Touch the one with the J to go to the Java perspective, which will look approximately like this:  
<img src="./MDImages/03JavaPerspective.png" width = "610"> 
There are many things you might want to do now, like rearrange this view by dragging parts, changing the source view to Hierarchical, etc., but we won't deal with this now.

#### In case something goes wrong
Gremlins and cosmic rays may cause conflicts between Eclipse/GitHub and your local file system. In the Java perspective, as shown above, the **Problems tab** may show, in addition to Warnings and Infos, Problems marked by a red X. For example, on macOS a problem may be listed indicating a failure to build because the resource .DS_Store already existed in the file system. 

If you have a problem like this, the best path is to redo the download process. The gremlins may have fallen asleep, and let it work the next time. Go to the Git perspective, right-click on the offending repository, and choose Remove Repository or Delete Repository, and indicate to delete every part of it. Then, once again clone the repository using the instructions above.

***
### Find Mesquite_Folder, and run Mesquite!
Go to the **MesquiteCore** folder. It will be in your workspace at step 5 above, but if you left the default place instead, it will be in yourUserDirectory/git. Inside MesquiteCore is **Mesquite_Folder**, which contains the executable Mesquite_Starter. Try making it run. Mesquite should start!

You may want to put the alias to Mesquite_Starter on your desktop or dock or taskbar or whatever you have. On macOS, it's a good idea to change memory allocation in the RunningOptions folder (by changing the value listed in the Mesquite-MemoryToUse.txt file).

***
### Moving your built version of Mesquite
Once you have built version of Mesquite, including the extra packages, you may want to move it to another computer without going through the whole process again in that other computer.

***
### Download and link extra packages
Zephyr and other special-purpose packages are not in the MesquiteCore repository. Instead they are other repositories.

To install them, you need to do the same cloning process as before, steps 2, 3, 4, 5 above. The repositories can be found by searching GitHub in the dialog of step 3(b) using these terms:
-	**Zephyr package**: Tree inference using external programs such as IQ-TREE, RAxML, and TNT. Search for **Mesquite-Zephyr**. Use the development branch.
-	**Chromaseq package**: Proofreading and assessing chromatograms from Sanger sequencing. Search for **MesquiteProject/Chromaseq**. Use the development branch.
-	**Cartographer package**: Building distributions maps. Search for **MesquiteProject/Cartographer**.
-	**On Deck** repository: New packages intended for the next release of Mesquite. For version 4.1, this includes the **Soga package** (for exploring introgression and concordance factors) and **Secateur package** (for pruning paralogy and other such issues within loci and gene trees). Search for **Mesquite_On_Deck**. Use the development branch.

After you've done the cloning, you will see in the Java perspective that there are new projects for each of these packages.

#### Adding classpaths.txt to link in the other packages
However, by itself, cloning the repositories of extra packages won't allow them to be used when Mesquite runs, because Mesquite is running from the MesquiteCore folder, and the other packages are in other folders. To help Mesquite find the other packages, you need to put a text file called **classpaths.txt** within MesquiteCore/Mesquite_Folder. 

There is an example classpaths.txt file in the repository, in MesquiteCore/Additional Files. If you put all of your repositories (MesquiteCore and the repositories for the other packages) into the same folder, then this example file should work for you. Put a **copy** of it into Mesquite_Folder.

Once the classpaths.txt file is in Mesquite_Folder, restart Mesquite, and you should see in the log window notifications like "Additional Modules loading from...". New menu items will appear. For instance, if you installed Zephyr, you should see Likelihood show up under Tree Inference in the Analysis menu.

Specifications as to how to write your own classpaths.txt file are given in a section below.

***
### Moving your built version of Mesquite
Once you have built a version of Mesquite and its extra packages, and you have linked the extra packages as described above, you may want to move it to another computer, without going through the whole process again in that other computer. The easiest way is simply to move the entire folder containing the cloned repositories:

  - Folder containing repositories
    - **MesquiteCore**
        - **Mesquite_Folder**
        - Source
        - Resources
        - Executables
        - *etc*.
    - **Mesquite-Zephyr**
        - **Mesquite_Folder** 
        - Source
        - *etc*.
    - **Mesquite_On_Deck**
        -  **Mesquite_Folder** 
        - *etc*.

To run Mesquite from this copy, just go into MesquiteCore/Mesquite_Folder and use Mesquite_Starter.

However, each repository is big and has many files, including the source code and various extra files. You can safely reduce the size of the copy you make to move. From this copy, in each of the repositories, you can delete the Source, Resources, and other folders and files, except for Mesquite_Folder and its contents. 

It is possible to make a single unified Mesquite_Folder with all of the extra packages, but you have to merge the contents of Mesquite_Folder/mesquite and Mesquite_Folder/apps without losing any files.

***
### Updating as needed
Once you have done the setup above, you should have a working copy of Mesquite and its extra packages. However, it will be the development version as of the day you cloned the repositories. Periodically, you may want to update to the very latest version.

To update to get the latest changes in the development copy of Mesquite and the other packages, go to the Java perspective, Package Explorer tab (upper left). Right click on MesquiteCore. A dropdown menu should appear, in which there is a submenu Team. That's the important submenu. In it, choose Pull to pull new code from GitHub.
<img src="./MDImages/06Pull.png" width = "510"> 
Likewise, go to the project folders for the other packages (Zephyr, etc.) you have installed, and choose Pull to update them.

Whenever you update one of the projects, update all. Dependencies may make them not talk to each other well when their versions are not synchronized.

Sometimes, when you do this, Eclipse will clean your Mesquite_Folder and remove any changes you made to it.  So, for example, if you have edited the Mesquite-MemoryToUse.txt file in the RunningOptions folder, those edits may be thrown away and replaced by the original version of that file. After updating, you may wish to check that file in particular, as well as the classpaths.txt file, to make sure they are as you wish. 

***
### Running Mesquite within Eclipse
This section is optional for those who merely want to use Eclipse to download the latest development version of Mesquite.

To diagnose or understand errors, or for coding, you may want to run Mesquite within Eclipse. To do that, you set up a Run or Debug configuration. One set up, you just ask to run or debug, and Mesquite will run within the Eclipse environment. 

#### Set up the Run or Debug configuration

1.     Make a new **Run or Debug Configuration**. This is key to get Mesquite ready to run. Select Run>Run Configuration or Run>Debug Configuration. Select Java Application:<img src="./MDImages/04RunConfigA.png" width = "510">   
And then touch on the icon ![](MDImages/04RunConfig2.png)at upper left that is a blank page with a +, "New launch configuration".

2.     Change the name of the configuration to Mesquite (this is optional, but why not?). <img src="./MDImages/04RunConfigB.png" width = "510"> 

3.     **Set the Main class**. With the Main tab still selected, touch Search under Main class.
 <img src="./MDImages/04RunConfigB2.png" width = "510">   
You will see Select Main Type. Choose "Mesquite - mesquite".
 <img src="./MDImages/04RunConfigE.png" width = "280"> 

4.  If you are running Windows: In order to make file opening function properly, go to the Arguments tab, and add the following text into the VM arguments textbox:  
     `-Dmesquite.lib.noconsoleinput=true`

5.  Go to the Arguments tab and under **Working Directory** touch Other:<img src="./MDImages/04RunConfigD.png" width = "510"> 

6.  Touch the Workspace button, and you will see this. Select Mesquite_Folder:<img src="./MDImages/04RunConfigE.png" width = "310"> 

7.  The button at lower right of the configuration dialog will have changed to either Run or Debug (depending on which configuration you are building). Touch it, and Mesquite will start!!!  
<img src="./MDImages/04RunConfigF.png" width = "510"> 

#### Starting Mesquite within Eclipse
Once the Run or Debug Configurations are set up, you can start Mesquite by touching on the little insect icon at upper left of the Java perspective (![](MDImages/debug.png)). You can also select items from the Run menu.

As Mesquite is running within Eclipse, notice that the Console tab is outputting a lot of details. These details include the same text as in Mesquite's Log Window, but there are extra details that can be helpful for debugging.

To give Mesquite more **memory** when you are running it within Eclipse, paste this text into the VM arguments box of the Arguments tab of the Run or Debug Configurations dialog box:
  `-Xmx6G -XX:+EnableDynamicAgentLoading`
The first part of that gives Mesquite 6GB of memory; edit this to whatever number you want. For phylogenomic work, if your computer can handle it, we'd suggest 16, 32, 64 or more GB. The second part of that is to prevent Java from complaining about the fact it's dynamically loading modules.

If you will be spending time looking at the code, it's a good idea to set up the Java perspective to your convenience. Given the number of classes in Mesquite, you will probably want to switch the layout to "Hierarchical". You can do this by touching on the little triangle at the upper right of the Package Explorer panel, and choosing Layout>Hierarchical in the popup menu.

***
### Details about the classpaths.txt file
The file classpaths.txt needs to contain a line, for each other package to be linked, indicating the relative path to that package. Thus, if this is the arrangement of folders:

  - git
    - **MesquiteCore**
      - Mesquite_Folder
        - classpaths.txt
        - ***Mesquite_Starter*** (more than one, for macOS, Windows, Linux)
    - **Mesquite-Zephyr**
      - Mesquite_Folder 
    - **Mesquite_On_Deck**
      - Mesquite_Folder 

then the classpaths.txt file should contain these two lines:
 
`../../Mesquite-Zephyr/Mesquite_Folder`

`../../Mesquite_On_Deck/Mesquite_Folder`

The Eclipse copy of Mesquite sees the world from within MesquiteCore/Mesquite_Folder. The first line tells Mesquite to go up one directory (into MesquiteCore), then again (into git), then dive into Mesquite-Zephyr, and then into Mesquite_Folder, in order to find more modules. The second says the same for Mesquite_On_Deck. The next time Mesquite starts, it should be able to find Zephyr and On Deck.

If something goes wrong and the extra package can't find libraries when you try to run Mesquite, you may have to go into the Run or Debug configuration and go to the Dependencies tab.
