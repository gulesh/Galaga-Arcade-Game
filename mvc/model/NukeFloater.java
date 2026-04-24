package edu.uchicago.litteken._09final_project.mvc.model;

import edu.uchicago.litteken._09final_project.mvc.controller.CommandCenterGalaga;
import edu.uchicago.litteken._09final_project.mvc.controller.Galaga;
import edu.uchicago.litteken._09final_project.mvc.controller.SoundLoader;

import java.awt.*;
import java.util.LinkedList;

public class NukeFloater extends Floater {

	//spawn every 12 seconds
	public static final int SPAWN_NUKE_FLOATER = Galaga.FRAMES_PER_SECOND * 12;
	public NukeFloater() {
		setColor(Color.YELLOW);
		setExpiry(120);
	}

	@Override
	public void removeFromGame(LinkedList<Movable> list) {
		super.removeFromGame(list);
		//if getExpiry() > 0, then this remove was the result of a collision, rather than natural mortality
		if (getExpiry() > 0) {
			SoundLoader.playSound("nuke-up.wav");
			//CommandCenterGalaga.getInstance().getFalcon().setNukeMeter(Falcon.MAX_NUKE); //commenting to remove the error
		}

	}


}
