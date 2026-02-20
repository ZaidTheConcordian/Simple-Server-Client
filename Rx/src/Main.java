// All the package we need to make the connection and teh GUI
import java.io.*;
import java.net.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;


public class Main {
    //The attribude of the calss
    private static JFrame frame;
    private static JButton connectButton;
    private static JLabel statusLabel;  // Added status label
    private static JButton setButton;
    private static JButton addButton;
    private static JButton sendButton;
    private static JTextField countField;
    private static JTextField numberField;
    private static JTextField displayField;
    private static JLabel countLabel;
    private static JLabel numberLabel;
    private static List<Double> numbers;
    private static int numberCount;
    private static Socket clientSocket;
    private static DataOutputStream outToServer;
    private static BufferedReader inFromServer;

    //The main function that runs the code Independent of other main in the project
    public static void main(String[] args) {
        numbers = new ArrayList<>(); // Creating a pointer / dynamic
        createAndShowGUI(); // call the function that does all the magic
    }

    private static void createAndShowGUI() {
        frame = new JFrame("TCP Client"); // Create a new window named TCP CLIENT
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BoxLayout(frame.getContentPane(), BoxLayout.Y_AXIS));
        frame.setSize(400, 300); //The size of the window

        // Panel for connect button and status
        JPanel connectionPanel = new JPanel();
        connectionPanel.setLayout(new FlowLayout(FlowLayout.LEFT)); // Left align
        connectButton = new JButton("Connect"); // Connect button
        statusLabel = new JLabel("Status: Disconnected"); // Status label
        statusLabel.setForeground(Color.RED); // Initial color red for disconnected
        connectionPanel.add(connectButton); // Add connect button to panel
        connectionPanel.add(statusLabel); // Add status label to panel
        frame.add(connectionPanel); // Add panel to frame
        frame.add(Box.createVerticalStrut(10)); // Add some vertical spacing

        // Count input panel (initially hidden)
        JPanel countPanel = new JPanel(); // Panel for count input
        countPanel.setLayout(new FlowLayout(FlowLayout.LEFT)); // Left align
        countLabel = new JLabel("Enter number count:"); // Label for count input
        countField = new JTextField(10); // Text field for count input
        setButton = new JButton("Set"); // Set button
        countPanel.add(countLabel); // Add label to panel
        countPanel.add(countField); // Add text field to panel
        countPanel.add(setButton); // Add set button to panel
        countLabel.setVisible(false); // Initially hidden
        countField.setVisible(false); // Initially hidden
        setButton.setVisible(false); // Initially hidden
        frame.add(countPanel); // Add panel to frame
        frame.add(Box.createVerticalStrut(10)); // Add some vertical spacing

        // Number input panel (initially hidden)
        JPanel numberPanel = new JPanel(); // Panel for number input
        numberPanel.setLayout(new FlowLayout(FlowLayout.LEFT)); // Left align
        numberLabel = new JLabel("Enter number:"); // Label for number input
        numberField = new JTextField(10); // Text field for number input
        addButton = new JButton("Add"); // Add button
        numberPanel.add(numberLabel); // Add label to panel
        numberPanel.add(numberField);// Add text field to panel
        numberPanel.add(addButton); // Add add button to panel
        numberLabel.setVisible(false); // Initially hidden
        numberField.setVisible(false); // Initially hidden
        addButton.setVisible(false); // Initially hidden
        frame.add(numberPanel); // Add panel to frame
        frame.add(Box.createVerticalStrut(10)) ; // Add some vertical spacing

        // Display field panel
        JPanel displayPanel = new JPanel(); // Panel for display field
        displayPanel.setLayout(new FlowLayout(FlowLayout.LEFT));// Left align
        displayField = new JTextField(30);  // Text field for displaying numbers
        displayField.setEditable(false); // Make it non-editable
        displayField.setVisible(false); // Initially hidden
        displayPanel.add(displayField); // Add display field to panel
        frame.add(displayPanel); // Add panel to frame
        frame.add(Box.createVerticalStrut(10)); // Add some vertical spacing

        // Send button panel (initially hidden)
        JPanel sendPanel = new JPanel(); // Panel for send button
        sendPanel.setLayout(new FlowLayout(FlowLayout.LEFT)); // Left align
        sendButton = new JButton("Send"); // Send button
        sendButton.setVisible(false); // Initially hidden
        sendPanel.add(sendButton); // Add send button to panel
        frame.add(sendPanel); // Add panel to frame

        // Connect Button Action
        connectButton.addActionListener(e -> { // When connect button is clicked
            if (connectButton.getText().equals("Connect")) { // If the button says Connect
                try { // Try to connect to server
                    clientSocket = new Socket("localhost", 6789); // Connect to server on port 6789
                    System.out.println("Connected to server on port 6789");

                    outToServer = new DataOutputStream(clientSocket.getOutputStream()); // Output stream to server
                    inFromServer = new BufferedReader(new InputStreamReader(clientSocket.getInputStream())); // Input stream from server

                    connectButton.setText("Disconnect"); // Change button text to Disconnect
                    statusLabel.setText("Status: Connected"); // Update status label
                    statusLabel.setForeground(Color.GREEN); // Change color to green

                    // Show and enable count input components
                    countLabel.setVisible(true);
                    countField.setVisible(true);
                    setButton.setVisible(true);
                    countLabel.setEnabled(true);
                    countField.setEnabled(true);
                    setButton.setEnabled(true);

                } catch (IOException ex) {// If connection fails
                    JOptionPane.showMessageDialog(frame, "Connection failed: " + ex.getMessage());// Show error message
                    System.err.println("Connection failed: " + ex.getMessage());// Print error to console
                    statusLabel.setText("Status: Connection Failed"); // Update status label
                    statusLabel.setForeground(Color.RED); // Change color to red
                }
            } else { // If the button says Disconnect
                try { // Disconnect from server
                    if (clientSocket != null && !clientSocket.isClosed()) {// If socket is open
                        clientSocket.close();// Close the socket
                    }
                    connectButton.setText("Connect"); // Change button text to Connect
                    statusLabel.setText("Status: Disconnected"); // Update status label
                    statusLabel.setForeground(Color.RED);

                    // Hide all components
                    countLabel.setVisible(false);
                    countField.setVisible(false);
                    setButton.setVisible(false);
                    numberLabel.setVisible(false);
                    numberField.setVisible(false);
                    addButton.setVisible(false);
                    displayField.setVisible(false);
                    sendButton.setVisible(false);

                    // Clear data
                    numbers.clear();
                    displayField.setText("");
                    countField.setText("");
                    numberField.setText("");
                } catch (IOException ex) { // If disconnection fails
                    System.err.println("Error closing connection: " + ex.getMessage());
                }
            }
        });

        // Set Button Action
        setButton.addActionListener(e -> {// When set button is clicked
            try {
                numberCount = Integer.parseInt(countField.getText()); // Get the number count
                numbers.clear();// Clear previous numbers

                // Disable count input components
                countLabel.setEnabled(false);
                countField.setEnabled(false);
                setButton.setEnabled(false);

                // Show number input components
                numberLabel.setVisible(true);
                numberField.setVisible(true);
                addButton.setVisible(true);
                displayField.setVisible(true);
                displayField.setText("");
                System.out.println("Number count set to: " + numberCount);
            } catch (NumberFormatException ex) { // If input is not a valid number
                JOptionPane.showMessageDialog(frame, "Please enter a valid number"); // Show error message
            }
        });

        // Add Button Action
        addButton.addActionListener(e -> { // When add button is clicked
            try {
                double num = Double.parseDouble(numberField.getText()); // Get the number to add
                numbers.add(num);// Add number to the list
                displayField.setText(numbers.toString()); // Update display field
                numberField.setText(""); // Clear number input field
                System.out.println("Added number: " + num);

                if (numbers.size() >= numberCount) { // If we have enough numbers
                    // Hide number input components
                    numberLabel.setVisible(false);
                    numberField.setVisible(false);
                    addButton.setVisible(false);
                    sendButton.setVisible(true);
                }
            } catch (NumberFormatException ex) { // If input is not a valid number
                JOptionPane.showMessageDialog(frame, "Please enter a valid number");
            }
        });

        // Send Button Action
        sendButton.addActionListener(e -> { // When send button is clicked
            try {
                // Send count
                outToServer.writeBytes(numberCount + "\n"); // Send the count of numbers first
                System.out.println("Sending count: " + numberCount);

                // Send numbers
                for (Double number : numbers) { // Send each number
                    outToServer.writeBytes(number + "\n"); // Send number to server
                    System.out.println("Sending number: " + number);
                }

                // Receive and display results
                String sum = inFromServer.readLine(); // Read sum from server
                String avg = inFromServer.readLine(); // Read average from server
                String max = inFromServer.readLine(); // Read maximum from server
                String min = inFromServer.readLine(); // Read minimum from server

                // Display results in a dialog
                //%n is used to create a new line in the string
                //%s is used to format the string Kinda like f-strings in python
                String results = String.format("Results from server:%nSum: %s%nAverage: %s%nMaximum: %s%nMinimum: %s",
                        sum, avg, max, min);
                JOptionPane.showMessageDialog(frame, results);
                System.out.println(results);

                // Reset GUI for new input
                numbers.clear();
                displayField.setText("");
                sendButton.setVisible(false);
                countField.setText("");
                countLabel.setVisible(true);
                countField.setVisible(true);
                setButton.setVisible(true);

            } catch (IOException ex) { // If sending fails
                JOptionPane.showMessageDialog(frame, "Error sending data: " + ex.getMessage());
                System.err.println("Error sending data: " + ex.getMessage());
            }
        });

        frame.setVisible(true);// Make the window visible
    }
}