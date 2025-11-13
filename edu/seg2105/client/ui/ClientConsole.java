package edu.seg2105.client.ui;
// This file contains material supporting section 3.7 of the textbook:
// "Object Oriented Software Engineering" and is issued under the open-source
// license found at www.lloseng.com 

import java.io.*;
import java.util.Scanner;

import edu.seg2105.client.backend.ChatClient;
import edu.seg2105.client.common.*;

/**
 * This class constructs the UI for a chat client.  It implements the
 * chat interface in order to activate the display() method.
 * Warning: Some of the code here is cloned in ServerConsole 
 *
 * @author Fran&ccedil;ois B&eacute;langer
 * @author Dr Timothy C. Lethbridge  
 * @author Dr Robert Lagani&egrave;re
 */
public class ClientConsole implements ChatIF 
{
  //Class variables *************************************************
  
  /**
   * The default port to connect on.
   */
  final public static int DEFAULT_PORT = 5555;
  
  //Instance variables **********************************************
  
  /**
   * The instance of the client that created this ConsoleChat.
   */
  ChatClient client;
  
  
  
  /**
   * Scanner to read from the console
   */
  Scanner fromConsole; 

  
  //Constructors ****************************************************

  /**
   * Constructs an instance of the ClientConsole UI.
   *
   * @Param loginId a mandatory field stating the user ID
   * @param host The host to connect to.
   * @param port The port to connect on.
   */
  public ClientConsole(String loginId, String host, int port) {
	  try {
	    client = new ChatClient(loginId, host, port, this);
	  } catch (IOException e) {
	    System.out.println("Error: Can't setup connection! Terminating client.");
	    System.exit(1);
	  }
	  fromConsole = new Scanner(System.in);   
	}
  
  //Instance methods ************************************************
  
  /**
   * This method waits for input from the console.  Once it is 
   * received, it sends it to the client's message handler.
   */
  public void accept() {
	  try {
	    while (true) {
	      String line = fromConsole.nextLine();   
	      if (line.startsWith("#")) {
	        if (handleCommand(line)) continue;    
	      } else {
	        // optional guard:
	        if (!client.isConnected()) {
	          display("Not connected. Use #login to reconnect.");
	          continue;
	        }
	        client.handleMessageFromClientUI(line);
	      }
	    }
	  } catch (Exception ex) {
	    System.out.println("Unexpected error while reading from console!");
	  }
	}
  /** 
   * This method will handle the cases in which a user
   * uses the "#" symbol in front of a message. The different cases
   * correspond to different commands
   * 
   * @Param line is the message/command to be checked
   */
  private boolean handleCommand(String line) {
	  String[] parts = line.trim().split("\\s+");
	  String cmd = parts[0].toLowerCase();

	  switch (cmd) {
	    case "#quit":
	      client.quit();  
	      return true;

	    case "#logoff":
	      if (!client.isConnected()) {
	        System.out.println("Already logged off.");
	        return true;
	      }
	      try { client.closeConnection(); } catch (Exception e) {}
	      System.out.println("Logged off.");
	      return true;

	    case "#login":
	      if (client.isConnected()) {
	        System.out.println("Already logged in.");
	        return true;
	      }
	      try { client.openConnection(); } catch (Exception e) {
	        System.out.println("Login failed: " + e.getMessage());
	      }
	      return true;

	    case "#sethost":
	      if (parts.length < 2) {
	        System.out.println("Usage: #sethost <host>");
	        return true;
	      }
	      if (client.isConnected()) {
	        System.out.println("Cannot change host while connected. Use #logoff first.");
	        return true;
	      }
	      client.setHost(parts[1]);
	      System.out.println("Host set to " + parts[1]);
	      return true;

	    case "#setport":
	      if (parts.length < 2) {
	        System.out.println("Usage: #setport <port>");
	        return true;
	      }
	      if (client.isConnected()) {
	        System.out.println("Cannot change port while connected. Use #logoff first.");
	        return true;
	      }
	      try {
	        client.setPort(Integer.parseInt(parts[1]));
	        System.out.println("Port set to " + parts[1]);
	      } catch (NumberFormatException e) {
	        System.out.println("Invalid port number.");
	      }
	      return true;

	    case "#gethost":
	      System.out.println("Current host: " + client.getHost());
	      return true;

	    case "#getport":
	      System.out.println("Current port: " + client.getPort());
	      return true;

	    default:
	      System.out.println("Unknown command: " + cmd);
	      return true;
	  }
	}

  /**
   * This method overrides the method in the ChatIF interface.  It
   * displays a message onto the screen.
   *
   * @param message The string to be displayed.
   */
  public void display(String message) 
  {
    System.out.println("> " + message);
  }

  
  //Class methods ***************************************************
  
  /**
   * This method is responsible for the creation of the Client UI.
   *
   * @param args[0] The host to connect to.
   */
  public static void main(String[] args) {
	  if (args.length < 1 || args[0].isBlank()) {
	    System.out.println("Usage: <loginId> [host] [port]");
	    System.exit(1);
	  }

	  String loginId = args[0];
	  String host = (args.length >= 2 && !args[1].isBlank()) ? args[1] : "localhost";
	  int port = DEFAULT_PORT;
	  if (args.length >= 3) {
	    try { port = Integer.parseInt(args[2]); }
	    catch (NumberFormatException e) {
	      System.out.println("Invalid port. Using default " + DEFAULT_PORT + ".");
	    }
	  }

	  ClientConsole chat = new ClientConsole(loginId, host, port);
	  chat.accept();
	}
}
//End of ConsoleChat class
