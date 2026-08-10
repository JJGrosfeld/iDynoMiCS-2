package processManager.library;

import java.util.LinkedList;
import java.util.List;

import linearAlgebra.Vector;
import org.w3c.dom.Element;

import agent.Agent;
import agent.Body;
import compartment.AgentContainer;
import compartment.EnvironmentContainer;
import processManager.ProcessDeparture;
import referenceLibrary.AspectRef;
import surface.Point;
import surface.Surface;
import surface.Voxel;
import utility.ExtraMath;
import utility.Helper;


/**
 * Proces that quadratically scales the agent's removal rate with the agent's heigh
 * Based on "Individual based modeling of Pseudomonas aeruginosa biofilm with three detachment mechanisms" (Li et al., 2015)
 * Author - Jakob Grosfeld
 */


public class AgentQuadraticRemoval extends ProcessDeparture {
	
	private String DETACHMENT_RATE = AspectRef.detachmentRate;

	private double _detachmentRate;

	@Override
	public void init( Element xmlElem, EnvironmentContainer environment, 
			AgentContainer agents, String compartmentName)
	{
		super.init(xmlElem, environment, agents, compartmentName);

		this._detachmentRate = Helper.setIfNone( 
				this.getDouble( DETACHMENT_RATE ), 0.1 );
	}

	/**
	 *
	 * @return List of agents to be removed
	 *
	 * Each agent detaches with probability
 	*
 	*     p_detach = detachmentRate * dt * (agent_dist / biofilmThickness)^2
 	*
 	* where agent_dist is the agent's position above the attachement surface along dimension [1],
 	* biofilmThickness is the current maximum agent height in the compartment,
 	* and dt is the global timestep. Because the ratio is squared, agents near the
 	* biofilm surface detach far more readily than agents deep in the biofilm..
	 */
	@Override
	public LinkedList<Agent> agentsDepart()
	{
		LinkedList<Agent> departures = new LinkedList<Agent>();

		List<Agent> allAgents = this._agents.getAllAgents();

		/* Loop over all agents to get biofilm thickness */
        double biofilmThickness = 0.0;
        for ( Agent a : allAgents ) {
           double y = this.agentY( a );
			if (y > biofilmThickness) {
				biofilmThickness = y;
			}
		
		}
		/*Loop over all agents and calculate detachment probability */
		for (Agent a : allAgents) {
			double ratio = this.agentY( a ) / biofilmThickness;
			double p = this._detachmentRate * this.getTimeStepSize() * Math.pow(ratio, 2);

			if ( p > 1.0 ){
				p = 1.0;
			}
			if ( ExtraMath.getUniRandDbl() < p ){
				departures.add( a );
			}
		}
		return departures;
	}

	private double agentY( Agent a )
    {
        List<Point> points =
                ((Body) a.getValue( AspectRef.agentBody )).getPoints();
		double y = 0.0;
        for ( Point p : points )
        {
            y = p.getPosition()[1];
        }
        return y;
    }
	
	
}
