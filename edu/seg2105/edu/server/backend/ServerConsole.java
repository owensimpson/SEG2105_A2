package edu.seg2105.edu.server.backend;

import java.io.IOException;
import java.util.Scanner;
import edu.seg2105.client.common.ChatIF; 

public class ServerConsole implements ChatIF {
  public static final int DEFAULT_PORT = 5555;

  private final EchoServer server;
  private final Scanner fromConsole = new Scanner(System.in);
  
  private volatile boolean running = true; //used to allow for the clean closing of server without disabling JVM

  /** Create a console wrapper around an EchoServer bound to the given port. */
  public ServerConsole(int port) {
    this.server = new EchoServer(port);
  }

  /** ChatIF: echo lines to the server console. */
  @Override
  public void display(String message) {
    System.out.println(message);
  }

  /** Start reading from System.in and handle commands or broadcasts. */
  public void accept() {
	  try {
	    while (running && fromConsole.hasNextLine()) {
	      String line = fromConsole.nextLine();
	      if (line.startsWith("#")) {
	        handleCommand(line);
	      } else {
	        String out = "SERVER MSG> " + line;
	        display(out);
	        server.sendToAllClients(out);
	      }
	    }
	  } catch (Exception ignore) {
	  }
	}

  /** Handle server-side #commands. */
  private void handleCommand(String line) {
    String[] p = line.trim().split("\\s+");
    String cmd = p[0].toLowerCase();

    switch (cmd) {
    case "#quit":
    	  try { server.close(); } catch (IOException ignore) {}
    	  running = false;         
    	  try { fromConsole.close(); } catch (Exception ignore) {}  
    	  display("Server terminated.");
    	  break;  

      case "#stop":           
        server.stopListening();
        break;

      case "#close":          
        try { server.close(); } catch (IOException ignore) {}
        break;

      case "#start":         
        try {
          server.listen();
        } catch (IOException e) {
          display("ERROR: Could not start listening: " + e.getMessage());
        }
        break;

      case "#setport":        
        if (p.length < 2) { display("Usage: #setport <port>"); break; }
        if (server.isListening() || server.getNumberOfClients() > 0) {
          display("ERROR: setport only allowed when server is closed and no clients are connected.");
          break;
        }
        try {
          int newPort = Integer.parseInt(p[1]);
          server.setPort(newPort);
          display("Port set to " + newPort);
        } catch (NumberFormatException e) {
          display("ERROR: invalid port number.");
        }
        break;

      case "#getport":
        display("Current port: " + server.getPort());
        break;

      default:
        display("Unknown command: " + cmd);
    }
  }

  
  public static void main(String[] args) {
	  int port = DEFAULT_PORT;
	  if (args.length > 0) try { port = Integer.parseInt(args[0]); } catch (NumberFormatException ignore) {}

	  ServerConsole console = new ServerConsole(port);
	  try {
	    console.server.listen();
	  } catch (IOException e) {
	    console.display("ERROR: Could not listen for clients: " + e.getMessage());
	  }

	  console.accept();  
	  
	}
}