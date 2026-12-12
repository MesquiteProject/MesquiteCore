/* Mesquite source code.  Copyright 1997 and onward, W. Maddison and D. Maddison. 


Disclaimer:  The Mesquite source code is lengthy and we are few.  There are no doubt inefficiencies and goofs in this code. 
The commenting leaves much to be desired. Please approach this source code with the spirit of helping out.
Perhaps with your help we can be more than a few, and make Mesquite better.

Mesquite is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY.
Mesquite's web site is http://mesquiteproject.org

This source code and its compiled class files are free and modifiable under the terms of 
GNU Lesser General Public License.  (http://www.gnu.org/copyleft/lesser.html)
 */

package mesquite.trees.lib;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.Stroke;
import java.awt.geom.Arc2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;

import mesquite.lib.MesquiteDouble;
import mesquite.lib.tree.MesquiteTree;
import mesquite.lib.tree.Tree;
import mesquite.lib.tree.TreeDisplay;
import mesquite.lib.tree.TreeDrawing;
import mesquite.lib.ui.ColorDistribution;
import mesquite.lib.ui.GraphicsUtil;


public class DrawTreeUtil {
	/*=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=*/
	/*###################### For SquareLineTree, SquareTree, BallsNSticks especially ###################*/
	/*=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=*/
	private static int getOffset(int width, int edgeWidth) {
		return (width-edgeWidth)/2;
	}
	/*_________________________________________________*/
	public static void UPdefineDiagonalPoly(TreeDrawing treeDrawing, Path2D poly, int width, boolean internalNode, double Nx, double Ny, double mNx, double mNy) {
		if (poly!=null) {
			Nx -= getOffset(width,treeDrawing.getEdgeWidth());
			mNx -= getOffset(width,treeDrawing.getEdgeWidth());
			poly.reset();
			if (internalNode)  {
				poly.moveTo(Nx, Ny);
				poly.lineTo(Nx+width/2, Ny-width/2);//Ny+width/2 for down
				poly.lineTo(Nx+width, Ny);
				poly.lineTo(mNx+width, mNy);
				poly.lineTo(mNx, mNy);
				poly.lineTo(Nx, Ny);
			}
			else {
				poly.moveTo(Nx, Ny);
				poly.lineTo(Nx+width, Ny);
				poly.lineTo(mNx+width, mNy);
				poly.lineTo(mNx, mNy);
				poly.lineTo(Nx, Ny);
			}
		}
	}
	/*_________________________________________________*/
	public static void DOWNdefineDiagonalPoly(TreeDrawing treeDrawing, Path2D poly, int width, boolean internalNode, double Nx, double Ny, double mNx, double mNy) {
		if (poly!=null){
			Nx -= getOffset(width,treeDrawing.getEdgeWidth());
			mNx -= getOffset(width,treeDrawing.getEdgeWidth());
			poly.reset();
			if (internalNode) 
			{
				poly.moveTo(Nx, Ny);
				poly.lineTo(Nx+width/2, Ny+width/2);
				poly.lineTo(Nx+width, Ny);
				poly.lineTo(mNx+width, mNy);
				poly.lineTo(mNx, mNy);
				poly.lineTo(Nx, Ny);
			}
			else
			{
				poly.moveTo(Nx, Ny);
				poly.lineTo(Nx+width, Ny);
				poly.lineTo(mNx+width, mNy);
				poly.lineTo(mNx, mNy);
				poly.lineTo(Nx, Ny);
			}
		}
	}
	/*_________________________________________________*/
	public static void RIGHTdefineDiagonalPoly(TreeDrawing treeDrawing, Path2D poly,int width, boolean internalNode, double Nx, double Ny, double mNx, double mNy) {
		if (poly!=null) {
			Ny -= getOffset(width,treeDrawing.getEdgeWidth());
			mNy -= getOffset(width,treeDrawing.getEdgeWidth());
			poly.reset();
			if (internalNode) 
			{
				poly.moveTo(Nx, Ny);
				poly.lineTo(Nx+width/2, Ny+width/2);
				poly.lineTo(Nx, Ny+width);
				poly.lineTo(mNx, mNy+width);
				poly.lineTo(mNx, mNy);
				poly.lineTo(Nx, Ny);
			}
			else
			{
				poly.moveTo(Nx, Ny);
				poly.lineTo(Nx, Ny+width);
				poly.lineTo(mNx, mNy+width);
				poly.lineTo(mNx, mNy);
				poly.lineTo(Nx, Ny);
			}
		}
	}
	/*_________________________________________________*/
	public static void LEFTdefineDiagonalPoly(TreeDrawing treeDrawing, Path2D poly, int width, boolean internalNode, double Nx, double Ny, double mNx, double mNy) {
		if (poly!=null) {
			Ny -= getOffset(width,treeDrawing.getEdgeWidth());
			mNy -= getOffset(width,treeDrawing.getEdgeWidth());
			poly.reset();
			if (internalNode) 
			{
				poly.moveTo(Nx, Ny);
				poly.lineTo(Nx-width/2, Ny+width/2);
				poly.lineTo(Nx, Ny+width);
				poly.lineTo(mNx, mNy+width);
				poly.lineTo(mNx, mNy);
				poly.lineTo(Nx, Ny);
			}
			else
			{
				poly.moveTo(Nx, Ny);
				poly.lineTo(Nx, Ny+width);
				poly.lineTo(mNx, mNy+width);
				poly.lineTo(mNx, mNy);
				poly.lineTo(Nx, Ny);
			}
		}
	}
	/*_________________________________________________*/
	public static void UPdefineSquarePoly(TreeDrawing treeDrawing, Path2D poly, int width, boolean isRoot, double Nx, double Ny, double mNx, double mNy, double nShortcut) {
		Nx -= getOffset(width, treeDrawing.getEdgeWidth());
		mNx -= getOffset(width, treeDrawing.getEdgeWidth());
		mNy -= getOffset(width, treeDrawing.getEdgeWidth());
		poly.reset();
		if (isRoot) {
			poly.moveTo(Nx, Ny); //root left
			poly.lineTo(Nx+width, Ny);	 //root right
			poly.lineTo(Nx+width, mNy); //subroot right
			poly.lineTo(Nx, mNy); //subroot let
			poly.lineTo(Nx, Ny); //return to root left
		}
		else if (Nx<mNx) //left leaning (*)
		{
			poly.moveTo(Nx, Ny); // daughter left
			poly.lineTo(Nx+width, Ny);	//daughter right 
			poly.lineTo(Nx+width, mNy -  nShortcut); //corner right
			poly.lineTo(mNx+width, mNy); //mother up
			poly.lineTo(mNx, mNy+width); //mother down
			poly.lineTo(Nx, mNy+width -  nShortcut); //corner left
			poly.lineTo(Nx, Ny); //return to daughter left
		}
		else //right leaning (*)
		{
			poly.moveTo(Nx, Ny);// daughter left
			poly.moveTo(Nx+width, Ny);// daughter right
			poly.lineTo(Nx+width, mNy+width -  nShortcut);// corner right
			poly.lineTo(mNx+width, mNy+width); //mother down
			poly.lineTo(mNx, mNy); //mother up
			poly.lineTo(Nx, mNy -  nShortcut); //corner left
			poly.lineTo(Nx, Ny); //return to daughter left
		}
	}
	/*_________________________________________________*/
	//makes polygon counterclockwise
	public static void DOWNdefineSquarePoly(TreeDrawing treeDrawing, Path2D poly, int width, boolean isRoot, double Nx, double Ny, double mNx, double mNy, double nShortcut) {
		Nx -= getOffset(width, treeDrawing.getEdgeWidth());
		mNx -= getOffset(width, treeDrawing.getEdgeWidth());
		mNy += getOffset(width, treeDrawing.getEdgeWidth());
		poly.reset();
		if (isRoot) {
			poly.moveTo(Nx, Ny); // root right
			poly.lineTo(Nx+width, Ny);	//root left
			poly.lineTo(Nx+width, mNy);//subroot left
			poly.lineTo(Nx, mNy); //subroot right
			poly.lineTo(Nx, Ny); //return to root right
		}
		else if (Nx>mNx) //left leaning
		{
			poly.moveTo(Nx, Ny); //daughter right
			poly.lineTo(Nx+width, Ny);//daughter left
			poly.lineTo(Nx+width, mNy-width + nShortcut);//corner left
			poly.lineTo(mNx+width, mNy-width); //mother down * on x
			poly.lineTo(mNx, mNy); //mother up 
			poly.lineTo(Nx, mNy + nShortcut); //corner right
			poly.lineTo(Nx, Ny); //return to daughter right
		}
		else //right leaning
		{
			poly.moveTo(Nx, Ny); // daughter right
			poly.lineTo(Nx+width, Ny);	//daughter left
			poly.lineTo(Nx+width, mNy + nShortcut);//corner left
			poly.lineTo(mNx+width, mNy); //mother up * on x
			poly.lineTo(mNx, mNy-width); //mother down 
			poly.lineTo(Nx, mNy-width + nShortcut); //corner right
			poly.lineTo(Nx, Ny); //return to daughter right
		}
	}
	/*_________________________________________________*/
	//makes polygon clockwise
	public static void RIGHTdefineSquarePoly(TreeDrawing treeDrawing, Path2D poly, int width, boolean isRoot, double Nx, double Ny, double mNx, double mNy, double nShortcut) {
		Ny -= getOffset(width, treeDrawing.getEdgeWidth());
		mNy -= getOffset(width, treeDrawing.getEdgeWidth());
		mNx += getOffset(width, treeDrawing.getEdgeWidth());
		poly.reset();
		if (isRoot) {
			poly.moveTo(Nx, Ny); // root left
			poly.lineTo(Nx, Ny+width);	//root right
			poly.lineTo(mNx, Ny+width);//subroot right
			poly.lineTo(mNx, Ny); //subroot left
			poly.lineTo(Nx, Ny); //return to root left
		}
		else if (Ny<mNy) //leans left
		{
			poly.moveTo(Nx, Ny); // daughter left
			poly.lineTo(Nx, Ny+width);	//daughter right
			poly.lineTo(mNx + nShortcut, Ny+width);//corner right
			poly.lineTo(mNx, mNy+width); //mother up * on y
			poly.lineTo(mNx-width, mNy); //mother down
			poly.lineTo(mNx-width + nShortcut, Ny); //corner left
			poly.lineTo(Nx, Ny); //return to daughter left
		}
		else
		{
			poly.moveTo(Nx, Ny);// daughter left
			poly.lineTo(Nx, Ny+width);//daughter right
			poly.lineTo(mNx-width + nShortcut, Ny+width);//corner right
			poly.lineTo(mNx-width, mNy+width); //mother down * on y
			poly.lineTo(mNx, mNy); //mother up 
			poly.lineTo(mNx + nShortcut, Ny); //corner left
			poly.lineTo(Nx, Ny); //return to daughter left
		}

	}
	/*_________________________________________________*/
	//makes polygon counterclockwise
	public static void LEFTdefineSquarePoly(TreeDrawing treeDrawing,Path2D poly, int width, boolean isRoot, double Nx, double Ny, double mNx, double mNy, double nShortcut) {
		Ny -= getOffset(width, treeDrawing.getEdgeWidth());
		mNy -= getOffset(width, treeDrawing.getEdgeWidth());
		mNx -= getOffset(width, treeDrawing.getEdgeWidth());
		poly.reset();
		if (isRoot) {
			poly.moveTo(Nx, Ny); // root right
			poly.lineTo(Nx, Ny+width);	//root left
			poly.lineTo(mNx, Ny+width);//subroot left
			poly.lineTo(mNx, Ny); //subroot right
			poly.lineTo(Nx, Ny); //return to root right
		}
		else if (Ny>mNy) //left leaning
		{
			poly.moveTo(Nx, Ny); // daughter right
			poly.lineTo(Nx, Ny+width);	//daughter left
			poly.lineTo(mNx+width -  nShortcut, Ny+width);//corner left  
			poly.lineTo(mNx+width, mNy+width); //mother down
			poly.lineTo(mNx, mNy); //mother up
			poly.lineTo(mNx -  nShortcut, Ny); //corner right
			poly.lineTo(Nx, Ny); //return to daughter right
		}
		else
		{
			poly.moveTo(Nx, Ny);// daughter right
			poly.lineTo(Nx, Ny+width); //daughter left
			poly.lineTo(mNx -  nShortcut, Ny+width);//corner left
			poly.lineTo(mNx, mNy+width); //mother up
			poly.lineTo(mNx+width, mNy);//mother down
			poly.lineTo(mNx+width -  nShortcut, Ny); //corner right
			poly.lineTo(Nx, Ny); //return to daughter right
		}
	}

	public static void drawOneTriangle(TreeDisplay treeDisplay, double[] x, double[] y, double edgewidth, Tree tree, Graphics g, int node){
		double unitWidth = treeDisplay.getTreeDrawing().triangleWidthInCollapsed();
		double triWidth = treeDisplay.getTaxonSpacing()*unitWidth/2.0;
		double triOffset = ((int)edgewidth)/2;
		int mother = tree.motherOfNode(node);
		if (treeDisplay.isUp() || treeDisplay.isDown()){
			double xMother = x[mother] + triOffset;
			if (treeDisplay.isUp())
				GraphicsUtil.drawPolygon(g, new double[] {xMother, xMother-triWidth, xMother+triWidth}, new double[] {y[mother],y[node]+edgewidth/2, y[node]+edgewidth/2}, edgewidth);
			else
				GraphicsUtil.drawPolygon(g, new double[] {xMother, xMother-triWidth, xMother+triWidth}, new double[] {y[mother],y[node]-edgewidth/2, y[node]-edgewidth/2}, edgewidth);
		}
		else {
			double yMother = y[mother] + triOffset;
			if (treeDisplay.isRight())
				GraphicsUtil.drawPolygon(g, new double[] {x[mother], x[node]-edgewidth/2, x[node]-edgewidth/2}, new double[] {yMother,yMother-triWidth, yMother+triWidth}, edgewidth);
			else 
				GraphicsUtil.drawPolygon(g, new double[] {x[mother], x[node]+edgewidth/2, x[node]+edgewidth/2}, new double[] {yMother,yMother-triWidth, yMother+triWidth}, edgewidth);
		}
	}


	public static void fillOneTriangle(TreeDisplay treeDisplay, double[] x, double[] y, double originalEdgewidth, double edgewidth, double inset, int triangleFillMode, Tree tree, Graphics g, int node){
		double unitWidth = treeDisplay.getTreeDrawing().triangleWidthInCollapsed();
		double triWidth = treeDisplay.getTaxonSpacing()*unitWidth/2.0;
		double triOffset =((int)originalEdgewidth)/2;
		double motherOffset = edgewidth/2.0;

		int mother = tree.motherOfNode(node);
		double yMother = y[mother];
		double xMother = x[mother];
		double xNode = x[node];
		double yNode = y[node];
		if (treeDisplay.isUp() || treeDisplay.isDown()){
			xMother +=  triOffset;
			if (treeDisplay.isUp()){
				yMother += -inset;
				yNode += inset/2+ originalEdgewidth/2;
			}
			else {
				yMother += inset;
				yNode -= inset/2+ originalEdgewidth/2;
			}
			GraphicsUtil.fillPolygon(g, new double[] {xMother, xMother-triWidth+inset, xMother+triWidth-inset}, new double[] {yMother,yNode, yNode}, triangleFillMode);
			GraphicsUtil.drawPolygon(g, new double[] {xMother, xMother-triWidth+inset, xMother+triWidth-inset}, new double[] {yMother,yNode, yNode}, edgewidth);
		}
		else {
			yMother += triOffset;
			if (treeDisplay.isRight()){
				xMother += inset;
				xNode -= inset/2+ originalEdgewidth/2;
			}
			else if (treeDisplay.isLeft()){
				xMother -= inset;
				xNode += inset/2+ originalEdgewidth/2;
			}
			GraphicsUtil.fillPolygon(g, new double[] {xMother, xNode, xNode}, new double[] {yMother, yMother-triWidth+inset, yMother+triWidth-inset}, triangleFillMode);
			GraphicsUtil.drawPolygon(g, new double[] {xMother, xNode, xNode}, new double[] {yMother, yMother-triWidth+inset, yMother+triWidth-inset}, edgewidth);

		}
	}

	/*_________________________________________________*/
	public static void drawOneCurvedBranch(TreeDisplay treeDisplay, double[] x, double[] y, int edgewidth, Tree tree, Graphics g, int node, int start, int width, int adj, boolean emphasizeNodes, Path2D nodePoly, BasicStroke defaultStroke) {
		if (tree.nodeExists(node)) {
			int nM = tree.motherOfNode(node);
			double xN=x[node];
			double xnM = x[nM];
			double yN =y[node];
			double ynM = y[nM];
			boolean done = false;
			try{
				if ( g instanceof Graphics2D) {
					if (treeDisplay.getOrientation()==TreeDisplay.UP) {
						if (xnM>xN){ //leans left
							xN += width/2+start;
							xnM += width/2;
							ynM += edgewidth - width/2 -start;
							yN += width/2;
						}
						else {
							if (start>1)
								start++;
							xN += width/2+start;
							xnM += width/2;
							ynM += width/2 +start;
							yN += width/2;
						}

					}
					else if (treeDisplay.getOrientation()==TreeDisplay.DOWN){ //����
						if (xnM>xN){ //leans left
							xN += width/2+start;
							xnM += width/2;
							ynM -= edgewidth - width/2 -start;
							yN -= width/2;
						}
						else {
							if (start>1)
								start++;
							xN += width/2+start;
							xnM += width/2;
							ynM -= width/2 +start;
							yN -= width/2;
						}
					}
					else  if (treeDisplay.getOrientation()==TreeDisplay.RIGHT) {
						if (ynM>yN){ //leans left
							yN += width/2+start;
							ynM += width/2;
							xnM -= edgewidth - width/2 -start;
							xN -= width/2;
						}
						else {
							if (start>1)
								start++;
							yN += width/2+start;
							ynM += width/2;
							xnM -= width/2 +start;
							xN -= width/2;
						}

					}
					else  if (treeDisplay.getOrientation()==TreeDisplay.LEFT){  //����
						if (ynM>yN){ //leans right
							yN += width/2+start;
							ynM += width/2;
							xnM += edgewidth - width/2 -start;
							xN += width/2;
						}
						else {
							if (start>1)
								start++;
							yN += width/2+start;
							ynM += width/2;
							xnM += width/2 +start;
							xN += width/2;
						}
					}
					Arc2D.Double arc = null;
					if (treeDisplay.getOrientation()==TreeDisplay.UP) {
						if (xnM>xN) {  //leans left
							//g.setColor(Color.blue);
							arc = new Arc2D.Double(xN, yN-(ynM-yN), (xnM-xN)*2,  (ynM - yN)*2, 180, 90, Arc2D.OPEN); // left
							//g.drawRect(xN, yN-(ynM-yN), (xnM-xN)*2,  (ynM - yN)*2);
						}
						else {
							//g.setColor(Color.green);
							arc = new Arc2D.Double(xnM-(xN-xnM), yN - (ynM - yN), (xN-xnM)*2,  (ynM - yN)*2, 0, -90, Arc2D.OPEN); //right
							//g.drawRect(xnM-(xN-xnM), yN - (ynM - yN), (xN-xnM)*2,  (ynM - yN)*2);
						}
					}

					else if (treeDisplay.getOrientation()==TreeDisplay.DOWN){//����
						if (xnM>xN) {  //leans right
							//g.setColor(Color.blue);
							arc = new Arc2D.Double(xN, ynM, (xnM-xN)*2,  -(ynM - yN)*2, 90, 90, Arc2D.OPEN); // left
							//g.drawRect(xN, yN-(ynM-yN), (xnM-xN)*2,  (ynM - yN)*2);
						}
						else {
							//g.setColor(Color.green);
							arc = new Arc2D.Double(xnM-(xN-xnM), ynM, (xN-xnM)*2,  -(ynM - yN)*2, 0, 90, Arc2D.OPEN); //right
							//g.drawRect(xnM-(xN-xnM), yN - (ynM - yN), (xN-xnM)*2,  (ynM - yN)*2);
						}
					}
					else  if (treeDisplay.getOrientation()==TreeDisplay.RIGHT) {
						if (ynM>yN) { //leans left
							//g.setColor(Color.blue);
							arc = new Arc2D.Double(xnM, yN, (xN-xnM)*2,  (ynM - yN)*2, 90, 90, Arc2D.OPEN); // left
							//g.drawRect(xN, yN-(ynM-yN), (xnM-xN)*2,  (ynM - yN)*2);
						}
						else {
							//g.setColor(Color.green);
							arc = new Arc2D.Double(xnM, ynM + (ynM - yN), (xN-xnM)*2,  -(ynM - yN)*2, 180,90, Arc2D.OPEN); //right
							//g.drawRect(xnM-(xN-xnM), yN - (ynM - yN), (xN-xnM)*2,  (ynM - yN)*2);
						}
					}
					else  if (treeDisplay.getOrientation()==TreeDisplay.LEFT){ //����
						if (ynM>yN) { //leans right
							//g.setColor(Color.blue);
							arc = new Arc2D.Double(xN - (xnM-xN), yN, -(xN-xnM)*2,  (ynM - yN)*2, 0, 90, Arc2D.OPEN); 
							//g.drawRect(xN, yN-(ynM-yN), (xnM-xN)*2,  (ynM - yN)*2);
						}
						else {
							//g.setColor(Color.green);
							arc = new Arc2D.Double(xN - (xnM-xN), ynM + (ynM - yN), -(xN-xnM)*2, - (ynM - yN)*2, 0,-90, Arc2D.OPEN); 
							//g.drawRect(xnM-(xN-xnM), yN - (ynM - yN), (xN-xnM)*2,  (ynM - yN)*2);
						}
					}
					if (arc!=null) {
						BasicStroke wideStroke;
						if (defaultStroke != null)
							wideStroke = new BasicStroke(width, defaultStroke.getEndCap(), defaultStroke.getLineJoin(), defaultStroke.getMiterLimit(), defaultStroke.getDashArray(), defaultStroke.getDashPhase());
						else
							wideStroke = new BasicStroke(width);

						Graphics2D g2 = (Graphics2D)g;
						Stroke oldStroke = g2.getStroke();
						g2.setStroke(wideStroke);
						g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
						g2.draw(arc);
						done  = true;
						g2.setStroke(oldStroke);
					}
				}

			}
			catch (Throwable t){
			}
			if (!done){
				if (treeDisplay.getOrientation()==TreeDisplay.UP) {
					if (xnM > xN)  ynM += edgewidth-1-start;
					else ynM+=start;
				}
				else if (treeDisplay.getOrientation()==TreeDisplay.DOWN){ //����
					if (xnM > xN)  ynM -= edgewidth-1-start;
					else ynM-=start;
					xnM +=adj; //why this adj is needed, I don't know.  But it seems to work.
					xN += adj;
				}
				else  if (treeDisplay.getOrientation()==TreeDisplay.RIGHT) {
					if (ynM > yN)  xnM -= edgewidth-1-start;
					else xnM-=start;
				}
				else  if (treeDisplay.getOrientation()==TreeDisplay.LEFT){  //����
					if (ynM > yN) xnM += edgewidth-1-start;
					else xnM+=start;
					ynM +=adj;//why this adj is needed, I don't know.  But it seems to work.
					yN += adj;
				}
				else
					System.out.println("Error: wrong tree orientation in Arc Tree");
				for (int i=0; i<width; i++) {
					if (treeDisplay.getOrientation()==TreeDisplay.UP) {
						if (xnM>xN) {
							GraphicsUtil.drawArc(g,xN + start, yN - (ynM - yN), (xnM-xN)*2,  (ynM - yN)*2, 180, 90); // left
							ynM--;
						}
						else {
							GraphicsUtil.drawArc(g,xnM-(xN-xnM) + start, yN - (ynM - yN), (xN-xnM)*2,  (ynM - yN)*2, 0, -90); //right
							ynM++; //** start off -

						}
						xN++;
					}

					else if (treeDisplay.getOrientation()==TreeDisplay.DOWN){//����
						if (xnM>xN) {
							GraphicsUtil.drawArc(g,xN - start,ynM, (xnM-xN)*2,  (yN -ynM)*2, 90, 90); //right
							ynM++;
						}
						else {
							GraphicsUtil.drawArc(g,xnM-(xN-xnM) - start,ynM, (xN-xnM)*2,   (yN -ynM)*2, 0, 90); //left 
							ynM--;  //**start off + edgewidth
						}
						xN++;
					}
					else  if (treeDisplay.getOrientation()==TreeDisplay.RIGHT) {
						if (ynM>yN) {
							GraphicsUtil.drawArc(g,xnM, yN + start, (xN-xnM)*2,  (ynM - yN)*2, 90, 90);  //left
							xnM++;
						}
						else {
							GraphicsUtil.drawArc(g,xnM,ynM - (yN -ynM) + start, (xN-xnM)*2,  (yN -ynM)*2, 180, 90);  //right 
							xnM--;  //start off + edgewidth
						}
						yN++;
					}
					else  if (treeDisplay.getOrientation()==TreeDisplay.LEFT){ //����
						if (ynM>yN) {
							GraphicsUtil.drawArc(g,xN - (xnM-xN), yN - start, (xnM-xN)*2,  (ynM - yN)*2, 0, 90);  //right
							xnM--;
						}
						else {
							GraphicsUtil.drawArc(g,xN - (xnM-xN),ynM - (yN -ynM) - start, (xnM-xN)*2,  (yN -ynM)*2, 0, -90);  //left 
							xnM++;  //start off - edgewidth
						}
						yN++;
					}

				}
			}

			if (emphasizeNodes && nodePoly!=null) {
				Color prev = g.getColor();
				g.setColor(Color.red);//for testing
				if (g instanceof Graphics2D)
					((Graphics2D)g).fill(nodePoly);
				g.setColor(prev);
			}
		}
	}

	/*_________________________________________________*/
	public static void drawOneSquareLineBranch(TreeDisplay treeDisplay, double[] x, double[] y, int edgewidth, Tree tree, Graphics g, int node, float start, float width, int adj, boolean emphasizeNodes, Path2D nodePoly, BasicStroke defaultStroke) {
		if (width< 0)
			width = 0;
		if (tree.nodeExists(node)) {

			int nM = tree.motherOfNode(node);
			double xN=x[node];
			double xnM = x[nM];
			double yN =y[node];
			double ynM = y[nM];  // y position of mother of node
			float halfEdge = edgewidth/2;
			if ( g instanceof Graphics2D) {
				BasicStroke wideStroke;
				if (defaultStroke != null)
					wideStroke = new BasicStroke(width, defaultStroke.getEndCap(), defaultStroke.getLineJoin(), defaultStroke.getMiterLimit(), defaultStroke.getDashArray(), defaultStroke.getDashPhase());
				else
					wideStroke = new BasicStroke(width);
				Graphics2D g2 = (Graphics2D)g;
				Stroke stroke = g2.getStroke();
				g2.setStroke(wideStroke);
				Shape line;
				g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
				if (treeDisplay.getOrientation()==TreeDisplay.UP) {
					if (yN!=ynM){
						line = new Line2D.Double(xN+halfEdge,yN+halfEdge,xN+halfEdge,ynM+halfEdge);
						g2.draw(line);
					}
					line = new Line2D.Double(xN+halfEdge,ynM+halfEdge,xnM+halfEdge,ynM+halfEdge);
					if (node!=tree.getRoot())
						g2.draw(line);
				}
				else if (treeDisplay.getOrientation()==TreeDisplay.DOWN){ 
					if (yN!=ynM){
						line = new Line2D.Double(xN+halfEdge,yN-halfEdge,xN+halfEdge,ynM-halfEdge);
						g2.draw(line);
					}
					line = new Line2D.Double(xN+halfEdge,ynM-halfEdge,xnM+halfEdge,ynM-halfEdge);
					if (node!=tree.getRoot())
						g2.draw(line);
				}
				else  if (treeDisplay.getOrientation()==TreeDisplay.RIGHT) {
					if (xN!=xnM){
						line = new Line2D.Double(xN-halfEdge,yN+halfEdge,xnM-halfEdge,yN+halfEdge);  // draws the horizontal lines
						g2.draw(line);
					}
					line = new Line2D.Double(xnM-halfEdge,yN+halfEdge,xnM-halfEdge,ynM+halfEdge);  // draws the vertical lines
					if (node!=tree.getRoot())
						g2.draw(line);
				}
				else  if (treeDisplay.getOrientation()==TreeDisplay.LEFT){  
					if (xN!=xnM){
						line = new Line2D.Double(xN+halfEdge,yN+halfEdge,xnM+halfEdge,yN+halfEdge);
						g2.draw(line);
					}
					line = new Line2D.Double(xnM+halfEdge,yN+halfEdge,xnM+halfEdge,ynM+halfEdge);
					if (node!=tree.getRoot())
						g2.draw(line);
				}
				g2.setStroke(stroke);
			}

			if (emphasizeNodes && nodePoly!=null) {
				Color prev = g.getColor();
				g.setColor(Color.green);//for testing
				//	g.fillPolygon(nodePoly);
				GraphicsUtil.fillRect(g, x[node]-1, y[node]-1,2,2);
				g.setColor(prev);
			}
		}
	}

	/*_________________________________________________*/
	public static void fillOneSquareLineBranch(TreeDisplay treeDisplay, double[] x, double[] y, int edgewidth, Tree tree, Graphics g, int node, float start, float lineWidth, float inset, boolean emphasizeNodes, Path2D nodePoly, BasicStroke defaultStroke) {
		if (tree.nodeExists(node)) {
			int nM = tree.motherOfNode(node);
			double xN=x[node];
			double xnM = x[nM];
			double yN =y[node];
			double ynM = y[nM];  // y position of mother of node
			double xNHor, xnMHor, yNVert;
			double ynMVert;
			double halfLine = lineWidth/2;
			Shape line;
			if (g instanceof Graphics2D && lineWidth >=0) {
				BasicStroke wideStroke;
				if (defaultStroke != null)
					wideStroke = new BasicStroke(lineWidth, defaultStroke.getEndCap(), defaultStroke.getLineJoin(), defaultStroke.getMiterLimit(), defaultStroke.getDashArray(), defaultStroke.getDashPhase());
				else
					wideStroke = new BasicStroke(lineWidth);
				Graphics2D g2 = (Graphics2D)g;
				Stroke stroke = g2.getStroke();
				g2.setStroke(wideStroke);
				g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
				if (treeDisplay.getOrientation()==TreeDisplay.UP) {
					xNHor = xN+start+halfLine;
					if (xN>xnM){ // branch going to right
						ynMVert = ynM+start+halfLine;
						if (yN!=ynM){
							line = new Line2D.Double(xNHor,yN+halfLine+inset,xNHor,ynM-halfLine+start);  // draws the vertical lines
							g2.draw(line);
						}
						if (xN!=xnM){ //yes, redundant, but for understanding
							line = new Line2D.Double(xNHor,ynMVert,xnM+edgewidth,ynMVert);  // draws the horizontal lines
							if (node!=tree.getRoot())
								g2.draw(line);
						}
					}
					else { // branch going to left
						ynMVert = ynM+edgewidth-start-halfLine;
						if (yN!=ynM){
							line = new Line2D.Double(xNHor,yN+halfLine+inset,xNHor,ynMVert);  // draws the vertical lines
							g2.draw(line);
						}
						if (xN!=xnM){
							line = new Line2D.Double(xNHor,ynMVert,xnM+halfLine,ynMVert);  // draws the horizontal lines
							if (node!=tree.getRoot())
								g2.draw(line);
						}
					}
				}
				else if (treeDisplay.getOrientation()==TreeDisplay.DOWN){ //����
					xNHor = xN+start+halfLine;
					if (xN>xnM){ // branch going to right
						ynMVert = ynM-start-halfLine;
						if (yN!=ynM){
							line = new Line2D.Double(xNHor,yN-halfLine-inset,xNHor,ynMVert);  // draws the vertical lines
							g2.draw(line);
						}
						line = new Line2D.Double(xNHor,ynMVert,xnM+edgewidth,ynMVert);  // draws the horizontal lines
						if (xN!=xnM){
							if (node!=tree.getRoot())
								g2.draw(line);
						}
					}
					else { // branch going to left
						ynMVert = ynM-edgewidth+start+halfLine;
						if (yN!=ynM){
							line = new Line2D.Double(xNHor,yN-halfLine-inset,xNHor,ynMVert);  // draws the vertical lines
							g2.draw(line);
						}
						if (xN!=xnM){
							line = new Line2D.Double(xNHor,ynMVert,xnM+halfLine,ynMVert);  // draws the horizontal lines
							if (node!=tree.getRoot())
								g2.draw(line);
						}
					}
				}
				else  if (treeDisplay.getOrientation()==TreeDisplay.RIGHT) {
					yNVert = yN+start+halfLine;
					if (yN>ynM){ // branch going down
						xnMHor = xnM-start-halfLine;
						if (xN!=xnM){
							line = new Line2D.Double(xN-halfLine-inset,yNVert,xnMHor,yNVert);  // draws the horizontal lines
							g2.draw(line);
						}
						if (yN!=ynM){
							line = new Line2D.Double(xnMHor,yNVert,xnMHor,ynM+edgewidth+halfLine-inset);  // draws the vertical lines
							if (node!=tree.getRoot())
								g2.draw(line);
						}
					}
					else { // branch going up
						xnMHor = xnM+start-edgewidth+halfLine;
						if (xN!=xnM){
							line = new Line2D.Double(xN-halfLine-inset,yNVert,xnMHor,yNVert);  // draws the horizontal lines
							g2.draw(line);
						}
						if (yN!=ynM){
							line = new Line2D.Double(xnMHor,yNVert,xnMHor,ynM-halfLine+inset);  // draws the vertical lines
							if (node!=tree.getRoot())
								g2.draw(line);
						}
					}
				}
				else  if (treeDisplay.getOrientation()==TreeDisplay.LEFT){  //����
					yNVert = yN+start+halfLine;
					if (yN>ynM){ // branch going down
						xnMHor = xnM+start+halfLine;
						if (xN!=xnM){
							line = new Line2D.Double(xN+halfLine+1,yNVert,xnMHor,yNVert);  // draws the horizontal lines
							g2.draw(line);
						}
						if (yN!=ynM){
							line = new Line2D.Double(xnMHor,yNVert,xnMHor,ynM+edgewidth+halfLine-1);  // draws the vertical lines
							g2.draw(line);
						}
					}
					else { // branch going up
						xnMHor = xnM+edgewidth-start-halfLine;
						if (xN!=xnM){
							line = new Line2D.Double(xN+halfLine+inset,yNVert,xnMHor,yNVert);  // draws the horizontal lines
							g2.draw(line);
						}
						if (yN!=ynM){
							line = new Line2D.Double(xnMHor,yNVert,xnMHor,ynM-halfLine+inset);  // draws the vertical lines
							g2.draw(line);
						}
					}
				}
				g2.setStroke(stroke);
			}

			if (emphasizeNodes && nodePoly!=null) {
				Color prev = g.getColor();
				g.setColor(Color.green);//for testing
				//	g.fillPolygon(nodePoly);
				GraphicsUtil.fillRect(g, x[node]-1, y[node]-1,2,2);
				g.setColor(prev);
			}
		}
	}


	/*_________________________________________________*/
	public static boolean inSquareLineBranch(TreeDisplay treeDisplay, double[] x, double[] y, int edgewidth, int taxonSpacing, Tree tree, int node, int h, int v) {
		if (tree.nodeExists(node)) {
			int nM = tree.motherOfNode(node);
			double xN=x[node];
			double xnM = x[nM];
			double yN =y[node];
			double ynM = y[nM];
			int halfEdgewidth = edgewidth/2;
			int nearby = 4;
			int halfTaxonSpacing = taxonSpacing/2 -4;
			if (nearby> halfTaxonSpacing) nearby = halfTaxonSpacing;
			if (nearby< 1) nearby = 1;

			if (treeDisplay.getOrientation()==TreeDisplay.UP) {
				if ((h>=xN-nearby) && (h<=xN+edgewidth+nearby) && (v>=yN) && (v<=ynM))  //with vertical part of branch
					return true;
				if (xnM>xN) {  // mother is to the right of node
					if ((h>=xN) && (h<=xnM) && (v>=ynM-halfEdgewidth-nearby) && (v<=ynM+halfEdgewidth+nearby))  //with horizontal part of branch
						return true;
				}
				else {
					if ((h>=xnM) && (h<=xN) && (v>=ynM-halfEdgewidth-nearby) && (v<=ynM+halfEdgewidth+nearby))  //with horizontal part of branch
						return true;
				}
			}

			else if (treeDisplay.getOrientation()==TreeDisplay.DOWN){
				if ((h>=xN-nearby) && (h<=xN+edgewidth+nearby) && (v>=ynM) && (v<=yN))  //with vertical part of branch
					return true;
				if (xnM>xN) {  // mother is to the right of node
					if ((h>=xN) && (h<=xnM) && (v>=ynM-halfEdgewidth-nearby) && (v<=ynM+halfEdgewidth+nearby))  //with horizontal part of branch
						return true;
				}
				else {
					if ((h>=xnM) && (h<=xN) && (v>=ynM-halfEdgewidth-nearby) && (v<=ynM+halfEdgewidth+nearby))  //with horizontal part of branch
						return true;
				}
			}
			else  if (treeDisplay.getOrientation()==TreeDisplay.RIGHT) {
				if ((v>=yN-nearby) && (v<=yN+edgewidth+nearby) && (h>=xnM) && (h<=xN))  //with horizontal part of branch
					return true;
				if (ynM>yN) {  // mother is below node
					if ((v>=yN) && (v<=ynM) && (h>=xnM-halfEdgewidth-nearby) && (h<=xnM+halfEdgewidth+nearby))  //with vertical part of branch
						return true;
				}
				else {
					if ((v>=ynM) && (v<=yN) && (h>=xnM-halfEdgewidth-nearby) && (h<=xnM+halfEdgewidth+nearby))  //with vertical part of branch
						return true;
				}
			}
			else  if (treeDisplay.getOrientation()==TreeDisplay.LEFT){ 
				if ((v>=yN-nearby) && (v<=yN+edgewidth+nearby) && (h>=xN) && (h<=xnM))  //with horizontal part of branch
					return true;
				if (ynM>yN) { // mother is below node
					if ((v>=yN) && (v<=ynM) && (h>=xnM-halfEdgewidth-nearby) && (h<=xnM+halfEdgewidth+nearby))  //with vertical part of branch
						return true;
				}
				else {
					if ((v>=ynM) && (v<=yN) && (h>=xnM-halfEdgewidth-nearby) && (h<=xnM+halfEdgewidth+nearby))  //with vertical part of branch
						return true;
				}
			}

		}
		return false;
	}




	/*_________________________________________________*/
	public static boolean inBranch(TreeDisplay treeDisplay, double[] x, double[] y, int edgewidth, Tree tree, int node, int h, int v) {
		if (tree.nodeExists(node)) {
			int nM = tree.motherOfNode(node);
			double xN=x[node];
			double xnM = x[nM];
			double yN =y[node];
			double ynM = y[nM];
			double centerX, centerY,axisX, axisY;
			centerX =  centerY =  axisX =   axisY =0;

			if (treeDisplay.getOrientation()==TreeDisplay.UP) {
				if (xnM>xN) {
					if (h< xN || h>xnM)
						return false;
					centerX = xnM;
					centerY = yN;
					axisX =  xnM-xN;
					axisY =ynM + edgewidth - yN;
				}
				else {
					if (h< xnM || h>xN+ edgewidth)
						return false;
					centerX = xnM;
					centerY = yN;
					axisX =  xN-xnM+ edgewidth;
					axisY =ynM + edgewidth - yN;
				}
				if (v < yN || v> ynM + edgewidth)
					return false;
			}

			else if (treeDisplay.getOrientation()==TreeDisplay.DOWN){
				if (xnM>xN) {
					if (h< xN || h>xnM)
						return false;
					centerX = xnM;
					centerY = yN;
					axisX =  xnM-xN;
					axisY =yN - ynM + edgewidth;
				}
				else {
					if (h< xnM || h>xN+ edgewidth)
						return false;
					centerX = xnM;
					centerY = yN;
					axisX =  xN-xnM+ edgewidth;
					axisY =yN - ynM + edgewidth;
				}
				if (v < ynM || v> yN)
					return false;
			}
			else  if (treeDisplay.getOrientation()==TreeDisplay.RIGHT) {
				if (ynM>yN) {
					if (v< yN || v>ynM)
						return false;
					centerX = xN;
					centerY = ynM;
					axisX =  xN-xnM+ edgewidth;
					axisY =ynM - yN;
				}
				else {
					if (v< ynM || v>yN+ edgewidth)
						return false;
					centerX = xN;
					centerY = ynM;
					axisX =  xN-xnM+ edgewidth;
					axisY =yN - ynM+ edgewidth;
				}
				if (h < xnM-edgewidth || h> xN)
					return false;
			}
			else  if (treeDisplay.getOrientation()==TreeDisplay.LEFT){ 
				if (ynM>yN) {
					if (v< yN- edgewidth || v>ynM)
						return false;
					centerX = xN;
					centerY = ynM;
					axisX =  xnM-xN+ edgewidth;
					axisY =ynM - yN+ edgewidth;
				}
				else {
					if (v< ynM || v>yN)
						return false;
					centerX = xN;
					centerY = ynM;
					axisX =  xnM-xN+ edgewidth;
					axisY =yN - ynM;
				}
				if (h < xN || h> xnM+ edgewidth)
					return false;
			}

			if ((h-centerX)*(h-centerX)/(axisX*axisX) + (v-centerY)*(v-centerY)/(axisY*axisY) <= 1.0)  //inside outer edge
				if ((h-centerX)*(h-centerX)/((axisX-edgewidth)*(axisX-edgewidth)) + (v-centerY)*(v-centerY)/((axisY-edgewidth)*(axisY-edgewidth)) > 1.0){ //outside inner edge
					return true;
				}
		}
		return false;
	}

	/*=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=*/
	/*################### For Node/branch/tree clouds for HighlightConcerns & others ###################*/
	/*=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=*/
	public static void drawTipCloud(TreeDisplay treeDisplay, MesquiteTree tree, int node, Graphics g, Color color, double sizeMultiplier){
		drawTipCloud(treeDisplay, tree, node, g, color, sizeMultiplier, ColorDistribution.strongRamp);
	}
	public static void drawTipCloud(TreeDisplay treeDisplay, MesquiteTree tree, int node, Graphics g, Color color, double sizeMultiplier, Composite[] ramp){
		double edgeWidth = treeDisplay.getTreeDrawing().getEdgeWidth();
		double centeringOffsetX = 0; double centeringOffsetY =0;
		if (treeDisplay.isUp()){
			centeringOffsetX = edgeWidth/2;
			centeringOffsetY = edgeWidth/2;
		}
		else if (treeDisplay.isDown()){
			centeringOffsetX = edgeWidth/2;
			centeringOffsetY = -edgeWidth/2;
		}
		else if (treeDisplay.isRight()){
			centeringOffsetY = edgeWidth/2;
			centeringOffsetX = -edgeWidth/2;
		}
		else if (treeDisplay.isLeft())
			centeringOffsetY = edgeWidth/2;
		double x = treeDisplay.getTreeDrawing().x[node] + centeringOffsetX;
		double y = treeDisplay.getTreeDrawing().y[node] + centeringOffsetY;
		double cloudWidth = MesquiteDouble.minimum(treeDisplay.getTaxonSpacing()*sizeMultiplier,  treeDisplay.getTreeDrawing().useEdgeWidth()*sizeMultiplier*5);
		GraphicsUtil.fillFadingOval(g, x-cloudWidth/2, y-cloudWidth/2, cloudWidth,cloudWidth, color);
	}

	/*_________________________________________________________________*/
	public static void drawBranchCloud(TreeDisplay treeDisplay, MesquiteTree tree, int node, Graphics g, Color color, double sizeMultiplier){
	drawBranchCloud(treeDisplay, tree, node, g, color, sizeMultiplier, ColorDistribution.strongRamp);
	}
	
	public static void drawBranchCloud(TreeDisplay treeDisplay, MesquiteTree tree, int node, Graphics g, Color color, double sizeMultiplier, Composite[] ramp){
		double edgeWidth = treeDisplay.getTreeDrawing().getEdgeWidth();
		double centeringOffsetX = 0; double centeringOffsetY =0;
		if (treeDisplay.isUp()){
			centeringOffsetX = edgeWidth/2;
			centeringOffsetY = edgeWidth/2;
		}
		else if (treeDisplay.isDown()){
			centeringOffsetX = edgeWidth/2;
			centeringOffsetY = -edgeWidth/2;
		}
		else if (treeDisplay.isRight()){
			centeringOffsetY = edgeWidth/2;
			centeringOffsetX = -edgeWidth/2;
		}
		else if (treeDisplay.isLeft())
			centeringOffsetY = edgeWidth/2;

		//input treeDisplay, node, g, adjMliplier,. Centering offsets calculated on the fly

		double bx = treeDisplay.getTreeDrawing().lineBaseX[node];
		double by = treeDisplay.getTreeDrawing().lineBaseY[node];
		double tx = treeDisplay.getTreeDrawing().lineTipX[node];
		double ty = treeDisplay.getTreeDrawing().lineTipY[node];
		double centreX = (bx+tx)/2.0 + centeringOffsetX;
		double centreY =(by+ty)/2.0 + centeringOffsetY;
		double cloudWidth = MesquiteDouble.minimum(treeDisplay.getTaxonSpacing()*sizeMultiplier,  treeDisplay.getTreeDrawing().useEdgeWidth()*sizeMultiplier*4);
		if (cloudWidth<2*treeDisplay.getTreeDrawing().useEdgeWidth())
			cloudWidth = 2*treeDisplay.getTreeDrawing().useEdgeWidth();
		double cloudLength = cloudWidth;
		if (bx == tx){ //up down
			cloudLength = Math.abs(by-ty)/1.3;
			if (cloudLength < cloudWidth)
				cloudLength = cloudWidth;
			GraphicsUtil.fillFadingOval(g, centreX-cloudWidth/2, centreY-cloudLength/2, cloudWidth,cloudLength, color, ramp);
		}
		else if (by == ty){ // left right
			cloudLength = Math.abs(bx-tx)/1.3;
			if (cloudLength < cloudWidth)
				cloudLength = cloudWidth;
			GraphicsUtil.fillFadingOval(g, centreX-cloudLength/2, centreY-cloudWidth/2, cloudLength,cloudWidth, color, ramp);
		}
		else
			GraphicsUtil.fillFadingOval(g, centreX-cloudWidth/2, centreY-cloudWidth/2, cloudWidth,cloudWidth, color, ramp);

	}
	/*_________________________________________________________________*/
	public static void drawTreeCloud(TreeDisplay treeDisplay, MesquiteTree tree, Graphics g, Color color, double sizeMultiplier){
		drawTreeCloud(treeDisplay, tree, g, color, sizeMultiplier, ColorDistribution.strongRamp);
	}
	
	public static void drawTreeCloud(TreeDisplay treeDisplay, MesquiteTree tree, Graphics g, Color color, double sizeMultiplier, Composite[] ramp){
		double spanTree = 0;
		double subRootX = treeDisplay.getTreeDrawing().lineBaseX[tree.getRoot()];
		double subRootY = treeDisplay.getTreeDrawing().lineBaseY[tree.getRoot()];

		if (treeDisplay.isUp()){
			subRootY = treeDisplay.effectiveFieldHeight() + treeDisplay.effectiveFieldBottomMargin();
			spanTree = Math.abs(treeDisplay.getTreeDrawing().x[tree.rightmostTerminalOfNode(tree.getRoot())]-treeDisplay.getTreeDrawing().x[tree.leftmostTerminalOfNode(tree.getRoot())])*0.6;
		}
		else if (treeDisplay.isDown()){
			subRootY = 0;
			spanTree = Math.abs(treeDisplay.getTreeDrawing().x[tree.rightmostTerminalOfNode(tree.getRoot())]-treeDisplay.getTreeDrawing().x[tree.leftmostTerminalOfNode(tree.getRoot())])*0.6;
		}
		else if (treeDisplay.isRight()){
			spanTree = Math.abs(treeDisplay.getTreeDrawing().y[tree.rightmostTerminalOfNode(tree.getRoot())]-treeDisplay.getTreeDrawing().y[tree.leftmostTerminalOfNode(tree.getRoot())])*0.6;
			subRootX = 0; //treeDisplay.effectiveFieldLeftMargin();
		}
		else if (treeDisplay.isLeft()){
			spanTree = Math.abs(treeDisplay.getTreeDrawing().y[tree.rightmostTerminalOfNode(tree.getRoot())]-treeDisplay.getTreeDrawing().y[tree.leftmostTerminalOfNode(tree.getRoot())])*0.6;
			subRootX = treeDisplay.effectiveFieldWidth() + treeDisplay.effectiveFieldRightMargin();
		}

		double cloudWidth = MesquiteDouble.minimum(treeDisplay.getTaxonSpacing()*(sizeMultiplier+1),  treeDisplay.getTreeDrawing().useEdgeWidth()*(sizeMultiplier+1)*5);
		tree.rightmostTerminalOfNode(tree.getRoot());
		if (treeDisplay.isUp() || treeDisplay.isDown())
			GraphicsUtil.fillFadingOval(g, subRootX-spanTree/2, subRootY-cloudWidth/2, spanTree,cloudWidth, color);
		else if (treeDisplay.isLeft() || treeDisplay.isRight())
			GraphicsUtil.fillFadingOval(g, subRootX-cloudWidth/2, subRootY-spanTree/2, cloudWidth,spanTree, color);
		else
			GraphicsUtil.fillFadingOval(g, subRootX-cloudWidth/2, subRootY-cloudWidth/2, cloudWidth,cloudWidth, color);
	}	

}
