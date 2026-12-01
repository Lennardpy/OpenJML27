package checkers;
import javax.swing.JFrame; // JApplet was removed in JDK 26 (JEP 504)

/**
 * Main game applet
 */
public class CheckersApplet extends JFrame
{
	private static final long serialVersionUID = 7076766047708629733L;
	private final GamePanel gamePanel;
	
	public CheckersApplet()
	{
		gamePanel = new GamePanel(new Board());
		setContentPane(gamePanel);
	}
}
