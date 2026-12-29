import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class secretaryHome extends JFrame{
    private JList newsList;
    private JList requestList;
    private JList messagesList;
    private JLabel nameLabel;
    private JLabel usernameLabel;
    private JLabel emailLabel;
    private JToolBar menu;
    private JPanel secretaryMenu;
    private JLabel timeLabel;
    private JLabel typeLabel;
    private User user;

    private DefaultListModel<String> requestListModel;


    public secretaryHome(JFrame parent, User user) {
        this.user = user;
        setTitle("Secretary Menu");
        setContentPane(secretaryMenu);
        setMinimumSize(new Dimension(1300, 800));
        setLocationRelativeTo(parent);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setVisible(true);

        JButton manageButton = new JButton("Manage Students");
        JButton crAccButton = new JButton("Create Accounts");
        JButton requestsButton = new JButton("Requests");
        JButton regulationsButton = new JButton("Regulations");
        JButton messageButton = new JButton("Send a Message");
        JButton emergencyButton = new JButton("Emergency");
        JButton profile = new JButton("My Profile");
        JButton logoutButton = new JButton("Logout");

        menu.add(manageButton);
        menu.add(new JSeparator(SwingConstants.VERTICAL)); // Add separator
        menu.add(crAccButton);
        menu.add(new JSeparator(SwingConstants.VERTICAL)); // Add separator
        menu.add(requestsButton);
        menu.add(new JSeparator(SwingConstants.VERTICAL));
        menu.add(regulationsButton);
        menu.add(new JSeparator(SwingConstants.VERTICAL));
        menu.add(messageButton);
        menu.add(new JSeparator(SwingConstants.VERTICAL));
        menu.add(emergencyButton);
        menu.add(new JSeparator(SwingConstants.VERTICAL));
        menu.add(profile);
        menu.add(new JSeparator(SwingConstants.VERTICAL));
        menu.add(logoutButton);

        logoutButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
                new Login(null);
            }
        });

        manageButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
                new manageStudents(null, user);
            }
        });

        regulationsButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
                new secretaryRegulations(null, user);
            }
        });

        profile.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
                secretaryProfile secrProfile = new secretaryProfile(null, user);
                secrProfile.setVisible(true);
            }
        });

        messageButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
                secretarySendMessage sendMessage = new secretarySendMessage(null, user);
                sendMessage.setVisible(true);
            }
        });

        requestsButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
                secretaryRequests requests = new secretaryRequests(null, user);
                requests.setVisible(true);
            }
        });

        crAccButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
                secretaryCrAccount crAcc = new secretaryCrAccount(null, user);
                crAcc.setVisible(true);
            }
        });

        emergencyButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
                secretaryEmergency emergency = new secretaryEmergency(null, user);
                emergency.setVisible(true);
            }
        });

        requestList.addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    // Get the selected request
                    String selectedRequest = (String) requestList.getSelectedValue();

                    // Extract the username
                    String[] parts = selectedRequest.split(", ");
                    String username = null;
                    for (String part : parts) {
                        if (part.startsWith("Username: ")) {
                            username = part.substring("Username: ".length());
                            break;
                        }
                    }

                    if (username != null) {
                        // Open a new window to display detailed information
                        displayRequestDetails(username);
                    } else {
                        System.out.println("Username not found in selected request: " + selectedRequest);
                        JOptionPane.showMessageDialog(null, "Error: Username not found", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }
        });




        requestListModel = new DefaultListModel<>();
        requestList.setModel(requestListModel);

        populateLabels();
        populateRequests();


        Timer timer = new Timer(1000, e -> updateTime());
        timer.start();
    }



    private void displayRequestDetails(String username) {
        try {
            Connection connection = DB_config.getConnection();
            String query = "SELECT * FROM requests WHERE username = ?";
            PreparedStatement preparedStatement = connection.prepareStatement(query);
            preparedStatement.setString(1, username);

            // Execute the query
            ResultSet resultSet = preparedStatement.executeQuery();

            // Check if result set has data
            if (resultSet.next()) {
                // Extract detailed information about the request
                int requestId = resultSet.getInt("idrequests");
                String name = resultSet.getString("name");
                String date = resultSet.getString("date_requested");
                String about = resultSet.getString("about");
                String userType = resultSet.getString("user_type");
                String emergency = resultSet.getString("emergency");

                // Create and display a new window with the detailed information
                JFrame requestDetailsFrame = new JFrame("Request Details");
                JPanel panel = new JPanel();
                panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
                panel.add(new JLabel("Request ID: " + requestId));
                panel.add(new JLabel("Username: " + username));
                panel.add(new JLabel("Name: " + name));
                panel.add(new JLabel("Date: " + date));
                panel.add(new JLabel("About: " + about));
                panel.add(new JLabel("User Type: " + userType));
                panel.add(new JLabel("Emergency: " + emergency));

                requestDetailsFrame.getContentPane().add(panel);
                requestDetailsFrame.pack();
                requestDetailsFrame.setLocationRelativeTo(null);
                requestDetailsFrame.setVisible(true);
            } else {
                JOptionPane.showMessageDialog(null, "Request details not found", "Error", JOptionPane.ERROR_MESSAGE);
            }

            // Close resources
            resultSet.close();
            preparedStatement.close();
            connection.close();
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }



    private void updateTime() {
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMMM yyyy HH:mm:ss");
        String formattedDateTime = now.format(formatter);
        timeLabel.setText(formattedDateTime);
    }

    private void populateLabels(){
        try {
            Connection connection = DB_config.getConnection();
            String query = "SELECT type, username, name, email FROM users WHERE username = '" + user.username + "'";
            PreparedStatement preparedStatement = connection.prepareStatement(query);

            // Execute the query
            ResultSet resultSet = preparedStatement.executeQuery();

            // Check if result set has data
            if (resultSet.next()) {
                // Update the JLabels with fetched information
                typeLabel.setText("Type: " + resultSet.getString("type"));
                nameLabel.setText("Name: " + resultSet.getString("name"));
                usernameLabel.setText("Username: " + resultSet.getString("username"));
                emailLabel.setText("Email: " + resultSet.getString("email"));
            }else {
                System.out.println("No data found for user ID: " + user.getId());
            }

            resultSet.close();
            preparedStatement.close();
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    private void populateRequests() {
        try {
            Connection connection = DB_config.getConnection();
            String query = "SELECT * FROM requests";
            PreparedStatement preparedStatement = connection.prepareStatement(query);

            ResultSet resultSet = preparedStatement.executeQuery();

            // Create a DefaultListModel to hold the data
            DefaultListModel<String> listModel = new DefaultListModel<>();

            // Iterate over the result set and add each row to the list model
            while (resultSet.next()) {

                int requestId = resultSet.getInt("idrequests");
                String username = resultSet.getString("username");
                String name = resultSet.getString("name");
                String date = resultSet.getString("date_requested");
                String about = resultSet.getString("about");
                String userType = resultSet.getString("user_type");



                String rowData = String.format("Username: %s, Date: %s" ,
                        username, date);

                // Add the row's data to the list model
                listModel.addElement(rowData);
            }

            // Set the populated list model to the requestList JList
            requestList.setModel(listModel);


            resultSet.close();
            preparedStatement.close();
            connection.close();
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

}

