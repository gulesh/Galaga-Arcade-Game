package edu.uchicago.litteken._09final_project.mvc.model;

import edu.uchicago.litteken._09final_project.mvc.controller.CommandCenterGalaga;
import edu.uchicago.litteken._09final_project.mvc.controller.Galaga;
import edu.uchicago.litteken._09final_project.mvc.controller.SoundLoader;

import java.awt.*;
import java.util.LinkedList;

public class ShieldFloater extends Floater {
	//spawn every 25 seconds
	public static final int SPAWN_SHIELD_FLOATER = Galaga.FRAMES_PER_SECOND * 25;
	public ShieldFloater() {
		setColor(Color.CYAN);
		setExpiry(260);
	}

	@Override
	public void removeFromGame(LinkedList<Movable> list) {
		super.removeFromGame(list);
		//if getExpiry() > 0, then this remove was the result of a collision, rather than natural mortality
		if (getExpiry() > 0) {
			SoundLoader.playSound("shieldup.wav");
		    //CommandCenterGalaga.getInstance().getFalcon().setShield(Falcon.MAX_SHIELD); //Uncomment and fix the error for use later
	   }

	}


}
