package edu.seg2105.edu.server.backend;
// This file contains material supporting section 3.7 of the textbook:
// "Object Oriented Software Engineering" and is issued under the open-source
// license found at www.lloseng.com 


import java.io.IOException;

import ocsf.server.*;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * This class overrides some of the methods in the abstract 
 * superclass in order to give more functionality to the server.
 *
 * @author Dr Timothy C. Lethbridge
 * @author Dr Robert Lagani&egrave;re
 * @author Fran&ccedil;ois B&eacute;langer
 * @author Paul Holden
 */
public class EchoServer extends AbstractServer 
{
  //Class variables *************************************************
  
  /**
   * The default port to listen on.
   */
  final public static int DEFAULT_PORT = 5555;
  private final Set<String> activeIds = ConcurrentHashMap.newKeySet();
  
  //Constructors ****************************************************
  
  /**
   * Constructs an instance of the echo server.
   *
   * @param port The port number to connect on.
   */
  public EchoServer(int port) 
  {
    super(port);
  }

  
  //Instance methods ************************************************
  
  private void sendToClientSafe(ConnectionToClient client, String line) {
	  try { client.sendToClient(line); } catch (IOException ignore) {}
	}

	private void closeClient(ConnectionToClient client) {
	  try { client.close(); } catch (IOException ignore) {}
	}
  
	private boolean isLoginIdInUse(String id) {
	    return activeIds.contains(id);
	}
	
  /**
   * This method handles any messages received from the client.
   *
   * @param msg The message received from the client.
   * @param client The connection from which the message originated.
   */
	public void handleMessageFromClient(Object msg, ConnectionToClient client) {
		  String text = String.valueOf(msg).trim();

		  String currentId = (String) client.getInfo("loginID");   

		  System.out.println("Message received: " + text + " from " + (currentId == null ? "null" : currentId) + ".");

		  if (currentId == null) {
		    if (text.startsWith("#login ")) {
		      String id = text.substring("#login ".length()).trim();
		      if (id.isEmpty()) {
		        sendToClientSafe(client, "ERROR: login ID cannot be empty. Closing connection.");
		        closeClient(client);
		        return;
		      }

		      if (isLoginIdInUse(id)) {                
		        sendToClientSafe(client, "ERROR: login ID already in use. Closing connection.");
		        closeClient(client);
		        return;
		      }

		      client.setInfo("loginID", id);            

		      System.out.println(id + " has logged on.");

		      return; 
		    } else {
		      sendToClientSafe(client, "ERROR: You must login first using: #login <id>. Closing connection.");
		      closeClient(client);
		      return;
		    }
		  }

		  if (text.startsWith("#login ")) {
		    sendToClientSafe(client, "ERROR: already logged in as " + currentId + ".");
		    return;
		  }

		  sendToAllClients(currentId + "> " + text);
		}
  /**
   * This method overrides the one in the superclass.  Called
   * when the server starts listening for connections.
   */
  protected void serverStarted()
  {
    System.out.println
      ("Server listening for connections on port " + getPort());
  }
  
  @Override
  synchronized protected void clientException(ConnectionToClient client, Throwable exception) {
	    String id = (String) client.getInfo("loginID");

	    if (id != null && activeIds.remove(id)) {
	        sendToAllClients("*** " + id + " has left ***");
	    }

	    String whoId = (id != null ? id : "null");
	    System.out.println(whoId + " has disconnected.");
	}
  /**
   * This method overrides the one in the superclass.  Called
   * when the server stops listening for connections.
   */
  protected void serverStopped()
  {
    System.out.println
      ("Server has stopped listening for connections.");
  }
  
  @Override
  protected void clientConnected(ConnectionToClient client) {
	  System.out.println("A new client has connected to the server.");
	  String addr = client.getInetAddress() != null
	      ? client.getInetAddress().getHostAddress()
	      : "unknown";
	  client.setInfo("addr", addr); 
	}
  
  @Override
  synchronized protected void clientDisconnected(ConnectionToClient client) {
	    String id = (String) client.getInfo("loginID");
	    if (id != null && activeIds.remove(id)) {
	        sendToAllClients("*** " + id + " has left ***");
	    }
	    System.out.println((id != null ? id : "null") + " has disconnected.");
	}
  
  //Class methods ***************************************************
  
  /**
   * This method is responsible for the creation of 
   * the server instance (there is no UI in this phase).
   *
   * @param args[0] The port number to listen on.  Defaults to 5555 
   *          if no argument is entered.
   */
  public static void main(String[] args) 
  {
    int port = 0; //Port to listen on

    try
    {
      port = Integer.parseInt(args[0]); //Get port from command line
    }
    catch(Throwable t)
    {
      port = DEFAULT_PORT; //Set port to 5555
    }
	
    EchoServer sv = new EchoServer(port);
    
    try 
    {
      sv.listen(); //Start listening for connections
    } 
    catch (Exception ex) 
    {
      System.out.println("ERROR - Could not listen for clients!");
    }
  }
}
//End of EchoServer class
